package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.StatusTroca;

public enum StatusTroca {
    PENDENTE("Aguardando Substituto", "warning", "fa-clock"),
    ACEITA_SUBSTITUTO("Aguardando Inspetor", "info", "fa-user-check"),
    APROVADA_INSPETOR("Aguardando Comando", "primary", "fa-user-shield"),
    REJEITADA_INSPETOR("Rejeitada pelo Inspetor", "danger", "fa-user-slash"),
    REJEITADA_SUBSTITUTO("Recusada pelo Substituto", "danger", "fa-user-times"),
    APROVADA("Aprovada", "success", "fa-check-circle"),
    REJEITADA_SUPERVISOR("Rejeitada pelo Comando", "danger", "fa-times-circle"),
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
        return this == ACEITA_SUBSTITUTO || this == APROVADA_INSPETOR;
    }

    public boolean isAguardandoInspetor() {
        return this == ACEITA_SUBSTITUTO;
    }

    public boolean isAguardandoComando() {
        return this == APROVADA_INSPETOR;
    }

    public boolean isAprovadaPeloInspetor() {
        return this == APROVADA_INSPETOR || this == APROVADA;
    }

    public boolean isFinalizado() {
        return this == APROVADA || this == REJEITADA_SUBSTITUTO ||
               this == REJEITADA_INSPETOR || this == REJEITADA_SUPERVISOR || this == CANCELADA;
    }
}
