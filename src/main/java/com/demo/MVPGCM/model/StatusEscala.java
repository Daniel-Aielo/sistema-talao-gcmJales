package com.demo.MVPGCM.model;

public enum StatusEscala {
    RASCUNHO("Rascunho", "secondary"),
    PUBLICADA("Publicada", "success"),
    ENCERRADA("Encerrada", "dark");

    private final String descricao;
    private final String badge;

    StatusEscala(String descricao, String badge) {
        this.descricao = descricao;
        this.badge = badge;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getBadge() {
        return badge;
    }
}
