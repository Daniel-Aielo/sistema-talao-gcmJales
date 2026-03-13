package com.demo.MVPGCM.modules.talao.dto;

import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.talao.model.Talao;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DTO resumido para listagens de taloes.
 * Evita expor entidades completas e reduz trafego de dados.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalaoResumoDTO {

    private Long id;
    private String numero;
    private String statusDescricao;
    private String statusCor;
    private LocalDateTime dataHoraAbertura;
    private LocalDateTime dataHoraFechamento;
    private String naturezaCodigo;
    private String naturezaNome;
    private String naturezaCorTexto;
    private String naturezaCorFundo;
    private String grupoNome;
    private String local;
    private String viaturaPrefixo;
    private String viaturaPlaca;
    private Integer kmInicial;
    private Integer kmFinal;
    private String operadorNome;
    private String gcmSolicitanteNome;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static TalaoResumoDTO fromEntity(Talao talao) {
        if (talao == null) return null;

        TalaoResumoDTOBuilder builder = TalaoResumoDTO.builder()
                .id(talao.getId())
                .numero(talao.getNumero())
                .dataHoraAbertura(talao.getDataHoraAbertura())
                .dataHoraFechamento(talao.getDataHoraFechamento())
                .local(talao.getLocal())
                .kmInicial(talao.getKmInicial())
                .kmFinal(talao.getKmFinal());

        if (talao.getStatus() != null) {
            builder.statusDescricao(talao.getStatus().name())
                   .statusCor(talao.getStatus() == StatusTalao.ABERTO ? "warning" : "success");
        }

        if (talao.getNatureza() != null) {
            builder.naturezaCodigo(talao.getNatureza().getCodigo())
                   .naturezaNome(talao.getNatureza().getNome())
                   .naturezaCorTexto(talao.getNatureza().getCorTexto())
                   .naturezaCorFundo(talao.getNatureza().getCorFundo());

            if (talao.getNatureza().getGrupo() != null) {
                builder.grupoNome(talao.getNatureza().getGrupo().getNome());
            }
        }

        if (talao.getViatura() != null) {
            builder.viaturaPrefixo(talao.getViatura().getPrefixo())
                   .viaturaPlaca(talao.getViatura().getPlaca());
        }

        if (talao.getOperador() != null) {
            builder.operadorNome(talao.getOperador().getNome());
        }

        if (talao.getGcmSolicitante() != null) {
            builder.gcmSolicitanteNome(talao.getGcmSolicitante().getNome());
        }

        return builder.build();
    }

    public String getDataHoraAberturaFormatada() {
        return dataHoraAbertura != null ? dataHoraAbertura.format(FORMATTER) : "-";
    }

    public String getDataHoraFechamentoFormatada() {
        return dataHoraFechamento != null ? dataHoraFechamento.format(FORMATTER) : "-";
    }

    public Integer getKmRodados() {
        if (kmInicial != null && kmFinal != null && kmFinal >= kmInicial) {
            return kmFinal - kmInicial;
        }
        return null;
    }
}
