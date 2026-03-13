package com.demo.MVPGCM.modules.efetivo.model;

/**
 * Status de uma convocacao.
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
public enum StatusConvocacao {
    PLANEJADA("Planejada", "secondary", "fa-edit"),
    PUBLICADA("Publicada", "info", "fa-bullhorn"),
    EM_ANDAMENTO("Em Andamento", "warning", "fa-play-circle"),
    CONCLUIDA("Concluida", "success", "fa-check-circle"),
    CANCELADA("Cancelada", "danger", "fa-ban");

    private final String descricao;
    private final String badge;
    private final String icone;

    StatusConvocacao(String descricao, String badge, String icone) {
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

    public boolean isPlanejada() {
        return this == PLANEJADA;
    }

    public boolean isPublicada() {
        return this == PUBLICADA;
    }

    public boolean isAtiva() {
        return this == PUBLICADA || this == EM_ANDAMENTO;
    }

    public boolean isFinalizada() {
        return this == CONCLUIDA || this == CANCELADA;
    }
}
