package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

public enum TipoDepoente {
    SINDICADO("Sindicado", "Agente sob investigacao"),
    ACUSADO("Acusado", "Acusado no PAD"),
    TESTEMUNHA("Testemunha", "Pessoa que presenciou os fatos"),
    VITIMA("Vitima", "Pessoa que sofreu os efeitos da conduta"),
    INFORMANTE("Informante", "Pessoa com informacoes relevantes"),
    PERITO("Perito", "Especialista tecnico");

    private final String descricao;
    private final String detalhe;

    TipoDepoente(String descricao, String detalhe) {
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
