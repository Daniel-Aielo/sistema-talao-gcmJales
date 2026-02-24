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
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "denuncias")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Denuncia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Numero do protocolo (gerado automaticamente)
    @Column(nullable = false, unique = true, length = 20)
    private String protocolo;

    @NotNull(message = "Tipo de denuncia e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoDenuncia tipo;

    @NotNull(message = "Data de recebimento e obrigatoria")
    @Column(nullable = false)
    private LocalDateTime dataRecebimento;

    // GCM denunciado
    @NotNull(message = "GCM denunciado e obrigatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_denunciado_id", nullable = false)
    private Gcm gcmDenunciado;

    // === DADOS DO DENUNCIANTE (opcional para anonima) ===

    @Size(max = 100, message = "Nome do denunciante deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String denuncianteNome;

    @Size(max = 14, message = "CPF do denunciante deve ter no maximo 14 caracteres")
    @Column(length = 14)
    private String denuncianteCpf;

    @Size(max = 20, message = "Telefone do denunciante deve ter no maximo 20 caracteres")
    @Column(length = 20)
    private String denuncianteTelefone;

    @Email(message = "Email do denunciante invalido")
    @Size(max = 100, message = "Email do denunciante deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String denuncianteEmail;

    @Size(max = 300, message = "Endereco do denunciante deve ter no maximo 300 caracteres")
    @Column(length = 300)
    private String denuncianteEndereco;

    // === DESCRICAO DOS FATOS ===

    @NotBlank(message = "Descricao dos fatos e obrigatoria")
    @Size(min = 20, max = 5000, message = "Descricao deve ter entre 20 e 5000 caracteres")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    // Data em que os fatos ocorreram
    private LocalDate dataFatos;

    @Size(max = 300, message = "Local dos fatos deve ter no maximo 300 caracteres")
    @Column(length = 300)
    private String localFatos;

    // === STATUS E TRAMITACAO ===

    @NotNull(message = "Status e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusDenuncia status = StatusDenuncia.RECEBIDA;

    // Parecer do corregedor sobre admissibilidade
    @Size(max = 2000, message = "Parecer deve ter no maximo 2000 caracteres")
    @Column(columnDefinition = "TEXT")
    private String parecerAdmissibilidade;

    // Data do parecer
    private LocalDateTime dataParecer;

    // Usuario que emitiu o parecer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_parecer_id")
    private Usuario usuarioParecer;

    // Motivo do arquivamento (quando arquivada)
    @Size(max = 1000, message = "Motivo de arquivamento deve ter no maximo 1000 caracteres")
    @Column(columnDefinition = "TEXT")
    private String motivoArquivamento;

    private LocalDateTime dataArquivamento;

    // === VINCULO COM SINDICANCIA/PAD ===

    @OneToOne(mappedBy = "denuncia", fetch = FetchType.LAZY)
    private Sindicancia sindicancia;

    @OneToOne(mappedBy = "denuncia", fetch = FetchType.LAZY)
    private PAD pad;

    // === ANEXOS ===

    @OneToMany(mappedBy = "denuncia", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DenunciaAnexo> anexos = new ArrayList<>();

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

    public boolean isAnonima() {
        return tipo == TipoDenuncia.ANONIMA;
    }

    public boolean permiteEdicao() {
        return status.permiteEdicao();
    }

    public boolean isFinalizada() {
        return status.isFinalizado();
    }

    public boolean temSindicancia() {
        return sindicancia != null;
    }

    public boolean temPAD() {
        return pad != null;
    }

    public boolean podeInstaurarSindicancia() {
        return status == StatusDenuncia.EM_ANALISE && !temSindicancia();
    }

    public boolean podeInstaurarPAD() {
        return (status == StatusDenuncia.EM_ANALISE || status == StatusDenuncia.SINDICANCIA_INSTAURADA)
               && !temPAD();
    }

    public boolean podeArquivar() {
        return status == StatusDenuncia.RECEBIDA || status == StatusDenuncia.EM_ANALISE;
    }

    public String getResumo() {
        if (descricao == null) return "";
        return descricao.length() > 100 ? descricao.substring(0, 100) + "..." : descricao;
    }

    public String getDenuncianteDisplay() {
        if (isAnonima()) return "Anonimo";
        if (denuncianteNome != null && !denuncianteNome.isEmpty()) return denuncianteNome;
        return "Nao informado";
    }

    /**
     * Gera protocolo no formato: DEN-YYYYMMDD-XXX
     */
    public static String gerarProtocolo(int sequencial) {
        return String.format("DEN-%s-%03d",
            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")),
            sequencial);
    }
}
