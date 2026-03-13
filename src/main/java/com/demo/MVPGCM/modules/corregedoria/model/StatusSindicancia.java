package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

public enum StatusSindicancia {
    EM_ANDAMENTO("Em Andamento", "warning", "Sindicancia em curso"),
    PRORROGADA("Prorrogada", "info", "Prazo prorrogado"),
    ARQUIVADA("Arquivada", "secondary", "Arquivada sem penalidade"),
    ADVERTENCIA_APLICADA("Advertencia Aplicada", "primary", "Concluida com advertencia"),
    CONVERTIDA_PAD("Convertida em PAD", "danger", "Instaurado PAD"),
    CONCLUIDA("Concluida", "success", "Sindicancia finalizada");

    private final String descricao;
    private final String cor;
    private final String detalhe;

    StatusSindicancia(String descricao, String cor, String detalhe) {
        this.descricao = descricao;
        this.cor = cor;
        this.detalhe = detalhe;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCor() {
        return cor;
    }

    public String getDetalhe() {
        return detalhe;
    }

    public boolean permiteEdicao() {
        return this == EM_ANDAMENTO || this == PRORROGADA;
    }

    public boolean isFinalizado() {
        return this == ARQUIVADA || this == ADVERTENCIA_APLICADA ||
               this == CONVERTIDA_PAD || this == CONCLUIDA;
    }
}
