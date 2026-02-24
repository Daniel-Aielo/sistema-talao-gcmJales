package com.demo.MVPGCM.exception;

/**
 * Excecao para recursos nao encontrados (HTTP 404).
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String recurso, Long id) {
        super(recurso + " com ID " + id + " nao encontrado(a)");
    }

    public ResourceNotFoundException(String recurso, String identificador) {
        super(recurso + " '" + identificador + "' nao encontrado(a)");
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
