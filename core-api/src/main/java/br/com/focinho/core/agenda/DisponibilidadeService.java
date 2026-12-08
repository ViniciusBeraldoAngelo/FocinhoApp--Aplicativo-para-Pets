package br.com.focinho.core.agenda;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Ocupacao;
import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Regras;
import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Resultado;
import br.com.focinho.core.comum.Porte;
import br.com.focinho.core.comum.RecursoNaoEncontradoException;
import br.com.focinho.core.comum.RegraNegocioException;
import br.com.focinho.core.funcionamento.FuncionamentoService;
import br.com.focinho.core.loja.Loja;
import br.com.focinho.core.loja.LojaService;
import br.com.focinho.core.profissional.Profissional;
import br.com.focinho.core.profissional.ProfissionalService;
import br.com.focinho.core.servico.PrecoPorPorte;
import br.com.focinho.core.servico.Servico;
import br.com.focinho.core.servico.ServicoService;

/** Junta os dados do banco e entrega para a calculadora, que decide os horários livres. */
@Service
@Transactional(readOnly = true)
public class DisponibilidadeService {

    /**
     * De quanto em quanto tempo os horários começam (8:00, 8:30, 9:00...).
     * Hipótese a validar com o tosador do piloto; pode virar configuração da loja.
     */
    static final int PASSO_MINUTOS = 30;

    private final LojaService lojas;
    private final ServicoService servicos;
    private final ProfissionalService profissionais;
    private final FuncionamentoService funcionamento;
    private final AgendamentoRepository agendamentos;
    private final Clock relogio;

    public DisponibilidadeService(LojaService lojas, ServicoService servicos, ProfissionalService profissionais,
            FuncionamentoService funcionamento, AgendamentoRepository agendamentos, Clock relogio) {
        this.lojas = lojas;
        this.servicos = servicos;
        this.profissionais = profissionais;
        this.funcionamento = funcionamento;
        this.agendamentos = agendamentos;
        this.relogio = relogio;
    }

    public record Disponibilidade(Servico servico, PrecoPorPorte preco, Resultado resultado) {
    }

    public Disponibilidade consultar(UUID lojaId, UUID servicoId, Porte porte, LocalDate data, UUID profissionalId) {
        return consultar(lojaId, servicoId, porte, data, profissionalId, null);
    }

    /**
     * @param ignorarAgendamentoId agendamento que não conta como ocupação. Usado na remarcação:
     *                             o horário atual do próprio agendamento não pode bloquear a mudança.
     */
    public Disponibilidade consultar(UUID lojaId, UUID servicoId, Porte porte, LocalDate data, UUID profissionalId,
            UUID ignorarAgendamentoId) {
        Loja loja = lojas.buscar(lojaId);
        Servico servico = servicos.buscar(lojaId, servicoId);
        if (!servico.isAtivo()) {
            throw new RegraNegocioException("O serviço \"" + servico.getNome() + "\" não está disponível no momento.");
        }
        PrecoPorPorte preco = servico.precoPara(porte).orElseThrow(() -> new RegraNegocioException(
                "O serviço \"" + servico.getNome() + "\" não é oferecido para pets de porte " + porte + "."));

        List<UUID> candidatos = profissionais.listar(lojaId, true).stream()
                .map(Profissional::getId)
                .filter(id -> profissionalId == null || id.equals(profissionalId))
                .toList();
        if (profissionalId != null && candidatos.isEmpty()) {
            throw new RecursoNaoEncontradoException("Profissional não encontrado ou inativo.");
        }

        ZoneId zona = ZoneId.of(loja.getFusoHorario());
        Regras regras = new Regras(loja.getAntecedenciaMinimaMinutos(), loja.getJanelaMaximaDias(),
                loja.getIntervaloDeslocamentoMinutos(), PASSO_MINUTOS);

        Resultado resultado = CalculadoraDeDisponibilidade.calcular(data, zona,
                funcionamento.buscarGrade(lojaId),
                funcionamento.ehFolga(lojaId, data) ? Set.of(data) : Set.of(),
                candidatos,
                ocupacoesDoDia(lojaId, data, zona, regras.intervaloDeslocamentoMinutos(), ignorarAgendamentoId),
                preco.duracaoMinutos(), regras, Instant.now(relogio));
        return new Disponibilidade(servico, preco, resultado);
    }

    /** Busca o dia inteiro, com folga do deslocamento para pegar atendimentos que encostam nas bordas. */
    private List<Ocupacao> ocupacoesDoDia(UUID lojaId, LocalDate data, ZoneId zona, int deslocamentoMinutos,
            UUID ignorarAgendamentoId) {
        Duration margem = Duration.ofMinutes(deslocamentoMinutos);
        Instant de = data.atStartOfDay(zona).toInstant().minus(margem);
        Instant ate = data.plusDays(1).atStartOfDay(zona).toInstant().plus(margem);
        return agendamentos.findByLojaIdAndStatusNotAndInicioLessThanAndFimGreaterThan(
                        lojaId, StatusAgendamento.CANCELADO, ate, de)
                .stream()
                .filter(a -> !a.getId().equals(ignorarAgendamentoId))
                .map(a -> new Ocupacao(a.getProfissionalId(), a.getInicio(), a.getFim()))
                .toList();
    }
}
