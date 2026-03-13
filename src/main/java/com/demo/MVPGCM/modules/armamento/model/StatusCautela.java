package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.armamento.model.Arma;

/**
 * Status de uma cautela de arma.
 * Cada status possui descricao, classe CSS (badge) e icone FontAwesome.
 */
public enum StatusCautela {
    ATIVA("Ativa", "info", "fa-clock"),
    PENDENTE_CONFERENCIA("Pendente Conferencia", "warning", "fa-hourglass-half"),
    DEVOLVIDA("Devolvida", "success", "fa-check-circle"),
    CANCELADA("Cancelada", "secondary", "fa-times-circle");

    private final String descricao;
    private final String badge;
    private final String icone;

    StatusCautela(String descricao, String badge, String icone) {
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
     * Verifica se a cautela esta aberta (ativa ou pendente).
     */
    public boolean isAberta() {
        return this == ATIVA || this == PENDENTE_CONFERENCIA;
    }

    /**
     * Verifica se a cautela foi finalizada.
     */
    public boolean isFinalizada() {
        return this == DEVOLVIDA || this == CANCELADA;
    }

    /**
     * Verifica se o status requer atencao/acao.
     */
    public boolean requerAtencao() {
        return this == PENDENTE_CONFERENCIA;
    }

    /**
     * Verifica se a cautela pode ser devolvida.
     */
    public boolean podeDevolver() {
        return this == ATIVA || this == PENDENTE_CONFERENCIA;
    }

    /**
     * Verifica se a cautela pode ser cancelada.
     */
    public boolean podeCancelar() {
        return this == ATIVA;
    }
}
