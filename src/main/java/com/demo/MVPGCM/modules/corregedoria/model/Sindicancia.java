package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.validation.ValidPrazo;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sindicancias", indexes = {
    @Index(name = "idx_sindicancia_numero", columnList = "numero"),
    @Index(name = "idx_sindicancia_status", columnList = "status"),
    @Index(name = "idx_sindicancia_data_abertura", columnList = "data_abertura"),
    @Index(name = "idx_sindicancia_gcm_sindicado", columnList = "gcm_sindicado_id")
})
@EntityListeners(AuditingEntityListener.class)
@ValidPrazo(dataInicio = "dataAbertura", prazo = "prazo", message = "Prazo deve ser posterior a data de abertura")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sindicancia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Numero da sindicancia (gerado automaticamente)
    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    // Vinculo com denuncia (opcional - pode ser instaurada de oficio)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "denuncia_id")
    private Denuncia denuncia;

    // GCM sindicado
    @NotNull(message = "GCM sindicado e obrigatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_sindicado_id", nullable = false)
    private Gcm gcmSindicado;

    // GCM sindicante (responsavel pela apuracao)
    @NotNull(message = "Sindicante e obrigatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_sindicante_id", nullable = false)
    private Gcm gcmSindicante;

    // === DATAS E PRAZOS ===

    @NotNull(message = "Data de abertura e obrigatoria")
    @PastOrPresent(message = "Data de abertura nao pode ser futura")
    @Column(nullable = false)
    private LocalDate dataAbertura;

    // Prazo legal: 30 dias prorrogaveis por mais 30
    @NotNull(message = "Prazo e obrigatorio")
    @Column(nullable = false)
    private LocalDate prazo;

    // Se foi prorrogada
    @Column(nullable = false)
    private Boolean prorrogada = false;

    private LocalDate dataProrrogacao;

    @Size(max = 500, message = "Motivo da prorrogacao deve ter no maximo 500 caracteres")
    @Column(length = 500)
    private String motivoProrrogacao;

    private LocalDate dataConclusao;

    // === DESCRICAO DOS FATOS ===

    @NotBlank(message = "Descricao dos fatos e obrigatoria")
    @Size(min = 20, max = 5000, message = "Descricao deve ter entre 20 e 5000 caracteres")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String fatos;

    // Possivel enquadramento legal
    @Size(max = 500, message = "Enquadramento deve ter no maximo 500 caracteres")
    @Column(length = 500)
    private String enquadramento;

    // === STATUS ===

    @NotNull(message = "Status e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusSindicancia status = StatusSindicancia.EM_ANDAMENTO;

    // === CONCLUSAO ===

    @Size(max = 5000, message = "Conclusao deve ter no maximo 5000 caracteres")
    @Column(columnDefinition = "TEXT")
    private String conclusao;

    @Size(max = 2000, message = "Recomendacao deve ter no maximo 2000 caracteres")
    @Column(columnDefinition = "TEXT")
    private String recomendacao;

    // Penalidade aplicada (se advertencia)
    @OneToOne(mappedBy = "sindicancia", fetch = FetchType.LAZY)
    private Penalidade penalidade;

    // PAD gerado (se convertida)
    @OneToOne(mappedBy = "sindicancia", fetch = FetchType.LAZY)
    private PAD pad;

    // === DEPOIMENTOS ===

    @OneToMany(mappedBy = "sindicancia", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Depoimento> depoimentos = new ArrayList<>();

    // === ANEXOS ===

    @OneToMany(mappedBy = "sindicancia", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SindicanciaAnexo> anexos = new ArrayList<>();

    // === OBSERVACOES ===

    @Size(max = 2000, message = "Observacoes deve ter no maximo 2000 caracteres")
    @Column(columnDefinition = "TEXT")
    private String observacoes;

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

    public boolean permiteEdicao() {
        return status.permiteEdicao();
    }

    public boolean isEmAndamento() {
        return status == StatusSindicancia.EM_ANDAMENTO || status == StatusSindicancia.PRORROGADA;
    }

    // Alias para compatibilidade com templates
    public Gcm getSindicante() {
        return gcmSindicante;
    }

    public boolean isFinalizada() {
        return status.isFinalizado();
    }

    public boolean isPrazoVencido() {
        return prazo != null && LocalDate.now().isAfter(prazo) && !isFinalizada();
    }

    public boolean isPrazoProximoVencer() {
        if (prazo == null || isFinalizada()) return false;
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), prazo);
        return diasRestantes >= 0 && diasRestantes <= 5;
    }

    public long getDiasRestantes() {
        if (prazo == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), prazo);
    }

    public boolean podeProrrogar() {
        return !prorrogada && status == StatusSindicancia.EM_ANDAMENTO;
    }

    public boolean podeConverterPAD() {
        return status == StatusSindicancia.EM_ANDAMENTO && pad == null;
    }

    public boolean podeConcluir() {
        return status == StatusSindicancia.EM_ANDAMENTO || status == StatusSindicancia.PRORROGADA;
    }

    public boolean temPAD() {
        return pad != null;
    }

    public boolean temPenalidade() {
        return penalidade != null;
    }

    public boolean temDenuncia() {
        return denuncia != null;
    }

    public String getResumoFatos() {
        if (fatos == null) return "";
        return fatos.length() > 100 ? fatos.substring(0, 100) + "..." : fatos;
    }

    // Aliases para compatibilidade com templates
    public LocalDate getPrazoFinal() {
        return prazo;
    }

    public String getEmenta() {
        return fatos;
    }

    public String getFatosApurados() {
        return fatos;
    }

    public Usuario getUsuarioConclusao() {
        return null; // TODO: Implementar se necessario
    }

    public boolean podePropor() {
        return isEmAndamento();
    }

    /**
     * Gera numero no formato: SIN-YYYY-XXX
     */
    public static String gerarNumero(int ano, int sequencial) {
        return String.format("SIN-%04d-%03d", ano, sequencial);
    }

    /**
     * Calcula prazo inicial (30 dias)
     */
    public static LocalDate calcularPrazoInicial(LocalDate dataAbertura) {
        return dataAbertura.plusDays(30);
    }

    /**
     * Calcula novo prazo apos prorrogacao (+30 dias)
     */
    public LocalDate calcularNovoPrazo() {
        return prazo.plusDays(30);
    }

    /**
     * Retorna a porcentagem de conclusao baseada no prazo.
     */
    public int getPercentualPrazo() {
        if (dataAbertura == null || prazo == null) return 0;
        long totalDias = ChronoUnit.DAYS.between(dataAbertura, prazo);
        long diasDecorridos = ChronoUnit.DAYS.between(dataAbertura, LocalDate.now());
        if (totalDias <= 0) return 100;
        int percentual = (int) ((diasDecorridos * 100) / totalDias);
        return Math.min(100, Math.max(0, percentual));
    }

    /**
     * Retorna a classe CSS de urgencia baseada no prazo.
     */
    public String getClasseUrgencia() {
        if (isFinalizada()) return "";
        if (isPrazoVencido()) return "urgency-critical";
        if (isPrazoProximoVencer()) return "urgency-warning";
        return "";
    }

    /**
     * Retorna o total de dias do prazo.
     */
    public long getTotalDiasPrazo() {
        if (dataAbertura == null || prazo == null) return 30;
        return ChronoUnit.DAYS.between(dataAbertura, prazo);
    }
}
