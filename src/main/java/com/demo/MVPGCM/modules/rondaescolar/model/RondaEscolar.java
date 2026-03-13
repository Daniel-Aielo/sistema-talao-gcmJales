package com.demo.MVPGCM.modules.rondaescolar.model;
import com.demo.MVPGCM.modules.rondaescolar.model.OcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoLocal;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.rondaescolar.model.Escola;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rondas_escolares", indexes = {
    @Index(name = "idx_ronda_escola", columnList = "escola_id"),
    @Index(name = "idx_ronda_gcm", columnList = "gcm_id"),
    @Index(name = "idx_ronda_data", columnList = "data_hora"),
    @Index(name = "idx_ronda_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RondaEscolar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === RELACIONAMENTOS PRINCIPAIS ===

    @NotNull(message = "Escola e obrigatoria")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escola_id", nullable = false)
    private Escola escola;

    @NotNull(message = "GCM e obrigatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "viatura_id")
    private Viatura viatura;

    // === DADOS DA RONDA ===

    @NotNull(message = "Data e hora sao obrigatorias")
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusRonda status = StatusRonda.PENDENTE;

    // === COORDENADAS GPS DO CHECK-IN ===

    @Column(name = "latitude_checkin", precision = 10)
    private Double latitudeCheckin;

    @Column(name = "longitude_checkin", precision = 10)
    private Double longitudeCheckin;

    @Column(name = "precisao_gps")
    private Double precisaoGps; // em metros

    @Column(name = "distancia_escola")
    private Double distanciaEscola; // distancia do check-in ate a escola em metros

    // === FOTO COMPROBATORIA ===

    @Column(name = "foto_dados", columnDefinition = "bytea")
    private byte[] foto;

    @Column(name = "foto_tipo", length = 50)
    private String fotoTipo;

    // === OBSERVACOES ===

    @Size(max = 1000, message = "Observacoes deve ter no maximo 1000 caracteres")
    @Column(length = 1000)
    private String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_local", length = 30)
    private SituacaoLocal situacaoLocal;

    // === CONTROLE DE TEMPO ===

    @Column(name = "hora_chegada")
    private LocalDateTime horaChegada;

    @Column(name = "hora_saida")
    private LocalDateTime horaSaida;

    @Column(name = "duracao_minutos")
    private Integer duracaoMinutos;

    // === OCORRENCIAS ===

    @OneToMany(mappedBy = "ronda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OcorrenciaEscolar> ocorrencias = new ArrayList<>();

    // === AUDITORIA ===

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", length = 100, updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    // === METODOS UTILITARIOS ===

    public boolean temFoto() {
        return foto != null && foto.length > 0;
    }

    public boolean temCoordenadas() {
        return latitudeCheckin != null && longitudeCheckin != null;
    }

    public String getCoordenadas() {
        if (!temCoordenadas()) return null;
        return latitudeCheckin + ", " + longitudeCheckin;
    }

    public String getDataHoraFormatada() {
        if (dataHora == null) return "-";
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getDataFormatada() {
        if (dataHora == null) return "-";
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getHoraFormatada() {
        if (dataHora == null) return "-";
        return dataHora.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public boolean isRealizada() {
        return status == StatusRonda.REALIZADA;
    }

    public boolean isPendente() {
        return status == StatusRonda.PENDENTE;
    }

    public boolean isCancelada() {
        return status == StatusRonda.CANCELADA;
    }

    public boolean temOcorrencias() {
        return ocorrencias != null && !ocorrencias.isEmpty();
    }

    public int getTotalOcorrencias() {
        return ocorrencias != null ? ocorrencias.size() : 0;
    }

    public String getResumo() {
        StringBuilder sb = new StringBuilder();
        if (escola != null) {
            sb.append(escola.getNome());
        }
        sb.append(" - ").append(getDataHoraFormatada());
        if (gcm != null) {
            sb.append(" (").append(gcm.getNome()).append(")");
        }
        return sb.toString();
    }

    // Calcula distancia entre check-in e escola (formula Haversine simplificada)
    public void calcularDistanciaEscola() {
        if (!temCoordenadas() || escola == null || !escola.temCoordenadas()) {
            this.distanciaEscola = null;
            return;
        }

        double lat1 = Math.toRadians(latitudeCheckin);
        double lon1 = Math.toRadians(longitudeCheckin);
        double lat2 = Math.toRadians(escola.getLatitude());
        double lon2 = Math.toRadians(escola.getLongitude());

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(lat1) * Math.cos(lat2) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // Raio da Terra em metros
        double raioTerra = 6371000;
        this.distanciaEscola = raioTerra * c;
    }

    public String getDistanciaFormatada() {
        if (distanciaEscola == null) return "-";
        if (distanciaEscola < 1000) {
            return String.format("%.0f m", distanciaEscola);
        }
        return String.format("%.2f km", distanciaEscola / 1000);
    }

    // Calcula duracao automaticamente se tiver hora chegada e saida
    public void calcularDuracao() {
        if (horaChegada != null && horaSaida != null) {
            long minutos = java.time.Duration.between(horaChegada, horaSaida).toMinutes();
            this.duracaoMinutos = (int) minutos;
        }
    }

    public String getDuracaoFormatada() {
        if (duracaoMinutos == null) return "-";
        if (duracaoMinutos < 60) {
            return duracaoMinutos + " min";
        }
        int horas = duracaoMinutos / 60;
        int mins = duracaoMinutos % 60;
        return horas + "h " + mins + "min";
    }

    public String getSituacaoLocalDescricao() {
        return situacaoLocal != null ? situacaoLocal.getDescricao() : "-";
    }

    public String getSituacaoLocalBadgeClass() {
        return situacaoLocal != null ? situacaoLocal.getBadgeClass() : "secondary";
    }

    public boolean isSituacaoCritica() {
        return situacaoLocal == SituacaoLocal.CRITICO;
    }
}
