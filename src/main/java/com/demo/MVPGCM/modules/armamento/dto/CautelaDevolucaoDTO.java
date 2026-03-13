package com.demo.MVPGCM.modules.armamento.dto;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.Municao;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para registro de devolucao de cautela.
 * Usado no fluxo de devolucao de arma e municao.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CautelaDevolucaoDTO {

    // === Identificacao da Cautela ===

    @NotNull(message = "ID da cautela e obrigatorio")
    private Long cautelaId;

    // === Devolucao ===

    private LocalDateTime dataDevolucao;

    // === Municao Devolvida ===

    @Min(value = 0, message = "Quantidade de municao devolvida nao pode ser negativa")
    private Integer municaoDevolvida;

    // === Observacoes ===

    @Size(max = 500, message = "Observacoes deve ter no maximo 500 caracteres")
    private String observacoesDevolucao;

    // === Codigo de Confirmacao ===

    @Size(max = 20, message = "Codigo de confirmacao invalido")
    private String codigoConfirmacao;

    // === Campos auxiliares para exibicao no form ===

    private String armaIdentificacao;
    private String gcmNome;
    private Integer municaoEntregue;
    private LocalDateTime dataSaida;
    private String motivo;

    /**
     * Cria DTO de devolucao a partir de dados da cautela.
     */
    public static CautelaDevolucaoDTO fromCautela(Long cautelaId, String armaIdentificacao,
                                                   String gcmNome, Integer municaoEntregue,
                                                   LocalDateTime dataSaida, String motivo) {
        return CautelaDevolucaoDTO.builder()
                .cautelaId(cautelaId)
                .armaIdentificacao(armaIdentificacao)
                .gcmNome(gcmNome)
                .municaoEntregue(municaoEntregue)
                .dataSaida(dataSaida)
                .motivo(motivo)
                .dataDevolucao(LocalDateTime.now())
                .municaoDevolvida(municaoEntregue) // valor padrao: mesma quantidade entregue
                .build();
    }

    /**
     * Calcula quantidade de municao consumida.
     */
    public Integer getMunicaoConsumida() {
        if (municaoEntregue == null || municaoEntregue == 0) return 0;
        if (municaoDevolvida == null) return municaoEntregue;
        return municaoEntregue - municaoDevolvida;
    }

    /**
     * Verifica se houve consumo de municao.
     */
    public boolean houveConsumoMunicao() {
        Integer consumida = getMunicaoConsumida();
        return consumida != null && consumida > 0;
    }

    /**
     * Verifica se a quantidade devolvida eh valida.
     */
    public boolean isMunicaoDevolvidaValida() {
        if (municaoEntregue == null || municaoEntregue == 0) return true;
        if (municaoDevolvida == null) return true;
        return municaoDevolvida >= 0 && municaoDevolvida <= municaoEntregue;
    }

    /**
     * Retorna percentual de municao devolvida.
     */
    public int getPercentualDevolvido() {
        if (municaoEntregue == null || municaoEntregue == 0) return 100;
        if (municaoDevolvida == null) return 0;
        return (int) ((municaoDevolvida * 100.0) / municaoEntregue);
    }
}
