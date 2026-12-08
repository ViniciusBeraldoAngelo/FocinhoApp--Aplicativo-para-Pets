package br.com.focinho.core.agenda;

import static java.time.DayOfWeek.MONDAY;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Horario;
import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.MotivoSemHorario;
import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Ocupacao;
import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Regras;
import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.Resultado;
import br.com.focinho.core.funcionamento.GradeSemanal;
import br.com.focinho.core.funcionamento.GradeSemanal.Intervalo;

/** RF02, RN01, RN02, RN03, RN05 e RN08. */
class CalculadoraDeDisponibilidadeTest {

    private static final ZoneId GOIANIA = ZoneId.of("America/Sao_Paulo");
    /** Segunda-feira. */
    private static final LocalDate SEGUNDA = LocalDate.of(2026, 12, 14);
    /** Sexta-feira anterior, 10h: longe o bastante para a antecedência não interferir. */
    private static final Instant AGORA = LocalDate.of(2026, 12, 11).atTime(10, 0).atZone(GOIANIA).toInstant();
    private static final Regras LOJA = new Regras(120, 30, 0, 30);
    private static final Regras MOVEL = new Regras(120, 30, 30, 30);
    private static final UUID CARLA = UUID.randomUUID();
    private static final UUID BRUNO = UUID.randomUUID();

    private static Intervalo intervalo(String inicio, String fim) {
        return new Intervalo(MONDAY, LocalTime.parse(inicio), LocalTime.parse(fim));
    }

    private static GradeSemanal segunda(String abre, String fecha, Intervalo... pausas) {
        return new GradeSemanal(List.of(intervalo(abre, fecha)), List.of(pausas));
    }

    private static Ocupacao ocupado(UUID profissional, String inicio, String fim) {
        return new Ocupacao(profissional,
                SEGUNDA.atTime(LocalTime.parse(inicio)).atZone(GOIANIA).toInstant(),
                SEGUNDA.atTime(LocalTime.parse(fim)).atZone(GOIANIA).toInstant());
    }

    private static List<String> inicios(Resultado r) {
        return r.horarios().stream().map(h -> h.inicio().toLocalTime().toString()).toList();
    }

    private static Resultado calcular(GradeSemanal grade, List<UUID> profissionais, List<Ocupacao> ocupacoes,
            int duracao, Regras regras, Instant agora) {
        return CalculadoraDeDisponibilidade.calcular(SEGUNDA, GOIANIA, grade, Set.of(), profissionais, ocupacoes,
                duracao, regras, agora);
    }

    @Test
    void diaLivreOfereceHorariosDeMeiaEmMeiaHoraQueCabemNoExpediente() {
        Resultado r = calcular(segunda("08:00", "12:00"), List.of(CARLA), List.of(), 60, LOJA, AGORA);

        assertThat(inicios(r)).containsExactly("08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00");
        assertThat(r.motivoSemHorario()).isNull();
    }

    @Test
    void duracaoDependeDoPorteEAtendimentoLongoTemMenosHorarios() {
        Resultado r = calcular(segunda("08:00", "12:00"), List.of(CARLA), List.of(), 150, LOJA, AGORA);

        assertThat(inicios(r)).containsExactly("08:00", "08:30", "09:00", "09:30");
        Horario ultimo = r.horarios().getLast();
        assertThat(ultimo.fim().toLocalTime()).isEqualTo(LocalTime.of(12, 0));
    }

    @Test
    void atendimentoNaoPodeEncostarNaPausa() {
        Resultado r = calcular(segunda("08:00", "15:00", intervalo("12:00", "13:00")), List.of(CARLA), List.of(),
                60, LOJA, AGORA);

        assertThat(inicios(r)).contains("11:00", "13:00").doesNotContain("11:30", "12:00", "12:30");
    }

    @Test
    void profissionalOcupadoNaoRecebeAtendimentoSobreposto() {
        Resultado r = calcular(segunda("08:00", "12:00"), List.of(CARLA), List.of(ocupado(CARLA, "09:00", "10:00")),
                60, LOJA, AGORA);

        assertThat(inicios(r)).containsExactly("08:00", "10:00", "10:30", "11:00");
    }

    @Test
    void comDoisProfissionaisOHorarioContinuaLivreComQuemNaoEstaOcupado() {
        Resultado r = calcular(segunda("08:00", "12:00"), List.of(CARLA, BRUNO),
                List.of(ocupado(CARLA, "09:00", "10:00")), 60, LOJA, AGORA);

        Horario nove = r.horarios().stream()
                .filter(h -> h.inicio().toLocalTime().equals(LocalTime.of(9, 0)))
                .findFirst().orElseThrow();
        assertThat(nove.profissionaisLivres()).containsExactly(BRUNO);
    }

    @Test
    void tosadorMovelPrecisaDoIntervaloDeDeslocamentoAntesEDepois() {
        Resultado r = calcular(segunda("07:00", "13:00"), List.of(CARLA), List.of(ocupado(CARLA, "09:00", "10:00")),
                60, MOVEL, AGORA);

        // 07:30-08:30 deixa 30 min até as 9h; 08:00-09:00 não deixa. Depois, só a partir de 10:30.
        assertThat(inicios(r)).contains("07:30", "10:30").doesNotContain("08:00", "08:30", "10:00");
    }

    @Test
    void respeitaAAntecedenciaMinima() {
        Instant segundaNoveEDez = SEGUNDA.atTime(9, 10).atZone(GOIANIA).toInstant();

        Resultado r = calcular(segunda("08:00", "14:00"), List.of(CARLA), List.of(), 60, LOJA, segundaNoveEDez);

        // Antecedência de 2h: o primeiro horário possível começa depois das 11:10.
        assertThat(inicios(r)).first().isEqualTo("11:30");
    }

    @Test
    void dataPassadaOuAlemDaJanelaNaoTemHorario() {
        Instant depoisDaSegunda = SEGUNDA.plusDays(1).atTime(8, 0).atZone(GOIANIA).toInstant();
        Instant muitoAntes = SEGUNDA.minusDays(31).atTime(8, 0).atZone(GOIANIA).toInstant();

        assertThat(calcular(segunda("08:00", "12:00"), List.of(CARLA), List.of(), 60, LOJA, depoisDaSegunda)
                .motivoSemHorario()).isEqualTo(MotivoSemHorario.FORA_DA_JANELA);
        assertThat(calcular(segunda("08:00", "12:00"), List.of(CARLA), List.of(), 60, LOJA, muitoAntes)
                .motivoSemHorario()).isEqualTo(MotivoSemHorario.FORA_DA_JANELA);
    }

    @Test
    void folgaFechaODia() {
        Resultado r = CalculadoraDeDisponibilidade.calcular(SEGUNDA, GOIANIA, segunda("08:00", "12:00"),
                Set.of(SEGUNDA), List.of(CARLA), List.of(), 60, LOJA, AGORA);

        assertThat(r.horarios()).isEmpty();
        assertThat(r.motivoSemHorario()).isEqualTo(MotivoSemHorario.FOLGA);
    }

    @Test
    void diaSemExpedienteEstaFechado() {
        Resultado r = CalculadoraDeDisponibilidade.calcular(SEGUNDA.plusDays(1), GOIANIA,
                segunda("08:00", "12:00"), Set.of(), List.of(CARLA), List.of(), 60, LOJA, AGORA);

        assertThat(r.motivoSemHorario()).isEqualTo(MotivoSemHorario.FECHADO);
    }

    @Test
    void semProfissionalAtivoNaoHaHorario() {
        Resultado r = calcular(segunda("08:00", "12:00"), List.of(), List.of(), 60, LOJA, AGORA);

        assertThat(r.motivoSemHorario()).isEqualTo(MotivoSemHorario.SEM_PROFISSIONAL);
    }

    @Test
    void diaLotadoInformaQueNaoHaHorarioLivre() {
        Resultado r = calcular(segunda("08:00", "12:00"), List.of(CARLA), List.of(ocupado(CARLA, "08:00", "12:00")),
                60, LOJA, AGORA);

        assertThat(r.horarios()).isEmpty();
        assertThat(r.motivoSemHorario()).isEqualTo(MotivoSemHorario.SEM_HORARIO_LIVRE);
    }

    @Test
    void atendimentoMaiorQueOExpedienteNaoCabe() {
        Resultado r = calcular(segunda("08:00", "10:00"), List.of(CARLA), List.of(), 180, LOJA, AGORA);

        assertThat(r.motivoSemHorario()).isEqualTo(MotivoSemHorario.SEM_HORARIO_LIVRE);
    }

    @Test
    void expedienteAteQuaseMeiaNoiteTermina() {
        Resultado r = calcular(segunda("22:00", "23:59"), List.of(CARLA), List.of(), 60, LOJA, AGORA);

        assertThat(inicios(r)).containsExactly("22:00", "22:30");
    }
}
