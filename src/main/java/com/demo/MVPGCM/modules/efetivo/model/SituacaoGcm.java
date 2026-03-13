package com.demo.MVPGCM.modules.efetivo.model;

public enum SituacaoGcm {
    ATIVO("Ativo", "success", "fa-check-circle"),
    FERIAS("Férias", "info", "fa-umbrella-beach"),
    LICENCA_MEDICA("Licença Médica", "warning", "fa-notes-medical"),
    LICENCA_PREMIO("Licença Prêmio", "info", "fa-award"),
    AFASTADO("Afastado", "secondary", "fa-user-slash"),
    SUSPENSO("Suspenso", "danger", "fa-ban"),
    CEDIDO("Cedido", "secondary", "fa-exchange-alt"),
    DEMITIDO("Demitido", "dark", "fa-user-times"),
    APOSENTADO("Aposentado", "secondary", "fa-user-clock");

    private final String descricao;
    private final String badge;
    private final String icone;

    SituacaoGcm(String descricao, String badge, String icone) {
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

    public boolean isDisponivelParaEscala() {
        return this == ATIVO;
    }
}
