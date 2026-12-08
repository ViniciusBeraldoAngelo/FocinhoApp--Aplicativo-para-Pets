package br.com.focinho.core.agenda;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.focinho.core.agenda.DisponibilidadeApi.DisponibilidadeResposta;
import br.com.focinho.core.comum.Porte;

@RestController
public class DisponibilidadeController {

    private final DisponibilidadeService servico;

    public DisponibilidadeController(DisponibilidadeService servico) {
        this.servico = servico;
    }

    /** RF02: horários livres de um dia para um serviço e porte. Usado pelo agente e pelo painel. */
    @GetMapping("/api/lojas/{lojaId}/disponibilidade")
    DisponibilidadeResposta consultar(@PathVariable UUID lojaId,
            @RequestParam UUID servicoId,
            @RequestParam Porte porte,
            @RequestParam LocalDate data,
            @RequestParam(required = false) UUID profissionalId) {
        return DisponibilidadeResposta.de(servico.consultar(lojaId, servicoId, porte, data, profissionalId));
    }
}
