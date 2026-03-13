package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;

/**
 * Tipos de alteracao que podem ser registradas no historico da escala.
 */
public enum TipoAlteracaoEscala {

    // Escala
    ESCALA_CRIADA("Escala criada", "success", "fa-plus-circle"),
    ESCALA_PUBLICADA("Escala publicada", "primary", "fa-check-circle"),
    ESCALA_ENCERRADA("Escala encerrada", "secondary", "fa-lock"),
    ESCALA_DUPLICADA("Escala duplicada", "info", "fa-copy"),

    // Itens
    ITEM_ADICIONADO("GCM adicionado", "success", "fa-user-plus"),
    ITEM_REMOVIDO("GCM removido", "danger", "fa-user-minus"),
    ITEM_ALTERADO("Item alterado", "warning", "fa-edit"),

    // Geracao
    GERACAO_AUTOMATICA("Geracao automatica", "info", "fa-magic"),
    ESCALA_LIMPA("Escala limpa", "warning", "fa-eraser"),

    // Ocorrencias
    OCORRENCIA_REGISTRADA("Ocorrencia registrada", "warning", "fa-exclamation-triangle"),
    SUBSTITUTO_ATRIBUIDO("Substituto atribuido", "success", "fa-user-check");

    private final String descricao;
    private final String badge;
    private final String icone;

    TipoAlteracaoEscala(String descricao, String badge, String icone) {
        this.descricao = descricao;
        this.badge = badge;
        this.icone = icone;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getBadge() {
        return badge;
    }

    public String getIcone() {
        return icone;
    }
}
