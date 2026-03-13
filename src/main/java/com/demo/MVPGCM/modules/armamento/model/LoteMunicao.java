package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.armamento.model.Municao;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lotes_municao", indexes = {
    @Index(name = "idx_lote_numero", columnList = "numero_lote"),
    @Index(name = "idx_lote_validade", columnList = "data_validade"),
    @Index(name = "idx_lote_municao", columnList = "municao_id")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoteMunicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "municao_id", nullable = false)
    private Municao municao;

    @NotBlank(message = "Numero do lote e obrigatorio")
    @Size(max = 50, message = "Numero do lote deve ter no maximo 50 caracteres")
    @Column(name = "numero_lote", nullable = false, length = 50)
    private String numeroLote;

    @Size(max = 100, message = "Fabricante deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String fabricante;

    @NotNull(message = "Data de validade e obrigatoria")
    @Column(name = "data_validade", nullable = false)
    private LocalDate dataValidade;

    @NotNull(message = "Quantidade inicial e obrigatoria")
    @Min(value = 1, message = "Quantidade inicial deve ser no minimo 1")
    @Column(name = "quantidade_inicial", nullable = false)
    private Integer quantidadeInicial;

    @Column(name = "saldo_atual", nullable = false)
    private Integer saldoAtual = 0;

    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;

    @Size(max = 50, message = "Nota fiscal deve ter no maximo 50 caracteres")
    @Column(name = "nota_fiscal", length = 50)
    private String notaFiscal;

    @Column(length = 500)
    private String observacoes;

    @Column(nullable = false)
    private Boolean ativo = true;

    // === RELACIONAMENTOS ===

    @OneToMany(mappedBy = "lote", cascade = CascadeType.ALL)
    private List<MovimentacaoMunicao> movimentacoes = new ArrayList<>();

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
        if (saldoAtual == null || saldoAtual == 0) {
            saldoAtual = quantidadeInicial;
        }
        if (dataEntrada == null) {
            dataEntrada = LocalDate.now();
        }
    }

    public boolean isVencido() {
        return dataValidade != null && dataValidade.isBefore(LocalDate.now());
    }

    public boolean isProximoVencer() {
        if (dataValidade == null) return false;
        LocalDate limite = LocalDate.now().plusDays(90);
        return dataValidade.isBefore(limite) && !isVencido();
    }

    public boolean temSaldo() {
        return saldoAtual != null && saldoAtual > 0;
    }

    public long diasParaVencimento() {
        if (dataValidade == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(LocalDate.now(), dataValidade);
    }

    public String getIdentificacao() {
        return numeroLote + " - " + (municao != null ? municao.getCalibreDescricao() : "");
    }
}
