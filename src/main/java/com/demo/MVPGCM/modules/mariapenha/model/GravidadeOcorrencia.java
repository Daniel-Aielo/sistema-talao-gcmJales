package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.rondaescolar.model.OcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.GravidadeOcorrencia;

/**
 * Enum para classificacao de gravidade de ocorrencias escolares.
 * Usado em OcorrenciaEscolar para substituir campo String.
 */
public enum GravidadeOcorrencia {
    LEVE("Leve", "success"),
    MEDIA("Media", "warning"),
    GRAVE("Grave", "danger");

    private final String descricao;
    private final String badgeClass;

    GravidadeOcorrencia(String descricao, String badgeClass) {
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
