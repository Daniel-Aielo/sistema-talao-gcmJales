package com.demo.MVPGCM.modules.armamento.dto;
import com.demo.MVPGCM.modules.frota.model.Manutencao;

import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * DTO completo para visualizacao detalhada de uma arma.
 * Inclui dados de auditoria e estatisticas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArmaDetalheDTO {

    // === Identificacao ===
    private Long id;
    private String numeroSerie;
    private String numeroPatrimonio;
    private String modelo;
    private String fabricante;

    // === Calibre ===
    private CalibreArma calibre;
    private String calibreDescricao;
    private String calibreBadge;
    private String calibreEspecifico;
    private String tipoArma;

    // === Status ===
    private StatusArma status;
    private String statusDescricao;
    private String statusBadge;
    private String statusIcone;
    private boolean ativo;

    // === Documentacao ===
    private LocalDate dataAquisicao;
    private String numeroNotaFiscal;
    private String numeroRegistro;
    private LocalDate dataRegistro;
    private LocalDate validadeRegistro;

    // === Alertas ===
    private boolean registroVencido;
    private boolean registroProximoVencer;
    private long diasParaVencimento;

    // === Foto ===
    private boolean temFoto;

    // === Observacoes ===
    private String observacoes;

    // === Auditoria ===
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    // === Estatisticas (preenchidas pelo service) ===
    private int totalCautelas;
    private int totalManutencoes;
    private int cautelasAtivas;
    private int manutencoesEmAndamento;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static ArmaDetalheDTO fromEntity(Arma arma) {
        if (arma == null) return null;

        ArmaDetalheDTOBuilder builder = ArmaDetalheDTO.builder()
                .id(arma.getId())
                .numeroSerie(arma.getNumeroSerie())
                .numeroPatrimonio(arma.getNumeroPatrimonio())
                .modelo(arma.getModelo())
                .fabricante(arma.getFabricante())
                .calibreEspecifico(arma.getCalibreEspecifico())
                .ativo(arma.getAtivo() != null && arma.getAtivo())
                .dataAquisicao(arma.getDataAquisicao())
                .numeroNotaFiscal(arma.getNumeroNotaFiscal())
                .numeroRegistro(arma.getNumeroRegistro())
                .dataRegistro(arma.getDataRegistro())
                .validadeRegistro(arma.getValidadeRegistro())
                .registroVencido(arma.isRegistroVencido())
                .registroProximoVencer(arma.isRegistroProximoVencer())
                .temFoto(arma.temFoto())
                .observacoes(arma.getObservacoes())
                .createdAt(arma.getCreatedAt())
                .updatedAt(arma.getUpdatedAt())
                .createdBy(arma.getCreatedBy())
                .updatedBy(arma.getUpdatedBy());

        // Calibre
        if (arma.getCalibre() != null) {
            builder.calibre(arma.getCalibre())
                   .calibreDescricao(arma.getCalibreDescricao())
                   .calibreBadge(arma.getCalibre().getBadge())
                   .tipoArma(arma.getCalibre().getTipoArma());
        }

        // Status
        StatusArma status = arma.getStatus();
        if (status != null) {
            builder.status(status)
                   .statusDescricao(status.getDescricao())
                   .statusBadge(status.getBadge())
                   .statusIcone(status.getIcone());
        }

        // Calcular dias para vencimento
        if (arma.getValidadeRegistro() != null) {
            long dias = ChronoUnit.DAYS.between(LocalDate.now(), arma.getValidadeRegistro());
            builder.diasParaVencimento(dias);
        }

        // Estatisticas basicas (podem ser preenchidas depois pelo service)
        if (arma.getCautelas() != null) {
            builder.totalCautelas(arma.getCautelas().size());
        }
        if (arma.getManutencoes() != null) {
            builder.totalManutencoes(arma.getManutencoes().size());
        }

        return builder.build();
    }

    // === Metodos de Formatacao ===

    public String getDataAquisicaoFormatada() {
        return dataAquisicao != null ? dataAquisicao.format(DATE_FORMATTER) : "-";
    }

    public String getDataRegistroFormatada() {
        return dataRegistro != null ? dataRegistro.format(DATE_FORMATTER) : "-";
    }

    public String getValidadeRegistroFormatada() {
        return validadeRegistro != null ? validadeRegistro.format(DATE_FORMATTER) : "-";
    }

    public String getCreatedAtFormatado() {
        return createdAt != null ? createdAt.format(DATETIME_FORMATTER) : "-";
    }

    public String getUpdatedAtFormatado() {
        return updatedAt != null ? updatedAt.format(DATETIME_FORMATTER) : "-";
    }

    public String getIdentificacao() {
        return modelo + " - " + numeroSerie;
    }

    // === Metodos de Status ===

    public boolean temAlerta() {
        return registroVencido || registroProximoVencer;
    }

    public String getAlertaTexto() {
        if (registroVencido) {
            return "Registro vencido ha " + Math.abs(diasParaVencimento) + " dia(s)";
        }
        if (registroProximoVencer) {
            return "Registro vence em " + diasParaVencimento + " dia(s)";
        }
        return null;
    }

    public String getAlertaBadge() {
        if (registroVencido) return "danger";
        if (registroProximoVencer) return "warning";
        return null;
    }

    public boolean isDisponivelCautela() {
        return ativo && status == StatusArma.OPERACIONAL;
    }

    public boolean isCautelada() {
        return status == StatusArma.CAUTELADA;
    }

    public boolean isEmManutencao() {
        return status == StatusArma.MANUTENCAO;
    }
}
