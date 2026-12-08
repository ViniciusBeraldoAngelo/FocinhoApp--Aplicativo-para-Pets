package br.com.focinho.core.integracao;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * RNF02: uma loja nunca enxerga nem altera dados de outra.
 * Tentativas de acessar dados de outra loja respondem 404, como se o dado não existisse.
 */
class IsolamentoEntreLojasTest extends TesteDeIntegracao {

    private String lojaA;
    private String lojaB;
    private String tutorDaLojaB;

    @BeforeEach
    void criarDuasLojas() throws Exception {
        lojaA = novaLoja("LOJA");
        lojaB = novaLoja("LOJA");
        tutorDaLojaB = novoTutor(lojaB, "(62) 98888-1111");
    }

    @Test
    void lojaNaoLeTutorDeOutraLoja() throws Exception {
        mvc.perform(get("/api/lojas/" + lojaA + "/tutores/" + tutorDaLojaB))
                .andExpect(status().isNotFound());
    }

    @Test
    void listagemSoTrazTutoresDaPropriaLoja() throws Exception {
        novoTutor(lojaA, "(62) 97777-2222");
        mvc.perform(get("/api/lojas/" + lojaA + "/tutores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].telefone").value("+5562977772222"));
    }

    @Test
    void buscaPorTelefoneNaoEncontraTutorDeOutraLoja() throws Exception {
        mvc.perform(get("/api/lojas/" + lojaA + "/tutores").param("telefone", "(62) 98888-1111"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void lojaNaoCadastraPetEmTutorDeOutraLoja() throws Exception {
        enviar("/api/lojas/" + lojaA + "/tutores/" + tutorDaLojaB + "/pets", """
                {"nome": "Thor", "especie": "CAO", "porte": "GRANDE"}
                """).andExpect(status().isNotFound());
    }

    @Test
    void mesmoTelefonePodeSerClienteDeDuasLojas() throws Exception {
        novoTutor(lojaA, "(62) 98888-1111");
    }

    @Test
    void lojaInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/lojas/00000000-0000-0000-0000-000000000000/servicos"))
                .andExpect(status().isNotFound());
    }
}
