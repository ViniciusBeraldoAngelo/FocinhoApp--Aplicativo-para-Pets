package br.com.focinho.core.loja;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import br.com.focinho.core.loja.LojaApi.Configuracoes;
import br.com.focinho.core.loja.LojaApi.CriarLoja;
import br.com.focinho.core.loja.LojaApi.LojaResposta;
import jakarta.validation.Valid;

@RestController
public class LojaController {

    private final LojaService servico;

    public LojaController(LojaService servico) {
        this.servico = servico;
    }

    /** RF15: só o administrador da plataforma cria lojas. Autenticação entra no bloco 7. */
    @PostMapping("/api/admin/lojas")
    ResponseEntity<LojaResposta> criar(@Valid @RequestBody CriarLoja pedido) {
        Loja loja = servico.criar(pedido);
        return ResponseEntity.created(URI.create("/api/lojas/" + loja.getId())).body(LojaResposta.de(loja));
    }

    @GetMapping("/api/admin/lojas")
    List<LojaResposta> listar() {
        return servico.listar().stream().map(LojaResposta::de).toList();
    }

    @GetMapping("/api/lojas/{lojaId}")
    LojaResposta buscar(@PathVariable UUID lojaId) {
        return LojaResposta.de(servico.buscar(lojaId));
    }

    @PutMapping("/api/lojas/{lojaId}/configuracoes")
    LojaResposta atualizarConfiguracoes(@PathVariable UUID lojaId, @Valid @RequestBody Configuracoes pedido) {
        return LojaResposta.de(servico.atualizarConfiguracoes(lojaId, pedido));
    }
}
