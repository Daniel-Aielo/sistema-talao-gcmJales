package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.armamento.model.Arma;

public enum TipoMedidaProtetiva {
    AFASTAMENTO_LAR("Afastamento do lar"),
    PROIBICAO_APROXIMACAO("Proibição de aproximação"),
    PROIBICAO_CONTATO("Proibição de contato"),
    PROIBICAO_FREQUENTAR("Proibição de frequentar locais"),
    RESTRICAO_VISITAS("Restrição de visitas aos dependentes"),
    SUSPENSAO_PORTE_ARMA("Suspensão de porte de arma"),
    APREENSAO_ARMA("Apreensão de arma"),
    ALIMENTOS_PROVISIONAIS("Alimentos provisionais"),
    CAUTELAR_BENS("Cautelar de bens"),
    OUTRA("Outra medida");

    private final String descricao;

    TipoMedidaProtetiva(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
