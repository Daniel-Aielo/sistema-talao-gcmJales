package com.demo.MVPGCM.modules.armamento.model;

public enum TipoMovimentacaoMunicao {
    ENTRADA_COMPRA("Entrada - Compra"),
    ENTRADA_DEVOLUCAO("Entrada - Devolucao"),
    ENTRADA_TRANSFERENCIA("Entrada - Transferencia"),
    SAIDA_DISTRIBUICAO("Saida - Distribuicao"),
    SAIDA_DESCARTE("Saida - Descarte"),
    SAIDA_TREINAMENTO("Saida - Treinamento"),
    SAIDA_CAUTELA("Saida - Cautela"),
    AJUSTE_INVENTARIO("Ajuste de Inventario");

    private final String descricao;

    TipoMovimentacaoMunicao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isEntrada() {
        return this.name().startsWith("ENTRADA_");
    }

    public boolean isSaida() {
        return this.name().startsWith("SAIDA_");
    }
}
