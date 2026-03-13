package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.mariapenha.model.TipoOcorrenciaMariaPenha;

public enum TipoOcorrenciaMariaPenha {
    DESCUMPRIMENTO_MEDIDA("Descumprimento de medida protetiva"),
    AMEACA("Ameaca"),
    LESAO_CORPORAL("Lesao corporal"),
    INJURIA("Injuria"),
    PERSEGUICAO("Perseguicao/Stalking"),
    DANO_PATRIMONIO("Dano ao patrimonio"),
    TENTATIVA_CONTATO("Tentativa de contato"),
    APROXIMACAO("Aproximacao indevida"),
    VIOLENCIA_PSICOLOGICA("Violencia psicologica"),
    VIOLENCIA_SEXUAL("Violencia sexual"),
    CARCERE_PRIVADO("Carcere privado"),
    EMERGENCIA("Situacao de emergencia"),
    OUTRO("Outro");

    private final String descricao;

    TipoOcorrenciaMariaPenha(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isGrave() {
        return this == LESAO_CORPORAL || this == VIOLENCIA_SEXUAL ||
               this == CARCERE_PRIVADO || this == EMERGENCIA;
    }
}
