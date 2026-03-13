package com.demo.MVPGCM.modules.efetivo.model;

/**
 * Status individual de um GCM em uma convocacao.
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
public enum StatusConvocacaoGcm {
    PENDENTE("Pendente", "warning", "fa-clock"),
    ACEITA("Aceita", "success", "fa-check"),
    RECUSADA("Recusada", "danger", "fa-times"),
    PRESENTE("Presente", "success", "fa-user-check"),
    AUSENTE("Ausente", "danger", "fa-user-times"),
    DISPENSADO("Dispensado", "secondary", "fa-user-minus");

    private final String descricao;
    private final String badge;
    private final String icone;

    StatusConvocacaoGcm(String descricao, String badge, String icone) {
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

    public boolean isPendente() {
        return this == PENDENTE;
    }

    public boolean isConfirmado() {
        return this == ACEITA || this == PRESENTE;
    }

    public boolean isRecusado() {
        return this == RECUSADA;
    }

    public boolean isPresente() {
        return this == PRESENTE;
    }

    public boolean isFinalizado() {
        return this == PRESENTE || this == AUSENTE || this == DISPENSADO;
    }
}
