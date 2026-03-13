package com.demo.MVPGCM.modules.mariapenha.model;

public enum VinculoAgressor {
    MARIDO("Marido"),
    EX_MARIDO("Ex-marido"),
    COMPANHEIRO("Companheiro"),
    EX_COMPANHEIRO("Ex-companheiro"),
    NAMORADO("Namorado"),
    EX_NAMORADO("Ex-namorado"),
    PAI("Pai"),
    PADRASTO("Padrasto"),
    IRMAO("Irmao"),
    FILHO("Filho"),
    TIO("Tio"),
    AVO("Avo"),
    PRIMO("Primo"),
    CUNHADO("Cunhado"),
    SOGRO("Sogro"),
    OUTRO_FAMILIAR("Outro familiar"),
    OUTRO("Outro");

    private final String descricao;

    VinculoAgressor(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isRelacaoIntima() {
        return this == MARIDO || this == EX_MARIDO || this == COMPANHEIRO ||
               this == EX_COMPANHEIRO || this == NAMORADO || this == EX_NAMORADO;
    }
}
