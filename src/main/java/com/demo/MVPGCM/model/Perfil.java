package com.demo.MVPGCM.model;
import com.demo.MVPGCM.modules.efetivo.model.Turno;

public enum Perfil {
    ADMIN("Administrador", "Acesso total ao sistema", 100),
    COMANDANTE("Comandante", "Acesso operacional completo", 90),
    SUBCOMANDANTE("Subcomandante", "Acesso operacional", 80),
    CORREGEDOR("Corregedor", "Acesso a corregedoria e efetivo", 70),
    INSPETOR("Inspetor", "Acesso ao setor/turno", 60),
    AGENTE("Agente", "Abertura/fechamento de taloes e consultas", 50);

    private final String descricao;
    private final String permissoes;
    private final int nivel;

    Perfil(String descricao, String permissoes, int nivel) {
        this.descricao = descricao;
        this.permissoes = permissoes;
        this.nivel = nivel;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getPermissoes() {
        return permissoes;
    }

    public int getNivel() {
        return nivel;
    }

    // Verifica se este perfil tem nivel igual ou superior ao informado
    public boolean temNivelMinimo(Perfil perfilMinimo) {
        return this.nivel >= perfilMinimo.nivel;
    }

    // Perfis que podem acessar o modulo Efetivo
    public boolean podeAcessarEfetivo() {
        return this == ADMIN || this == COMANDANTE || this == SUBCOMANDANTE || this == CORREGEDOR;
    }

    // Perfis que podem acessar a Corregedoria
    public boolean podeAcessarCorregedoria() {
        return this == ADMIN || this == CORREGEDOR;
    }
}
