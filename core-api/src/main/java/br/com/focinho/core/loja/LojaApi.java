package br.com.focinho.core.loja;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Formatos de entrada e saída da API de lojas. */
public final class LojaApi {

    private LojaApi() {
    }

    public record CriarLoja(
            @NotBlank(message = "Informe o nome da loja.") @Size(max = 120) String nome,
            @NotNull(message = "Informe o tipo: LOJA ou MOVEL.") TipoLoja tipo) {
    }

    public record Configuracoes(
            @NotBlank(message = "Informe o nome da loja.") @Size(max = 120) String nome,
            @Min(value = 0, message = "A antecedência não pode ser negativa.") int antecedenciaMinimaMinutos,
            @Min(value = 1, message = "A janela deve ter ao menos 1 dia.")
            @Max(value = 365, message = "A janela pode ter no máximo 365 dias.") int janelaMaximaDias,
            @Min(value = 0, message = "O prazo não pode ser negativo.") int prazoCancelamentoHoras,
            @Min(value = 0, message = "O intervalo não pode ser negativo.") int intervaloDeslocamentoMinutos,
            @NotBlank(message = "Informe o nome do atendente virtual.") @Size(max = 60) String nomeAtendenteVirtual) {
    }

    public record LojaResposta(UUID id, String nome, TipoLoja tipo, int antecedenciaMinimaMinutos,
            int janelaMaximaDias, int prazoCancelamentoHoras, int intervaloDeslocamentoMinutos,
            String nomeAtendenteVirtual, String fusoHorario) {

        static LojaResposta de(Loja loja) {
            return new LojaResposta(loja.getId(), loja.getNome(), loja.getTipo(),
                    loja.getAntecedenciaMinimaMinutos(), loja.getJanelaMaximaDias(),
                    loja.getPrazoCancelamentoHoras(), loja.getIntervaloDeslocamentoMinutos(),
                    loja.getNomeAtendenteVirtual(), loja.getFusoHorario());
        }
    }
}
