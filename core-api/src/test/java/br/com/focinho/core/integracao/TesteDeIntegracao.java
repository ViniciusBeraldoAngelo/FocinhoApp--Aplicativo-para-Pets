package br.com.focinho.core.integracao;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

/**
 * Base dos testes de integração: aplicação inteira + PostgreSQL real.
 * Cada teste cria as próprias lojas, então os testes não dependem uns dos outros.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class TesteDeIntegracao {

    @Autowired
    protected MockMvc mvc;

    protected ResultActions enviar(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected String idCriado(String url, String json) throws Exception {
        String resposta = enviar(url, json).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    protected String novaLoja(String tipo) throws Exception {
        String nome = "Loja " + UUID.randomUUID();
        return idCriado("/api/admin/lojas", """
                {"nome": "%s", "tipo": "%s"}
                """.formatted(nome, tipo));
    }

    protected String novoTutor(String lojaId, String telefone) throws Exception {
        return idCriado("/api/lojas/" + lojaId + "/tutores", """
                {"nome": "Ana", "telefone": "%s"}
                """.formatted(telefone));
    }
}
