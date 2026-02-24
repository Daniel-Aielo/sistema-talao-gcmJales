package com.demo.MVPGCM.model;

public enum TipoChecklist {
    SAIDA("Saida do Plantao"),
    RETORNO("Retorno do Plantao"),
    TROCA_TURNO("Troca de Turno");

    private final String descricao;

    TipoChecklist(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
