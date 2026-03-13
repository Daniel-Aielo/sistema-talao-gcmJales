package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;

public enum TipoDenuncia {
    INTERNA("Interna", "Denuncia feita por membro da corporacao"),
    EXTERNA("Externa", "Denuncia feita por cidadao identificado"),
    ANONIMA("Anonima", "Denuncia anonima");

    private final String descricao;
    private final String detalhe;

    TipoDenuncia(String descricao, String detalhe) {
        this.descricao = descricao;
        this.detalhe = detalhe;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getDetalhe() {
        return detalhe;
    }
}
