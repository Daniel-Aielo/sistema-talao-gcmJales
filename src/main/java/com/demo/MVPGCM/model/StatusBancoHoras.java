package com.demo.MVPGCM.model;

/**
 * Status de um registro no banco de horas.
 */
public enum StatusBancoHoras {
    PENDENTE("Pendente", "yellow"),
    COMPENSADO("Compensado", "green"),
    CANCELADO("Cancelado", "gray");

    private final String descricao;
    private final String badge;

    StatusBancoHoras(String descricao, String badge) {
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
