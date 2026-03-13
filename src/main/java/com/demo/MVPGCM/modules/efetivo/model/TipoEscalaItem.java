package com.demo.MVPGCM.modules.efetivo.model;

public enum TipoEscalaItem {
    SERVICO("Servico", "S", "success", "fa-briefcase"),
    FOLGA("Folga", "F", "info", "fa-home"),
    FERIAS("Ferias", "FE", "primary", "fa-umbrella-beach"),
    LICENCA_MEDICA("Licenca Medica", "LM", "warning", "fa-hospital"),
    LICENCA_PREMIO("Licenca Premio", "LP", "info", "fa-award"),
    FALTA("Falta", "FA", "danger", "fa-times-circle"),
    DISPENSA("Dispensa", "D", "secondary", "fa-user-minus");

    private final String descricao;
    private final String sigla;
    private final String badge;
    private final String icone;

    TipoEscalaItem(String descricao, String sigla, String badge, String icone) {
        this.descricao = descricao;
        this.sigla = sigla;
        this.badge = badge;
        this.icone = icone;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getSigla() {
        return sigla;
    }

    public String getBadge() {
        return badge;
    }

    public String getIcone() {
        return icone;
    }

    public boolean isAusencia() {
        return this != SERVICO && this != FOLGA;
    }
}
