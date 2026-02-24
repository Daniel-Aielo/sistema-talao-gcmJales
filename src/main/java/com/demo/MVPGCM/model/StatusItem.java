package com.demo.MVPGCM.model;

public enum StatusItem {
    OK("OK", "success"),
    ATENCAO("Atencao", "warning"),
    PROBLEMA("Problema", "danger"),
    NAO_VERIFICADO("Nao Verificado", "secondary");

    private final String descricao;
    private final String badgeClass;

    StatusItem(String descricao, String badgeClass) {
        this.descricao = descricao;
        this.badgeClass = badgeClass;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
