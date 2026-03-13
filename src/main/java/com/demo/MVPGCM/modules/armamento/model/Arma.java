package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.ManutencaoArma;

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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "armas", indexes = {
    @Index(name = "idx_arma_numero_serie", columnList = "numero_serie"),
    @Index(name = "idx_arma_patrimonio", columnList = "numero_patrimonio"),
    @Index(name = "idx_arma_status", columnList = "status"),
    @Index(name = "idx_arma_calibre", columnList = "calibre")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Arma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === IDENTIFICACAO ===

    @NotBlank(message = "Numero de serie e obrigatorio")
    @Size(max = 50, message = "Numero de serie deve ter no maximo 50 caracteres")
    @Column(name = "numero_serie", nullable = false, unique = true, length = 50)
    private String numeroSerie;

    @Size(max = 50, message = "Numero de patrimonio deve ter no maximo 50 caracteres")
    @Column(name = "numero_patrimonio", unique = true, length = 50)
    private String numeroPatrimonio;

    @NotBlank(message = "Modelo e obrigatorio")
    @Size(max = 100, message = "Modelo deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String modelo;

    @NotBlank(message = "Fabricante e obrigatorio")
    @Size(max = 100, message = "Fabricante deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String fabricante;

    @NotNull(message = "Calibre e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CalibreArma calibre;

    @Size(max = 20, message = "Calibre especifico deve ter no maximo 20 caracteres")
    @Column(name = "calibre_especifico", length = 20)
    private String calibreEspecifico;

    // === STATUS E SITUACAO ===

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusArma status = StatusArma.OPERACIONAL;

    @Column(nullable = false)
    private Boolean ativo = true;

    // === DATAS E DOCUMENTACAO ===

    @PastOrPresent(message = "Data de aquisicao deve ser no passado ou presente")
    @Column(name = "data_aquisicao")
    private LocalDate dataAquisicao;

    @Size(max = 50, message = "Numero da NF deve ter no maximo 50 caracteres")
    @Column(name = "numero_nota_fiscal", length = 50)
    private String numeroNotaFiscal;

    @Size(max = 50, message = "Numero do registro deve ter no maximo 50 caracteres")
    @Column(name = "numero_registro", length = 50)
    private String numeroRegistro;

    @Column(name = "data_registro")
    private LocalDate dataRegistro;

    @Column(name = "validade_registro")
    private LocalDate validadeRegistro;

    // === FOTO ===

    @Column(name = "foto_dados", columnDefinition = "BYTEA")
    private byte[] foto;

    @Column(name = "foto_tipo", length = 50)
    private String fotoTipo;

    // === OBSERVACOES ===

    @Column(length = 1000)
    private String observacoes;

    // === RELACIONAMENTOS ===

    @OneToMany(mappedBy = "arma", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ManutencaoArma> manutencoes = new ArrayList<>();

    @OneToMany(mappedBy = "arma", cascade = CascadeType.ALL)
    private List<CautelaArma> cautelas = new ArrayList<>();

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

    public String getCalibreDescricao() {
        if (calibre == CalibreArma.OUTRO && calibreEspecifico != null && !calibreEspecifico.isBlank()) {
            return calibreEspecifico;
        }
        return calibre != null ? calibre.getDescricao() : "";
    }

    public boolean isRegistroVencido() {
        return validadeRegistro != null && validadeRegistro.isBefore(LocalDate.now());
    }

    public boolean isRegistroProximoVencer() {
        if (validadeRegistro == null) return false;
        LocalDate limite = LocalDate.now().plusDays(60);
        return validadeRegistro.isBefore(limite) && !isRegistroVencido();
    }

    public boolean isDisponivelCautela() {
        return ativo && status == StatusArma.OPERACIONAL;
    }

    public boolean isCautelada() {
        return status == StatusArma.CAUTELADA;
    }

    public boolean temAlerta() {
        return isRegistroVencido() || isRegistroProximoVencer();
    }

    public String getIdentificacao() {
        return modelo + " - " + numeroSerie;
    }

    public int getContadorAlertas() {
        int count = 0;
        if (isRegistroVencido()) count++;
        if (isRegistroProximoVencer() && !isRegistroVencido()) count++;
        return count;
    }

    public StatusArma getStatus() {
        return status != null ? status : StatusArma.OPERACIONAL;
    }
}
