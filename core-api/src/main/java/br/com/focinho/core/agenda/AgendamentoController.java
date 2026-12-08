package br.com.focinho.core.agenda;

import java.net.URI;
import java.time.LocalDate;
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

import br.com.focinho.core.agenda.AgendamentoApi.AgendamentoResposta;
import br.com.focinho.core.agenda.AgendamentoApi.Cancelamento;
import br.com.focinho.core.agenda.AgendamentoApi.NovoAgendamento;
import br.com.focinho.core.agenda.AgendamentoApi.Remarcacao;
import br.com.focinho.core.comum.RegraNegocioException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lojas/{lojaId}/agendamentos")
public class AgendamentoController {

    private final AgendamentoService servico;

    public AgendamentoController(AgendamentoService servico) {
        this.servico = servico;
    }

    /** RF03: agenda em um horário oferecido pela disponibilidade. 409 se alguém reservou antes. */
    @PostMapping
    ResponseEntity<AgendamentoResposta> agendar(@PathVariable UUID lojaId,
            @Valid @RequestBody NovoAgendamento pedido) {
        AgendamentoResposta resposta = AgendamentoResposta.de(servico.agendar(lojaId, pedido));
        return ResponseEntity.created(URI.create("/api/lojas/" + lojaId + "/agendamentos/" + resposta.id()))
                .body(resposta);
    }

    /** Com {@code tutorId}: próximos agendamentos do tutor (RF07). Com {@code data}: agenda do dia (RF11). */
    @GetMapping
    List<AgendamentoResposta> listar(@PathVariable UUID lojaId,
            @RequestParam(required = false) LocalDate data,
            @RequestParam(required = false) UUID tutorId,
            @RequestParam(required = false) UUID profissionalId) {
        if (tutorId != null) {
            return servico.listarDoTutor(lojaId, tutorId).stream().map(AgendamentoResposta::de).toList();
        }
        if (data == null) {
            throw new RegraNegocioException("Informe a data (agenda do dia) ou o tutorId (agendamentos do tutor).");
        }
        return servico.listarDoDia(lojaId, data, profissionalId).stream().map(AgendamentoResposta::de).toList();
    }

    @GetMapping("/{agendamentoId}")
    AgendamentoResposta buscar(@PathVariable UUID lojaId, @PathVariable UUID agendamentoId) {
        return AgendamentoResposta.de(servico.buscar(lojaId, agendamentoId));
    }

    /** RF04: remarca na mesma operação; o horário antigo fica livre e o novo fica reservado. */
    @PutMapping("/{agendamentoId}/horario")
    AgendamentoResposta remarcar(@PathVariable UUID lojaId, @PathVariable UUID agendamentoId,
            @Valid @RequestBody Remarcacao pedido) {
        return AgendamentoResposta.de(servico.remarcar(lojaId, agendamentoId, pedido));
    }

    /** RF05 e RN04: cancela; {@code cancelamentoTardio} indica que o dono precisa ser avisado. */
    @PostMapping("/{agendamentoId}/cancelamento")
    AgendamentoResposta cancelar(@PathVariable UUID lojaId, @PathVariable UUID agendamentoId,
            @RequestBody(required = false) Cancelamento pedido) {
        UUID tutorId = pedido == null ? null : pedido.tutorId();
        return AgendamentoResposta.de(servico.cancelar(lojaId, agendamentoId, tutorId));
    }
}
