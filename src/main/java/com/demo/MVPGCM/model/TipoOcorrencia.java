package com.demo.MVPGCM.model;

public enum TipoOcorrencia {
    ATESTADO("Atestado Medico", "warning", "fa-file-medical", true),
    FALTA("Falta", "danger", "fa-times-circle", false),
    TROCA("Troca de Plantao", "info", "fa-exchange-alt", true),
    DISPENSA("Dispensa", "secondary", "fa-user-minus", false),
    COBERTURA("Cobertura Extra", "success", "fa-user-plus", true),
    LICENCA("Licenca", "primary", "fa-calendar-minus", false),
    FERIAS("Ferias", "primary", "fa-umbrella-beach", false),
    ATRASO("Atraso", "warning", "fa-clock", false);

    private final String descricao;
    private final String badge;
    private final String icone;
    private final boolean exigeSubstituto;

    TipoOcorrencia(String descricao, String badge, String icone, boolean exigeSubstituto) {
        this.descricao = descricao;
        this.badge = badge;
        this.icone = icone;
        this.exigeSubstituto = exigeSubstituto;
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

    public boolean isExigeSubstituto() {
        return exigeSubstituto;
    }

    public boolean isAusencia() {
        return this == ATESTADO || this == FALTA || this == DISPENSA ||
               this == LICENCA || this == FERIAS;
    }

    public boolean isGeraDebito() {
        return this == TROCA || this == COBERTURA;
    }
}
