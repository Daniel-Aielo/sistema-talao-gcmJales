package com.demo.MVPGCM.dto;

import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO resumido para listagens de viaturas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ViaturaResumoDTO {

    private Long id;
    private String prefixo;
    private String placa;
    private String modelo;
    private String marca;
    private Integer anoFabricacao;
    private Integer anoModelo;
    private String statusDescricao;
    private Integer kmAtual;
    private Boolean ativo;
    private Boolean temAlertas;
    private Integer contadorAlertas;

    public static ViaturaResumoDTO fromEntity(Viatura viatura) {
        if (viatura == null) return null;

        return ViaturaResumoDTO.builder()
                .id(viatura.getId())
                .prefixo(viatura.getPrefixo())
                .placa(viatura.getPlaca())
                .modelo(viatura.getModelo())
                .marca(viatura.getMarca())
                .anoFabricacao(viatura.getAnoFabricacao())
                .anoModelo(viatura.getAnoModelo())
                .statusDescricao(viatura.getStatus() != null ? viatura.getStatus().getDescricao() : null)
                .kmAtual(viatura.getKmAtual())
                .ativo(viatura.getAtivo())
                .temAlertas(viatura.temAlerta())
                .contadorAlertas(viatura.getContadorAlertas())
                .build();
    }

    public String getPrefixoPlaca() {
        return prefixo + " - " + placa;
    }

    public String getDescricaoCompleta() {
        return prefixo + " (" + placa + ") - " + marca + " " + modelo;
    }
}
