package br.com.focinho.core.funcionamento;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import br.com.focinho.core.comum.RegraNegocioException;

/**
 * Grade semanal da loja: em que horário abre cada dia e quais pausas tem (RF09, RN08).
 * Classe de domínio pura, sem banco, para as regras serem testadas de forma rápida e isolada.
 */
public record GradeSemanal(List<Intervalo> dias, List<Intervalo> pausas) {

    public record Intervalo(DayOfWeek diaSemana, LocalTime inicio, LocalTime fim) {

        boolean contem(Intervalo outro) {
            return !outro.inicio.isBefore(inicio) && !outro.fim.isAfter(fim);
        }

        boolean sobrepoe(Intervalo outro) {
            return inicio.isBefore(outro.fim) && outro.inicio.isBefore(fim);
        }
    }

    public GradeSemanal {
        dias = List.copyOf(dias);
        pausas = List.copyOf(pausas);
        validar(dias, pausas);
    }

    private static void validar(List<Intervalo> dias, List<Intervalo> pausas) {
        Map<DayOfWeek, Intervalo> funcionamento = new EnumMap<>(DayOfWeek.class);
        for (Intervalo dia : dias) {
            exigirOrdem(dia, "O horário de abertura deve ser antes do fechamento");
            if (funcionamento.put(dia.diaSemana(), dia) != null) {
                throw new RegraNegocioException(nomeDoDia(dia.diaSemana()) + " foi informado mais de uma vez.");
            }
        }

        Map<DayOfWeek, List<Intervalo>> pausasPorDia = new EnumMap<>(DayOfWeek.class);
        for (Intervalo pausa : pausas) {
            exigirOrdem(pausa, "O início da pausa deve ser antes do fim");
            Intervalo dia = funcionamento.get(pausa.diaSemana());
            if (dia == null) {
                throw new RegraNegocioException("Há uma pausa em " + nomeDoDia(pausa.diaSemana())
                        + ", mas a loja não abre nesse dia.");
            }
            if (!dia.contem(pausa)) {
                throw new RegraNegocioException("A pausa de " + nomeDoDia(pausa.diaSemana())
                        + " precisa ficar dentro do horário de funcionamento.");
            }
            pausasPorDia.computeIfAbsent(pausa.diaSemana(), d -> new ArrayList<>()).add(pausa);
        }

        for (List<Intervalo> doDia : pausasPorDia.values()) {
            doDia.sort(Comparator.comparing(Intervalo::inicio));
            for (int i = 1; i < doDia.size(); i++) {
                if (doDia.get(i - 1).sobrepoe(doDia.get(i))) {
                    throw new RegraNegocioException("Há pausas sobrepostas em "
                            + nomeDoDia(doDia.get(i).diaSemana()) + ".");
                }
            }
        }
    }

    private static void exigirOrdem(Intervalo intervalo, String mensagem) {
        if (!intervalo.inicio().isBefore(intervalo.fim())) {
            throw new RegraNegocioException(mensagem + " (" + nomeDoDia(intervalo.diaSemana()) + ").");
        }
    }

    static String nomeDoDia(DayOfWeek dia) {
        return switch (dia) {
            case MONDAY -> "segunda-feira";
            case TUESDAY -> "terça-feira";
            case WEDNESDAY -> "quarta-feira";
            case THURSDAY -> "quinta-feira";
            case FRIDAY -> "sexta-feira";
            case SATURDAY -> "sábado";
            case SUNDAY -> "domingo";
        };
    }
}
