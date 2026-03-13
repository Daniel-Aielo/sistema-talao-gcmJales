package com.demo.MVPGCM.modules.efetivo.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representa um GCM convocado para uma escala extra.
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
@Entity
@Table(name = "convocacao_gcms",
       uniqueConstraints = @UniqueConstraint(columnNames = {"convocacao_id", "gcm_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConvocacaoGcm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "convocacao_id", nullable = false)
    private Convocacao convocacao;

    @ManyToOne
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusConvocacaoGcm status = StatusConvocacaoGcm.PENDENTE;

    // Justificativa em caso de recusa
    @Column(name = "justificativa_recusa", length = 500)
    private String justificativaRecusa;

    // Data/hora da resposta (aceite ou recusa)
    @Column(name = "data_resposta")
    private LocalDateTime dataResposta;

    // Data/hora do registro de presenca
    @Column(name = "data_presenca")
    private LocalDateTime dataPresenca;

    // Observacoes gerais
    @Column(length = 255)
    private String observacao;

    // Creditos gerados para este GCM (pode variar por horas trabalhadas)
    @Column(name = "creditos_gerados")
    private Integer creditosGerados;

    // Construtor conveniente
    public ConvocacaoGcm(Convocacao convocacao, Gcm gcm) {
        this.convocacao = convocacao;
        this.gcm = gcm;
        this.status = StatusConvocacaoGcm.PENDENTE;
    }

    // === Metodos utilitarios ===

    public boolean isPodeResponder() {
        return status == StatusConvocacaoGcm.PENDENTE &&
               convocacao.getStatus().isAtiva();
    }

    public boolean isPodeRegistrarPresenca() {
        return status == StatusConvocacaoGcm.ACEITA &&
               convocacao.getStatus() == StatusConvocacao.EM_ANDAMENTO;
    }

    public String getStatusDescricao() {
        return status.getDescricao();
    }

    public String getGcmNome() {
        return gcm != null ? gcm.getNome() : "";
    }

    public String getGcmMatricula() {
        return gcm != null ? gcm.getMatricula() : "";
    }
}
