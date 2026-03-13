package com.demo.MVPGCM.modules.armamento.dto;

import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * DTO resumido para listagens de armas.
 * Nao inclui dados pesados como foto.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArmaResumoDTO {

    private Long id;
    private String modelo;
    private String fabricante;
    private String numeroSerie;
    private String numeroPatrimonio;

    // Calibre
    private CalibreArma calibre;
    private String calibreDescricao;
    private String calibreBadge;
    private String calibreEspecifico;

    // Status
    private StatusArma status;
    private String statusDescricao;
    private String statusBadge;
    private String statusIcone;

    // Flags
    private boolean temFoto;
    private boolean ativo;
    private boolean registroVencido;
    private boolean registroProximoVencer;
    private boolean disponivelCautela;

    // Datas
    private LocalDate validadeRegistro;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static ArmaResumoDTO fromEntity(Arma arma) {
        if (arma == null) return null;

        ArmaResumoDTOBuilder builder = ArmaResumoDTO.builder()
                .id(arma.getId())
                .modelo(arma.getModelo())
                .fabricante(arma.getFabricante())
                .numeroSerie(arma.getNumeroSerie())
                .numeroPatrimonio(arma.getNumeroPatrimonio())
                .temFoto(arma.temFoto())
                .ativo(arma.getAtivo() != null && arma.getAtivo())
                .validadeRegistro(arma.getValidadeRegistro())
                .registroVencido(arma.isRegistroVencido())
                .registroProximoVencer(arma.isRegistroProximoVencer())
                .disponivelCautela(arma.isDisponivelCautela());

        // Calibre
        if (arma.getCalibre() != null) {
            builder.calibre(arma.getCalibre())
                   .calibreDescricao(arma.getCalibreDescricao())
                   .calibreBadge(arma.getCalibre().getBadge())
                   .calibreEspecifico(arma.getCalibreEspecifico());
        }

        // Status
        StatusArma status = arma.getStatus();
        if (status != null) {
            builder.status(status)
                   .statusDescricao(status.getDescricao())
                   .statusBadge(status.getBadge())
                   .statusIcone(status.getIcone());
        }

        return builder.build();
    }

    // === Metodos de Formatacao ===

    public String getValidadeRegistroFormatada() {
        return validadeRegistro != null ? validadeRegistro.format(DATE_FORMATTER) : "-";
    }

    public String getIdentificacao() {
        return modelo + " - " + numeroSerie;
    }

    public boolean temAlerta() {
        return registroVencido || registroProximoVencer;
    }

    public String getAlertaTexto() {
        if (registroVencido) return "Registro Vencido";
        if (registroProximoVencer) return "Registro Vencendo";
        return null;
    }

    public String getAlertaBadge() {
        if (registroVencido) return "danger";
        if (registroProximoVencer) return "warning";
        return null;
    }
}
