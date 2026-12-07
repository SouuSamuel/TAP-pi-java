package br.com.conexaomusas.exception;

import org.springframework.http.HttpStatus;

/**
 * Lançada quando uma regra de negócio impede a operação.
 * Padrão 409 (Conflict); pode usar 400 quando o dado enviado não faz sentido.
 */
public class RegraNegocioException extends RuntimeException {

    private final HttpStatus status;

    public RegraNegocioException(String mensagem) {
        this(HttpStatus.CONFLICT, mensagem);
    }

    public RegraNegocioException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
