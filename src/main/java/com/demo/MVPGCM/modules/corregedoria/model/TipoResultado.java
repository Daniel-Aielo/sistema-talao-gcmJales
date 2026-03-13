package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.model.Notificacao;

/**
 * Tipo de resultado/desfecho do atendimento.
 * Define a ação principal realizada no fechamento do talão.
 */
public enum TipoResultado {

    ORIENTACAO("Orientação", "Orientação verbal às partes envolvidas"),
    ENCAMINHAMENTO_DP("Encaminhamento DP", "Encaminhamento à Delegacia de Polícia"),
    ENCAMINHAMENTO_HOSPITAL("Encaminhamento Hospital", "Encaminhamento a unidade de saúde"),
    ENCAMINHAMENTO_CRAS("Encaminhamento CRAS", "Encaminhamento ao CRAS/Assistência Social"),
    ENCAMINHAMENTO_CONSELHO("Encaminhamento Conselho Tutelar", "Encaminhamento ao Conselho Tutelar"),
    TERMO_CIRCUNSTANCIADO("Termo Circunstanciado", "Lavratura de Termo Circunstanciado"),
    APREENSAO("Apreensão", "Apreensão de materiais/objetos"),
    CONDUCAO("Condução", "Condução de envolvido à delegacia"),
    FLAGRANTE("Flagrante", "Prisão em flagrante delito"),
    ADVERTENCIA("Advertência", "Advertência verbal ou escrita"),
    NOTIFICACAO("Notificação", "Notificação ou auto de infração"),
    MEDIACAO("Mediação", "Mediação de conflito entre partes"),
    PATRULHAMENTO("Patrulhamento", "Apenas patrulhamento preventivo"),
    APOIO("Apoio", "Apoio a outros órgãos"),
    SEM_RESULTADO("Sem resultado específico", "Nenhuma ação específica necessária"),
    OUTRO("Outro", "Outro tipo de resultado não listado");

    private final String descricao;
    private final String detalhe;

    TipoResultado(String descricao, String detalhe) {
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
