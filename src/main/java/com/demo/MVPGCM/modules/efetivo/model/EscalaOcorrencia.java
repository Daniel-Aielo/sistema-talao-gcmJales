package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "escala_ocorrencias")
public class EscalaOcorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escala_id", nullable = false)
    private Escala escala;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOcorrencia tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_original_id", nullable = false)
    private Gcm gcmOriginal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_substituto_id")
    private Gcm gcmSubstituto;

    @Column(length = 500)
    private String motivo;

    @Column(length = 255)
    private String anexo;

    @Column(length = 255)
    private String anexoNome;

    private Boolean resolvida = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criado_por_id")
    private Usuario criadoPor;

    @Column(nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atualizado_por_id")
    private Usuario atualizadoPor;

    private LocalDateTime atualizadoEm;

    // === Metodos auxiliares ===

    public String getResumo() {
        StringBuilder sb = new StringBuilder();
        sb.append(tipo.getDescricao()).append(" - ").append(gcmOriginal.getNome());
        if (gcmSubstituto != null) {
            sb.append(" (coberto por ").append(gcmSubstituto.getNome()).append(")");
        }
        return sb.toString();
    }

    public boolean isAusenciaSemCobertura() {
        return tipo.isAusencia() && gcmSubstituto == null;
    }

    public boolean isTroca() {
        return tipo == TipoOcorrencia.TROCA;
    }

    public boolean temAnexo() {
        return anexo != null && !anexo.isEmpty();
    }

    @PrePersist
    protected void onCreate() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}
