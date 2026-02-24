package com.demo.MVPGCM.model;

public enum StatusTroca {
    PENDENTE("Aguardando Substituto", "warning", "fa-clock"),
    ACEITA_SUBSTITUTO("Aguardando Aprovacao", "info", "fa-user-check"),
    REJEITADA_SUBSTITUTO("Recusada pelo Substituto", "danger", "fa-user-times"),
    APROVADA("Aprovada", "success", "fa-check-circle"),
    REJEITADA_SUPERVISOR("Rejeitada pelo Supervisor", "danger", "fa-times-circle"),
    CANCELADA("Cancelada", "secondary", "fa-ban");

    private final String descricao;
    private final String badge;
    private final String icone;

    StatusTroca(String descricao, String badge, String icone) {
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

    public boolean isPendente() {
        return this == PENDENTE;
    }

    public boolean isAguardandoAprovacao() {
        return this == ACEITA_SUBSTITUTO;
    }

    public boolean isFinalizado() {
        return this == APROVADA || this == REJEITADA_SUBSTITUTO ||
               this == REJEITADA_SUPERVISOR || this == CANCELADA;
    }
}
