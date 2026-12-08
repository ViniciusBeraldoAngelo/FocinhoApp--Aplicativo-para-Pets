package br.com.focinho.core.integracao;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** RF08, RF09, RF10 e RF15: cadastros que a loja precisa antes de abrir a agenda. */
class CadastrosDaLojaTest extends TesteDeIntegracao {

    @Test
    void lojaNovaNasceComConfiguracoesPadrao() throws Exception {
        String loja = novaLoja("MOVEL");
        mvc.perform(get("/api/lojas/" + loja))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("MOVEL"))
                .andExpect(jsonPath("$.antecedenciaMinimaMinutos").value(120))
                .andExpect(jsonPath("$.janelaMaximaDias").value(30))
                .andExpect(jsonPath("$.prazoCancelamentoHoras").value(12))
                .andExpect(jsonPath("$.intervaloDeslocamentoMinutos").value(30));
    }

    @Test
    void servicoGuardaPrecoEDuracaoPorPorte() throws Exception {
        String loja = novaLoja("LOJA");
        String servico = idCriado("/api/lojas/" + loja + "/servicos", """
                {"nome": "Banho", "precos": [
                    {"porte": "GRANDE", "precoCentavos": 8000, "duracaoMinutos": 90},
                    {"porte": "PEQUENO", "precoCentavos": 4500, "duracaoMinutos": 60}
                ]}
                """);

        mvc.perform(get("/api/lojas/" + loja + "/servicos/" + servico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precos", hasSize(2)))
                .andExpect(jsonPath("$.precos[0].porte").value("PEQUENO"))
                .andExpect(jsonPath("$.precos[0].precoCentavos").value(4500))
                .andExpect(jsonPath("$.precos[1].duracaoMinutos").value(90));
    }

    @Test
    void servicoComPorteRepetidoEhRecusado() throws Exception {
        String loja = novaLoja("LOJA");
        enviar("/api/lojas/" + loja + "/servicos", """
                {"nome": "Tosa", "precos": [
                    {"porte": "PEQUENO", "precoCentavos": 5000, "duracaoMinutos": 60},
                    {"porte": "PEQUENO", "precoCentavos": 6000, "duracaoMinutos": 60}
                ]}
                """).andExpect(status().is(422));
    }

    @Test
    void servicoSemPrecoEhRecusadoComMensagemPorCampo() throws Exception {
        String loja = novaLoja("LOJA");
        enviar("/api/lojas/" + loja + "/servicos", """
                {"nome": "Hidratação", "precos": []}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.precos").exists());
    }

    @Test
    void gradeDeFuncionamentoEhSalvaESubstituida() throws Exception {
        String loja = novaLoja("LOJA");
        String url = "/api/lojas/" + loja + "/funcionamento";
        String grade = """
                {"dias": [
                    {"diaSemana": "MONDAY", "inicio": "08:00", "fim": "18:00"},
                    {"diaSemana": "SATURDAY", "inicio": "08:00", "fim": "12:00"}
                 ],
                 "pausas": [{"diaSemana": "MONDAY", "inicio": "12:00", "fim": "13:00"}]}
                """;
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(grade)).andExpect(status().isOk());
        // Salvar de novo a mesma grade não pode violar a unicidade (loja, dia).
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(grade)).andExpect(status().isOk());

        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dias", hasSize(2)))
                .andExpect(jsonPath("$.dias[0].diaSemana").value("MONDAY"))
                .andExpect(jsonPath("$.dias[0].inicio", startsWith("08:00")))
                .andExpect(jsonPath("$.pausas", hasSize(1)));
    }

    @Test
    void gradeIncoerenteEhRecusada() throws Exception {
        String loja = novaLoja("LOJA");
        mvc.perform(put("/api/lojas/" + loja + "/funcionamento").contentType(MediaType.APPLICATION_JSON).content("""
                {"dias": [{"diaSemana": "MONDAY", "inicio": "08:00", "fim": "18:00"}],
                 "pausas": [{"diaSemana": "TUESDAY", "inicio": "12:00", "fim": "13:00"}]}
                """))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail", startsWith("Há uma pausa em terça-feira")));
    }

    @Test
    void folgaFuturaEhCadastradaEListada() throws Exception {
        String loja = novaLoja("LOJA");
        String data = LocalDate.now().plusDays(10).toString();
        idCriado("/api/lojas/" + loja + "/folgas", """
                {"data": "%s", "motivo": "Feriado"}
                """.formatted(data));

        mvc.perform(get("/api/lojas/" + loja + "/folgas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].data").value(data));
    }

    @Test
    void profissionalDesativadoSaiDaListaDeAtivos() throws Exception {
        String loja = novaLoja("LOJA");
        String url = "/api/lojas/" + loja + "/profissionais";
        String profissional = idCriado(url, """
                {"nome": "Carla"}
                """);
        idCriado(url, """
                {"nome": "Bruno"}
                """);

        mvc.perform(put(url + "/" + profissional).contentType(MediaType.APPLICATION_JSON).content("""
                {"nome": "Carla", "ativo": false}
                """)).andExpect(status().isOk());

        mvc.perform(get(url).param("apenasAtivos", "true"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Bruno"));
    }

    @Test
    void petEhCadastradoParaOTutor() throws Exception {
        String loja = novaLoja("LOJA");
        String tutor = novoTutor(loja, "(62) 96666-3333");
        idCriado("/api/lojas/" + loja + "/tutores/" + tutor + "/pets", """
                {"nome": "Mel", "especie": "GATO", "porte": "PEQUENO", "observacoes": "idosa"}
                """);

        mvc.perform(get("/api/lojas/" + loja + "/tutores/" + tutor + "/pets"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Mel"))
                .andExpect(jsonPath("$[0].observacoes").value("idosa"));
    }

    @Test
    void telefoneRepetidoNaMesmaLojaEhRecusado() throws Exception {
        String loja = novaLoja("LOJA");
        novoTutor(loja, "(62) 95555-4444");
        enviar("/api/lojas/" + loja + "/tutores", """
                {"nome": "Outra pessoa", "telefone": "+55 62 95555-4444"}
                """).andExpect(status().is(422));
    }
}
