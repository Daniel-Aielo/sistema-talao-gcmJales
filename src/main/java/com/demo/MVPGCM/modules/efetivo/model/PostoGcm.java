package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

public enum PostoGcm {
    GCM("GCM", "GCM", 1, "secondary"),
    GCM_CLASSE_A("GCM Classe A", "GCM-A", 2, "secondary"),
    GCM_CLASSE_B("GCM Classe B", "GCM-B", 3, "secondary"),
    GCM_CLASSE_C("GCM Classe C", "GCM-C", 4, "secondary"),
    INSPETOR("Inspetor", "Insp.", 5, "primary"),
    INSPETOR_CLASSE_A("Inspetor Classe A", "Insp.A", 6, "primary"),
    INSPETOR_CLASSE_B("Inspetor Classe B", "Insp.B", 7, "primary"),
    SUBCOMANDANTE("Subcomandante", "Sub-Cmd", 8, "warning"),
    COMANDANTE("Comandante", "Cmd", 9, "danger");

    private final String descricao;
    private final String abreviacao;
    private final int nivel;
    private final String badge;

    PostoGcm(String descricao, String abreviacao, int nivel, String badge) {
        this.descricao = descricao;
        this.abreviacao = abreviacao;
        this.nivel = nivel;
        this.badge = badge;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getAbreviacao() {
        return abreviacao;
    }

    public int getNivel() {
        return nivel;
    }

    public String getBadge() {
        return badge;
    }

    public boolean isGraduado() {
        return nivel >= 5; // Inspetor ou acima
    }
}
