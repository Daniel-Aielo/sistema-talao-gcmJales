package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.model.Alerta;

public enum SituacaoVisita {
    VITIMA_BEM("Sem problemas", "ok", 4),
    VITIMA_AUSENTE("Ausente no endere\u00e7o", "atencao", 3),
    VITIMA_MUDOU("Mudou de endere\u00e7o", "atencao", 3),
    CONTATO_AGRESSOR("Contato com agressor", "alerta", 2),
    DESCUMPRIMENTO("Descumprimento de medida", "critico", 1),
    EMERGENCIA("Emerg\u00eancia", "critico", 1),
    AMEACA("Sofreu amea\u00e7as", "alerta", 2),
    AGRESSAO("Sofreu agress\u00e3o", "critico", 1),
    OUTRO("Outra situa\u00e7\u00e3o", "atencao", 3);

    private final String descricao;
    private final String gravidade;
    private final int prioridade;

    SituacaoVisita(String descricao, String gravidade, int prioridade) {
        this.descricao = descricao;
        this.gravidade = gravidade;
        this.prioridade = prioridade;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getGravidade() {
        return gravidade;
    }

    public int getPrioridade() {
        return prioridade;
    }

    public boolean isAlerta() {
        return this == CONTATO_AGRESSOR || this == DESCUMPRIMENTO ||
               this == EMERGENCIA || this == AMEACA || this == AGRESSAO;
    }

    public boolean isGrave() {
        return this == EMERGENCIA || this == AGRESSAO || this == DESCUMPRIMENTO;
    }

    public boolean isCritico() {
        return "critico".equals(gravidade);
    }

    public boolean isAlertaNivel() {
        return "alerta".equals(gravidade);
    }

    public boolean isOk() {
        return "ok".equals(gravidade);
    }
}
