package com.demo.MVPGCM.modules.armamento.dto;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.Municao;
import com.demo.MVPGCM.model.Alerta;

import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.model.StatusCautela;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * DTO resumido para listagens de cautelas.
 * Inclui dados essenciais da arma, GCM e status.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CautelaResumoDTO {

    // === Identificacao ===
    private Long id;
    private String codigoConfirmacao;

    // === Arma ===
    private Long armaId;
    private String armaModelo;
    private String armaNumeroSerie;
    private String armaIdentificacao;
    private String armaCalibre;

    // === GCM ===
    private Long gcmId;
    private String gcmNome;
    private String gcmMatricula;
    private String gcmPosto;

    // === Status ===
    private StatusCautela status;
    private String statusDescricao;
    private String statusBadge;
    private String statusIcone;

    // === Datas ===
    private LocalDateTime dataSaida;
    private LocalDateTime dataDevolucao;
    private LocalDateTime dataPrevistaDevolucao;

    // === Municao ===
    private Integer municaoQuantidade;
    private Integer municaoDevolvida;
    private Integer municaoConsumida;

    // === Flags ===
    private boolean ativa;
    private boolean atrasada;
    private boolean temMunicaoPendente;
    private boolean confirmadaGcm;

    // === Responsaveis (nome apenas) ===
    private String entreguePorNome;
    private String recebidoPorNome;

    // === Motivo ===
    private String motivo;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Converte entidade CautelaArma para DTO resumido.
     */
    public static CautelaResumoDTO fromEntity(CautelaArma cautela) {
        if (cautela == null) return null;

        CautelaResumoDTOBuilder builder = CautelaResumoDTO.builder()
                .id(cautela.getId())
                .codigoConfirmacao(cautela.getCodigoConfirmacao())
                .dataSaida(cautela.getDataSaida())
                .dataDevolucao(cautela.getDataDevolucao())
                .dataPrevistaDevolucao(cautela.getDataPrevistaDevolucao())
                .municaoQuantidade(cautela.getMunicaoQuantidade())
                .municaoDevolvida(cautela.getMunicaoDevolvida())
                .municaoConsumida(cautela.getMunicaoConsumida())
                .ativa(cautela.isAtiva())
                .atrasada(cautela.isAtrasada())
                .temMunicaoPendente(cautela.temMunicaoPendente())
                .confirmadaGcm(cautela.getConfirmadoGcm() != null && cautela.getConfirmadoGcm())
                .motivo(cautela.getMotivo());

        // Arma
        if (cautela.getArma() != null) {
            builder.armaId(cautela.getArma().getId())
                   .armaModelo(cautela.getArma().getModelo())
                   .armaNumeroSerie(cautela.getArma().getNumeroSerie())
                   .armaIdentificacao(cautela.getArma().getIdentificacao())
                   .armaCalibre(cautela.getArma().getCalibreDescricao());
        }

        // GCM
        if (cautela.getGcm() != null) {
            builder.gcmId(cautela.getGcm().getId())
                   .gcmNome(cautela.getGcm().getNomeCompleto())
                   .gcmMatricula(cautela.getGcm().getMatricula())
                   .gcmPosto(cautela.getGcm().getPosto() != null ? cautela.getGcm().getPosto().getDescricao() : null);
        }

        // Status
        StatusCautela status = cautela.getStatus();
        if (status != null) {
            builder.status(status)
                   .statusDescricao(status.getDescricao())
                   .statusBadge(status.getBadge())
                   .statusIcone(status.getIcone());
        }

        // Responsaveis
        if (cautela.getEntreguePor() != null) {
            builder.entreguePorNome(cautela.getEntreguePor().getNome());
        }
        if (cautela.getRecebidoPor() != null) {
            builder.recebidoPorNome(cautela.getRecebidoPor().getNome());
        }

        return builder.build();
    }

    // === Metodos de Formatacao ===

    /**
     * Retorna data/hora de saida formatada.
     */
    public String getDataSaidaFormatada() {
        return dataSaida != null ? dataSaida.format(DATE_TIME_FORMATTER) : "-";
    }

    /**
     * Retorna data/hora de devolucao formatada.
     */
    public String getDataDevolucaoFormatada() {
        return dataDevolucao != null ? dataDevolucao.format(DATE_TIME_FORMATTER) : "-";
    }

    /**
     * Retorna data prevista de devolucao formatada.
     */
    public String getDataPrevistaDevolucaoFormatada() {
        return dataPrevistaDevolucao != null ? dataPrevistaDevolucao.format(DATE_TIME_FORMATTER) : "-";
    }

    /**
     * Retorna apenas a data de saida formatada (sem hora).
     */
    public String getDataSaidaCurtaFormatada() {
        return dataSaida != null ? dataSaida.format(DATE_FORMATTER) : "-";
    }

    /**
     * Calcula horas em cautela.
     */
    public long getHorasEmCautela() {
        if (dataSaida == null) return 0;
        LocalDateTime fim = dataDevolucao != null ? dataDevolucao : LocalDateTime.now();
        return ChronoUnit.HOURS.between(dataSaida, fim);
    }

    /**
     * Retorna tempo em cautela formatado de forma legivel.
     */
    public String getTempoFormatado() {
        long horas = getHorasEmCautela();

        if (horas < 24) {
            return horas + "h";
        }

        long dias = horas / 24;
        long horasRestantes = horas % 24;

        if (horasRestantes == 0) {
            return dias + "d";
        }
        return dias + "d " + horasRestantes + "h";
    }

    /**
     * Retorna resumo da cautela (arma + GCM).
     */
    public String getResumo() {
        String armaInfo = armaIdentificacao != null ? armaIdentificacao : "Arma";
        String gcmInfo = gcmNome != null ? gcmNome : "GCM";
        return armaInfo + " para " + gcmInfo;
    }

    /**
     * Retorna resumo curto para tabelas.
     */
    public String getResumoCurto() {
        String armaInfo = armaModelo != null ? armaModelo : "Arma";
        String gcmInfo = gcmNome != null ? extrairPrimeiroNome(gcmNome) : "GCM";
        return armaInfo + " - " + gcmInfo;
    }

    private String extrairPrimeiroNome(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.isBlank()) return "";
        String[] partes = nomeCompleto.trim().split("\\s+");
        return partes[0];
    }

    // === Metodos de Alerta ===

    /**
     * Verifica se a cautela possui algum alerta.
     */
    public boolean temAlerta() {
        return atrasada || (ativa && temMunicaoPendente);
    }

    /**
     * Retorna texto de alerta, se houver.
     */
    public String getAlertaTexto() {
        if (atrasada) return "Devolucao Atrasada";
        if (ativa && temMunicaoPendente) return "Municao Pendente";
        return null;
    }

    /**
     * Retorna classe de badge para alerta.
     */
    public String getAlertaBadge() {
        if (atrasada) return "danger";
        if (ativa && temMunicaoPendente) return "warning";
        return null;
    }

    /**
     * Retorna icone para alerta.
     */
    public String getAlertaIcone() {
        if (atrasada) return "fa-exclamation-triangle";
        if (ativa && temMunicaoPendente) return "fa-exclamation-circle";
        return null;
    }

    // === Metodos de Municao ===

    /**
     * Retorna texto formatado da municao (quantidade/devolvida).
     */
    public String getMunicaoFormatada() {
        if (municaoQuantidade == null || municaoQuantidade == 0) {
            return "Sem municao";
        }

        if (status != null && status.isFinalizada() && municaoDevolvida != null) {
            return municaoDevolvida + "/" + municaoQuantidade;
        }

        return municaoQuantidade + " proj.";
    }

    /**
     * Verifica se houve consumo de municao.
     */
    public boolean houveConsumoMunicao() {
        return municaoConsumida != null && municaoConsumida > 0;
    }

    // === Metodos de Status ===

    /**
     * Verifica se pode registrar devolucao.
     */
    public boolean podeDevolver() {
        return status != null && status.podeDevolver();
    }

    /**
     * Verifica se pode cancelar.
     */
    public boolean podeCancelar() {
        return status != null && status.podeCancelar();
    }

    /**
     * Verifica se a cautela foi finalizada.
     */
    public boolean isFinalizada() {
        return status != null && status.isFinalizada();
    }
}
