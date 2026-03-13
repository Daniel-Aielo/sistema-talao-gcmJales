package com.demo.MVPGCM.modules.frota.model;
import com.demo.MVPGCM.modules.frota.model.StatusViatura;

public enum StatusViatura {
    OPERACIONAL("Operacional"),
    EM_MANUTENCAO("Em Manutenção"),
    AGUARDANDO_PECA("Aguardando Peça"),
    RESERVA("Reserva"),
    BAIXADA("Baixada");

    private final String descricao;

    StatusViatura(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
