package com.demo.MVPGCM.modules.mariapenha.model;

public enum StatusMedidaProtetiva {
    VIGENTE("Vigente"),
    VENCIDA("Vencida"),
    RENOVADA("Renovada"),
    REVOGADA("Revogada"),
    CUMPRIDA("Cumprida");

    private final String descricao;

    StatusMedidaProtetiva(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isAtiva() {
        return this == VIGENTE || this == RENOVADA;
    }
}
