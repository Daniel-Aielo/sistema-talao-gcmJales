package com.demo.MVPGCM.modules.efetivo.model;

import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Convocacao para escala extra (eventos, operacoes, reforco).
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
@Entity
@Table(name = "convocacoes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Convocacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String nome;

    @Column(length = 500, columnDefinition = "VARCHAR(500)")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoConvocacao tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusConvocacao status = StatusConvocacao.PLANEJADA;

    // Periodo da convocacao
    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim", nullable = false)
    private LocalDate dataFim;

    // Horario (opcional - para eventos com horario especifico)
    @Column(name = "horario_inicio")
    private LocalTime horarioInicio;

    @Column(name = "horario_fim")
    private LocalTime horarioFim;

    // Local do evento/operacao
    @Column(length = 200, columnDefinition = "VARCHAR(200)")
    private String local;

    // Quantidade minima de GCMs necessarios
    @Column(name = "quantidade_minima")
    private Integer quantidadeMinima;

    // Creditos gerados por participacao (em horas)
    @Column(name = "creditos_por_participacao")
    private Integer creditosPorParticipacao = 8;

    // GCMs convocados
    @OneToMany(mappedBy = "convocacao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ConvocacaoGcm> gcmsConvocados = new ArrayList<>();

    // Auditoria
    @ManyToOne
    @JoinColumn(name = "criado_por")
    private Usuario criadoPor;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @ManyToOne
    @JoinColumn(name = "publicado_por")
    private Usuario publicadoPor;

    @Column(name = "data_publicacao")
    private LocalDateTime dataPublicacao;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
    }

    // === Metodos utilitarios ===

    public int getTotalConvocados() {
        return gcmsConvocados != null ? gcmsConvocados.size() : 0;
    }

    public long getConfirmados() {
        if (gcmsConvocados == null) return 0;
        return gcmsConvocados.stream()
            .filter(g -> g.getStatus().isConfirmado())
            .count();
    }

    public long getPendentes() {
        if (gcmsConvocados == null) return 0;
        return gcmsConvocados.stream()
            .filter(g -> g.getStatus().isPendente())
            .count();
    }

    public long getRecusados() {
        if (gcmsConvocados == null) return 0;
        return gcmsConvocados.stream()
            .filter(g -> g.getStatus().isRecusado())
            .count();
    }

    public long getPresentes() {
        if (gcmsConvocados == null) return 0;
        return gcmsConvocados.stream()
            .filter(g -> g.getStatus().isPresente())
            .count();
    }

    public boolean isQuantidadeMinimaAtingida() {
        if (quantidadeMinima == null) return true;
        return getConfirmados() >= quantidadeMinima;
    }

    public boolean isPodePublicar() {
        return status == StatusConvocacao.PLANEJADA && getTotalConvocados() > 0;
    }

    public boolean isPodeIniciar() {
        return status == StatusConvocacao.PUBLICADA;
    }

    public boolean isPodeConcluir() {
        return status == StatusConvocacao.EM_ANDAMENTO;
    }

    public boolean isPodeCancelar() {
        return status == StatusConvocacao.PLANEJADA || status == StatusConvocacao.PUBLICADA;
    }

    public String getPeriodoFormatado() {
        if (dataInicio.equals(dataFim)) {
            return String.format("%02d/%02d/%d",
                dataInicio.getDayOfMonth(), dataInicio.getMonthValue(), dataInicio.getYear());
        }
        return String.format("%02d/%02d a %02d/%02d/%d",
            dataInicio.getDayOfMonth(), dataInicio.getMonthValue(),
            dataFim.getDayOfMonth(), dataFim.getMonthValue(), dataFim.getYear());
    }

    public String getHorarioFormatado() {
        if (horarioInicio == null) return "-";
        if (horarioFim == null) return horarioInicio.toString();
        return horarioInicio.toString() + " - " + horarioFim.toString();
    }
}
