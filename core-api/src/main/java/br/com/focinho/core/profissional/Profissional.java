package br.com.focinho.core.profissional;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/** Quem executa o banho e tosa. Cada profissional tem agenda própria (RF10, RN02). */
@Entity
@Table(name = "profissional")
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loja_id", nullable = false, updatable = false)
    private UUID lojaId;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Profissional() {
    }

    public Profissional(UUID lojaId, String nome) {
        this.lojaId = lojaId;
        this.nome = nome;
        this.ativo = true;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
    }

    public void atualizar(String nome, boolean ativo) {
        this.nome = nome;
        this.ativo = ativo;
    }

    public UUID getId() {
        return id;
    }

    public UUID getLojaId() {
        return lojaId;
    }

    public String getNome() {
        return nome;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
