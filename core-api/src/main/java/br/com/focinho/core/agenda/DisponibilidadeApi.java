package br.com.focinho.core.agenda;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import br.com.focinho.core.agenda.CalculadoraDeDisponibilidade.MotivoSemHorario;
import br.com.focinho.core.agenda.DisponibilidadeService.Disponibilidade;
import br.com.focinho.core.comum.Porte;

public final class DisponibilidadeApi {

    private DisponibilidadeApi() {
    }

    public record HorarioResposta(OffsetDateTime inicio, OffsetDateTime fim, List<UUID> profissionaisLivres) {
    }

    /**
     * Traz preço e duração junto com os horários: o agente só pode citar valores que vieram
     * de uma ferramenta (RA02), então tudo o que ele precisa dizer ao tutor está aqui.
     */
    public record DisponibilidadeResposta(LocalDate data, UUID servicoId, String servico, Porte porte,
            int precoCentavos, int duracaoMinutos, List<HorarioResposta> horarios,
            MotivoSemHorario motivoSemHorario, String mensagem) {

        static DisponibilidadeResposta de(Disponibilidade d) {
            var r = d.resultado();
            List<HorarioResposta> horarios = r.horarios().stream()
                    .map(h -> new HorarioResposta(h.inicio().toOffsetDateTime(), h.fim().toOffsetDateTime(),
                            h.profissionaisLivres()))
                    .toList();
            return new DisponibilidadeResposta(r.data(), d.servico().getId(), d.servico().getNome(),
                    d.preco().porte(), d.preco().precoCentavos(), d.preco().duracaoMinutos(), horarios,
                    r.motivoSemHorario(), mensagem(r.motivoSemHorario()));
        }

        private static String mensagem(MotivoSemHorario motivo) {
            if (motivo == null) {
                return null;
            }
            return switch (motivo) {
                case FORA_DA_JANELA -> "Essa data está fora do período em que a loja aceita agendamentos.";
                case FOLGA -> "A loja não abre nessa data.";
                case FECHADO -> "A loja não abre nesse dia da semana.";
                case SEM_PROFISSIONAL -> "Não há profissional disponível nessa data.";
                case SEM_HORARIO_LIVRE -> "Todos os horários desse dia já estão ocupados.";
            };
        }
    }
}
