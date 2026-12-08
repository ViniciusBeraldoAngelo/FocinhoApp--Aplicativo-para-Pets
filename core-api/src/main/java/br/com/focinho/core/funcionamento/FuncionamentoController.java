package br.com.focinho.core.funcionamento;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.focinho.core.funcionamento.FuncionamentoApi.CriarFolga;
import br.com.focinho.core.funcionamento.FuncionamentoApi.FolgaResposta;
import br.com.focinho.core.funcionamento.FuncionamentoApi.Grade;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lojas/{lojaId}")
public class FuncionamentoController {

    private final FuncionamentoService servico;

    public FuncionamentoController(FuncionamentoService servico) {
        this.servico = servico;
    }

    @PutMapping("/funcionamento")
    Grade definirGrade(@PathVariable UUID lojaId, @Valid @RequestBody Grade pedido) {
        return Grade.de(servico.definirGrade(lojaId, pedido.paraDominio()));
    }

    @GetMapping("/funcionamento")
    Grade buscarGrade(@PathVariable UUID lojaId) {
        return Grade.de(servico.buscarGrade(lojaId));
    }

    @PostMapping("/folgas")
    ResponseEntity<FolgaResposta> criarFolga(@PathVariable UUID lojaId, @Valid @RequestBody CriarFolga pedido) {
        Folga folga = servico.criarFolga(lojaId, pedido);
        return ResponseEntity.created(URI.create("/api/lojas/" + lojaId + "/folgas/" + folga.getId()))
                .body(FolgaResposta.de(folga));
    }

    @GetMapping("/folgas")
    List<FolgaResposta> listarFolgas(@PathVariable UUID lojaId) {
        return servico.listarFolgasFuturas(lojaId).stream().map(FolgaResposta::de).toList();
    }

    @DeleteMapping("/folgas/{folgaId}")
    ResponseEntity<Void> removerFolga(@PathVariable UUID lojaId, @PathVariable UUID folgaId) {
        servico.removerFolga(lojaId, folgaId);
        return ResponseEntity.noContent().build();
    }
}
