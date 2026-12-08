package br.com.focinho.core.agenda;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Horario;
import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Resultado;
import br.com.focinho.core.agenda.DisponibilidadeService.Disponibilidade;
import br.com.focinho.core.comum.ConflitoException;
import br.com.focinho.core.comum.Porte;
import br.com.focinho.core.comum.RecursoNaoEncontradoException;
import br.com.focinho.core.comum.RegraNegocioException;
import br.com.focinho.core.loja.Loja;
import br.com.focinho.core.loja.LojaService;
import br.com.focinho.core.profissional.Profissional;
import br.com.focinho.core.profissional.ProfissionalRepository;
import br.com.focinho.core.servico.Servico;
import br.com.focinho.core.servico.ServicoRepository;
import br.com.focinho.core.tutor.Pet;
import br.com.focinho.core.tutor.PetRepository;
import br.com.focinho.core.tutor.TutorService;

/**
 * Agendar, remarcar e cancelar (RF03, RF04, RF05, RF12).
 *
 * <p>Proteção em duas camadas contra dupla reserva (ADR-0004):
 * <ol>
 * <li>a aplicação só aceita um horário que a calculadora de disponibilidade oferece agora;</li>
 * <li>o banco recusa dois bloqueios sobrepostos do mesmo profissional, o que cobre o caso de
 * duas pessoas confirmarem o mesmo horário ao mesmo tempo (RN06).</li>
 * </ol>
 */
@Service
@Transactional
public class AgendamentoService {

    /** Nome da exclusion constraint criada na migração V3. */
    static final String TRAVA_DUPLA_RESERVA = "ex_agendamento_sem_sobreposicao";

    private static final Set<StatusAgendamento> ATIVOS = Set.of(StatusAgendamento.RESERVADO,
            StatusAgendamento.CONFIRMADO);

    private final AgendamentoRepository agendamentos;
    private final DisponibilidadeService disponibilidade;
    private final LojaService lojas;
    private final TutorService tutores;
    private final ServicoRepository servicos;
    private final PetRepository pets;
    private final ProfissionalRepository profissionais;
    private final Clock relogio;

    public AgendamentoService(AgendamentoRepository agendamentos, DisponibilidadeService disponibilidade,
            LojaService lojas, TutorService tutores, ServicoRepository servicos, PetRepository pets,
            ProfissionalRepository profissionais, Clock relogio) {
        this.agendamentos = agendamentos;
        this.disponibilidade = disponibilidade;
        this.lojas = lojas;
        this.tutores = tutores;
        this.servicos = servicos;
        this.pets = pets;
        this.profissionais = profissionais;
        this.relogio = relogio;
    }

    /** Agendamento com os nomes que o agente e o painel exibem. */
    public record Detalhe(Agendamento agendamento, String pet, String servico, String profissional, ZoneId zona) {
    }

    private record Escolha(UUID profissionalId, Instant inicio, Instant fim, int precoCentavos) {
    }

    public Detalhe agendar(UUID lojaId, AgendamentoApi.NovoAgendamento pedido) {
        Loja loja = lojas.buscar(lojaId);
        Pet pet = tutores.buscarPet(lojaId, pedido.tutorId(), pedido.petId());
        Escolha escolha = escolherHorario(loja, pedido.servicoId(), pet.getPorte(), pedido.inicio().toInstant(),
                pedido.profissionalId(), null);

        Agendamento agendamento = new Agendamento(lojaId, escolha.profissionalId(), pedido.tutorId(), pet.getId(),
                pedido.servicoId(), escolha.inicio(), escolha.fim(), escolha.precoCentavos(), deslocamento(loja));
        return detalhar(List.of(salvarComTrava(agendamento)), loja).getFirst();
    }

    public Detalhe remarcar(UUID lojaId, UUID agendamentoId, AgendamentoApi.Remarcacao pedido) {
        Loja loja = lojas.buscar(lojaId);
        Agendamento agendamento = buscarDoTutor(lojaId, agendamentoId, pedido.tutorId());
        agendamento.exigirQuePodeAlterar(agora(), "remarcar");
        Pet pet = tutores.buscarPet(lojaId, agendamento.getTutorId(), agendamento.getPetId());

        Escolha escolha = escolherHorario(loja, agendamento.getServicoId(), pet.getPorte(),
                pedido.inicio().toInstant(), pedido.profissionalId(), agendamento.getId());
        agendamento.remarcar(escolha.profissionalId(), escolha.inicio(), escolha.fim(), deslocamento(loja), agora());
        return detalhar(List.of(salvarComTrava(agendamento)), loja).getFirst();
    }

    public Detalhe cancelar(UUID lojaId, UUID agendamentoId, UUID tutorId) {
        Loja loja = lojas.buscar(lojaId);
        Agendamento agendamento = buscarDoTutor(lojaId, agendamentoId, tutorId);
        agendamento.cancelar(agora(), loja.getPrazoCancelamentoHoras());
        return detalhar(List.of(agendamento), loja).getFirst();
    }

    @Transactional(readOnly = true)
    public Detalhe buscar(UUID lojaId, UUID agendamentoId) {
        Loja loja = lojas.buscar(lojaId);
        return detalhar(List.of(buscarDoTutor(lojaId, agendamentoId, null)), loja).getFirst();
    }

    /** Agenda de um dia da loja, para o painel (RF11). */
    @Transactional(readOnly = true)
    public List<Detalhe> listarDoDia(UUID lojaId, LocalDate data, UUID profissionalId) {
        Loja loja = lojas.buscar(lojaId);
        ZoneId zona = ZoneId.of(loja.getFusoHorario());
        List<Agendamento> doDia = agendamentos.findByLojaIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
                        lojaId, data.atStartOfDay(zona).toInstant(), data.plusDays(1).atStartOfDay(zona).toInstant())
                .stream()
                .filter(a -> profissionalId == null || a.getProfissionalId().equals(profissionalId))
                .toList();
        return detalhar(doDia, loja);
    }

    /** Próximos agendamentos ativos do tutor, para o agente responder "o que eu tenho marcado?" (RF07). */
    @Transactional(readOnly = true)
    public List<Detalhe> listarDoTutor(UUID lojaId, UUID tutorId) {
        Loja loja = lojas.buscar(lojaId);
        tutores.buscar(lojaId, tutorId);
        return detalhar(agendamentos.findByLojaIdAndTutorIdAndStatusInAndInicioGreaterThanEqualOrderByInicio(
                lojaId, tutorId, ATIVOS, agora()), loja);
    }

    private Escolha escolherHorario(Loja loja, UUID servicoId, Porte porte, Instant inicio, UUID profissionalId,
            UUID ignorarAgendamentoId) {
        LocalDate data = inicio.atZone(ZoneId.of(loja.getFusoHorario())).toLocalDate();
        Disponibilidade d = disponibilidade.consultar(loja.getId(), servicoId, porte, data, profissionalId,
                ignorarAgendamentoId);
        Resultado resultado = d.resultado();
        Horario horario = resultado.horarios().stream()
                .filter(h -> h.inicio().toInstant().equals(inicio))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Esse horário não está disponível. "
                        + (resultado.motivoSemHorario() != null
                                ? resultado.motivoSemHorario().mensagem()
                                : "Consulte os horários livres e escolha um deles.")));
        UUID escolhido = profissionalId != null ? profissionalId : horario.profissionaisLivres().getFirst();
        return new Escolha(escolhido, horario.inicio().toInstant(), horario.fim().toInstant(),
                d.preco().precoCentavos());
    }

    /** A segunda camada: se outra transação reservou o mesmo período, o banco recusa e viramos 409. */
    private Agendamento salvarComTrava(Agendamento agendamento) {
        try {
            return agendamentos.saveAndFlush(agendamento);
        } catch (DataIntegrityViolationException e) {
            if (violouTravaDeDuplaReserva(e)) {
                throw new ConflitoException(
                        "Esse horário acabou de ser reservado. Consulte os horários livres e escolha outro.");
            }
            throw e;
        }
    }

    static boolean violouTravaDeDuplaReserva(Throwable erro) {
        for (Throwable t = erro; t != null; t = t.getCause()) {
            if (t.getMessage() != null && t.getMessage().contains(TRAVA_DUPLA_RESERVA)) {
                return true;
            }
        }
        return false;
    }

    /** Com {@code tutorId}, só encontra agendamentos daquele tutor (RN07); sem, qualquer um da loja. */
    private Agendamento buscarDoTutor(UUID lojaId, UUID agendamentoId, UUID tutorId) {
        return agendamentos.findByIdAndLojaId(agendamentoId, lojaId)
                .filter(a -> tutorId == null || a.getTutorId().equals(tutorId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado."));
    }

    private List<Detalhe> detalhar(List<Agendamento> lista, Loja loja) {
        ZoneId zona = ZoneId.of(loja.getFusoHorario());
        Map<UUID, String> nomesServicos = nomes(servicos.findAllById(ids(lista, Agendamento::getServicoId)),
                Servico::getId, Servico::getNome);
        Map<UUID, String> nomesPets = nomes(pets.findAllById(ids(lista, Agendamento::getPetId)),
                Pet::getId, Pet::getNome);
        Map<UUID, String> nomesProfissionais = nomes(
                profissionais.findAllById(ids(lista, Agendamento::getProfissionalId)),
                Profissional::getId, Profissional::getNome);
        return lista.stream()
                .map(a -> new Detalhe(a, nomesPets.get(a.getPetId()), nomesServicos.get(a.getServicoId()),
                        nomesProfissionais.get(a.getProfissionalId()), zona))
                .toList();
    }

    private static Set<UUID> ids(List<Agendamento> lista, Function<Agendamento, UUID> campo) {
        return lista.stream().map(campo).collect(Collectors.toSet());
    }

    private static <T> Map<UUID, String> nomes(List<T> itens, Function<T, UUID> id, Function<T, String> nome) {
        return itens.stream().collect(Collectors.toMap(id, nome));
    }

    private static Duration deslocamento(Loja loja) {
        return Duration.ofMinutes(loja.getIntervaloDeslocamentoMinutos());
    }

    private Instant agora() {
        return Instant.now(relogio);
    }
}
