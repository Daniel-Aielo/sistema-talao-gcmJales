package com.demo.MVPGCM.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "trocas_plantao")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrocaPlantao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // GCM que solicita a troca (quer folgar neste dia)
    @ManyToOne
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Gcm solicitante;

    // GCM que vai cobrir (vai trabalhar no lugar)
    @ManyToOne
    @JoinColumn(name = "substituto_id", nullable = false)
    private Gcm substituto;

    // Data da troca
    @Column(nullable = false)
    private LocalDate data;

    // Escala onde a troca ocorre
    @ManyToOne
    @JoinColumn(name = "escala_id", nullable = false)
    private Escala escala;

    // Motivo da solicitacao
    @Column(length = 500)
    private String motivo;

    // Status da troca
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTroca status = StatusTroca.PENDENTE;

    // Data/hora da solicitacao
    private LocalDateTime dataSolicitacao;

    // Usuario que criou a solicitacao
    @ManyToOne
    @JoinColumn(name = "criado_por")
    private Usuario criadoPor;

    // Resposta do substituto
    private LocalDateTime dataRespostaSubstituto;

    @Column(length = 255)
    private String observacaoSubstituto;

    // Aprovacao do supervisor
    @ManyToOne
    @JoinColumn(name = "aprovado_por")
    private Usuario aprovadoPor;

    private LocalDateTime dataAprovacao;

    @Column(length = 255)
    private String observacaoAprovador;

    @PrePersist
    protected void onCreate() {
        dataSolicitacao = LocalDateTime.now();
    }

    // Metodos utilitarios

    public boolean isPendente() {
        return status == StatusTroca.PENDENTE;
    }

    public boolean isAguardandoAprovacao() {
        return status == StatusTroca.ACEITA_SUBSTITUTO;
    }

    public boolean isAprovada() {
        return status == StatusTroca.APROVADA;
    }

    public boolean isRejeitada() {
        return status == StatusTroca.REJEITADA_SUBSTITUTO || status == StatusTroca.REJEITADA_SUPERVISOR;
    }

    public boolean isCancelada() {
        return status == StatusTroca.CANCELADA;
    }

    public boolean isPodeAceitar() {
        return status == StatusTroca.PENDENTE;
    }

    public boolean isPodeAprovar() {
        return status == StatusTroca.ACEITA_SUBSTITUTO;
    }

    public boolean isPodeCancelar() {
        return status == StatusTroca.PENDENTE || status == StatusTroca.ACEITA_SUBSTITUTO;
    }

    public String getStatusDescricao() {
        return status.getDescricao();
    }

    public String getResumo() {
        return solicitante.getNome() + " -> " + substituto.getNome() + " (" +
               data.getDayOfMonth() + "/" + data.getMonthValue() + ")";
    }
}
