package com.demo.MVPGCM.modules.corregedoria.model;

public enum TipoPenalidade {
    ADVERTENCIA_VERBAL("Advertencia Verbal", "info", 1),
    ADVERTENCIA_ESCRITA("Advertencia Escrita", "warning", 2),
    REPREENSAO("Repreensao", "warning", 3),
    SUSPENSAO("Suspensao", "danger", 4),
    DEMISSAO("Demissao", "dark", 5),
    CASSACAO_APOSENTADORIA("Cassacao de Aposentadoria", "dark", 6);

    private final String descricao;
    private final String cor;
    private final int gravidade; // 1 = leve, 6 = gravissima

    TipoPenalidade(String descricao, String cor, int gravidade) {
        this.descricao = descricao;
        this.cor = cor;
        this.gravidade = gravidade;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCor() {
        return cor;
    }

    public int getGravidade() {
        return gravidade;
    }

    public boolean isGrave() {
        return gravidade >= 4;
    }
}
