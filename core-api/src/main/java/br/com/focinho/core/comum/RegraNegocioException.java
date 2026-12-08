package br.com.focinho.core.comum;

/** Pedido bem formado que viola uma regra de negócio. Responde 422 com mensagem para o usuário. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
