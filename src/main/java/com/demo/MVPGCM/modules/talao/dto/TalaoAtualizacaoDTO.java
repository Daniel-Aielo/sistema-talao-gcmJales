package com.demo.MVPGCM.modules.talao.dto;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Natureza;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para atualizacao de taloes existentes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalaoAtualizacaoDTO {

    @NotNull(message = "ID e obrigatorio")
    private Long id;

    @NotNull(message = "Natureza e obrigatoria")
    private Long naturezaId;

    @NotNull(message = "Viatura e obrigatoria")
    private Long viaturaId;

    @NotNull(message = "GCM Solicitante e obrigatorio")
    private Long gcmSolicitanteId;

    @NotBlank(message = "Local e obrigatorio")
    @Size(min = 3, max = 500, message = "Local deve ter entre 3 e 500 caracteres")
    private String local;

    @NotNull(message = "KM Inicial e obrigatorio")
    @Min(value = 0, message = "KM Inicial deve ser positivo")
    @Max(value = 9999999, message = "KM Inicial invalido")
    private Integer kmInicial;

    @Size(max = 2000, message = "Observacoes deve ter no maximo 2000 caracteres")
    private String observacoes;

    @DecimalMin(value = "-90.0", message = "Latitude invalida")
    @DecimalMax(value = "90.0", message = "Latitude invalida")
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "Longitude invalida")
    @DecimalMax(value = "180.0", message = "Longitude invalida")
    private Double longitude;
}
