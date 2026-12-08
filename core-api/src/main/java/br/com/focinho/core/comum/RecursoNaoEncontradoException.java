package br.com.focinho.core.comum;

/**
 * Recurso inexistente ou pertencente a outra loja. As duas situações respondem igual (404)
 * de propósito: assim uma loja não descobre nem que um id de outra loja existe (RNF02).
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
