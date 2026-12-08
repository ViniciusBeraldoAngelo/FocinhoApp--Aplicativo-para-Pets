package br.com.focinho.core.funcionamento;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.focinho.core.comum.RecursoNaoEncontradoException;
import br.com.focinho.core.comum.RegraNegocioException;
import br.com.focinho.core.loja.Loja;
import br.com.focinho.core.loja.LojaService;

@Service
@Transactional
public class FuncionamentoService {

    private final HorarioFuncionamentoRepository horarios;
    private final PausaRepository pausas;
    private final FolgaRepository folgas;
    private final LojaService lojas;

    public FuncionamentoService(HorarioFuncionamentoRepository horarios, PausaRepository pausas,
            FolgaRepository folgas, LojaService lojas) {
        this.horarios = horarios;
        this.pausas = pausas;
        this.folgas = folgas;
        this.lojas = lojas;
    }

    /** Troca a grade inteira. A validação acontece antes de apagar qualquer coisa. */
    public GradeSemanal definirGrade(UUID lojaId, GradeSemanal grade) {
        lojas.garantirQueExiste(lojaId);
        horarios.deleteByLojaId(lojaId);
        pausas.deleteByLojaId(lojaId);
        // Sem o flush, o Hibernate insere antes de apagar e viola a unicidade (loja, dia).
        horarios.flush();
        pausas.flush();
        horarios.saveAll(grade.dias().stream().map(d -> new HorarioFuncionamento(lojaId, d)).toList());
        pausas.saveAll(grade.pausas().stream().map(p -> new Pausa(lojaId, p)).toList());
        return grade;
    }

    @Transactional(readOnly = true)
    public GradeSemanal buscarGrade(UUID lojaId) {
        lojas.garantirQueExiste(lojaId);
        Comparator<GradeSemanal.Intervalo> ordem = Comparator
                .comparing(GradeSemanal.Intervalo::diaSemana)
                .thenComparing(GradeSemanal.Intervalo::inicio);
        return new GradeSemanal(
                horarios.findByLojaId(lojaId).stream().map(HorarioFuncionamento::comoIntervalo).sorted(ordem).toList(),
                pausas.findByLojaId(lojaId).stream().map(Pausa::comoIntervalo).sorted(ordem).toList());
    }

    public Folga criarFolga(UUID lojaId, FuncionamentoApi.CriarFolga pedido) {
        Loja loja = lojas.buscar(lojaId);
        if (pedido.data().isBefore(hoje(loja))) {
            throw new RegraNegocioException("Não é possível cadastrar folga em data passada.");
        }
        if (folgas.existsByLojaIdAndData(lojaId, pedido.data())) {
            throw new RegraNegocioException("Já existe uma folga cadastrada nessa data.");
        }
        return folgas.save(new Folga(lojaId, pedido.data(), pedido.motivo()));
    }

    @Transactional(readOnly = true)
    public List<Folga> listarFolgasFuturas(UUID lojaId) {
        Loja loja = lojas.buscar(lojaId);
        return folgas.findByLojaIdAndDataGreaterThanEqualOrderByData(lojaId, hoje(loja));
    }

    @Transactional(readOnly = true)
    public boolean ehFolga(UUID lojaId, LocalDate data) {
        return folgas.existsByLojaIdAndData(lojaId, data);
    }

    public void removerFolga(UUID lojaId, UUID folgaId) {
        Folga folga = folgas.findByIdAndLojaId(folgaId, lojaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Folga não encontrada."));
        folgas.delete(folga);
    }

    private static LocalDate hoje(Loja loja) {
        return LocalDate.now(ZoneId.of(loja.getFusoHorario()));
    }
}
