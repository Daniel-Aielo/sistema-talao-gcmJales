package com.demo.MVPGCM.model;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.Penalidade;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

/**
 * Tipos de entidades que podem ser auditadas no modulo Corregedoria.
 */
public enum TipoEntidadeAuditoria {
    DENUNCIA("Denuncia", "corregedoria/denuncias"),
    SINDICANCIA("Sindicancia", "corregedoria/sindicancias"),
    PAD("PAD", "corregedoria/pads"),
    PENALIDADE("Penalidade", "corregedoria/penalidades"),
    DEPOIMENTO("Depoimento", null),
    ANEXO("Anexo", null);

    private final String descricao;
    private final String urlBase;

    TipoEntidadeAuditoria(String descricao, String urlBase) {
        this.descricao = descricao;
        this.urlBase = urlBase;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getUrlBase() {
        return urlBase;
    }

    /**
     * Retorna a URL para visualizar a entidade.
     */
    public String getUrlVisualizacao(Long id) {
        if (urlBase == null || id == null) return null;
        return "/" + urlBase + "/" + id;
    }
}
