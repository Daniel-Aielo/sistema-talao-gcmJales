package com.demo.MVPGCM.modules.efetivo.model;

public enum TipoOcorrencia {
    // tipo(descricao, badge, icone, exigeSubstituto, geraDebitoBancoHoras)
    ATESTADO("Atestado Médico", "warning", "fa-file-medical", true, false),
    FALTA("Falta", "danger", "fa-times-circle", false, true),
    TROCA("Troca de Plantão", "info", "fa-exchange-alt", true, true),
    DISPENSA("Dispensa", "secondary", "fa-user-minus", false, false),
    COBERTURA("Cobertura Extra", "success", "fa-user-plus", true, false),
    LICENCA("Licença", "primary", "fa-calendar-minus", false, false),
    FERIAS("Férias", "primary", "fa-umbrella-beach", false, false),
    ATRASO("Atraso", "warning", "fa-clock", false, false);

    private final String descricao;
    private final String badge;
    private final String icone;
    private final boolean exigeSubstituto;
    private final boolean geraDebitoBancoHoras;

    TipoOcorrencia(String descricao, String badge, String icone, boolean exigeSubstituto, boolean geraDebitoBancoHoras) {
        this.descricao = descricao;
        this.badge = badge;
        this.icone = icone;
        this.exigeSubstituto = exigeSubstituto;
        this.geraDebitoBancoHoras = geraDebitoBancoHoras;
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

    /**
     * Indica se este tipo de ocorrencia gera debito no banco de horas.
     * TROCA e FALTA geram debito (quem foi coberto deve a quem cobriu).
     * ATESTADO, LICENCA, FERIAS, DISPENSA nao geram debito (sao direitos),
     * mas quem cobre ainda ganha credito.
     */
    public boolean isGeraDebitoBancoHoras() {
        return geraDebitoBancoHoras;
    }

    public boolean isAusencia() {
        return this == ATESTADO || this == FALTA || this == DISPENSA ||
               this == LICENCA || this == FERIAS;
    }

    public boolean isGeraDebito() {
        return this == TROCA || this == COBERTURA;
    }

    /**
     * Indica se este tipo de ocorrencia gera credito no banco de horas
     * para quem cobriu. Basicamente qualquer tipo que possa ter substituto.
     */
    public boolean isGeraCreditoBancoHoras() {
        return this != ATRASO; // Atraso nao gera nada no banco de horas
    }
}
