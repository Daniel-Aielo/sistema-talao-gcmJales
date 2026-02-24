package com.demo.MVPGCM.exception;

/**
 * Excecao para acesso negado (HTTP 403).
 */
public class AccessDeniedException extends BusinessException {

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException() {
        super("Acesso negado. Voce nao tem permissao para esta operacao.");
    }
}
