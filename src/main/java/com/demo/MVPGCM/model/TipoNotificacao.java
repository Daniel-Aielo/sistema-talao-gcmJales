package com.demo.MVPGCM.model;
import com.demo.MVPGCM.modules.efetivo.model.Escala;

/**
 * Tipos de notificacao do sistema.
 */
public enum TipoNotificacao {

    // Escalas
    ESCALA_PUBLICADA("Escala Publicada", "info", "fa-calendar-check", "Uma nova escala foi publicada"),
    ESCALA_ALTERADA("Alteracao na Escala", "warning", "fa-calendar-edit", "Houve alteracao na sua escala"),
    ESCALADO_SERVICO("Escalado para Servico", "success", "fa-user-check", "Voce foi escalado para servico"),
    REMOVIDO_ESCALA("Removido da Escala", "danger", "fa-user-times", "Voce foi removido da escala"),

    // Trocas de Plantao
    TROCA_SOLICITADA("Solicitacao de Troca", "info", "fa-exchange-alt", "Voce recebeu uma solicitacao de troca"),
    TROCA_APROVADA("Troca Aprovada", "success", "fa-check-circle", "Sua troca foi aprovada"),
    TROCA_RECUSADA("Troca Recusada", "danger", "fa-times-circle", "Sua troca foi recusada"),

    // Banco de Horas
    HORAS_CREDITADAS("Horas Creditadas", "success", "fa-plus-circle", "Horas foram creditadas no seu banco"),
    HORAS_DEBITADAS("Horas Debitadas", "warning", "fa-minus-circle", "Horas foram debitadas do seu banco"),

    // Alertas
    ALERTA_DOCUMENTO("Alerta de Documento", "warning", "fa-file-exclamation", "Documento proximo do vencimento"),
    ALERTA_FERIAS("Alerta de Ferias", "info", "fa-umbrella-beach", "Suas ferias estao proximas"),

    // Sistema
    AVISO_SISTEMA("Aviso do Sistema", "info", "fa-info-circle", "Aviso importante do sistema"),
    LEMBRETE("Lembrete", "secondary", "fa-bell", "Lembrete do sistema");

    private final String titulo;
    private final String badge;
    private final String icone;
    private final String descricaoPadrao;

    TipoNotificacao(String titulo, String badge, String icone, String descricaoPadrao) {
        this.titulo = titulo;
        this.badge = badge;
        this.icone = icone;
        this.descricaoPadrao = descricaoPadrao;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getBadge() {
        return badge;
    }

    public String getIcone() {
        return icone;
    }

    public String getDescricaoPadrao() {
        return descricaoPadrao;
    }
}
