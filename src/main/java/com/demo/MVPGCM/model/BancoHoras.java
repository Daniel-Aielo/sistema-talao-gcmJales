package com.demo.MVPGCM.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Registro de debito/credito entre GCMs.
 * Quando GCM A troca com GCM B, o B cobre o plantao de A.
 * Isso cria um debito: A deve a B.
 * Quando A cobrir B no futuro, o debito é compensado.
 */
@Entity
@Table(name = "banco_horas")
public class BancoHoras {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * GCM que deve (quem foi coberto/substituido)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "devedor_id", nullable = false)
    private Gcm devedor;

    /**
     * GCM que tem credito (quem cobriu/substituiu)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "credor_id", nullable = false)
    private Gcm credor;

    /**
     * Quantidade de dias (normalmente 1 por registro)
     */
    @Column(nullable = false)
    private Integer quantidade = 1;

    /**
     * Data do plantao que gerou o debito
     */
    @Column(nullable = false)
    private LocalDate dataPlantao;

    /**
     * Troca que originou este debito (quando vem do modulo de trocas)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "troca_origem_id")
    private TrocaPlantao trocaOrigem;

    /**
     * Ocorrencia que originou este credito/debito (quando vem do modulo de ocorrencias)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ocorrencia_origem_id")
    private EscalaOcorrencia ocorrenciaOrigem;

    /**
     * Indica se este registro gera debito para o GCM original.
     * false = apenas credito para quem cobriu (ex: atestado, licenca)
     * true = debito para quem foi coberto (ex: troca, falta)
     */
    @Column(nullable = false, columnDefinition = "BOOLEAN NOT NULL DEFAULT true")
    private Boolean geraDebito = true;

    /**
     * Troca que compensou este debito (quando pago)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "troca_compensacao_id")
    private TrocaPlantao trocaCompensacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusBancoHoras status = StatusBancoHoras.PENDENTE;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    private LocalDateTime dataCompensacao;

    private String observacao;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
    }

    // === GETTERS E SETTERS ===

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Gcm getDevedor() {
        return devedor;
    }

    public void setDevedor(Gcm devedor) {
        this.devedor = devedor;
    }

    public Gcm getCredor() {
        return credor;
    }

    public void setCredor(Gcm credor) {
        this.credor = credor;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public LocalDate getDataPlantao() {
        return dataPlantao;
    }

    public void setDataPlantao(LocalDate dataPlantao) {
        this.dataPlantao = dataPlantao;
    }

    public TrocaPlantao getTrocaOrigem() {
        return trocaOrigem;
    }

    public void setTrocaOrigem(TrocaPlantao trocaOrigem) {
        this.trocaOrigem = trocaOrigem;
    }

    public TrocaPlantao getTrocaCompensacao() {
        return trocaCompensacao;
    }

    public void setTrocaCompensacao(TrocaPlantao trocaCompensacao) {
        this.trocaCompensacao = trocaCompensacao;
    }

    public StatusBancoHoras getStatus() {
        return status;
    }

    public void setStatus(StatusBancoHoras status) {
        this.status = status;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataCompensacao() {
        return dataCompensacao;
    }

    public void setDataCompensacao(LocalDateTime dataCompensacao) {
        this.dataCompensacao = dataCompensacao;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public EscalaOcorrencia getOcorrenciaOrigem() {
        return ocorrenciaOrigem;
    }

    public void setOcorrenciaOrigem(EscalaOcorrencia ocorrenciaOrigem) {
        this.ocorrenciaOrigem = ocorrenciaOrigem;
    }

    public Boolean getGeraDebito() {
        return geraDebito;
    }

    public void setGeraDebito(Boolean geraDebito) {
        this.geraDebito = geraDebito;
    }

    // === METODOS UTILITARIOS ===

    public boolean isPendente() {
        return status == StatusBancoHoras.PENDENTE;
    }

    public boolean isCompensado() {
        return status == StatusBancoHoras.COMPENSADO;
    }

    public boolean isOrigemTroca() {
        return trocaOrigem != null;
    }

    public boolean isOrigemOcorrencia() {
        return ocorrenciaOrigem != null;
    }

    public String getOrigemDescricao() {
        if (trocaOrigem != null) {
            return "Troca #" + trocaOrigem.getId();
        } else if (ocorrenciaOrigem != null) {
            return ocorrenciaOrigem.getTipo().getDescricao() + " em " +
                   ocorrenciaOrigem.getData().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
        }
        return "Origem desconhecida";
    }

    public void compensar(TrocaPlantao trocaCompensacao) {
        this.trocaCompensacao = trocaCompensacao;
        this.status = StatusBancoHoras.COMPENSADO;
        this.dataCompensacao = LocalDateTime.now();
    }

    public void cancelar(String motivo) {
        this.status = StatusBancoHoras.CANCELADO;
        this.observacao = motivo;
    }
}
