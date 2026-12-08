package br.com.focinho.core.funcionamento;

import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.TUESDAY;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.focinho.core.comum.RegraNegocioException;
import br.com.focinho.core.funcionamento.GradeSemanal.Intervalo;

/** Requisitos RF09 e RN08: a grade da loja precisa ser coerente antes de ser salva. */
class GradeSemanalTest {

    private static Intervalo intervalo(DayOfWeek dia, String inicio, String fim) {
        return new Intervalo(dia, LocalTime.parse(inicio), LocalTime.parse(fim));
    }

    @Test
    void gradeComumComAlmocoEhAceita() {
        assertThatCode(() -> new GradeSemanal(
                List.of(intervalo(MONDAY, "08:00", "18:00"), intervalo(SATURDAY, "08:00", "12:00")),
                List.of(intervalo(MONDAY, "12:00", "13:00"))))
                .doesNotThrowAnyException();
    }

    @Test
    void aberturaDepoisDoFechamentoEhRecusada() {
        assertThatThrownBy(() -> new GradeSemanal(List.of(intervalo(MONDAY, "18:00", "08:00")), List.of()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("abertura");
    }

    @Test
    void mesmoDiaDuasVezesEhRecusado() {
        assertThatThrownBy(() -> new GradeSemanal(
                List.of(intervalo(MONDAY, "08:00", "12:00"), intervalo(MONDAY, "14:00", "18:00")), List.of()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("segunda-feira");
    }

    @Test
    void pausaEmDiaFechadoEhRecusada() {
        assertThatThrownBy(() -> new GradeSemanal(
                List.of(intervalo(MONDAY, "08:00", "18:00")),
                List.of(intervalo(TUESDAY, "12:00", "13:00"))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não abre");
    }

    @Test
    void pausaForaDoHorarioEhRecusada() {
        assertThatThrownBy(() -> new GradeSemanal(
                List.of(intervalo(MONDAY, "08:00", "18:00")),
                List.of(intervalo(MONDAY, "17:30", "18:30"))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("dentro do horário");
    }

    @Test
    void pausasSobrepostasSaoRecusadas() {
        assertThatThrownBy(() -> new GradeSemanal(
                List.of(intervalo(MONDAY, "08:00", "18:00")),
                List.of(intervalo(MONDAY, "12:00", "13:00"), intervalo(MONDAY, "12:30", "13:30"))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("sobrepostas");
    }

    @Test
    void pausasEncostadasNaoSaoSobreposicao() {
        assertThatCode(() -> new GradeSemanal(
                List.of(intervalo(MONDAY, "08:00", "18:00")),
                List.of(intervalo(MONDAY, "10:00", "10:15"), intervalo(MONDAY, "10:15", "10:30"))))
                .doesNotThrowAnyException();
    }
}
