package com.demo.MVPGCM.modules.rondaescolar.model;
import com.demo.MVPGCM.modules.rondaescolar.model.TipoOcorrenciaEscolar;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;

public enum TipoOcorrenciaEscolar {
    VANDALISMO("Vandalismo"),
    DROGAS("Drogas"),
    INVASAO("Invasao"),
    BRIGA("Briga"),
    FURTO("Furto"),
    AMEACA("Ameaca"),
    PERTURBACAO("Perturbacao do Sossego"),
    SUSPEITO("Pessoa Suspeita"),
    VEICULO_SUSPEITO("Veiculo Suspeito"),
    OUTROS("Outros");

    private final String descricao;

    TipoOcorrenciaEscolar(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
