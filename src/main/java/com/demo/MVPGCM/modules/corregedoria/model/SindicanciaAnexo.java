package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "sindicancia_anexos")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SindicanciaAnexo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sindicancia_id", nullable = false)
    private Sindicancia sindicancia;

    @NotBlank(message = "Nome do arquivo e obrigatorio")
    @Size(max = 255)
    @Column(nullable = false)
    private String nomeArquivo;

    @NotBlank(message = "Tipo do arquivo e obrigatorio")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String tipoArquivo;

    @NotNull(message = "Tamanho do arquivo e obrigatorio")
    @Min(value = 1, message = "Arquivo deve ter pelo menos 1 byte")
    @Max(value = 10485760, message = "Arquivo deve ter no maximo 10MB")
    @Column(nullable = false)
    private Long tamanho;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] dados;

    @Size(max = 500)
    @Column(length = 500)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TipoAnexoProcesso tipoAnexo;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    // Metodos utilitarios
    public boolean isImagem() {
        return tipoArquivo != null && tipoArquivo.startsWith("image/");
    }

    public boolean isPdf() {
        return tipoArquivo != null && tipoArquivo.equals("application/pdf");
    }

    public String getTamanhoFormatado() {
        if (tamanho == null) return "0 B";
        if (tamanho < 1024) return tamanho + " B";
        if (tamanho < 1024 * 1024) return String.format("%.1f KB", tamanho / 1024.0);
        return String.format("%.1f MB", tamanho / (1024.0 * 1024.0));
    }
}
