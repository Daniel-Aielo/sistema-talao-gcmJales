package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoLocal;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;

/**
 * Enum para classificacao da situacao do local durante ronda escolar.
 * Usado em RondaEscolar para substituir campo String.
 */
public enum SituacaoLocal {
    NORMAL("Normal", "success"),
    ATENCAO("Atencao Necessaria", "warning"),
    CRITICO("Situacao Critica", "danger");

    private final String descricao;
    private final String badgeClass;

    SituacaoLocal(String descricao, String badgeClass) {
        this.descricao = descricao;
        this.badgeClass = badgeClass;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
