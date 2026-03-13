package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.armamento.model.Arma;

/**
 * Calibres de armas suportados pelo sistema.
 * Cada calibre possui descricao e classe CSS (badge) para exibicao.
 */
public enum CalibreArma {
    CALIBRE_380(".380 ACP", "primary"),
    CALIBRE_9MM("9mm", "primary"),
    CALIBRE_40(".40 S&W", "info"),
    CALIBRE_45(".45 ACP", "info"),
    CALIBRE_38(".38 Special", "secondary"),
    CALIBRE_357(".357 Magnum", "warning"),
    CALIBRE_12("Calibre 12", "dark"),
    OUTRO("Outro", "light");

    private final String descricao;
    private final String badge;

    CalibreArma(String descricao, String badge) {
        this.descricao = descricao;
        this.badge = badge;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getBadge() {
        return badge;
    }

    // === Metodos Logicos ===

    /**
     * Verifica se e um calibre de pistola.
     */
    public boolean isPistola() {
        return this == CALIBRE_380 || this == CALIBRE_9MM ||
               this == CALIBRE_40 || this == CALIBRE_45;
    }

    /**
     * Verifica se e um calibre de revolver.
     */
    public boolean isRevolver() {
        return this == CALIBRE_38 || this == CALIBRE_357;
    }

    /**
     * Verifica se e um calibre de espingarda.
     */
    public boolean isEspingarda() {
        return this == CALIBRE_12;
    }

    /**
     * Retorna o tipo de arma baseado no calibre.
     */
    public String getTipoArma() {
        if (isPistola()) return "Pistola";
        if (isRevolver()) return "Revolver";
        if (isEspingarda()) return "Espingarda";
        return "Outro";
    }
}
