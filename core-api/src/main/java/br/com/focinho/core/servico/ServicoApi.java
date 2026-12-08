package br.com.focinho.core.servico;

import java.util.List;
import java.util.UUID;

import br.com.focinho.core.comum.Porte;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ServicoApi {

    private ServicoApi() {
    }

    public record Preco(
            @NotNull(message = "Informe o porte.") Porte porte,
            @Min(value = 1, message = "O preço deve ser maior que zero.") int precoCentavos,
            @Min(value = 5, message = "A duração mínima é de 5 minutos.")
            @Max(value = 600, message = "A duração máxima é de 600 minutos.") int duracaoMinutos) {

        PrecoPorPorte paraDominio() {
            return new PrecoPorPorte(porte, precoCentavos, duracaoMinutos);
        }

        static Preco de(PrecoPorPorte p) {
            return new Preco(p.porte(), p.precoCentavos(), p.duracaoMinutos());
        }
    }

    public record CriarServico(
            @NotBlank(message = "Informe o nome do serviço.") @Size(max = 120) String nome,
            @Size(max = 500) String descricao,
            @NotEmpty(message = "Informe o preço de pelo menos um porte.") List<@Valid Preco> precos) {
    }

    public record AtualizarServico(
            @NotBlank(message = "Informe o nome do serviço.") @Size(max = 120) String nome,
            @Size(max = 500) String descricao,
            boolean ativo,
            @NotEmpty(message = "Informe o preço de pelo menos um porte.") List<@Valid Preco> precos) {
    }

    public record ServicoResposta(UUID id, String nome, String descricao, boolean ativo, List<Preco> precos) {

        static ServicoResposta de(Servico s) {
            return new ServicoResposta(s.getId(), s.getNome(), s.getDescricao(), s.isAtivo(),
                    s.getPrecos().stream().map(Preco::de).toList());
        }
    }
}
