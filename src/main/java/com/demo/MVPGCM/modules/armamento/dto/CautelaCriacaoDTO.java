package com.demo.MVPGCM.modules.armamento.dto;
import com.demo.MVPGCM.modules.armamento.model.Municao;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.StatusCautela;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para criacao e edicao de cautelas de armas.
 * Contem validacoes Jakarta para garantir integridade dos dados.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CautelaCriacaoDTO {

    // === Identificacao (para edicao) ===
    private Long id;

    // === Arma e GCM (obrigatorios) ===

    @NotNull(message = "Selecione uma arma")
    private Long armaId;

    @NotNull(message = "Selecione um GCM")
    private Long gcmId;

    // === Datas ===

    @NotNull(message = "Data/hora de saida e obrigatoria")
    private LocalDateTime dataSaida;

    private LocalDateTime dataPrevistaDevolucao;

    // === Municao (opcional) ===

    @Min(value = 0, message = "Quantidade de municao nao pode ser negativa")
    @Max(value = 1000, message = "Quantidade de municao invalida")
    private Integer municaoQuantidade;

    private Long loteMunicaoId;

    // === Motivo e Observacoes ===

    @Size(max = 200, message = "Motivo deve ter no maximo 200 caracteres")
    private String motivo;

    @Size(max = 500, message = "Observacoes deve ter no maximo 500 caracteres")
    private String observacoesSaida;

    // === Campos auxiliares para exibicao no form ===
    // (preenchidos quando vem de uma entidade existente)

    private String armaIdentificacao;
    private String gcmNome;
    private String codigoConfirmacao;
    private StatusCautela status;

    /**
     * Verifica se eh uma edicao (possui ID).
     */
    public boolean isEdicao() {
        return id != null;
    }

    /**
     * Verifica se tem municao informada.
     */
    public boolean temMunicao() {
        return municaoQuantidade != null && municaoQuantidade > 0;
    }

    /**
     * Converte DTO para nova entidade CautelaArma.
     * IMPORTANTE: Arma, GCM e Usuario (entreguePor) devem ser setados no Service.
     */
    public CautelaArma toEntity() {
        CautelaArma cautela = new CautelaArma();
        cautela.setDataSaida(dataSaida != null ? dataSaida : LocalDateTime.now());
        cautela.setDataPrevistaDevolucao(dataPrevistaDevolucao);
        cautela.setMunicaoQuantidade(municaoQuantidade);
        cautela.setMotivo(motivo);
        cautela.setObservacoesSaida(observacoesSaida);
        cautela.setStatus(StatusCautela.ATIVA);
        return cautela;
    }

    /**
     * Atualiza entidade existente com dados do DTO.
     * Apenas campos editaveis sao atualizados.
     */
    public void updateEntity(CautelaArma cautela) {
        // Apenas alguns campos podem ser alterados em cautela ativa
        if (dataPrevistaDevolucao != null) {
            cautela.setDataPrevistaDevolucao(dataPrevistaDevolucao);
        }
        if (motivo != null) {
            cautela.setMotivo(motivo);
        }
        if (observacoesSaida != null) {
            cautela.setObservacoesSaida(observacoesSaida);
        }
    }

    /**
     * Cria DTO a partir de entidade existente (para edicao).
     */
    public static CautelaCriacaoDTO fromEntity(CautelaArma cautela) {
        if (cautela == null) return null;

        CautelaCriacaoDTOBuilder builder = CautelaCriacaoDTO.builder()
                .id(cautela.getId())
                .dataSaida(cautela.getDataSaida())
                .dataPrevistaDevolucao(cautela.getDataPrevistaDevolucao())
                .municaoQuantidade(cautela.getMunicaoQuantidade())
                .motivo(cautela.getMotivo())
                .observacoesSaida(cautela.getObservacoesSaida())
                .codigoConfirmacao(cautela.getCodigoConfirmacao())
                .status(cautela.getStatus());

        // Arma
        if (cautela.getArma() != null) {
            builder.armaId(cautela.getArma().getId())
                   .armaIdentificacao(cautela.getArma().getIdentificacao());
        }

        // GCM
        if (cautela.getGcm() != null) {
            builder.gcmId(cautela.getGcm().getId())
                   .gcmNome(cautela.getGcm().getNomeCompleto());
        }

        // Lote de municao
        if (cautela.getLoteMunicao() != null) {
            builder.loteMunicaoId(cautela.getLoteMunicao().getId());
        }

        return builder.build();
    }

    /**
     * Cria DTO vazio com valores padrao para nova cautela.
     */
    public static CautelaCriacaoDTO novoDTO() {
        return CautelaCriacaoDTO.builder()
                .dataSaida(LocalDateTime.now())
                .build();
    }

    // === Validacoes customizadas (para uso no Service) ===

    /**
     * Valida se a data prevista de devolucao eh futura.
     */
    public boolean isDataPrevistaDevolucaoValida() {
        if (dataPrevistaDevolucao == null) return true;
        return dataPrevistaDevolucao.isAfter(LocalDateTime.now());
    }

    /**
     * Valida se a data de saida nao eh futura.
     */
    public boolean isDataSaidaValida() {
        if (dataSaida == null) return false;
        return !dataSaida.isAfter(LocalDateTime.now().plusMinutes(5)); // tolerancia de 5 min
    }
}
