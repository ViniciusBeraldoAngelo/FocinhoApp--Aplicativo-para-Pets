package br.com.focinho.core.servico;

import java.time.Instant;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import br.com.focinho.core.comum.Porte;
import br.com.focinho.core.comum.RegraNegocioException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/** Serviço oferecido pela loja (banho, tosa...), com preço e duração por porte (RF08). */
@Entity
@Table(name = "servico")
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loja_id", nullable = false, updatable = false)
    private UUID lojaId;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false)
    private boolean ativo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "servico_preco", joinColumns = @JoinColumn(name = "servico_id"))
    private Set<PrecoPorPorte> precos = new HashSet<>();

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Servico() {
    }

    public Servico(UUID lojaId, String nome, String descricao, Collection<PrecoPorPorte> precos) {
        this.lojaId = lojaId;
        this.ativo = true;
        atualizar(nome, descricao, true, precos);
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
    }

    public void atualizar(String nome, String descricao, boolean ativo, Collection<PrecoPorPorte> novosPrecos) {
        validarPrecos(novosPrecos);
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = ativo;
        this.precos.clear();
        this.precos.addAll(novosPrecos);
    }

    /** Um serviço precisa de ao menos um porte, e cada porte aparece uma vez só. */
    static void validarPrecos(Collection<PrecoPorPorte> precos) {
        if (precos == null || precos.isEmpty()) {
            throw new RegraNegocioException("Informe o preço e a duração de pelo menos um porte.");
        }
        Set<Porte> vistos = EnumSet.noneOf(Porte.class);
        for (PrecoPorPorte preco : precos) {
            if (!vistos.add(preco.porte())) {
                throw new RegraNegocioException("O porte " + preco.porte() + " foi informado mais de uma vez.");
            }
        }
    }

    public Optional<PrecoPorPorte> precoPara(Porte porte) {
        return precos.stream().filter(p -> p.porte() == porte).findFirst();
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

    public String getDescricao() {
        return descricao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    /** Preços em ordem de porte, do menor para o maior. */
    public List<PrecoPorPorte> getPrecos() {
        return precos.stream().sorted(Comparator.comparing(PrecoPorPorte::porte)).toList();
    }
}
