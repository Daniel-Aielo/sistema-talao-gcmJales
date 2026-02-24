package com.demo.MVPGCM.model;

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

@Entity
@Table(name = "penalidades")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Penalidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === GCM PENALIZADO ===

    @NotNull(message = "GCM e obrigatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    // === TIPO DE PENALIDADE ===

    @NotNull(message = "Tipo de penalidade e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoPenalidade tipo;

    // === ORIGEM ===

    // Vinculo com sindicancia (se veio de sindicancia)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sindicancia_id")
    private Sindicancia sindicancia;

    // Vinculo com PAD (se veio de PAD)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pad_id")
    private PAD pad;

    // === DADOS DA PENALIDADE ===

    @NotNull(message = "Data de aplicacao e obrigatoria")
    @Column(nullable = false)
    private LocalDate dataAplicacao;

    // Para suspensao: numero de dias
    @Min(value = 1, message = "Dias de suspensao deve ser maior que zero")
    @Max(value = 90, message = "Dias de suspensao deve ser no maximo 90")
    private Integer diasSuspensao;

    // Para suspensao: data de inicio e fim
    private LocalDate dataInicioSuspensao;
    private LocalDate dataFimSuspensao;

    // === FUNDAMENTACAO ===

    @NotBlank(message = "Fundamentacao e obrigatoria")
    @Size(min = 20, max = 5000, message = "Fundamentacao deve ter entre 20 e 5000 caracteres")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String fundamentacao;

    // Transgressao (artigo/lei)
    @Size(max = 500, message = "Transgressao deve ter no maximo 500 caracteres")
    @Column(length = 500)
    private String transgressao;

    // === PUBLICACAO ===

    @Size(max = 100, message = "Numero da portaria deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String numeroPortaria;

    private LocalDate dataPortaria;

    @Size(max = 100, message = "Publicacao no Diario Oficial deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String publicacaoDiarioOficial;

    private LocalDate dataPublicacao;

    // === CUMPRIMENTO ===

    @Column(nullable = false)
    private Boolean cumprida = false;

    private LocalDate dataCumprimento;

    @Size(max = 1000, message = "Observacoes de cumprimento deve ter no maximo 1000 caracteres")
    @Column(length = 1000)
    private String observacoesCumprimento;

    // === APLICADOR ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aplicado_por_id")
    private Usuario aplicadoPor;

    // === RECURSO ===

    @Column(nullable = false)
    private Boolean houveRecurso = false;

    private LocalDate recursoData;

    @Size(max = 30)
    @Column(length = 30)
    private String recursoDecisao; // PROVIDO, IMPROVIDO, PARCIALMENTE_PROVIDO

    @Size(max = 2000, message = "Fundamentacao do recurso deve ter no maximo 2000 caracteres")
    @Column(columnDefinition = "TEXT")
    private String recursoFundamentacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recurso_julgado_por_id")
    private Usuario recursoJulgadoPor;

    @Column(nullable = false)
    private Boolean recursoProvido = false;

    // Campo legado para compatibilidade
    @Deprecated
    private LocalDate dataRecurso;

    @Deprecated
    @Size(max = 2000)
    @Column(columnDefinition = "TEXT")
    private String resultadoRecurso;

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

    public boolean isCumprida() {
        return cumprida != null && cumprida;
    }

    public boolean isHouveRecurso() {
        return houveRecurso != null && houveRecurso;
    }

    public boolean isRecursoProvido() {
        return recursoProvido != null && recursoProvido;
    }

    public boolean isSuspensao() {
        return tipo == TipoPenalidade.SUSPENSAO;
    }

    public boolean isDemissao() {
        return tipo == TipoPenalidade.DEMISSAO || tipo == TipoPenalidade.CASSACAO_APOSENTADORIA;
    }

    public boolean isGrave() {
        return tipo.isGrave();
    }

    public boolean veioDeSindicancia() {
        return sindicancia != null;
    }

    public boolean veioDePAD() {
        return pad != null;
    }

    public String getOrigem() {
        if (sindicancia != null) return "Sindicancia " + sindicancia.getNumero();
        if (pad != null) return "PAD " + pad.getNumero();
        return "Aplicacao direta";
    }

    public String getProcessoNumero() {
        if (sindicancia != null) return sindicancia.getNumero();
        if (pad != null) return pad.getNumero();
        return "-";
    }

    public boolean isPendenteCumprimento() {
        return !cumprida && tipo == TipoPenalidade.SUSPENSAO;
    }

    public boolean isEmCurso() {
        if (!isSuspensao() || dataInicioSuspensao == null || dataFimSuspensao == null) {
            return false;
        }
        LocalDate hoje = LocalDate.now();
        return !hoje.isBefore(dataInicioSuspensao) && !hoje.isAfter(dataFimSuspensao);
    }

    public String getDescricaoCompleta() {
        if (isSuspensao() && diasSuspensao != null) {
            return tipo.getDescricao() + " (" + diasSuspensao + " dias)";
        }
        return tipo.getDescricao();
    }
}
