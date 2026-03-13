package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.mariapenha.model.MedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "medidas_protetivas")
@EntityListeners(AuditingEntityListener.class)
public class MedidaProtetiva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vitima_id", nullable = false)
    private VitimaMariaPenha vitima;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agressor_id")
    private AgressorMariaPenha agressor;

    @Column(nullable = false, length = 50)
    private String numeroProcesso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMedidaProtetiva tipo;

    @Column(nullable = false)
    private LocalDate dataExpedicao;

    private LocalDate dataValidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusMedidaProtetiva status = StatusMedidaProtetiva.VIGENTE;

    @Column(length = 200)
    private String juizo;

    @Column(length = 200)
    private String vara;

    @Column(length = 100)
    private String juiz;

    private Integer distanciaMinima;

    @Column(length = 1000)
    private String descricaoMedida;

    @Column(length = 500)
    private String observacoes;

    @Column(columnDefinition = "BYTEA")
    private byte[] documento;

    @Column(length = 100)
    private String nomeDocumento;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @LastModifiedDate
    private LocalDateTime dataAtualizacao;

    @ManyToOne
    @JoinColumn(name = "cadastrado_por_id")
    private Usuario cadastradoPor;

    // Constructors
    public MedidaProtetiva() {
    }

    public MedidaProtetiva(VitimaMariaPenha vitima, String numeroProcesso, TipoMedidaProtetiva tipo, LocalDate dataExpedicao) {
        this.vitima = vitima;
        this.numeroProcesso = numeroProcesso;
        this.tipo = tipo;
        this.dataExpedicao = dataExpedicao;
        this.status = StatusMedidaProtetiva.VIGENTE;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public VitimaMariaPenha getVitima() {
        return vitima;
    }

    public void setVitima(VitimaMariaPenha vitima) {
        this.vitima = vitima;
    }

    public AgressorMariaPenha getAgressor() {
        return agressor;
    }

    public void setAgressor(AgressorMariaPenha agressor) {
        this.agressor = agressor;
    }

    public String getNumeroProcesso() {
        return numeroProcesso;
    }

    public void setNumeroProcesso(String numeroProcesso) {
        this.numeroProcesso = numeroProcesso;
    }

    public TipoMedidaProtetiva getTipo() {
        return tipo;
    }

    public void setTipo(TipoMedidaProtetiva tipo) {
        this.tipo = tipo;
    }

    public LocalDate getDataExpedicao() {
        return dataExpedicao;
    }

    public void setDataExpedicao(LocalDate dataExpedicao) {
        this.dataExpedicao = dataExpedicao;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(LocalDate dataValidade) {
        this.dataValidade = dataValidade;
    }

    public StatusMedidaProtetiva getStatus() {
        return status;
    }

    public void setStatus(StatusMedidaProtetiva status) {
        this.status = status;
    }

    public String getJuizo() {
        return juizo;
    }

    public void setJuizo(String juizo) {
        this.juizo = juizo;
    }

    public String getVara() {
        return vara;
    }

    public void setVara(String vara) {
        this.vara = vara;
    }

    public String getJuiz() {
        return juiz;
    }

    public void setJuiz(String juiz) {
        this.juiz = juiz;
    }

    public Integer getDistanciaMinima() {
        return distanciaMinima;
    }

    public void setDistanciaMinima(Integer distanciaMinima) {
        this.distanciaMinima = distanciaMinima;
    }

    public String getDescricaoMedida() {
        return descricaoMedida;
    }

    public void setDescricaoMedida(String descricaoMedida) {
        this.descricaoMedida = descricaoMedida;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public byte[] getDocumento() {
        return documento;
    }

    public void setDocumento(byte[] documento) {
        this.documento = documento;
    }

    public String getNomeDocumento() {
        return nomeDocumento;
    }

    public void setNomeDocumento(String nomeDocumento) {
        this.nomeDocumento = nomeDocumento;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    public Usuario getCadastradoPor() {
        return cadastradoPor;
    }

    public void setCadastradoPor(Usuario cadastradoPor) {
        this.cadastradoPor = cadastradoPor;
    }

    // Helper methods
    public boolean isVigente() {
        if (status != StatusMedidaProtetiva.VIGENTE && status != StatusMedidaProtetiva.RENOVADA) {
            return false;
        }
        if (dataValidade == null) {
            return true;
        }
        return !dataValidade.isBefore(LocalDate.now());
    }

    public boolean isVencida() {
        if (dataValidade == null) return false;
        return dataValidade.isBefore(LocalDate.now());
    }

    public boolean isProximaVencer() {
        if (dataValidade == null) return false;
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), dataValidade);
        return diasRestantes >= 0 && diasRestantes <= 15;
    }

    public long getDiasRestantes() {
        if (dataValidade == null) return -1;
        return ChronoUnit.DAYS.between(LocalDate.now(), dataValidade);
    }

    public String getStatusCalculado() {
        if (isVencida()) return "VENCIDA";
        if (isProximaVencer()) return "PROXIMA_VENCER";
        if (isVigente()) return "VIGENTE";
        return status.getDescricao();
    }

    public boolean temDocumento() {
        return documento != null && documento.length > 0;
    }

    public String getDataExpedicaoFormatada() {
        if (dataExpedicao == null) return "-";
        return dataExpedicao.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getDataValidadeFormatada() {
        if (dataValidade == null) return "Indeterminada";
        return dataValidade.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public void verificarEAtualizarStatus() {
        if (isVencida() && status == StatusMedidaProtetiva.VIGENTE) {
            this.status = StatusMedidaProtetiva.VENCIDA;
        }
    }
}
