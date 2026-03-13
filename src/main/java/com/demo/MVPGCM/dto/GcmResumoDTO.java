package com.demo.MVPGCM.dto;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO resumido para listagens de GCMs.
 * Usado em selects e listagens simples.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GcmResumoDTO {

    private Long id;
    private String matricula;
    private String nome;
    private String postoDescricao;
    private String postoAbreviacao;
    private String situacaoDescricao;
    private String lotacao;
    private Boolean ativo;
    private Boolean temFoto;
    private Boolean possuiPorteArma;
    private Boolean aptoServicoArmado;
    private String cnhCategoria;
    private Integer contadorAlertas;
    private Boolean temAlertas;

    public static GcmResumoDTO fromEntity(Gcm gcm) {
        if (gcm == null) return null;

        return GcmResumoDTO.builder()
                .id(gcm.getId())
                .matricula(gcm.getMatricula())
                .nome(gcm.getNome())
                .postoDescricao(gcm.getPosto() != null ? gcm.getPosto().getDescricao() : null)
                .postoAbreviacao(gcm.getPostoAbreviado())
                .situacaoDescricao(gcm.getSituacao() != null ? gcm.getSituacao().getDescricao() : null)
                .lotacao(gcm.getLotacao())
                .ativo(gcm.getAtivo())
                .temFoto(gcm.temFoto())
                .possuiPorteArma(gcm.getPossuiPorteArma())
                .aptoServicoArmado(gcm.getAptoServicoArmado())
                .cnhCategoria(gcm.getCnhCategoria())
                .contadorAlertas(gcm.contarAlertas())
                .temAlertas(gcm.temAlerta())
                .build();
    }

    public String getNomeCompleto() {
        if (postoAbreviacao != null && !postoAbreviacao.isEmpty()) {
            return postoAbreviacao + " " + nome;
        }
        return nome;
    }

    public String getMatriculaNome() {
        return matricula + " - " + nome;
    }
}
