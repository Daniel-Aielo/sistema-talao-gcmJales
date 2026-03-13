package com.demo.MVPGCM.modules.mariapenha.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "visitas_maria_penha")
@EntityListeners(AuditingEntityListener.class)
public class VisitaMariaPenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vitima_id", nullable = false)
    private VitimaMariaPenha vitima;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "viatura_id")
    private Viatura viatura;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoVisita situacao;

    private Double latitudeCheckin;

    private Double longitudeCheckin;

    private Double precisaoGps;

    private Double distanciaResidencia;

    @Column(columnDefinition = "BYTEA")
    private byte[] foto;

    @Column(length = 2000)
    private String observacoes;

    @Column(length = 500)
    private String localEncontro;

    private Boolean vitimaPresente = true;

    private Boolean agressorVisto = false;

    @Column(length = 500)
    private String informacoesAgressor;

    private Boolean providenciaTomada = false;

    @Column(length = 1000)
    private String descricaoProvidencia;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "ocorrencia_id")
    private OcorrenciaMariaPenha ocorrenciaGerada;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @LastModifiedDate
    private LocalDateTime dataAtualizacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atualizado_por_id")
    private Usuario atualizadoPor;

    // Constructors
    public VisitaMariaPenha() {
    }

    public VisitaMariaPenha(VitimaMariaPenha vitima, Gcm gcm, SituacaoVisita situacao) {
        this.vitima = vitima;
        this.gcm = gcm;
        this.situacao = situacao;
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

    public Gcm getGcm() {
        return gcm;
    }

    public void setGcm(Gcm gcm) {
        this.gcm = gcm;
    }

    public Viatura getViatura() {
        return viatura;
    }

    public void setViatura(Viatura viatura) {
        this.viatura = viatura;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public SituacaoVisita getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoVisita situacao) {
        this.situacao = situacao;
    }

    public Double getLatitudeCheckin() {
        return latitudeCheckin;
    }

    public void setLatitudeCheckin(Double latitudeCheckin) {
        this.latitudeCheckin = latitudeCheckin;
    }

    public Double getLongitudeCheckin() {
        return longitudeCheckin;
    }

    public void setLongitudeCheckin(Double longitudeCheckin) {
        this.longitudeCheckin = longitudeCheckin;
    }

    public Double getPrecisaoGps() {
        return precisaoGps;
    }

    public void setPrecisaoGps(Double precisaoGps) {
        this.precisaoGps = precisaoGps;
    }

    public Double getDistanciaResidencia() {
        return distanciaResidencia;
    }

    public void setDistanciaResidencia(Double distanciaResidencia) {
        this.distanciaResidencia = distanciaResidencia;
    }

    public byte[] getFoto() {
        return foto;
    }

    public void setFoto(byte[] foto) {
        this.foto = foto;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getLocalEncontro() {
        return localEncontro;
    }

    public void setLocalEncontro(String localEncontro) {
        this.localEncontro = localEncontro;
    }

    public Boolean getVitimaPresente() {
        return vitimaPresente;
    }

    public void setVitimaPresente(Boolean vitimaPresente) {
        this.vitimaPresente = vitimaPresente;
    }

    public Boolean getAgressorVisto() {
        return agressorVisto;
    }

    public void setAgressorVisto(Boolean agressorVisto) {
        this.agressorVisto = agressorVisto;
    }

    public String getInformacoesAgressor() {
        return informacoesAgressor;
    }

    public void setInformacoesAgressor(String informacoesAgressor) {
        this.informacoesAgressor = informacoesAgressor;
    }

    public Boolean getProvidenciaTomada() {
        return providenciaTomada;
    }

    public void setProvidenciaTomada(Boolean providenciaTomada) {
        this.providenciaTomada = providenciaTomada;
    }

    public String getDescricaoProvidencia() {
        return descricaoProvidencia;
    }

    public void setDescricaoProvidencia(String descricaoProvidencia) {
        this.descricaoProvidencia = descricaoProvidencia;
    }

    public OcorrenciaMariaPenha getOcorrenciaGerada() {
        return ocorrenciaGerada;
    }

    public void setOcorrenciaGerada(OcorrenciaMariaPenha ocorrenciaGerada) {
        this.ocorrenciaGerada = ocorrenciaGerada;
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

    public Usuario getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Usuario registradoPor) {
        this.registradoPor = registradoPor;
    }

    public Usuario getAtualizadoPor() {
        return atualizadoPor;
    }

    public void setAtualizadoPor(Usuario atualizadoPor) {
        this.atualizadoPor = atualizadoPor;
    }

    // Helper methods
    public boolean temCoordenadas() {
        return latitudeCheckin != null && longitudeCheckin != null;
    }

    /**
     * Valida se as coordenadas estao dentro dos ranges validos.
     * Latitude: -90 a 90
     * Longitude: -180 a 180
     */
    public boolean temCoordenadasValidas() {
        if (!temCoordenadas()) return false;
        return latitudeCheckin >= -90 && latitudeCheckin <= 90
            && longitudeCheckin >= -180 && longitudeCheckin <= 180;
    }

    /**
     * Valida coordenadas de um ponto externo.
     */
    public static boolean coordenadasValidas(Double lat, Double lon) {
        return lat != null && lon != null
            && lat >= -90 && lat <= 90
            && lon >= -180 && lon <= 180;
    }

    public boolean temFoto() {
        return foto != null && foto.length > 0;
    }

    public boolean isAlerta() {
        return situacao != null && situacao.isAlerta();
    }

    public boolean isGrave() {
        return situacao != null && situacao.isGrave();
    }

    public boolean gerouOcorrencia() {
        return ocorrenciaGerada != null;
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

    public void setCoordenadas(Double latitude, Double longitude, Double precisao) {
        this.latitudeCheckin = latitude;
        this.longitudeCheckin = longitude;
        this.precisaoGps = precisao;
    }

    public void calcularDistanciaResidencia() {
        // Validar coordenadas do check-in
        if (!temCoordenadasValidas()) {
            this.distanciaResidencia = null;
            return;
        }

        // Validar coordenadas da vitima
        if (vitima == null || !coordenadasValidas(vitima.getLatitude(), vitima.getLongitude())) {
            this.distanciaResidencia = null;
            return;
        }

        double lat1 = Math.toRadians(this.latitudeCheckin);
        double lon1 = Math.toRadians(this.longitudeCheckin);
        double lat2 = Math.toRadians(vitima.getLatitude());
        double lon2 = Math.toRadians(vitima.getLongitude());

        double dlon = lon2 - lon1;
        double dlat = lat2 - lat1;

        double a = Math.pow(Math.sin(dlat / 2), 2) +
                   Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dlon / 2), 2);
        double c = 2 * Math.asin(Math.sqrt(a));
        double r = 6371000; // Raio da Terra em metros

        this.distanciaResidencia = c * r;
    }

    public String getDistanciaFormatada() {
        if (distanciaResidencia == null) return "-";
        if (distanciaResidencia < 1000) {
            return String.format("%.0f m", distanciaResidencia);
        }
        return String.format("%.2f km", distanciaResidencia / 1000);
    }
}
