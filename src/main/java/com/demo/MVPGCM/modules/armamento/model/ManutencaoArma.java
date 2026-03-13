package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.ManutencaoArma;
import com.demo.MVPGCM.modules.frota.model.Manutencao;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "manutencoes_armas", indexes = {
    @Index(name = "idx_manut_arma_id", columnList = "arma_id"),
    @Index(name = "idx_manut_arma_data", columnList = "data_entrada")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManutencaoArma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arma_id", nullable = false)
    private Arma arma;

    @NotBlank(message = "Tipo de manutencao e obrigatorio")
    @Size(max = 100, message = "Tipo deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String tipo;

    @NotNull(message = "Data de entrada e obrigatoria")
    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;

    @Column(name = "data_saida")
    private LocalDate dataSaida;

    @Column(name = "data_previsao")
    private LocalDate dataPrevisao;

    @Column(length = 2000)
    private String descricao;

    @Column(name = "servico_realizado", length = 2000)
    private String servicoRealizado;

    @Column(precision = 10, scale = 2)
    private BigDecimal custo;

    @Size(max = 100, message = "Oficina deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String oficina;

    @Size(max = 50, message = "Ordem de servico deve ter no maximo 50 caracteres")
    @Column(name = "ordem_servico", length = 50)
    private String ordemServico;

    @Column(nullable = false)
    private Boolean concluida = false;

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

    public boolean isAtrasada() {
        if (concluida || dataPrevisao == null) return false;
        return LocalDate.now().isAfter(dataPrevisao);
    }

    public boolean isEmAndamento() {
        return !concluida && dataEntrada != null;
    }
}
