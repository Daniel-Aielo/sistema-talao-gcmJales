package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

public enum StatusPAD {
    INSTAURADO("Instaurado", "info", "PAD aberto"),
    EM_INSTRUCAO("Em Instrucao", "warning", "Fase de coleta de provas"),
    INDICIADO("Indiciado", "warning", "Acusado formalmente indiciado"),
    EM_DEFESA("Em Defesa", "primary", "Prazo para defesa do acusado"),
    EM_JULGAMENTO("Em Julgamento", "danger", "Aguardando decisao"),
    ARQUIVADO("Arquivado", "secondary", "Arquivado sem penalidade"),
    ABSOLVIDO("Absolvido", "success", "Acusado absolvido"),
    CONDENADO("Condenado", "dark", "Penalidade aplicada"),
    SUSPENSO("Suspenso", "secondary", "Processo suspenso");

    private final String descricao;
    private final String cor;
    private final String detalhe;

    StatusPAD(String descricao, String cor, String detalhe) {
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
        return this == INSTAURADO || this == EM_INSTRUCAO ||
               this == INDICIADO || this == EM_DEFESA || this == EM_JULGAMENTO;
    }

    public boolean isFinalizado() {
        return this == ARQUIVADO || this == ABSOLVIDO || this == CONDENADO;
    }
}
