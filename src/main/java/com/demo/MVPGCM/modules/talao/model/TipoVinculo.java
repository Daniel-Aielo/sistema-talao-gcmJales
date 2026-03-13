package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.talao.model.Talao;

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
