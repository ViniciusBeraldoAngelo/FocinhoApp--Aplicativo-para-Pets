package br.com.focinho.core.agenda;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import br.com.focinho.core.comum.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Um atendimento marcado. Os horários ficam em UTC (Instant); a conversão para o fuso
 * da loja acontece só na hora de calcular e exibir (ADR-0003).
 *
 * <p>As regras de estado (o que pode ser remarcado ou cancelado, e quando) ficam aqui dentro,
 * e não no serviço: assim nenhum caminho do sistema consegue pular uma delas.
 */
@Entity
@Table(name = "agendamento")
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loja_id", nullable = false, updatable = false)
    private UUID lojaId;

    @Column(name = "profissional_id", nullable = false)
    private UUID profissionalId;

    @Column(name = "tutor_id", nullable = false, updatable = false)
    private UUID tutorId;

    @Column(name = "pet_id", nullable = false, updatable = false)
    private UUID petId;

    @Column(name = "servico_id", nullable = false, updatable = false)
    private UUID servicoId;

    @Column(nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private Instant fim;

    /** Período travado na agenda do profissional: atendimento + metade do deslocamento de cada lado (ADR-0004). */
    @Column(name = "bloqueio_inicio", nullable = false)
    private Instant bloqueioInicio;

    @Column(name = "bloqueio_fim", nullable = false)
    private Instant bloqueioFim;

    /** Preço no momento da marcação: se a loja mudar a tabela depois, o combinado não muda. */
    @Column(name = "preco_centavos", nullable = false, updatable = false)
    private int precoCentavos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private StatusAgendamento status;

    @Column(name = "cancelado_em")
    private Instant canceladoEm;

    /** Cancelado depois do prazo da loja (RN04): o dono precisa ser avisado. */
    @Column(name = "cancelamento_tardio", nullable = false)
    private boolean cancelamentoTardio;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Agendamento() {
    }

    public Agendamento(UUID lojaId, UUID profissionalId, UUID tutorId, UUID petId, UUID servicoId,
            Instant inicio, Instant fim, int precoCentavos) {
        this(lojaId, profissionalId, tutorId, petId, servicoId, inicio, fim, precoCentavos, Duration.ZERO);
    }

    public Agendamento(UUID lojaId, UUID profissionalId, UUID tutorId, UUID petId, UUID servicoId,
            Instant inicio, Instant fim, int precoCentavos, Duration deslocamento) {
        this.lojaId = lojaId;
        this.tutorId = tutorId;
        this.petId = petId;
        this.servicoId = servicoId;
        this.precoCentavos = precoCentavos;
        this.status = StatusAgendamento.RESERVADO;
        definirHorario(profissionalId, inicio, fim, deslocamento);
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
    }

    /** RF04: troca o horário mantendo o mesmo agendamento. Volta a RESERVADO até nova confirmação. */
    public void remarcar(UUID novoProfissionalId, Instant novoInicio, Instant novoFim, Duration deslocamento,
            Instant agora) {
        exigirQuePodeAlterar(agora, "remarcar");
        definirHorario(novoProfissionalId, novoInicio, novoFim, deslocamento);
        this.status = StatusAgendamento.RESERVADO;
    }

    /**
     * RF05 e RN04: cancela e libera o horário. O cancelamento é sempre aceito antes do início;
     * depois do prazo da loja ele é marcado como tardio, para o dono ser avisado.
     */
    public void cancelar(Instant agora, int prazoCancelamentoHoras) {
        exigirQuePodeAlterar(agora, "cancelar");
        this.status = StatusAgendamento.CANCELADO;
        this.canceladoEm = agora;
        this.cancelamentoTardio = agora.isAfter(inicio.minus(Duration.ofHours(prazoCancelamentoHoras)));
    }

    /** Também usado pelo serviço, para dar o erro certo antes de procurar um novo horário. */
    void exigirQuePodeAlterar(Instant agora, String acao) {
        if (status == StatusAgendamento.CANCELADO) {
            throw new RegraNegocioException("Não é possível " + acao + " um agendamento que já foi cancelado.");
        }
        if (status == StatusAgendamento.CONCLUIDO) {
            throw new RegraNegocioException("Não é possível " + acao + " um atendimento já concluído.");
        }
        if (!agora.isBefore(inicio)) {
            throw new RegraNegocioException("Não é possível " + acao + " um atendimento que já começou.");
        }
    }

    private void definirHorario(UUID profissionalId, Instant inicio, Instant fim, Duration deslocamento) {
        if (!inicio.isBefore(fim)) {
            throw new IllegalArgumentException("O início deve ser antes do fim.");
        }
        Duration metade = deslocamento.dividedBy(2);
        this.profissionalId = profissionalId;
        this.inicio = inicio;
        this.fim = fim;
        this.bloqueioInicio = inicio.minus(metade);
        this.bloqueioFim = fim.plus(metade);
    }

    public UUID getId() {
        return id;
    }

    public UUID getLojaId() {
        return lojaId;
    }

    public UUID getProfissionalId() {
        return profissionalId;
    }

    public UUID getTutorId() {
        return tutorId;
    }

    public UUID getPetId() {
        return petId;
    }

    public UUID getServicoId() {
        return servicoId;
    }

    public Instant getInicio() {
        return inicio;
    }

    public Instant getFim() {
        return fim;
    }

    public Instant getBloqueioInicio() {
        return bloqueioInicio;
    }

    public Instant getBloqueioFim() {
        return bloqueioFim;
    }

    public int getPrecoCentavos() {
        return precoCentavos;
    }

    public StatusAgendamento getStatus() {
        return status;
    }

    public boolean isCancelamentoTardio() {
        return cancelamentoTardio;
    }
}
