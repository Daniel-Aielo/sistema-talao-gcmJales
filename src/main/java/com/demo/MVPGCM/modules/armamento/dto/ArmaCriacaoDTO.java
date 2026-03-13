package com.demo.MVPGCM.modules.armamento.dto;

import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para criacao e edicao de armas.
 * Inclui validacoes Jakarta com mensagens em portugues.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArmaCriacaoDTO {

    // ID null para criacao, preenchido para edicao
    private Long id;

    // === Identificacao ===

    @NotBlank(message = "Numero de serie e obrigatorio")
    @Size(max = 50, message = "Numero de serie deve ter no maximo 50 caracteres")
    private String numeroSerie;

    @Size(max = 50, message = "Numero de patrimonio deve ter no maximo 50 caracteres")
    private String numeroPatrimonio;

    @NotBlank(message = "Modelo e obrigatorio")
    @Size(max = 100, message = "Modelo deve ter no maximo 100 caracteres")
    private String modelo;

    @NotBlank(message = "Fabricante e obrigatorio")
    @Size(max = 100, message = "Fabricante deve ter no maximo 100 caracteres")
    private String fabricante;

    // === Calibre ===

    @NotNull(message = "Calibre e obrigatorio")
    private CalibreArma calibre;

    @Size(max = 20, message = "Calibre especifico deve ter no maximo 20 caracteres")
    private String calibreEspecifico;

    // === Status ===

    private StatusArma status;
    private Boolean ativo;

    // === Datas ===

    @PastOrPresent(message = "Data de aquisicao deve ser no passado ou presente")
    private LocalDate dataAquisicao;

    private LocalDate dataRegistro;
    private LocalDate validadeRegistro;

    // === Documentacao ===

    @Size(max = 50, message = "Numero da NF deve ter no maximo 50 caracteres")
    private String numeroNotaFiscal;

    @Size(max = 50, message = "Numero do registro deve ter no maximo 50 caracteres")
    private String numeroRegistro;

    // === Observacoes ===

    @Size(max = 1000, message = "Observacoes deve ter no maximo 1000 caracteres")
    private String observacoes;

    // === Metodos de Conversao ===

    /**
     * Converte DTO para nova entidade Arma.
     */
    public Arma toEntity() {
        Arma arma = new Arma();
        arma.setNumeroSerie(this.numeroSerie);
        arma.setNumeroPatrimonio(this.numeroPatrimonio);
        arma.setModelo(this.modelo);
        arma.setFabricante(this.fabricante);
        arma.setCalibre(this.calibre);
        arma.setCalibreEspecifico(this.calibreEspecifico);
        arma.setStatus(this.status != null ? this.status : StatusArma.OPERACIONAL);
        arma.setAtivo(this.ativo != null ? this.ativo : true);
        arma.setDataAquisicao(this.dataAquisicao);
        arma.setDataRegistro(this.dataRegistro);
        arma.setValidadeRegistro(this.validadeRegistro);
        arma.setNumeroNotaFiscal(this.numeroNotaFiscal);
        arma.setNumeroRegistro(this.numeroRegistro);
        arma.setObservacoes(this.observacoes);
        return arma;
    }

    /**
     * Atualiza entidade existente com dados do DTO.
     */
    public void updateEntity(Arma arma) {
        arma.setNumeroSerie(this.numeroSerie);
        arma.setNumeroPatrimonio(this.numeroPatrimonio);
        arma.setModelo(this.modelo);
        arma.setFabricante(this.fabricante);
        arma.setCalibre(this.calibre);
        arma.setCalibreEspecifico(this.calibreEspecifico);
        if (this.status != null) {
            arma.setStatus(this.status);
        }
        if (this.ativo != null) {
            arma.setAtivo(this.ativo);
        }
        arma.setDataAquisicao(this.dataAquisicao);
        arma.setDataRegistro(this.dataRegistro);
        arma.setValidadeRegistro(this.validadeRegistro);
        arma.setNumeroNotaFiscal(this.numeroNotaFiscal);
        arma.setNumeroRegistro(this.numeroRegistro);
        arma.setObservacoes(this.observacoes);
    }

    /**
     * Cria DTO a partir de entidade existente (para edicao).
     */
    public static ArmaCriacaoDTO fromEntity(Arma arma) {
        if (arma == null) return null;

        return ArmaCriacaoDTO.builder()
                .id(arma.getId())
                .numeroSerie(arma.getNumeroSerie())
                .numeroPatrimonio(arma.getNumeroPatrimonio())
                .modelo(arma.getModelo())
                .fabricante(arma.getFabricante())
                .calibre(arma.getCalibre())
                .calibreEspecifico(arma.getCalibreEspecifico())
                .status(arma.getStatus())
                .ativo(arma.getAtivo())
                .dataAquisicao(arma.getDataAquisicao())
                .dataRegistro(arma.getDataRegistro())
                .validadeRegistro(arma.getValidadeRegistro())
                .numeroNotaFiscal(arma.getNumeroNotaFiscal())
                .numeroRegistro(arma.getNumeroRegistro())
                .observacoes(arma.getObservacoes())
                .build();
    }

    // === Metodos Auxiliares ===

    public boolean isNovo() {
        return id == null;
    }

    public boolean isEdicao() {
        return id != null;
    }
}
