package com.demo.MVPGCM.modules.efetivo.model;

import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Entidade que representa uma escala consolidada de um mes.
 * Agrupa todas as escalas individuais (uma por turno) de um determinado mes/ano.
 */
@Entity
@Table(name = "escalas_consolidadas",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"mes", "ano"})
    },
    indexes = {
        @Index(name = "idx_consolidada_status", columnList = "status"),
        @Index(name = "idx_consolidada_mes_ano", columnList = "mes, ano")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EscalaConsolidada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer mes;  // 1-12

    @Column(nullable = false)
    private Integer ano;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusEscala status = StatusEscala.RASCUNHO;

    @Column(length = 500)
    private String observacoes;

    // Inverter pares: se true, Par 1 trabalha em dias pares (invertido)
    // Util para manter continuidade entre meses
    @Column(name = "inverter_pares")
    @Builder.Default
    private Boolean inverterPares = false;

    // Relacionamento com escalas individuais (uma por turno)
    @OneToMany(mappedBy = "consolidada", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Escala> escalas = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "criado_por")
    private Usuario criadoPor;

    private LocalDateTime dataCriacao;

    @ManyToOne
    @JoinColumn(name = "publicado_por")
    private Usuario publicadoPor;

    private LocalDateTime dataPublicacao;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
    }

    // === Metodos utilitarios ===

    public String getMesNome() {
        return YearMonth.of(ano, mes)
            .getMonth()
            .getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
    }

    public String getMesAnoFormatado() {
        return String.format("%s/%d", getMesNome(), ano);
    }

    public String getMesAnoCurto() {
        return String.format("%02d/%d", mes, ano);
    }

    public boolean isPodeEditar() {
        return status == StatusEscala.RASCUNHO;
    }

    public boolean isPodePublicar() {
        return status == StatusEscala.RASCUNHO && !escalas.isEmpty();
    }

    public boolean isPodeExcluir() {
        return status == StatusEscala.RASCUNHO;
    }

    /**
     * Retorna o total de turnos (escalas individuais) nesta consolidada.
     */
    public int getTotalTurnos() {
        return escalas != null ? escalas.size() : 0;
    }

    /**
     * Retorna lista de nomes dos turnos.
     */
    public List<String> getNomesTurnos() {
        if (escalas == null) return List.of();
        return escalas.stream()
            .map(e -> e.getTurno().getNome())
            .toList();
    }

    /**
     * Retorna o total de servicos em todas as escalas.
     */
    public long getTotalServicos() {
        if (escalas == null) return 0;
        return escalas.stream()
            .mapToLong(Escala::getTotalServicos)
            .sum();
    }

    /**
     * Retorna o total de GCMs unicos escalados em todas as escalas.
     */
    public long getTotalGcmsEscalados() {
        if (escalas == null) return 0;
        return escalas.stream()
            .flatMap(e -> e.getItens().stream())
            .filter(i -> i.getTipo() == TipoEscalaItem.SERVICO)
            .map(EscalaItem::getGcm)
            .filter(gcm -> gcm != null)
            .distinct()
            .count();
    }
}
