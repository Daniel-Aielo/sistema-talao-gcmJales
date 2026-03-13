package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Relacionamento entre Turno e GCM.
 * Define quais GCMs pertencem a cada turno.
 * Um GCM pode pertencer a apenas um turno ativo por vez.
 */
@Entity
@Table(name = "turno_gcms",
       uniqueConstraints = @UniqueConstraint(columnNames = {"turno_id", "gcm_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TurnoGcm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turno_id", nullable = false)
    private Turno turno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criado_por")
    private Usuario criadoPor;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
    }

    // Construtor conveniente
    public TurnoGcm(Turno turno, Gcm gcm) {
        this.turno = turno;
        this.gcm = gcm;
        this.ativo = true;
    }
}
