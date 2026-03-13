package com.demo.MVPGCM.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import java.time.LocalDate;

public class Alerta {

    public enum TipoAlerta {
        CRITICO("Critico", "danger"),
        URGENTE("Urgente", "warning"),
        ATENCAO("Atencao", "info");

        private final String descricao;
        private final String badge;

        TipoAlerta(String descricao, String badge) {
            this.descricao = descricao;
            this.badge = badge;
        }

        public String getDescricao() { return descricao; }
        public String getBadge() { return badge; }
    }

    public enum CategoriaAlerta {
        DOCUMENTACAO("Documentacao", "fa-file-alt"),
        MANUTENCAO("Manutencao", "fa-wrench"),
        EQUIPAMENTO("Equipamento", "fa-toolbox"),
        CHECKLIST("Checklist", "fa-clipboard-check"),
        ESCALA("Escala", "fa-calendar-alt"),
        OCORRENCIA("Ocorrencia", "fa-clipboard-list"),
        GCM("GCM", "fa-user-shield");

        private final String descricao;
        private final String icone;

        CategoriaAlerta(String descricao, String icone) {
            this.descricao = descricao;
            this.icone = icone;
        }

        public String getDescricao() { return descricao; }
        public String getIcone() { return icone; }
    }

    private Long entidadeId;
    private String entidadeTipo; // "VIATURA", "EQUIPAMENTO", "CHECKLIST"
    private String titulo;
    private String descricao;
    private TipoAlerta tipo;
    private CategoriaAlerta categoria;
    private LocalDate dataReferencia;
    private String linkAcao;

    public Alerta() {}

    public Alerta(Long entidadeId, String entidadeTipo, String titulo, String descricao,
                  TipoAlerta tipo, CategoriaAlerta categoria, String linkAcao) {
        this.entidadeId = entidadeId;
        this.entidadeTipo = entidadeTipo;
        this.titulo = titulo;
        this.descricao = descricao;
        this.tipo = tipo;
        this.categoria = categoria;
        this.linkAcao = linkAcao;
    }

    // Getters e Setters
    public Long getEntidadeId() { return entidadeId; }
    public void setEntidadeId(Long entidadeId) { this.entidadeId = entidadeId; }

    public String getEntidadeTipo() { return entidadeTipo; }
    public void setEntidadeTipo(String entidadeTipo) { this.entidadeTipo = entidadeTipo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public TipoAlerta getTipo() { return tipo; }
    public void setTipo(TipoAlerta tipo) { this.tipo = tipo; }

    public CategoriaAlerta getCategoria() { return categoria; }
    public void setCategoria(CategoriaAlerta categoria) { this.categoria = categoria; }

    public LocalDate getDataReferencia() { return dataReferencia; }
    public void setDataReferencia(LocalDate dataReferencia) { this.dataReferencia = dataReferencia; }

    public String getLinkAcao() { return linkAcao; }
    public void setLinkAcao(String linkAcao) { this.linkAcao = linkAcao; }
}
