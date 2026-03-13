package com.demo.MVPGCM.model;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.Penalidade;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

/**
 * Tipos de acoes que podem ser auditadas no modulo Corregedoria.
 */
public enum TipoAcaoAuditoria {
    // Acoes gerais
    CRIAR("Criacao", "success", "fas fa-plus-circle"),
    ATUALIZAR("Atualizacao", "info", "fas fa-edit"),
    EXCLUIR("Exclusao", "danger", "fas fa-trash"),
    VISUALIZAR("Visualizacao", "secondary", "fas fa-eye"),

    // Acoes de denuncia
    REGISTRAR_DENUNCIA("Registro de Denuncia", "success", "fas fa-file-alt"),
    INICIAR_ANALISE("Inicio de Analise", "info", "fas fa-search"),
    EMITIR_PARECER("Emissao de Parecer", "warning", "fas fa-gavel"),
    ARQUIVAR_DENUNCIA("Arquivamento", "secondary", "fas fa-archive"),

    // Acoes de sindicancia
    INSTAURAR_SINDICANCIA("Instauracao de Sindicancia", "success", "fas fa-folder-open"),
    PRORROGAR_SINDICANCIA("Prorrogacao de Sindicancia", "warning", "fas fa-clock"),
    CONCLUIR_SINDICANCIA("Conclusao de Sindicancia", "primary", "fas fa-check-circle"),
    SUSPENDER_SINDICANCIA("Suspensao de Sindicancia", "secondary", "fas fa-pause-circle"),

    // Acoes de PAD
    INSTAURAR_PAD("Instauracao de PAD", "success", "fas fa-folder-open"),
    INICIAR_INSTRUCAO("Inicio de Instrucao", "info", "fas fa-clipboard-list"),
    INDICIAR("Indiciamento", "warning", "fas fa-user-tag"),
    REGISTRAR_DEFESA("Registro de Defesa", "info", "fas fa-shield-alt"),
    ENVIAR_JULGAMENTO("Envio para Julgamento", "primary", "fas fa-balance-scale"),
    JULGAR_PAD("Julgamento de PAD", "dark", "fas fa-gavel"),
    PRORROGAR_PAD("Prorrogacao de PAD", "warning", "fas fa-clock"),

    // Acoes de penalidade
    APLICAR_PENALIDADE("Aplicacao de Penalidade", "danger", "fas fa-exclamation-triangle"),
    DEFINIR_SUSPENSAO("Definicao de Datas de Suspensao", "warning", "fas fa-calendar-alt"),
    MARCAR_CUMPRIDA("Marcacao como Cumprida", "success", "fas fa-check"),
    REGISTRAR_RECURSO("Registro de Recurso", "info", "fas fa-undo"),
    JULGAR_RECURSO("Julgamento de Recurso", "primary", "fas fa-balance-scale-right"),

    // Acoes de depoimento
    ADICIONAR_DEPOIMENTO("Adicao de Depoimento", "info", "fas fa-comment-alt"),
    REMOVER_DEPOIMENTO("Remocao de Depoimento", "danger", "fas fa-comment-slash"),

    // Acoes de anexo
    ADICIONAR_ANEXO("Adicao de Anexo", "info", "fas fa-paperclip"),
    REMOVER_ANEXO("Remocao de Anexo", "danger", "fas fa-unlink"),

    // Mudanca de status
    MUDANCA_STATUS("Mudanca de Status", "primary", "fas fa-exchange-alt");

    private final String descricao;
    private final String cor;
    private final String icone;

    TipoAcaoAuditoria(String descricao, String cor, String icone) {
        this.descricao = descricao;
        this.cor = cor;
        this.icone = icone;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCor() {
        return cor;
    }

    public String getIcone() {
        return icone;
    }

    /**
     * Retorna se a acao e considerada critica (requer atencao especial).
     */
    public boolean isCritica() {
        return this == EXCLUIR || this == JULGAR_PAD || this == APLICAR_PENALIDADE ||
               this == ARQUIVAR_DENUNCIA || this == INDICIAR;
    }
}
