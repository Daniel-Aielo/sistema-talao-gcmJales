package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.validation.CPF;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "depoimentos", indexes = {
    @Index(name = "idx_depoimento_sindicancia", columnList = "sindicancia_id"),
    @Index(name = "idx_depoimento_pad", columnList = "pad_id"),
    @Index(name = "idx_depoimento_data", columnList = "data_hora")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Depoimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Pode estar vinculado a sindicancia ou PAD
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sindicancia_id")
    private Sindicancia sindicancia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pad_id")
    private PAD pad;

    // === DADOS DO DEPOENTE ===

    @NotBlank(message = "Nome do depoente e obrigatorio")
    @Size(max = 100, message = "Nome deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nomeDepoente;

    @CPF(message = "CPF do depoente invalido")
    @Size(max = 14, message = "CPF deve ter no maximo 14 caracteres")
    @Column(length = 14)
    private String cpfDepoente;

    @Size(max = 20, message = "RG deve ter no maximo 20 caracteres")
    @Column(length = 20)
    private String rgDepoente;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TipoDepoente tipoDepoente;

    // Se o depoente e GCM
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_depoente_id")
    private Gcm gcmDepoente;

    // === DADOS DO DEPOIMENTO ===

    @NotNull(message = "Data/hora do depoimento e obrigatoria")
    @PastOrPresent(message = "Data/hora do depoimento nao pode ser futura")
    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Size(max = 200, message = "Local deve ter no maximo 200 caracteres")
    @Column(length = 200)
    private String local;

    @NotBlank(message = "Conteudo do depoimento e obrigatorio")
    @Size(min = 20, max = 10000, message = "Conteudo deve ter entre 20 e 10000 caracteres")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    // Perguntas e respostas (formato livre)
    @Column(columnDefinition = "TEXT")
    private String perguntasRespostas;

    // === RESPONSAVEIS ===

    // Quem tomou o depoimento
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id")
    private Usuario responsavel;

    // === OBSERVACOES ===

    @Size(max = 1000, message = "Observacoes deve ter no maximo 1000 caracteres")
    @Column(length = 1000)
    private String observacoes;

    // === AUDITORIA ===

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    // === METODOS UTILITARIOS ===

    public boolean isGcm() {
        return gcmDepoente != null;
    }

    public String getDeponenteDisplay() {
        if (gcmDepoente != null) {
            return gcmDepoente.getMatriculaNome();
        }
        return nomeDepoente;
    }

    public String getResumoConteudo() {
        if (conteudo == null) return "";
        return conteudo.length() > 150 ? conteudo.substring(0, 150) + "..." : conteudo;
    }
}
