package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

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
@Table(name = "pads", indexes = {
    @Index(name = "idx_pad_numero", columnList = "numero"),
    @Index(name = "idx_pad_status", columnList = "status"),
    @Index(name = "idx_pad_data_instauracao", columnList = "data_instauracao"),
    @Index(name = "idx_pad_gcm_acusado", columnList = "gcm_acusado_id")
})
@EntityListeners(AuditingEntityListener.class)
@ValidPrazo(dataInicio = "dataInstauracao", prazo = "prazo", message = "Prazo deve ser posterior a data de instauracao")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PAD {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Numero do PAD (gerado automaticamente)
    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    // === ORIGEM ===

    // Vinculo com denuncia (opcional)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "denuncia_id")
    private Denuncia denuncia;

    // Vinculo com sindicancia (opcional - pode ser convertida)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sindicancia_id")
    private Sindicancia sindicancia;

    // === PARTES ===

    // GCM acusado
    @NotNull(message = "GCM acusado e obrigatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_acusado_id", nullable = false)
    private Gcm gcmAcusado;

    // Presidente da comissao
    @NotNull(message = "Relator e obrigatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_relator_id", nullable = false)
    private Gcm gcmRelator;

    // Membros da comissao (pode ter mais de um)
    @Size(max = 200, message = "Membros da comissao deve ter no maximo 200 caracteres")
    @Column(length = 200)
    private String membrosComissao;

    // Defensor (advogado ou defensor dativo)
    @Size(max = 100, message = "Defensor deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String defensor;

    @Size(max = 20, message = "OAB do defensor deve ter no maximo 20 caracteres")
    @Column(length = 20)
    private String defensorOab;

    // === DATAS E PRAZOS ===

    @NotNull(message = "Data de instauracao e obrigatoria")
    @PastOrPresent(message = "Data de instauracao nao pode ser futura")
    @Column(nullable = false)
    private LocalDate dataInstauracao;

    // Prazo para conclusao (60 dias prorrogaveis)
    @NotNull(message = "Prazo e obrigatorio")
    @Column(nullable = false)
    private LocalDate prazo;

    @Column(nullable = false)
    private Boolean prorrogado = false;

    private LocalDate dataProrrogacao;

    @Size(max = 500, message = "Motivo da prorrogacao deve ter no maximo 500 caracteres")
    @Column(length = 500)
    private String motivoProrrogacao;

    // Data do indiciamento
    private LocalDate dataIndiciamento;

    // Prazo para defesa (10 dias)
    private LocalDate prazoDefesa;

    // Data de recebimento da defesa
    private LocalDate dataDefesa;

    // Data do julgamento
    private LocalDate dataJulgamento;

    private LocalDate dataConclusao;

    // === ACUSACAO ===

    @NotBlank(message = "Descricao dos fatos e obrigatoria")
    @Size(min = 20, max = 10000, message = "Descricao deve ter entre 20 e 10000 caracteres")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String fatos;

    // Transgressao (artigo/lei infringida)
    @Size(max = 500, message = "Transgressao deve ter no maximo 500 caracteres")
    @Column(length = 500)
    private String transgressao;

    // Enquadramento legal
    @Size(max = 500, message = "Enquadramento deve ter no maximo 500 caracteres")
    @Column(length = 500)
    private String enquadramento;

    // === STATUS ===

    @NotNull(message = "Status e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPAD status = StatusPAD.INSTAURADO;

    // === DEFESA ===

    @Column(columnDefinition = "TEXT")
    private String defesaEscrita;

    // === JULGAMENTO E DECISAO ===

    @Column(columnDefinition = "TEXT")
    private String relatorioFinal;

    @Column(columnDefinition = "TEXT")
    private String fundamentacao;

    @Column(columnDefinition = "TEXT")
    private String decisao;

    // Penalidade aplicada
    @OneToOne(mappedBy = "pad", fetch = FetchType.LAZY)
    private Penalidade penalidade;

    // === DEPOIMENTOS ===

    @OneToMany(mappedBy = "pad", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Depoimento> depoimentos = new ArrayList<>();

    // === ANEXOS ===

    @OneToMany(mappedBy = "pad", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PADAnexo> anexos = new ArrayList<>();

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
        return status == StatusPAD.INSTAURADO || status == StatusPAD.EM_INSTRUCAO ||
               status == StatusPAD.INDICIADO || status == StatusPAD.EM_DEFESA ||
               status == StatusPAD.EM_JULGAMENTO;
    }

    // Alias para compatibilidade com templates
    public Gcm getPresidente() {
        return gcmRelator;
    }

    public boolean isFinalizado() {
        return status.isFinalizado();
    }

    public boolean isPrazoVencido() {
        return prazo != null && LocalDate.now().isAfter(prazo) && !isFinalizado();
    }

    public boolean isPrazoProximoVencer() {
        if (prazo == null || isFinalizado()) return false;
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), prazo);
        return diasRestantes >= 0 && diasRestantes <= 10;
    }

    public long getDiasRestantes() {
        if (prazo == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), prazo);
    }

    public boolean isPrazoDefesaVencido() {
        return prazoDefesa != null && LocalDate.now().isAfter(prazoDefesa) && dataDefesa == null;
    }

    public boolean podeProrrogar() {
        return !prorrogado && (status == StatusPAD.INSTAURADO ||
               status == StatusPAD.EM_INSTRUCAO || status == StatusPAD.INDICIADO);
    }

    public boolean podeIndiciar() {
        return status == StatusPAD.EM_INSTRUCAO && dataIndiciamento == null;
    }

    public boolean podeRecusarDefesa() {
        return status == StatusPAD.EM_DEFESA || status == StatusPAD.INDICIADO;
    }

    public boolean podeJulgar() {
        return status == StatusPAD.EM_DEFESA || status == StatusPAD.EM_JULGAMENTO;
    }

    public boolean temPenalidade() {
        return penalidade != null;
    }

    public boolean temSindicancia() {
        return sindicancia != null;
    }

    public boolean temDenuncia() {
        return denuncia != null;
    }

    public String getResumoFatos() {
        if (fatos == null) return "";
        return fatos.length() > 100 ? fatos.substring(0, 100) + "..." : fatos;
    }

    public String getOrigem() {
        if (sindicancia != null) return "Sindicancia " + sindicancia.getNumero();
        if (denuncia != null) return "Denuncia " + denuncia.getProtocolo();
        return "Instaurado de oficio";
    }

    /**
     * Gera numero no formato: PAD-YYYY-XXX
     */
    public static String gerarNumero(int ano, int sequencial) {
        return String.format("PAD-%04d-%03d", ano, sequencial);
    }

    /**
     * Calcula prazo inicial (60 dias)
     */
    public static LocalDate calcularPrazoInicial(LocalDate dataInstauracao) {
        return dataInstauracao.plusDays(60);
    }

    /**
     * Calcula prazo de defesa (10 dias uteis apos indiciamento)
     */
    public static LocalDate calcularPrazoDefesa(LocalDate dataIndiciamento) {
        return dataIndiciamento.plusDays(10);
    }

    /**
     * Retorna a porcentagem de conclusao baseada no prazo.
     */
    public int getPercentualPrazo() {
        if (dataInstauracao == null || prazo == null) return 0;
        long totalDias = ChronoUnit.DAYS.between(dataInstauracao, prazo);
        long diasDecorridos = ChronoUnit.DAYS.between(dataInstauracao, LocalDate.now());
        if (totalDias <= 0) return 100;
        int percentual = (int) ((diasDecorridos * 100) / totalDias);
        return Math.min(100, Math.max(0, percentual));
    }

    /**
     * Retorna a classe CSS de urgencia baseada no prazo.
     */
    public String getClasseUrgencia() {
        if (isFinalizado()) return "";
        if (isPrazoVencido()) return "urgency-critical";
        if (isPrazoProximoVencer()) return "urgency-warning";
        return "";
    }

    /**
     * Retorna o total de dias do prazo.
     */
    public long getTotalDiasPrazo() {
        if (dataInstauracao == null || prazo == null) return 60;
        return ChronoUnit.DAYS.between(dataInstauracao, prazo);
    }

    /**
     * Retorna a fase atual do PAD como texto.
     */
    public String getFaseAtual() {
        return switch (status) {
            case INSTAURADO -> "Instaurado";
            case EM_INSTRUCAO -> "Em Instrucao";
            case INDICIADO -> "Indiciado";
            case EM_DEFESA -> "Aguardando Defesa";
            case EM_JULGAMENTO -> "Em Julgamento";
            case CONDENADO -> "Condenado";
            case ABSOLVIDO -> "Absolvido";
            case ARQUIVADO -> "Arquivado";
            case SUSPENSO -> "Suspenso";
        };
    }

    /**
     * Verifica se o PAD esta em fase critica (aguardando defesa vencida).
     */
    public boolean isFaseCritica() {
        return isPrazoDefesaVencido() || isPrazoVencido();
    }
}
