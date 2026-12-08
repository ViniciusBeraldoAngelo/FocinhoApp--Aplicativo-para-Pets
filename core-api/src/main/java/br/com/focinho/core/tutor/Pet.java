package br.com.focinho.core.tutor;

import java.time.Instant;
import java.util.UUID;

import br.com.focinho.core.comum.Porte;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/** Pet de um tutor. O porte define preço e duração do atendimento (RN01). */
@Entity
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loja_id", nullable = false, updatable = false)
    private UUID lojaId;

    @Column(name = "tutor_id", nullable = false, updatable = false)
    private UUID tutorId;

    @Column(nullable = false, length = 60)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Especie especie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Porte porte;

    @Column(length = 60)
    private String raca;

    /** Ex.: "agressivo com secador", "alérgico a perfume", "idoso". */
    @Column(length = 500)
    private String observacoes;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Pet() {
    }

    public Pet(UUID lojaId, UUID tutorId, String nome, Especie especie, Porte porte, String raca,
            String observacoes) {
        this.lojaId = lojaId;
        this.tutorId = tutorId;
        this.nome = nome;
        this.especie = especie;
        this.porte = porte;
        this.raca = raca;
        this.observacoes = observacoes;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTutorId() {
        return tutorId;
    }

    public String getNome() {
        return nome;
    }

    public Especie getEspecie() {
        return especie;
    }

    public Porte getPorte() {
        return porte;
    }

    public String getRaca() {
        return raca;
    }

    public String getObservacoes() {
        return observacoes;
    }
}
