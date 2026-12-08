package br.com.focinho.core.agenda;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import br.com.focinho.core.funcionamento.GradeSemanal;

/**
 * Calcula os horários livres de um dia para um serviço (RF02).
 *
 * <p>Classe pura: recebe tudo o que precisa (grade, folgas, ocupações, regras e o "agora") e não
 * acessa banco nem relógio. Isso deixa cada regra de negócio testável de forma rápida e
 * determinística.
 *
 * <p>Um horário está disponível quando:
 * <ol>
 * <li>o dia está dentro da janela de agendamento (RN03) e não é folga (RN08);</li>
 * <li>o atendimento inteiro cabe no funcionamento do dia e não encosta em pausa (RN08);</li>
 * <li>começa pelo menos {@code antecedenciaMinimaMinutos} depois de agora (RN03);</li>
 * <li>pelo menos um profissional está livre durante todo o atendimento (RN02), respeitando o
 * intervalo de deslocamento antes e depois de outros atendimentos (RN05).</li>
 * </ol>
 */
public final class CalculadoraDeDisponibilidade {

    private CalculadoraDeDisponibilidade() {
    }

    public record Regras(int antecedenciaMinimaMinutos, int janelaMaximaDias, int intervaloDeslocamentoMinutos,
            int passoMinutos) {
    }

    /** Período em que um profissional já está ocupado. */
    public record Ocupacao(UUID profissionalId, Instant inicio, Instant fim) {
    }

    public record Horario(ZonedDateTime inicio, ZonedDateTime fim, List<UUID> profissionaisLivres) {
    }

    /** Por que não há horário no dia. Ajuda o agente a explicar e sugerir outra data (IHC09). */
    public enum MotivoSemHorario {
        FORA_DA_JANELA("Essa data está fora do período em que a loja aceita agendamentos."),
        FOLGA("A loja não abre nessa data."),
        FECHADO("A loja não abre nesse dia da semana."),
        SEM_PROFISSIONAL("Não há profissional disponível nessa data."),
        SEM_HORARIO_LIVRE("Todos os horários desse dia já estão ocupados.");

        private final String mensagem;

        MotivoSemHorario(String mensagem) {
            this.mensagem = mensagem;
        }

        public String mensagem() {
            return mensagem;
        }
    }

    public record Resultado(LocalDate data, List<Horario> horarios, MotivoSemHorario motivoSemHorario) {

        static Resultado sem(LocalDate data, MotivoSemHorario motivo) {
            return new Resultado(data, List.of(), motivo);
        }
    }

    public static Resultado calcular(LocalDate data, ZoneId zona, GradeSemanal grade, Set<LocalDate> folgas,
            List<UUID> profissionais, List<Ocupacao> ocupacoes, int duracaoMinutos, Regras regras, Instant agora) {

        LocalDate hoje = agora.atZone(zona).toLocalDate();
        if (data.isBefore(hoje) || data.isAfter(hoje.plusDays(regras.janelaMaximaDias()))) {
            return Resultado.sem(data, MotivoSemHorario.FORA_DA_JANELA);
        }
        if (folgas.contains(data)) {
            return Resultado.sem(data, MotivoSemHorario.FOLGA);
        }
        Optional<GradeSemanal.Intervalo> expediente = grade.dias().stream()
                .filter(d -> d.diaSemana() == data.getDayOfWeek())
                .findFirst();
        if (expediente.isEmpty()) {
            return Resultado.sem(data, MotivoSemHorario.FECHADO);
        }
        if (profissionais.isEmpty()) {
            return Resultado.sem(data, MotivoSemHorario.SEM_PROFISSIONAL);
        }

        List<GradeSemanal.Intervalo> pausasDoDia = grade.pausas().stream()
                .filter(p -> p.diaSemana() == data.getDayOfWeek())
                .toList();
        Duration duracao = Duration.ofMinutes(duracaoMinutos);
        Duration deslocamento = Duration.ofMinutes(regras.intervaloDeslocamentoMinutos());
        Instant primeiroInicioPermitido = agora.plus(Duration.ofMinutes(regras.antecedenciaMinimaMinutos()));

        List<Horario> horarios = new ArrayList<>();
        int abertura = expediente.get().inicio().toSecondOfDay() / 60;
        int fechamento = expediente.get().fim().toSecondOfDay() / 60;
        // Itera em minutos do dia: o laço termina sempre, sem risco de "virar" a meia-noite.
        for (int minuto = abertura; minuto + duracaoMinutos <= fechamento; minuto += regras.passoMinutos()) {
            LocalTime inicio = LocalTime.ofSecondOfDay(minuto * 60L);
            LocalTime fim = inicio.plus(duracao);
            if (encostaEmPausa(inicio, fim, pausasDoDia)) {
                continue;
            }
            ZonedDateTime inicioNaZona = data.atTime(inicio).atZone(zona);
            if (inicioNaZona.toInstant().isBefore(primeiroInicioPermitido)) {
                continue;
            }
            ZonedDateTime fimNaZona = inicioNaZona.plus(duracao);
            List<UUID> livres = profissionaisLivres(profissionais, ocupacoes,
                    inicioNaZona.toInstant().minus(deslocamento), fimNaZona.toInstant().plus(deslocamento));
            if (!livres.isEmpty()) {
                horarios.add(new Horario(inicioNaZona, fimNaZona, livres));
            }
        }

        return horarios.isEmpty()
                ? Resultado.sem(data, MotivoSemHorario.SEM_HORARIO_LIVRE)
                : new Resultado(data, List.copyOf(horarios), null);
    }

    private static boolean encostaEmPausa(LocalTime inicio, LocalTime fim, List<GradeSemanal.Intervalo> pausas) {
        return pausas.stream().anyMatch(p -> inicio.isBefore(p.fim()) && p.inicio().isBefore(fim));
    }

    /** Profissionais sem nenhuma ocupação no período [de, ate), já ampliado pelo deslocamento. */
    private static List<UUID> profissionaisLivres(List<UUID> profissionais, List<Ocupacao> ocupacoes,
            Instant de, Instant ate) {
        Set<UUID> ocupados = new HashSet<>();
        for (Ocupacao o : ocupacoes) {
            if (o.inicio().isBefore(ate) && de.isBefore(o.fim())) {
                ocupados.add(o.profissionalId());
            }
        }
        return profissionais.stream().filter(p -> !ocupados.contains(p)).toList();
    }
}
