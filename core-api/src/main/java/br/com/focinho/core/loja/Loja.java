package br.com.focinho.core.loja;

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

/** A loja é o "tenant": todo dado de agenda pertence a exatamente uma loja (RF15, RNF02). */
@Entity
@Table(name = "loja")
public class Loja {

    static final int ANTECEDENCIA_PADRAO_MINUTOS = 120; // RN03
    static final int JANELA_PADRAO_DIAS = 30; // RN03
    static final int PRAZO_CANCELAMENTO_PADRAO_HORAS = 12; // RN04
    static final int DESLOCAMENTO_PADRAO_MOVEL_MINUTOS = 30; // RN05

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoLoja tipo;

    @Column(name = "antecedencia_minima_minutos", nullable = false)
    private int antecedenciaMinimaMinutos;

    @Column(name = "janela_maxima_dias", nullable = false)
    private int janelaMaximaDias;

    @Column(name = "prazo_cancelamento_horas", nullable = false)
    private int prazoCancelamentoHoras;

    @Column(name = "intervalo_deslocamento_minutos", nullable = false)
    private int intervaloDeslocamentoMinutos;

    @Column(name = "nome_atendente_virtual", nullable = false, length = 60)
    private String nomeAtendenteVirtual;

    @Column(name = "fuso_horario", nullable = false, length = 60)
    private String fusoHorario;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Loja() {
    }

    public Loja(String nome, TipoLoja tipo) {
        this.nome = nome;
        this.tipo = tipo;
        this.antecedenciaMinimaMinutos = ANTECEDENCIA_PADRAO_MINUTOS;
        this.janelaMaximaDias = JANELA_PADRAO_DIAS;
        this.prazoCancelamentoHoras = PRAZO_CANCELAMENTO_PADRAO_HORAS;
        this.intervaloDeslocamentoMinutos = tipo == TipoLoja.MOVEL ? DESLOCAMENTO_PADRAO_MOVEL_MINUTOS : 0;
        this.nomeAtendenteVirtual = "Focinho";
        this.fusoHorario = "America/Sao_Paulo";
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
    }

    public void atualizarConfiguracoes(String nome, int antecedenciaMinimaMinutos, int janelaMaximaDias,
            int prazoCancelamentoHoras, int intervaloDeslocamentoMinutos, String nomeAtendenteVirtual) {
        this.nome = nome;
        this.antecedenciaMinimaMinutos = antecedenciaMinimaMinutos;
        this.janelaMaximaDias = janelaMaximaDias;
        this.prazoCancelamentoHoras = prazoCancelamentoHoras;
        this.intervaloDeslocamentoMinutos = intervaloDeslocamentoMinutos;
        this.nomeAtendenteVirtual = nomeAtendenteVirtual;
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public TipoLoja getTipo() {
        return tipo;
    }

    public int getAntecedenciaMinimaMinutos() {
        return antecedenciaMinimaMinutos;
    }

    public int getJanelaMaximaDias() {
        return janelaMaximaDias;
    }

    public int getPrazoCancelamentoHoras() {
        return prazoCancelamentoHoras;
    }

    public int getIntervaloDeslocamentoMinutos() {
        return intervaloDeslocamentoMinutos;
    }

    public String getNomeAtendenteVirtual() {
        return nomeAtendenteVirtual;
    }

    public String getFusoHorario() {
        return fusoHorario;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
