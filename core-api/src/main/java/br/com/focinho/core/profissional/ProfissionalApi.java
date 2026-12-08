package br.com.focinho.core.profissional;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ProfissionalApi {

    private ProfissionalApi() {
    }

    public record CriarProfissional(
            @NotBlank(message = "Informe o nome do profissional.") @Size(max = 120) String nome) {
    }

    public record AtualizarProfissional(
            @NotBlank(message = "Informe o nome do profissional.") @Size(max = 120) String nome,
            boolean ativo) {
    }

    public record ProfissionalResposta(UUID id, String nome, boolean ativo) {

        static ProfissionalResposta de(Profissional p) {
            return new ProfissionalResposta(p.getId(), p.getNome(), p.isAtivo());
        }
    }
}
