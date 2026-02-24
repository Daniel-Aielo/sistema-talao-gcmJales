package com.demo.MVPGCM.model;

public enum TipoVinculo {
    CONTINUACAO("Continuacao"),
    DESDOBRAMENTO("Desdobramento"),
    RELACIONADO("Relacionado");

    private final String descricao;

    TipoVinculo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
