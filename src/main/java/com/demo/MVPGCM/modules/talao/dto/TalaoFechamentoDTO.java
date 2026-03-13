package com.demo.MVPGCM.modules.talao.dto;
import com.demo.MVPGCM.modules.talao.model.Talao;

import com.demo.MVPGCM.modules.talao.model.ClassificacaoTalao;
import com.demo.MVPGCM.modules.corregedoria.model.TipoResultado;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para fechamento de taloes.
 * Contem campos obrigatorios para finalizar um talao.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalaoFechamentoDTO {

    @NotNull(message = "ID e obrigatorio")
    private Long id;

    @NotNull(message = "KM Final e obrigatorio")
    @Min(value = 0, message = "KM Final deve ser positivo")
    @Max(value = 9999999, message = "KM Final invalido")
    private Integer kmFinal;

    @NotNull(message = "Classificacao e obrigatoria")
    private ClassificacaoTalao classificacao;

    @NotNull(message = "Tipo de resultado e obrigatorio")
    private TipoResultado tipoResultado;

    @NotBlank(message = "Narrativa e obrigatoria")
    @Size(min = 10, max = 5000, message = "Narrativa deve ter entre 10 e 5000 caracteres")
    private String narrativa;

    @Size(max = 200, message = "Encaminhamento deve ter no maximo 200 caracteres")
    private String encaminhamento;

    @Size(max = 2000, message = "Observacoes deve ter no maximo 2000 caracteres")
    private String observacoes;
}
