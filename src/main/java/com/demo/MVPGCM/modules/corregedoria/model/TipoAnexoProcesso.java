package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.model.Notificacao;

public enum TipoAnexoProcesso {
    DOCUMENTO("Documento", "Documento oficial"),
    PROVA("Prova", "Material probatorio"),
    FOTO("Foto", "Registro fotografico"),
    VIDEO("Video", "Registro em video"),
    LAUDO("Laudo", "Laudo tecnico/pericial"),
    DEPOIMENTO("Depoimento", "Termo de depoimento"),
    DEFESA("Defesa", "Documento de defesa"),
    NOTIFICACAO("Notificacao", "Notificacao/citacao"),
    DECISAO("Decisao", "Decisao/despacho"),
    OUTROS("Outros", "Outros documentos");

    private final String descricao;
    private final String detalhe;

    TipoAnexoProcesso(String descricao, String detalhe) {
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
