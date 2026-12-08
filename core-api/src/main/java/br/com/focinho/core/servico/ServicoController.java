package br.com.focinho.core.servico;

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

import br.com.focinho.core.servico.ServicoApi.AtualizarServico;
import br.com.focinho.core.servico.ServicoApi.CriarServico;
import br.com.focinho.core.servico.ServicoApi.ServicoResposta;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lojas/{lojaId}/servicos")
public class ServicoController {

    private final ServicoService servico;

    public ServicoController(ServicoService servico) {
        this.servico = servico;
    }

    @PostMapping
    ResponseEntity<ServicoResposta> criar(@PathVariable UUID lojaId, @Valid @RequestBody CriarServico pedido) {
        Servico s = servico.criar(lojaId, pedido);
        return ResponseEntity.created(URI.create("/api/lojas/" + lojaId + "/servicos/" + s.getId()))
                .body(ServicoResposta.de(s));
    }

    @GetMapping
    List<ServicoResposta> listar(@PathVariable UUID lojaId,
            @RequestParam(defaultValue = "false") boolean apenasAtivos) {
        return servico.listar(lojaId, apenasAtivos).stream().map(ServicoResposta::de).toList();
    }

    @GetMapping("/{servicoId}")
    ServicoResposta buscar(@PathVariable UUID lojaId, @PathVariable UUID servicoId) {
        return ServicoResposta.de(servico.buscar(lojaId, servicoId));
    }

    @PutMapping("/{servicoId}")
    ServicoResposta atualizar(@PathVariable UUID lojaId, @PathVariable UUID servicoId,
            @Valid @RequestBody AtualizarServico pedido) {
        return ServicoResposta.de(servico.atualizar(lojaId, servicoId, pedido));
    }
}
