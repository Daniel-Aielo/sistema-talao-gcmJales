package com.demo.MVPGCM.exception;

/**
 * Excecao base para erros de regra de negocio.
 * Mensagens desta excecao sao exibidas diretamente ao usuario.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
