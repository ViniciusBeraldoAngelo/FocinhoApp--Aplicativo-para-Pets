package br.com.focinho.core.agenda;

import java.time.OffsetDateTime;
import java.util.UUID;

import br.com.focinho.core.agenda.AgendamentoService.Detalhe;
import jakarta.validation.constraints.NotNull;

public final class AgendamentoApi {

    private AgendamentoApi() {
    }

    /** O início precisa ser exatamente um dos horários devolvidos pela consulta de disponibilidade. */
    public record NovoAgendamento(
            @NotNull(message = "Informe o tutor.") UUID tutorId,
            @NotNull(message = "Informe o pet.") UUID petId,
            @NotNull(message = "Informe o serviço.") UUID servicoId,
            @NotNull(message = "Informe o horário de início.") OffsetDateTime inicio,
            UUID profissionalId) {
    }

    /**
     * {@code tutorId} é enviado pelo agente: garante que o tutor só mexe nos próprios agendamentos
     * (RN07). O painel do dono não envia, e pode mexer em qualquer agendamento da loja (RF12).
     */
    public record Remarcacao(
            @NotNull(message = "Informe o novo horário de início.") OffsetDateTime inicio,
            UUID profissionalId,
            UUID tutorId) {
    }

    public record Cancelamento(UUID tutorId) {
    }

    /**
     * Traz os nomes junto com os ids: é tudo o que o agente precisa para o resumo de confirmação
     * (RA03) e o que o painel precisa para mostrar a agenda (IHC02), sem outras consultas.
     */
    public record AgendamentoResposta(UUID id, StatusAgendamento status, OffsetDateTime inicio, OffsetDateTime fim,
            UUID tutorId, UUID petId, String pet, UUID servicoId, String servico, UUID profissionalId,
            String profissional, int precoCentavos, boolean cancelamentoTardio) {

        static AgendamentoResposta de(Detalhe d) {
            Agendamento a = d.agendamento();
            return new AgendamentoResposta(a.getId(), a.getStatus(),
                    a.getInicio().atZone(d.zona()).toOffsetDateTime(),
                    a.getFim().atZone(d.zona()).toOffsetDateTime(),
                    a.getTutorId(), a.getPetId(), d.pet(), a.getServicoId(), d.servico(),
                    a.getProfissionalId(), d.profissional(), a.getPrecoCentavos(), a.isCancelamentoTardio());
        }
    }
}
