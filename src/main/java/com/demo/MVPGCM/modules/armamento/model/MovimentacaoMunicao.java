package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacoes_municao", indexes = {
    @Index(name = "idx_mov_lote", columnList = "lote_id"),
    @Index(name = "idx_mov_tipo", columnList = "tipo"),
    @Index(name = "idx_mov_data", columnList = "data_movimentacao")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimentacaoMunicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lote_id", nullable = false)
    private LoteMunicao lote;

    @NotNull(message = "Tipo de movimentacao e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoMovimentacaoMunicao tipo;

    @NotNull(message = "Quantidade e obrigatoria")
    @Min(value = 1, message = "Quantidade deve ser no minimo 1")
    @Column(nullable = false)
    private Integer quantidade;

    @Column(name = "saldo_anterior", nullable = false)
    private Integer saldoAnterior;

    @Column(name = "saldo_posterior", nullable = false)
    private Integer saldoPosterior;

    @Column(name = "data_movimentacao", nullable = false)
    private LocalDateTime dataMovimentacao;

    // === VINCULO COM CAUTELA (quando aplicavel) ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cautela_id")
    private CautelaArma cautela;

    // === RESPONSAVEIS ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id", nullable = false)
    private Usuario responsavel;

    @Size(max = 100, message = "Destinatario deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String destinatario;

    // === DOCUMENTACAO ===

    @Size(max = 50, message = "Numero do documento deve ter no maximo 50 caracteres")
    @Column(name = "numero_documento", length = 50)
    private String numeroDocumento;

    @Column(length = 500)
    private String observacoes;

    // === AUDITORIA ===

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @CreatedBy
    @Column(name = "created_by", length = 100, updatable = false)
    private String createdBy;

    // === METODOS UTILITARIOS ===

    @PrePersist
    protected void onCreate() {
        if (dataMovimentacao == null) {
            dataMovimentacao = LocalDateTime.now();
        }
    }

    public boolean isEntrada() {
        return tipo != null && tipo.isEntrada();
    }

    public boolean isSaida() {
        return tipo != null && tipo.isSaida();
    }

    public String getDescricaoTipo() {
        return tipo != null ? tipo.getDescricao() : "";
    }
}
