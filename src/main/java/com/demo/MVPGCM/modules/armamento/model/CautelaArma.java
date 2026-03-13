package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.Municao;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "cautelas_armas", indexes = {
    @Index(name = "idx_cautela_arma", columnList = "arma_id"),
    @Index(name = "idx_cautela_gcm", columnList = "gcm_id"),
    @Index(name = "idx_cautela_status", columnList = "status"),
    @Index(name = "idx_cautela_data_saida", columnList = "data_saida")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CautelaArma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === ARMA CAUTELADA ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arma_id", nullable = false)
    private Arma arma;

    // === GCM RESPONSAVEL ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    // === STATUS E DATAS ===

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusCautela status = StatusCautela.ATIVA;

    @NotNull(message = "Data/hora de saida e obrigatoria")
    @Column(name = "data_saida", nullable = false)
    private LocalDateTime dataSaida;

    @Column(name = "data_devolucao")
    private LocalDateTime dataDevolucao;

    @Column(name = "data_prevista_devolucao")
    private LocalDateTime dataPrevistaDevolucao;

    // === RESPONSAVEIS PELA OPERACAO ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entregue_por_id", nullable = false)
    private Usuario entreguePor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recebido_por_id")
    private Usuario recebidoPor;

    // === MUNICAO ENTREGUE ===

    @Column(name = "municao_quantidade")
    private Integer municaoQuantidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lote_municao_id")
    private LoteMunicao loteMunicao;

    @Column(name = "municao_devolvida")
    private Integer municaoDevolvida;

    // === CONFIRMACAO/ASSINATURA ===

    @Column(name = "codigo_confirmacao", length = 20)
    private String codigoConfirmacao;

    @Column(name = "confirmado_gcm")
    private Boolean confirmadoGcm = false;

    @Column(name = "data_confirmacao_gcm")
    private LocalDateTime dataConfirmacaoGcm;

    @Column(name = "confirmado_devolucao")
    private Boolean confirmadoDevolucao = false;

    @Column(name = "data_confirmacao_devolucao")
    private LocalDateTime dataConfirmacaoDevolucao;

    // === MOTIVO E OBSERVACOES ===

    @Size(max = 200, message = "Motivo deve ter no maximo 200 caracteres")
    @Column(length = 200)
    private String motivo;

    @Column(name = "observacoes_saida", length = 500)
    private String observacoesSaida;

    @Column(name = "observacoes_devolucao", length = 500)
    private String observacoesDevolucao;

    // === RELACIONAMENTO COM MOVIMENTACOES ===

    @OneToMany(mappedBy = "cautela", cascade = CascadeType.ALL)
    private List<MovimentacaoMunicao> movimentacoesMunicao = new ArrayList<>();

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

    // === METODOS UTILITARIOS ===

    @PrePersist
    protected void onCreate() {
        if (dataSaida == null) {
            dataSaida = LocalDateTime.now();
        }
        if (codigoConfirmacao == null) {
            codigoConfirmacao = gerarCodigoConfirmacao();
        }
    }

    private String gerarCodigoConfirmacao() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public boolean isAtiva() {
        return status == StatusCautela.ATIVA;
    }

    public boolean isDevolvida() {
        return status == StatusCautela.DEVOLVIDA;
    }

    public boolean isAtrasada() {
        if (!isAtiva() || dataPrevistaDevolucao == null) return false;
        return LocalDateTime.now().isAfter(dataPrevistaDevolucao);
    }

    public long getHorasEmCautela() {
        LocalDateTime fim = dataDevolucao != null ? dataDevolucao : LocalDateTime.now();
        return ChronoUnit.HOURS.between(dataSaida, fim);
    }

    public int getMunicaoConsumida() {
        if (municaoQuantidade == null) return 0;
        if (municaoDevolvida == null) return municaoQuantidade;
        return municaoQuantidade - municaoDevolvida;
    }

    public boolean temMunicaoPendente() {
        return isAtiva() && municaoQuantidade != null && municaoQuantidade > 0;
    }

    public String getResumo() {
        String armaInfo = arma != null ? arma.getIdentificacao() : "Arma desconhecida";
        String gcmInfo = gcm != null ? gcm.getNomeCompleto() : "GCM desconhecido";
        return armaInfo + " para " + gcmInfo;
    }
}
