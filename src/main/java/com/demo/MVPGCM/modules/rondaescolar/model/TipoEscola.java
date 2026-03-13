package com.demo.MVPGCM.modules.rondaescolar.model;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;

public enum TipoEscola {
    MUNICIPAL("Municipal"),
    ESTADUAL("Estadual"),
    PARTICULAR("Particular"),
    CRECHE("Creche"),
    CEI("CEI"),
    CMEI("CMEI"),
    OUTROS("Outros");

    private final String descricao;

    TipoEscola(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
