package br.com.focinho.core.profissional;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.focinho.core.profissional.ProfissionalApi.AtualizarProfissional;
import br.com.focinho.core.profissional.ProfissionalApi.CriarProfissional;
import br.com.focinho.core.profissional.ProfissionalApi.ProfissionalResposta;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lojas/{lojaId}/profissionais")
public class ProfissionalController {

    private final ProfissionalService servico;

    public ProfissionalController(ProfissionalService servico) {
        this.servico = servico;
    }

    @PostMapping
    ResponseEntity<ProfissionalResposta> criar(@PathVariable UUID lojaId,
            @Valid @RequestBody CriarProfissional pedido) {
        Profissional p = servico.criar(lojaId, pedido);
        return ResponseEntity.created(URI.create("/api/lojas/" + lojaId + "/profissionais/" + p.getId()))
                .body(ProfissionalResposta.de(p));
    }

    @GetMapping
    List<ProfissionalResposta> listar(@PathVariable UUID lojaId,
            @RequestParam(defaultValue = "false") boolean apenasAtivos) {
        return servico.listar(lojaId, apenasAtivos).stream().map(ProfissionalResposta::de).toList();
    }

    @PutMapping("/{profissionalId}")
    ProfissionalResposta atualizar(@PathVariable UUID lojaId, @PathVariable UUID profissionalId,
            @Valid @RequestBody AtualizarProfissional pedido) {
        return ProfissionalResposta.de(servico.atualizar(lojaId, profissionalId, pedido));
    }
}
