package com.demo.MVPGCM.modules.rondaescolar.model;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;

public enum StatusRonda {
    PENDENTE("Pendente"),
    REALIZADA("Realizada"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusRonda(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
