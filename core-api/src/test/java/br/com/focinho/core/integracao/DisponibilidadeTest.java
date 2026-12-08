package br.com.focinho.core.integracao;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.com.focinho.core.agenda.Agendamento;
import br.com.focinho.core.agenda.AgendamentoRepository;

/** RF02 de ponta a ponta: API, banco e calculadora juntos. */
class DisponibilidadeTest extends TesteDeIntegracao {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @Autowired
    private AgendamentoRepository agendamentos;

    private String loja;
    private String servico;
    private String carla;
    private String tutor;
    private String pet;
    private LocalDate proximaSegunda;

    @BeforeEach
    void prepararLoja() throws Exception {
        loja = novaLoja("LOJA");
        servico = idCriado("/api/lojas/" + loja + "/servicos", """
                {"nome": "Banho", "precos": [{"porte": "PEQUENO", "precoCentavos": 4500, "duracaoMinutos": 60}]}
                """);
        mvc.perform(put("/api/lojas/" + loja + "/funcionamento").contentType(MediaType.APPLICATION_JSON).content("""
                {"dias": [{"diaSemana": "MONDAY", "inicio": "08:00", "fim": "12:00"}], "pausas": []}
                """)).andExpect(status().isOk());
        carla = idCriado("/api/lojas/" + loja + "/profissionais", """
                {"nome": "Carla"}
                """);
        tutor = novoTutor(loja, "(62) 91234-5678");
        pet = idCriado("/api/lojas/" + loja + "/tutores/" + tutor + "/pets", """
                {"nome": "Thor", "especie": "CAO", "porte": "PEQUENO"}
                """);
        proximaSegunda = LocalDate.now(FUSO).with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }

    private MockHttpServletRequestBuilder consultar(String porte) {
        return get("/api/lojas/" + loja + "/disponibilidade")
                .param("servicoId", servico)
                .param("porte", porte)
                .param("data", proximaSegunda.toString());
    }

    @Test
    void horarioOcupadoNaoApareceEOsDemaisSim() throws Exception {
        agendamentos.save(new Agendamento(UUID.fromString(loja), UUID.fromString(carla), UUID.fromString(tutor),
                UUID.fromString(pet), UUID.fromString(servico),
                proximaSegunda.atTime(9, 0).atZone(FUSO).toInstant(),
                proximaSegunda.atTime(10, 0).atZone(FUSO).toInstant(), 4500));

        String dia = proximaSegunda.toString();
        mvc.perform(consultar("PEQUENO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precoCentavos").value(4500))
                .andExpect(jsonPath("$.duracaoMinutos").value(60))
                .andExpect(jsonPath("$.horarios[*].inicio", hasItem(startsWith(dia + "T08:00"))))
                .andExpect(jsonPath("$.horarios[*].inicio", hasItem(startsWith(dia + "T10:00"))))
                .andExpect(jsonPath("$.horarios[*].inicio", not(hasItem(startsWith(dia + "T09:00")))))
                .andExpect(jsonPath("$.horarios[*].inicio", not(hasItem(startsWith(dia + "T08:30")))))
                .andExpect(jsonPath("$.horarios[*].profissionaisLivres[0]", everyItem(startsWith(carla))))
                .andExpect(jsonPath("$.motivoSemHorario").doesNotExist());
    }

    @Test
    void porteNaoAtendidoPeloServicoEhRecusado() throws Exception {
        mvc.perform(consultar("GRANDE"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail", startsWith("O serviço \"Banho\" não é oferecido")));
    }

    @Test
    void folgaExplicaPorQueNaoHaHorario() throws Exception {
        idCriado("/api/lojas/" + loja + "/folgas", """
                {"data": "%s", "motivo": "Feriado"}
                """.formatted(proximaSegunda));

        mvc.perform(consultar("PEQUENO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horarios", hasSize(0)))
                .andExpect(jsonPath("$.motivoSemHorario").value("FOLGA"))
                .andExpect(jsonPath("$.mensagem").value("A loja não abre nessa data."));
    }

    @Test
    void servicoDeOutraLojaNaoEhEncontrado() throws Exception {
        String outraLoja = novaLoja("LOJA");
        mvc.perform(get("/api/lojas/" + outraLoja + "/disponibilidade")
                        .param("servicoId", servico)
                        .param("porte", "PEQUENO")
                        .param("data", proximaSegunda.toString()))
                .andExpect(status().isNotFound());
    }
}
