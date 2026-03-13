package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.talao.model.Talao;

/**
 * Classificação final do talão de ocorrência.
 * Define o desfecho/situação final do atendimento.
 */
public enum ClassificacaoTalao {

    PENDENTE("Pendente", "Aguardando providências ou desdobramentos"),
    RESOLVIDO("Resolvido", "Ocorrência resolvida no local"),
    ENCAMINHADO("Encaminhado", "Encaminhado para outro órgão"),
    ARQUIVADO("Arquivado", "Arquivado sem providências adicionais"),
    TRANSFERIDO("Transferido", "Transferido para outra unidade/turno");

    private final String descricao;
    private final String detalhe;

    ClassificacaoTalao(String descricao, String detalhe) {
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
