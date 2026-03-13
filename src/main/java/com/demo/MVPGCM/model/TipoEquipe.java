package com.demo.MVPGCM.model;
import com.demo.MVPGCM.modules.efetivo.model.Turno;

/**
 * Tipo de equipe dentro de um turno.
 * No regime 12x36, as equipes alternam:
 * - EQUIPE_A: trabalha nos dias impares (1, 3, 5, 7...)
 * - EQUIPE_B: trabalha nos dias pares (2, 4, 6, 8...)
 */
public enum TipoEquipe {
    EQUIPE_A("Equipe A", "Dias impares", "A", "primary"),
    EQUIPE_B("Equipe B", "Dias pares", "B", "info");

    private final String nome;
    private final String descricao;
    private final String sigla;
    private final String badge;

    TipoEquipe(String nome, String descricao, String sigla, String badge) {
        this.nome = nome;
        this.descricao = descricao;
        this.sigla = sigla;
        this.badge = badge;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getSigla() {
        return sigla;
    }

    public String getBadge() {
        return badge;
    }

    /**
     * Verifica se esta equipe trabalha no dia informado.
     * @param diaDoMes dia do mes (1-31)
     * @return true se a equipe trabalha neste dia
     */
    public boolean trabalhaNo(int diaDoMes) {
        if (this == EQUIPE_A) {
            return diaDoMes % 2 == 1; // dias impares
        } else {
            return diaDoMes % 2 == 0; // dias pares
        }
    }

    /**
     * Retorna a equipe que trabalha no dia informado.
     */
    public static TipoEquipe getEquipeDoDia(int diaDoMes) {
        return diaDoMes % 2 == 1 ? EQUIPE_A : EQUIPE_B;
    }
}
