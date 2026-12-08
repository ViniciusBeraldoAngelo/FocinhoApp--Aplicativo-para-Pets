package br.com.focinho.core.agenda;

import java.time.Instant;
import java.util.UUID;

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

    @Column(name = "servico_id", nullable = false)
    private UUID servicoId;

    @Column(nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private Instant fim;

    /** Preço no momento da marcação: se a loja mudar a tabela depois, o combinado não muda. */
    @Column(name = "preco_centavos", nullable = false)
    private int precoCentavos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private StatusAgendamento status;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Agendamento() {
    }

    public Agendamento(UUID lojaId, UUID profissionalId, UUID tutorId, UUID petId, UUID servicoId,
            Instant inicio, Instant fim, int precoCentavos) {
        this.lojaId = lojaId;
        this.profissionalId = profissionalId;
        this.tutorId = tutorId;
        this.petId = petId;
        this.servicoId = servicoId;
        this.inicio = inicio;
        this.fim = fim;
        this.precoCentavos = precoCentavos;
        this.status = StatusAgendamento.RESERVADO;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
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

    public int getPrecoCentavos() {
        return precoCentavos;
    }

    public StatusAgendamento getStatus() {
        return status;
    }
}
