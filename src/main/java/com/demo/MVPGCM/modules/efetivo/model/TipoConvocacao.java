package com.demo.MVPGCM.modules.efetivo.model;

/**
 * Tipos de convocacao para escala extra.
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
public enum TipoConvocacao {
    EVENTO("Evento", "fa-calendar-star", "Carnaval, Eleicoes, Shows"),
    OPERACAO("Operacao", "fa-shield-alt", "Operacoes policiais planejadas"),
    EMERGENCIA("Emergencia", "fa-exclamation-triangle", "Situacoes de emergencia"),
    REFORCO("Reforco", "fa-users", "Reforco de efetivo regular");

    private final String descricao;
    private final String icone;
    private final String exemplo;

    TipoConvocacao(String descricao, String icone, String exemplo) {
        this.descricao = descricao;
        this.icone = icone;
        this.exemplo = exemplo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getIcone() {
        return icone;
    }

    public String getExemplo() {
        return exemplo;
    }
}
