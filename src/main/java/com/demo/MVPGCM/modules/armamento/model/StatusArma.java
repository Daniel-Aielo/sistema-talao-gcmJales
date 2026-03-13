package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.frota.model.Manutencao;

/**
 * Status de uma arma no sistema.
 * Cada status possui descricao, classe CSS (badge) e icone FontAwesome.
 */
public enum StatusArma {
    OPERACIONAL("Operacional", "success", "fa-check-circle"),
    MANUTENCAO("Em Manutencao", "warning", "fa-wrench"),
    CAUTELADA("Cautelada", "info", "fa-file-signature"),
    BAIXADA("Baixada", "secondary", "fa-archive"),
    EXTRAVIADA("Extraviada", "danger", "fa-exclamation-triangle");

    private final String descricao;
    private final String badge;
    private final String icone;

    StatusArma(String descricao, String badge, String icone) {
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

    // === Metodos Logicos ===

    /**
     * Verifica se a arma esta disponivel para cautela.
     */
    public boolean isDisponivel() {
        return this == OPERACIONAL;
    }

    /**
     * Verifica se a arma esta em situacao ativa (nao baixada/extraviada).
     */
    public boolean isAtiva() {
        return this != BAIXADA && this != EXTRAVIADA;
    }

    /**
     * Verifica se o status requer atencao especial.
     */
    public boolean requerAtencao() {
        return this == MANUTENCAO || this == EXTRAVIADA;
    }

    /**
     * Verifica se a arma pode ser editada.
     */
    public boolean isEditavel() {
        return this != EXTRAVIADA;
    }
}
