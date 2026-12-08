package br.com.focinho.core.tutor;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Cliente da loja. Identificado pelo telefone, que é único dentro da loja (RN07).
 * Guarda só o necessário (RNF01): nome, telefone e, para o tosador móvel, endereço.
 */
@Entity
@Table(name = "tutor")
public class Tutor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loja_id", nullable = false, updatable = false)
    private UUID lojaId;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(length = 300)
    private String endereco;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Tutor() {
    }

    public Tutor(UUID lojaId, String nome, String telefoneNormalizado, String endereco) {
        this.lojaId = lojaId;
        this.nome = nome;
        this.telefone = telefoneNormalizado;
        this.endereco = endereco;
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

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEndereco() {
        return endereco;
    }
}
