package br.com.focinho.core.funcionamento;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "horario_funcionamento")
public class HorarioFuncionamento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loja_id", nullable = false, updatable = false)
    private UUID lojaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, length = 10)
    private DayOfWeek diaSemana;

    @Column(nullable = false)
    private LocalTime abertura;

    @Column(nullable = false)
    private LocalTime fechamento;

    protected HorarioFuncionamento() {
    }

    public HorarioFuncionamento(UUID lojaId, GradeSemanal.Intervalo intervalo) {
        this.lojaId = lojaId;
        this.diaSemana = intervalo.diaSemana();
        this.abertura = intervalo.inicio();
        this.fechamento = intervalo.fim();
    }

    public GradeSemanal.Intervalo comoIntervalo() {
        return new GradeSemanal.Intervalo(diaSemana, abertura, fechamento);
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }
}
