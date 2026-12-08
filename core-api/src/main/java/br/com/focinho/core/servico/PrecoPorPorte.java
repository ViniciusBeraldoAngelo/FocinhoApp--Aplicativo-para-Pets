package br.com.focinho.core.servico;

import br.com.focinho.core.comum.Porte;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Preço e duração de um serviço para um porte (RN01).
 * O preço fica em centavos (inteiro) para evitar erros de arredondamento com dinheiro.
 */
@Embeddable
public record PrecoPorPorte(
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) Porte porte,
        @Column(name = "preco_centavos", nullable = false) int precoCentavos,
        @Column(name = "duracao_minutos", nullable = false) int duracaoMinutos) {
}
