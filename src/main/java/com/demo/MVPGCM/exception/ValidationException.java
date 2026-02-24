package com.demo.MVPGCM.exception;

/**
 * Excecao para erros de validacao de dados.
 */
public class ValidationException extends BusinessException {

    private final String field;

    public ValidationException(String message) {
        super(message);
        this.field = null;
    }

    public ValidationException(String field, String message) {
        super(field + ": " + message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
