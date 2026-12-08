package br.com.focinho.core.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import br.com.focinho.core.agenda.Agendamento;
import br.com.focinho.core.agenda.AgendamentoApi.NovoAgendamento;
import br.com.focinho.core.agenda.AgendamentoRepository;
import br.com.focinho.core.agenda.AgendamentoService;
import br.com.focinho.core.comum.ConflitoException;
import br.com.focinho.core.comum.RegraNegocioException;

/** RF03, RF04, RF05, RF07, RF12, RN04, RN05, RN06 e RN07. */
class AgendamentoTest extends TesteDeIntegracao {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @Autowired
    private AgendamentoService servicoDeAgendamento;

    @Autowired
    private AgendamentoRepository repositorio;

    private String loja;
    private String banho;
    private String carla;
    private String ana;
    private String thor;
    private String bia;
    private String mel;
    /** Segunda-feira a pelo menos 2 dias de hoje: longe do prazo de cancelamento e dentro da janela. */
    private LocalDate segunda;

    @BeforeEach
    void prepararLoja() throws Exception {
        segunda = LocalDate.now(FUSO).plusDays(2).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        loja = novaLoja("LOJA");
        prepararCadastros(loja, "07:00", "13:00");
    }

    private void prepararCadastros(String idLoja, String abre, String fecha) throws Exception {
        banho = idCriado("/api/lojas/" + idLoja + "/servicos", """
                {"nome": "Banho", "precos": [{"porte": "PEQUENO", "precoCentavos": 4500, "duracaoMinutos": 60}]}
                """);
        mvc.perform(put("/api/lojas/" + idLoja + "/funcionamento").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"dias": [{"diaSemana": "MONDAY", "inicio": "%s", "fim": "%s"}], "pausas": []}
                        """.formatted(abre, fecha)))
                .andExpect(status().isOk());
        carla = idCriado("/api/lojas/" + idLoja + "/profissionais", """
                {"nome": "Carla"}
                """);
        ana = novoTutor(idLoja, "(62) 91111-1111");
        thor = idCriado("/api/lojas/" + idLoja + "/tutores/" + ana + "/pets", """
                {"nome": "Thor", "especie": "CAO", "porte": "PEQUENO"}
                """);
        bia = novoTutor(idLoja, "(62) 92222-2222");
        mel = idCriado("/api/lojas/" + idLoja + "/tutores/" + bia + "/pets", """
                {"nome": "Mel", "especie": "GATO", "porte": "PEQUENO"}
                """);
    }

    private OffsetDateTime as(int hora, int minuto) {
        return segunda.atTime(hora, minuto).atZone(FUSO).toOffsetDateTime();
    }

    private ResultActions agendar(String tutor, String pet, OffsetDateTime inicio) throws Exception {
        return enviar("/api/lojas/" + loja + "/agendamentos", """
                {"tutorId": "%s", "petId": "%s", "servicoId": "%s", "inicio": "%s"}
                """.formatted(tutor, pet, banho, inicio));
    }

    private String agendado(String tutor, String pet, OffsetDateTime inicio) throws Exception {
        String resposta = agendar(tutor, pet, inicio).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(resposta, "$.id");
    }

    private ResultActions disponibilidade() throws Exception {
        return mvc.perform(get("/api/lojas/" + loja + "/disponibilidade")
                .param("servicoId", banho).param("porte", "PEQUENO").param("data", segunda.toString()));
    }

    private String hora(int h, int m) {
        return segunda + "T%02d:%02d".formatted(h, m);
    }

    @Test
    void agendaHorarioLivreComResumoParaConfirmacao() throws Exception {
        agendar(ana, thor, as(9, 0))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RESERVADO"))
                .andExpect(jsonPath("$.inicio", startsWith(hora(9, 0))))
                .andExpect(jsonPath("$.pet").value("Thor"))
                .andExpect(jsonPath("$.servico").value("Banho"))
                .andExpect(jsonPath("$.profissional").value("Carla"))
                .andExpect(jsonPath("$.precoCentavos").value(4500));

        disponibilidade().andExpect(jsonPath("$.horarios[*].inicio", not(hasItem(startsWith(hora(9, 0))))));
    }

    @Test
    void horarioQueNaoFoiOferecidoEhRecusado() throws Exception {
        agendar(ana, thor, as(9, 15))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail", startsWith("Esse horário não está disponível")));
    }

    @Test
    void horarioJaReservadoNaoEhOferecidoParaOutroTutor() throws Exception {
        agendado(ana, thor, as(9, 0));
        agendar(bia, mel, as(9, 0)).andExpect(status().is(422));
    }

    @Test
    void tutorNaoAgendaComPetDeOutroTutor() throws Exception {
        agendar(ana, mel, as(9, 0)).andExpect(status().isNotFound());
    }

    @Test
    void bancoRecusaSobreposicaoMesmoSemPassarPelaAplicacao() {
        repositorio.saveAndFlush(novoAgendamentoDireto(as(9, 0), as(10, 0), Duration.ZERO));

        assertThatThrownBy(() -> repositorio.saveAndFlush(novoAgendamentoDireto(as(9, 30), as(10, 30), Duration.ZERO)))
                .isInstanceOf(DataIntegrityViolationException.class);
        // Encostado não é sobreposição: 10:00 até 11:00 é aceito.
        repositorio.saveAndFlush(novoAgendamentoDireto(as(10, 0), as(11, 0), Duration.ZERO));
    }

    @Test
    void agendamentoCanceladoNaoBloqueiaNoBanco() {
        Agendamento cancelado = novoAgendamentoDireto(as(9, 0), as(10, 0), Duration.ZERO);
        cancelado.cancelar(Instant.now(), 12);
        repositorio.saveAndFlush(cancelado);

        repositorio.saveAndFlush(novoAgendamentoDireto(as(9, 0), as(10, 0), Duration.ZERO));
    }

    @Test
    void duasConfirmacoesSimultaneasNoMesmoHorarioResultamEmUmaReservaSo() throws Exception {
        var pedidoAna = new NovoAgendamento(UUID.fromString(ana), UUID.fromString(thor), UUID.fromString(banho),
                as(9, 0), null);
        var pedidoBia = new NovoAgendamento(UUID.fromString(bia), UUID.fromString(mel), UUID.fromString(banho),
                as(9, 0), null);
        UUID idLoja = UUID.fromString(loja);
        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService threads = Executors.newFixedThreadPool(2);
        List<Future<?>> resultados = new ArrayList<>();
        for (var pedido : List.of(pedidoAna, pedidoBia)) {
            Callable<Object> tarefa = () -> {
                largada.await();
                return servicoDeAgendamento.agendar(idLoja, pedido);
            };
            resultados.add(threads.submit(tarefa));
        }
        largada.countDown();

        int sucessos = 0;
        int recusas = 0;
        for (Future<?> resultado : resultados) {
            try {
                resultado.get();
                sucessos++;
            } catch (java.util.concurrent.ExecutionException e) {
                // 409 se as duas passaram juntas pela checagem; 422 se a segunda já viu a primeira.
                assertThat(e.getCause()).isInstanceOfAny(ConflitoException.class, RegraNegocioException.class);
                recusas++;
            }
        }
        threads.shutdown();

        assertThat(sucessos).isEqualTo(1);
        assertThat(recusas).isEqualTo(1);
    }

    @Test
    void remarcarLiberaOHorarioAntigoEReservaONovo() throws Exception {
        String agendamento = agendado(ana, thor, as(9, 0));

        mvc.perform(put("/api/lojas/" + loja + "/agendamentos/" + agendamento + "/horario")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"inicio": "%s", "tutorId": "%s"}
                                """.formatted(as(11, 0), ana)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(agendamento))
                .andExpect(jsonPath("$.inicio", startsWith(hora(11, 0))));

        disponibilidade()
                .andExpect(jsonPath("$.horarios[*].inicio", hasItem(startsWith(hora(9, 0)))))
                .andExpect(jsonPath("$.horarios[*].inicio", not(hasItem(startsWith(hora(11, 0))))));
    }

    @Test
    void remarcarParaHorarioQueSobrepoeOProprioAgendamentoEhPermitido() throws Exception {
        String agendamento = agendado(ana, thor, as(9, 0));

        mvc.perform(put("/api/lojas/" + loja + "/agendamentos/" + agendamento + "/horario")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"inicio": "%s"}
                                """.formatted(as(9, 30))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inicio", startsWith(hora(9, 30))));
    }

    @Test
    void tutorNaoMexeEmAgendamentoDeOutroTutor() throws Exception {
        String agendamentoDaAna = agendado(ana, thor, as(9, 0));
        String url = "/api/lojas/" + loja + "/agendamentos/" + agendamentoDaAna;

        enviar(url + "/cancelamento", """
                {"tutorId": "%s"}
                """.formatted(bia)).andExpect(status().isNotFound());
        mvc.perform(put(url + "/horario").contentType(MediaType.APPLICATION_JSON).content("""
                {"inicio": "%s", "tutorId": "%s"}
                """.formatted(as(11, 0), bia))).andExpect(status().isNotFound());
    }

    @Test
    void cancelarNoPrazoLiberaOHorarioSemAvisoAoDono() throws Exception {
        String agendamento = agendado(ana, thor, as(9, 0));

        enviar("/api/lojas/" + loja + "/agendamentos/" + agendamento + "/cancelamento", """
                {"tutorId": "%s"}
                """.formatted(ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"))
                .andExpect(jsonPath("$.cancelamentoTardio").value(false));

        // O horário volta a ser oferecido e outro tutor consegue agendar.
        disponibilidade().andExpect(jsonPath("$.horarios[*].inicio", hasItem(startsWith(hora(9, 0)))));
        agendar(bia, mel, as(9, 0)).andExpect(status().isCreated());
    }

    @Test
    void cancelarDepoisDoPrazoMarcaComoTardio() throws Exception {
        mvc.perform(put("/api/lojas/" + loja + "/configuracoes").contentType(MediaType.APPLICATION_JSON).content("""
                {"nome": "Loja", "antecedenciaMinimaMinutos": 120, "janelaMaximaDias": 30,
                 "prazoCancelamentoHoras": 720, "intervaloDeslocamentoMinutos": 0, "nomeAtendenteVirtual": "Focinho"}
                """)).andExpect(status().isOk());
        String agendamento = agendado(ana, thor, as(9, 0));

        mvc.perform(post("/api/lojas/" + loja + "/agendamentos/" + agendamento + "/cancelamento"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelamentoTardio").value(true));
    }

    @Test
    void naoCancelaDuasVezes() throws Exception {
        String agendamento = agendado(ana, thor, as(9, 0));
        String url = "/api/lojas/" + loja + "/agendamentos/" + agendamento + "/cancelamento";

        mvc.perform(post(url)).andExpect(status().isOk());
        mvc.perform(post(url))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("Não é possível cancelar um agendamento que já foi cancelado."));
    }

    @Test
    void tutorVeSoOsPropriosAgendamentosAtivosEPainelVeODiaInteiro() throws Exception {
        String cancelado = agendado(ana, thor, as(8, 0));
        mvc.perform(post("/api/lojas/" + loja + "/agendamentos/" + cancelado + "/cancelamento"))
                .andExpect(status().isOk());
        agendado(ana, thor, as(10, 0));
        agendado(bia, mel, as(11, 0));

        mvc.perform(get("/api/lojas/" + loja + "/agendamentos").param("tutorId", ana))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].inicio", startsWith(hora(10, 0))));

        mvc.perform(get("/api/lojas/" + loja + "/agendamentos").param("data", segunda.toString()))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].status").value("CANCELADO"));
    }

    @Test
    void tosadorMovelRespeitaODeslocamentoNaAplicacaoENoBanco() throws Exception {
        loja = novaLoja("MOVEL");
        prepararCadastros(loja, "07:00", "13:00");
        agendado(ana, thor, as(9, 0));

        // Aplicação: 10:00 não deixa os 30 min de deslocamento; 10:30 deixa.
        agendar(bia, mel, as(10, 0)).andExpect(status().is(422));
        agendar(bia, mel, as(10, 30)).andExpect(status().isCreated());

        // Banco: mesmo gravando direto, 15 min de intervalo com 30 de deslocamento é recusado.
        assertThatThrownBy(() -> repositorio.saveAndFlush(
                novoAgendamentoDireto(as(11, 45), as(12, 45), Duration.ofMinutes(30))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Agendamento novoAgendamentoDireto(OffsetDateTime inicio, OffsetDateTime fim, Duration deslocamento) {
        return new Agendamento(UUID.fromString(loja), UUID.fromString(carla), UUID.fromString(ana),
                UUID.fromString(thor), UUID.fromString(banho), inicio.toInstant(), fim.toInstant(), 4500,
                deslocamento);
    }
}
