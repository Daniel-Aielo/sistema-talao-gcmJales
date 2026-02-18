package com.demo.MVPGCM.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "taloes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Talao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @Column(nullable = false)
    private LocalDateTime dataHoraAbertura;

    @ManyToOne
    @JoinColumn(name = "natureza_id", nullable = false)
    private Natureza natureza;

    @Column(nullable = false)
    private String local;

    @Column(nullable = false)
    private Integer kmInicial;

    @ManyToOne
    @JoinColumn(name = "viatura_id", nullable = false)
    private Viatura viatura;

    @ManyToOne
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcmSolicitante;

    @ManyToOne
    @JoinColumn(name = "operador_id", nullable = false)
    private Usuario operador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTalao status = StatusTalao.ABERTO;

    private LocalDateTime dataHoraFechamento;

    private Integer kmFinal;

    @Column(columnDefinition = "TEXT")
    private String observacoes;
}
