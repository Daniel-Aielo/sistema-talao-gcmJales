package com.demo.MVPGCM.validation;

/**
 * Grupos de validacao para diferentes operacoes.
 * Permite aplicar validacoes diferentes em criacao vs atualizacao.
 *
 * Uso:
 * - @NotNull(groups = ValidationGroups.Create.class) - obrigatorio apenas na criacao
 * - @NotNull(groups = ValidationGroups.Update.class) - obrigatorio apenas na atualizacao
 * - @NotNull - obrigatorio em ambos (Default group)
 */
public interface ValidationGroups {

    /**
     * Grupo de validacao para operacoes de criacao (POST).
     */
    interface Create {}

    /**
     * Grupo de validacao para operacoes de atualizacao (PUT/PATCH).
     */
    interface Update {}

    /**
     * Grupo de validacao para arquivamento de processos.
     */
    interface Arquivamento {}

    /**
     * Grupo de validacao para emissao de parecer.
     */
    interface Parecer {}

    /**
     * Grupo de validacao para transicoes de status.
     */
    interface TransicaoStatus {}

    /**
     * Grupo de validacao para aplicacao de penalidade.
     */
    interface AplicarPenalidade {}
}
