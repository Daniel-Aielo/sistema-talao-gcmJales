package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

public enum StatusDenuncia {
    RECEBIDA("Recebida", "info", "Denuncia registrada, aguardando analise"),
    EM_ANALISE("Em Analise", "warning", "Em juizo de admissibilidade"),
    IMPROCEDENTE("Improcedente", "secondary", "Arquivada por falta de fundamento"),
    ARQUIVADA("Arquivada", "secondary", "Arquivada sem instauracao de processo"),
    SINDICANCIA_INSTAURADA("Sindicancia Instaurada", "primary", "Sindicancia aberta para apuracao"),
    PAD_INSTAURADO("PAD Instaurado", "danger", "Processo Administrativo Disciplinar instaurado");

    private final String descricao;
    private final String cor;
    private final String detalhe;

    StatusDenuncia(String descricao, String cor, String detalhe) {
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
        return this == RECEBIDA || this == EM_ANALISE;
    }

    public boolean isFinalizado() {
        return this == IMPROCEDENTE || this == ARQUIVADA;
    }
}
