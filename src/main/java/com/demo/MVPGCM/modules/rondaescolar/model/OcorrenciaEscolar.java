package com.demo.MVPGCM.modules.rondaescolar.model;
import com.demo.MVPGCM.modules.rondaescolar.model.OcorrenciaEscolar;
import com.demo.MVPGCM.modules.rondaescolar.model.TipoOcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.GravidadeOcorrencia;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import com.demo.MVPGCM.modules.talao.model.Talao;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "ocorrencias_escolares", indexes = {
    @Index(name = "idx_ocorrencia_ronda", columnList = "ronda_id"),
    @Index(name = "idx_ocorrencia_tipo", columnList = "tipo"),
    @Index(name = "idx_ocorrencia_data", columnList = "data_hora")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OcorrenciaEscolar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === RELACIONAMENTO COM RONDA ===

    @NotNull(message = "Ronda e obrigatoria")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ronda_id", nullable = false)
    private RondaEscolar ronda;

    // === DADOS DA OCORRENCIA ===

    @NotNull(message = "Tipo de ocorrencia e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoOcorrenciaEscolar tipo;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    @NotBlank(message = "Descricao e obrigatoria")
    @Size(min = 10, max = 2000, message = "Descricao deve ter entre 10 e 2000 caracteres")
    @Column(nullable = false, length = 2000)
    private String descricao;

    @Size(max = 1000, message = "Providencias deve ter no maximo 1000 caracteres")
    @Column(length = 1000)
    private String providencias;

    // === ENVOLVIDOS ===

    @Column(name = "envolvidos", length = 500)
    private String envolvidos;

    @Column(name = "qtd_envolvidos")
    private Integer quantidadeEnvolvidos;

    // === VINCULO COM TALAO ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talao_id")
    private Talao talao;

    @Column(name = "numero_bo", length = 50)
    private String numeroBO; // Boletim de Ocorrencia externo

    // === FOTOS ===

    @Column(name = "foto1_dados", columnDefinition = "bytea")
    private byte[] foto1;

    @Column(name = "foto1_tipo", length = 50)
    private String foto1Tipo;

    @Column(name = "foto2_dados", columnDefinition = "bytea")
    private byte[] foto2;

    @Column(name = "foto2_tipo", length = 50)
    private String foto2Tipo;

    // === CLASSIFICACAO ===

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private GravidadeOcorrencia gravidade;

    @Column(name = "requer_acompanhamento")
    private Boolean requerAcompanhamento = false;

    @Column(name = "acompanhamento_concluido")
    private Boolean acompanhamentoConcluido = false;

    @Column(name = "observacoes_acompanhamento", length = 1000)
    private String observacoesAcompanhamento;

    // === AUDITORIA ===

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", length = 100, updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    // === METODOS UTILITARIOS ===

    public boolean temFoto1() {
        return foto1 != null && foto1.length > 0;
    }

    public boolean temFoto2() {
        return foto2 != null && foto2.length > 0;
    }

    public boolean temFotos() {
        return temFoto1() || temFoto2();
    }

    public int getTotalFotos() {
        int total = 0;
        if (temFoto1()) total++;
        if (temFoto2()) total++;
        return total;
    }

    public String getDataHoraFormatada() {
        if (dataHora == null) return "-";
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getTipoDescricao() {
        return tipo != null ? tipo.getDescricao() : "-";
    }

    public boolean isGrave() {
        return gravidade == GravidadeOcorrencia.GRAVE;
    }

    public String getGravidadeDescricao() {
        return gravidade != null ? gravidade.getDescricao() : "-";
    }

    public String getGravidadeBadgeClass() {
        return gravidade != null ? gravidade.getBadgeClass() : "secondary";
    }

    public boolean temTalaoVinculado() {
        return talao != null;
    }

    public boolean temBOExterno() {
        return numeroBO != null && !numeroBO.isEmpty();
    }

    public String getResumo() {
        StringBuilder sb = new StringBuilder();
        sb.append(getTipoDescricao());
        if (ronda != null && ronda.getEscola() != null) {
            sb.append(" - ").append(ronda.getEscola().getNome());
        }
        if (dataHora != null) {
            sb.append(" (").append(getDataHoraFormatada()).append(")");
        }
        return sb.toString();
    }

    public String getDescricaoResumida() {
        if (descricao == null) return "-";
        if (descricao.length() <= 100) return descricao;
        return descricao.substring(0, 97) + "...";
    }

    public boolean pendenciaAcompanhamento() {
        return Boolean.TRUE.equals(requerAcompanhamento) && !Boolean.TRUE.equals(acompanhamentoConcluido);
    }
}
