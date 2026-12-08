package br.com.focinho.core.funcionamento;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Data em que a loja não abre (feriado, férias). Nenhum horário é oferecido nela (RN08). */
@Entity
@Table(name = "folga")
public class Folga {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loja_id", nullable = false, updatable = false)
    private UUID lojaId;

    @Column(nullable = false)
    private LocalDate data;

    @Column(length = 200)
    private String motivo;

    protected Folga() {
    }

    public Folga(UUID lojaId, LocalDate data, String motivo) {
        this.lojaId = lojaId;
        this.data = data;
        this.motivo = motivo;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public String getMotivo() {
        return motivo;
    }
}
