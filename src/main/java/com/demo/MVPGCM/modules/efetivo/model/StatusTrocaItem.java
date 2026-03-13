package com.demo.MVPGCM.modules.efetivo.model;

/**
 * Status de cada item (dia) dentro de uma troca de plantao.
 */
public enum StatusTrocaItem {
    PENDENTE("Pendente", "warning", "fa-clock"),
    EFETIVADO("Efetivado", "success", "fa-check-circle"),
    FALHOU("Falhou", "danger", "fa-times-circle");

    private final String descricao;
    private final String badge;
    private final String icone;

    StatusTrocaItem(String descricao, String badge, String icone) {
        this.descricao = descricao;
        this.badge = badge;
        this.icone = icone;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getBadge() {
        return badge;
    }

    public String getIcone() {
        return icone;
    }
}
