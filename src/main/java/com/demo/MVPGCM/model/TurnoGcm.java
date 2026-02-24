package com.demo.MVPGCM.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Relacionamento entre Turno e GCM, definindo a qual equipe o GCM pertence.
 * Um GCM pode pertencer a diferentes equipes em turnos diferentes.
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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEquipe equipe;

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
    public TurnoGcm(Turno turno, Gcm gcm, TipoEquipe equipe) {
        this.turno = turno;
        this.gcm = gcm;
        this.equipe = equipe;
        this.ativo = true;
    }
}
