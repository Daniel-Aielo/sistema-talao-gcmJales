package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "talao_anexos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TalaoAnexo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "talao_id", nullable = false)
    private Talao talao;

    @Column(nullable = false)
    private String nomeOriginal;

    @Column(nullable = false)
    private String nomeArquivo; // Nome salvo no storage

    @Column(nullable = false)
    private String contentType;

    private Long tamanho; // em bytes

    @Column(nullable = false)
    private LocalDateTime dataUpload;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    private String descricao;

    public TalaoAnexo(Talao talao, String nomeOriginal, String nomeArquivo,
                      String contentType, Long tamanho, Usuario usuario) {
        this.talao = talao;
        this.nomeOriginal = nomeOriginal;
        this.nomeArquivo = nomeArquivo;
        this.contentType = contentType;
        this.tamanho = tamanho;
        this.usuario = usuario;
        this.dataUpload = LocalDateTime.now();
    }

    public boolean isImagem() {
        return contentType != null && contentType.startsWith("image/");
    }

    public String getTamanhoFormatado() {
        if (tamanho == null) return "-";
        if (tamanho < 1024) return tamanho + " B";
        if (tamanho < 1024 * 1024) return String.format("%.1f KB", tamanho / 1024.0);
        return String.format("%.1f MB", tamanho / (1024.0 * 1024.0));
    }
}
