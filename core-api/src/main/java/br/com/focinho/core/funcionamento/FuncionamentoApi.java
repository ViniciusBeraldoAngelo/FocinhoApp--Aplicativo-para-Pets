package br.com.focinho.core.funcionamento;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class FuncionamentoApi {

    private FuncionamentoApi() {
    }

    public record Intervalo(
            @NotNull(message = "Informe o dia da semana.") DayOfWeek diaSemana,
            @NotNull(message = "Informe o horário de início.") LocalTime inicio,
            @NotNull(message = "Informe o horário de fim.") LocalTime fim) {

        GradeSemanal.Intervalo paraDominio() {
            return new GradeSemanal.Intervalo(diaSemana, inicio, fim);
        }

        static Intervalo de(GradeSemanal.Intervalo i) {
            return new Intervalo(i.diaSemana(), i.inicio(), i.fim());
        }
    }

    /** Substitui a grade inteira de uma vez: o painel envia a semana completa. */
    public record Grade(
            @NotNull(message = "Informe os dias de funcionamento.") List<@Valid Intervalo> dias,
            List<@Valid Intervalo> pausas) {

        GradeSemanal paraDominio() {
            return new GradeSemanal(
                    dias.stream().map(Intervalo::paraDominio).toList(),
                    pausas == null ? List.of() : pausas.stream().map(Intervalo::paraDominio).toList());
        }

        static Grade de(GradeSemanal grade) {
            return new Grade(grade.dias().stream().map(Intervalo::de).toList(),
                    grade.pausas().stream().map(Intervalo::de).toList());
        }
    }

    public record CriarFolga(
            @NotNull(message = "Informe a data da folga.") LocalDate data,
            @Size(max = 200) String motivo) {
    }

    public record FolgaResposta(UUID id, LocalDate data, String motivo) {

        static FolgaResposta de(Folga f) {
            return new FolgaResposta(f.getId(), f.getData(), f.getMotivo());
        }
    }
}
