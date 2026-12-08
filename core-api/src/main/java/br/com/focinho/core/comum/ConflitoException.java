package br.com.focinho.core.comum;

/**
 * O pedido era válido quando foi feito, mas outra operação chegou antes (ex.: o horário foi
 * reservado por outro tutor entre a consulta e a confirmação). Responde 409.
 */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
