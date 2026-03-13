package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.talao.model.Talao;

public enum TipoEnvolvido {
    VITIMA("Vitima"),
    AUTOR("Autor"),
    TESTEMUNHA("Testemunha"),
    CONDUTOR("Condutor"),
    OUTRO("Outro");

    private final String descricao;

    TipoEnvolvido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
