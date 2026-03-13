package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.mariapenha.model.TipoOcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import com.demo.MVPGCM.modules.talao.model.Talao;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "ocorrencias_maria_penha")
@EntityListeners(AuditingEntityListener.class)
public class OcorrenciaMariaPenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vitima_id", nullable = false)
    private VitimaMariaPenha vitima;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agressor_id")
    private AgressorMariaPenha agressor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "visita_id")
    private VisitaMariaPenha visita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talao_id")
    private Talao talao;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOcorrenciaMariaPenha tipo;

    @Column(length = 3000, nullable = false)
    private String descricao;

    @Column(length = 2000)
    private String providencias;

    private String gravidade;

    private Double latitude;

    private Double longitude;

    @Column(length = 500)
    private String localOcorrencia;

    @Column(columnDefinition = "BYTEA")
    private byte[] foto1;

    @Column(columnDefinition = "BYTEA")
    private byte[] foto2;

    @Column(columnDefinition = "BYTEA")
    private byte[] foto3;

    private Boolean agressorPreso = false;

    private Boolean agressorIdentificado = true;

    @Column(length = 50)
    private String boletimOcorrencia;

    private Boolean encaminhadoDelegacia = false;

    @Column(length = 200)
    private String delegacia;

    private Boolean encaminhadoHospital = false;

    @Column(length = 200)
    private String hospital;

    private Boolean requerAcompanhamento = false;

    private Boolean acompanhamentoConcluido = false;

    @Column(length = 1000)
    private String observacoesAcompanhamento;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @LastModifiedDate
    private LocalDateTime dataAtualizacao;

    // Constructors
    public OcorrenciaMariaPenha() {
    }

    public OcorrenciaMariaPenha(VitimaMariaPenha vitima, Gcm gcm, TipoOcorrenciaMariaPenha tipo, String descricao) {
        this.vitima = vitima;
        this.gcm = gcm;
        this.tipo = tipo;
        this.descricao = descricao;
        this.dataHora = LocalDateTime.now();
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

    public Gcm getGcm() {
        return gcm;
    }

    public void setGcm(Gcm gcm) {
        this.gcm = gcm;
    }

    public VisitaMariaPenha getVisita() {
        return visita;
    }

    public void setVisita(VisitaMariaPenha visita) {
        this.visita = visita;
    }

    public Talao getTalao() {
        return talao;
    }

    public void setTalao(Talao talao) {
        this.talao = talao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public TipoOcorrenciaMariaPenha getTipo() {
        return tipo;
    }

    public void setTipo(TipoOcorrenciaMariaPenha tipo) {
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getProvidencias() {
        return providencias;
    }

    public void setProvidencias(String providencias) {
        this.providencias = providencias;
    }

    public String getGravidade() {
        return gravidade;
    }

    public void setGravidade(String gravidade) {
        this.gravidade = gravidade;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getLocalOcorrencia() {
        return localOcorrencia;
    }

    public void setLocalOcorrencia(String localOcorrencia) {
        this.localOcorrencia = localOcorrencia;
    }

    public byte[] getFoto1() {
        return foto1;
    }

    public void setFoto1(byte[] foto1) {
        this.foto1 = foto1;
    }

    public byte[] getFoto2() {
        return foto2;
    }

    public void setFoto2(byte[] foto2) {
        this.foto2 = foto2;
    }

    public byte[] getFoto3() {
        return foto3;
    }

    public void setFoto3(byte[] foto3) {
        this.foto3 = foto3;
    }

    public Boolean getAgressorPreso() {
        return agressorPreso;
    }

    public void setAgressorPreso(Boolean agressorPreso) {
        this.agressorPreso = agressorPreso;
    }

    public Boolean getAgressorIdentificado() {
        return agressorIdentificado;
    }

    public void setAgressorIdentificado(Boolean agressorIdentificado) {
        this.agressorIdentificado = agressorIdentificado;
    }

    public String getBoletimOcorrencia() {
        return boletimOcorrencia;
    }

    public void setBoletimOcorrencia(String boletimOcorrencia) {
        this.boletimOcorrencia = boletimOcorrencia;
    }

    public Boolean getEncaminhadoDelegacia() {
        return encaminhadoDelegacia;
    }

    public void setEncaminhadoDelegacia(Boolean encaminhadoDelegacia) {
        this.encaminhadoDelegacia = encaminhadoDelegacia;
    }

    public String getDelegacia() {
        return delegacia;
    }

    public void setDelegacia(String delegacia) {
        this.delegacia = delegacia;
    }

    public Boolean getEncaminhadoHospital() {
        return encaminhadoHospital;
    }

    public void setEncaminhadoHospital(Boolean encaminhadoHospital) {
        this.encaminhadoHospital = encaminhadoHospital;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public Boolean getRequerAcompanhamento() {
        return requerAcompanhamento;
    }

    public void setRequerAcompanhamento(Boolean requerAcompanhamento) {
        this.requerAcompanhamento = requerAcompanhamento;
    }

    public Boolean getAcompanhamentoConcluido() {
        return acompanhamentoConcluido;
    }

    public void setAcompanhamentoConcluido(Boolean acompanhamentoConcluido) {
        this.acompanhamentoConcluido = acompanhamentoConcluido;
    }

    public String getObservacoesAcompanhamento() {
        return observacoesAcompanhamento;
    }

    public void setObservacoesAcompanhamento(String observacoesAcompanhamento) {
        this.observacoesAcompanhamento = observacoesAcompanhamento;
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

    // Helper methods
    public boolean temCoordenadas() {
        return latitude != null && longitude != null;
    }

    public boolean temFotos() {
        return (foto1 != null && foto1.length > 0) ||
               (foto2 != null && foto2.length > 0) ||
               (foto3 != null && foto3.length > 0);
    }

    public int countFotos() {
        int count = 0;
        if (foto1 != null && foto1.length > 0) count++;
        if (foto2 != null && foto2.length > 0) count++;
        if (foto3 != null && foto3.length > 0) count++;
        return count;
    }

    public boolean isGrave() {
        return tipo != null && tipo.isGrave();
    }

    public boolean vinculadaATalao() {
        return talao != null;
    }

    public boolean vinculadaAVisita() {
        return visita != null;
    }

    public String getDataFormatada() {
        if (dataHora == null) return "-";
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getHoraFormatada() {
        if (dataHora == null) return "-";
        return dataHora.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public String getDataHoraFormatada() {
        if (dataHora == null) return "-";
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public boolean pendentaAcompanhamento() {
        return Boolean.TRUE.equals(requerAcompanhamento) &&
               !Boolean.TRUE.equals(acompanhamentoConcluido);
    }
}
