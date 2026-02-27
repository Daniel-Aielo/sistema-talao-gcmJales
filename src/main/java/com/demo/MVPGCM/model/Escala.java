package com.demo.MVPGCM.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "escalas",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"mes", "ano", "turno_id"})
    },
    indexes = {
        @Index(name = "idx_escala_status", columnList = "status"),
        @Index(name = "idx_escala_mes_ano", columnList = "mes, ano"),
        @Index(name = "idx_escala_turno", columnList = "turno_id")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Escala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer mes;  // 1-12

    @Column(nullable = false)
    private Integer ano;

    @ManyToOne
    @JoinColumn(name = "turno_id", nullable = false)
    private Turno turno;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusEscala status = StatusEscala.RASCUNHO;

    @Column(length = 500)
    private String observacoes;

    @ManyToOne
    @JoinColumn(name = "criado_por")
    private Usuario criadoPor;

    private LocalDateTime dataCriacao;

    @ManyToOne
    @JoinColumn(name = "publicado_por")
    private Usuario publicadoPor;

    private LocalDateTime dataPublicacao;

    @OneToMany(mappedBy = "escala", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EscalaItem> itens = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
    }

    // Metodos utilitarios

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

    public String getNomeCompleto() {
        return turno.getNome() + " - " + getMesAnoFormatado();
    }

    public boolean isPodeEditar() {
        return status == StatusEscala.RASCUNHO;
    }

    public boolean isPodePublicar() {
        return status == StatusEscala.RASCUNHO && !itens.isEmpty();
    }

    public boolean isPodeExcluir() {
        return status == StatusEscala.RASCUNHO;
    }

    public LocalDate getPrimeiroDia() {
        return LocalDate.of(ano, mes, 1);
    }

    public LocalDate getUltimoDia() {
        return YearMonth.of(ano, mes).atEndOfMonth();
    }

    public int getTotalDias() {
        return YearMonth.of(ano, mes).lengthOfMonth();
    }

    public long getTotalServicos() {
        return itens.stream()
            .filter(i -> i.getTipo() == TipoEscalaItem.SERVICO)
            .count();
    }

    public long getTotalFolgas() {
        return itens.stream()
            .filter(i -> i.getTipo() == TipoEscalaItem.FOLGA)
            .count();
    }

    public long getTotalAusencias() {
        return itens.stream()
            .filter(i -> i.getTipo().isAusencia())
            .count();
    }
}
