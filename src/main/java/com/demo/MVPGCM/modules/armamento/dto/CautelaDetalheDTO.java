package com.demo.MVPGCM.modules.armamento.dto;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.Municao;

import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.model.StatusCautela;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO detalhado para visualizacao completa de uma cautela.
 * Inclui todos os dados da cautela, arma, GCM, responsaveis e auditoria.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CautelaDetalheDTO {

    // === Identificacao ===
    private Long id;
    private String codigoConfirmacao;

    // === Arma (dados completos) ===
    private Long armaId;
    private String armaModelo;
    private String armaFabricante;
    private String armaNumeroSerie;
    private String armaNumeroPatrimonio;
    private String armaIdentificacao;
    private String armaCalibre;
    private String armaStatus;

    // === GCM (dados completos) ===
    private Long gcmId;
    private String gcmNome;
    private String gcmMatricula;
    private String gcmPosto;
    private String gcmLotacao;
    private String gcmTelefone;

    // === Status ===
    private StatusCautela status;
    private String statusDescricao;
    private String statusBadge;
    private String statusIcone;

    // === Datas ===
    private LocalDateTime dataSaida;
    private LocalDateTime dataDevolucao;
    private LocalDateTime dataPrevistaDevolucao;

    // === Confirmacoes ===
    private Boolean confirmadoGcm;
    private LocalDateTime dataConfirmacaoGcm;
    private Boolean confirmadoDevolucao;
    private LocalDateTime dataConfirmacaoDevolucao;

    // === Municao ===
    private Integer municaoQuantidade;
    private Integer municaoDevolvida;
    private Integer municaoConsumida;
    private Long loteMunicaoId;
    private String loteMunicaoIdentificacao;
    private String loteMunicaoCalibre;

    // === Responsaveis ===
    private Long entreguePorId;
    private String entreguePorNome;
    private String entreguePorLogin;

    private Long recebidoPorId;
    private String recebidoPorNome;
    private String recebidoPorLogin;

    // === Motivo e Observacoes ===
    private String motivo;
    private String observacoesSaida;
    private String observacoesDevolucao;

    // === Flags ===
    private boolean ativa;
    private boolean atrasada;
    private boolean temMunicaoPendente;

    // === Auditoria ===
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;

    // === Timeline de Eventos ===
    @Builder.Default
    private List<EventoTimeline> timeline = new ArrayList<>();

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Converte entidade CautelaArma para DTO detalhado.
     */
    public static CautelaDetalheDTO fromEntity(CautelaArma cautela) {
        if (cautela == null) return null;

        CautelaDetalheDTOBuilder builder = CautelaDetalheDTO.builder()
                .id(cautela.getId())
                .codigoConfirmacao(cautela.getCodigoConfirmacao())
                .dataSaida(cautela.getDataSaida())
                .dataDevolucao(cautela.getDataDevolucao())
                .dataPrevistaDevolucao(cautela.getDataPrevistaDevolucao())
                .confirmadoGcm(cautela.getConfirmadoGcm())
                .dataConfirmacaoGcm(cautela.getDataConfirmacaoGcm())
                .confirmadoDevolucao(cautela.getConfirmadoDevolucao())
                .dataConfirmacaoDevolucao(cautela.getDataConfirmacaoDevolucao())
                .municaoQuantidade(cautela.getMunicaoQuantidade())
                .municaoDevolvida(cautela.getMunicaoDevolvida())
                .municaoConsumida(cautela.getMunicaoConsumida())
                .motivo(cautela.getMotivo())
                .observacoesSaida(cautela.getObservacoesSaida())
                .observacoesDevolucao(cautela.getObservacoesDevolucao())
                .ativa(cautela.isAtiva())
                .atrasada(cautela.isAtrasada())
                .temMunicaoPendente(cautela.temMunicaoPendente())
                .createdAt(cautela.getCreatedAt())
                .updatedAt(cautela.getUpdatedAt())
                .createdBy(cautela.getCreatedBy());

        // Arma
        if (cautela.getArma() != null) {
            builder.armaId(cautela.getArma().getId())
                   .armaModelo(cautela.getArma().getModelo())
                   .armaFabricante(cautela.getArma().getFabricante())
                   .armaNumeroSerie(cautela.getArma().getNumeroSerie())
                   .armaNumeroPatrimonio(cautela.getArma().getNumeroPatrimonio())
                   .armaIdentificacao(cautela.getArma().getIdentificacao())
                   .armaCalibre(cautela.getArma().getCalibreDescricao())
                   .armaStatus(cautela.getArma().getStatus() != null ?
                              cautela.getArma().getStatus().getDescricao() : null);
        }

        // GCM
        if (cautela.getGcm() != null) {
            builder.gcmId(cautela.getGcm().getId())
                   .gcmNome(cautela.getGcm().getNomeCompleto())
                   .gcmMatricula(cautela.getGcm().getMatricula())
                   .gcmPosto(cautela.getGcm().getPosto() != null ?
                            cautela.getGcm().getPosto().getDescricao() : null)
                   .gcmLotacao(cautela.getGcm().getLotacao())
                   .gcmTelefone(cautela.getGcm().getTelefone());
        }

        // Status
        StatusCautela status = cautela.getStatus();
        if (status != null) {
            builder.status(status)
                   .statusDescricao(status.getDescricao())
                   .statusBadge(status.getBadge())
                   .statusIcone(status.getIcone());
        }

        // Responsavel pela entrega
        if (cautela.getEntreguePor() != null) {
            builder.entreguePorId(cautela.getEntreguePor().getId())
                   .entreguePorNome(cautela.getEntreguePor().getNome())
                   .entreguePorLogin(cautela.getEntreguePor().getLogin());
        }

        // Responsavel pelo recebimento
        if (cautela.getRecebidoPor() != null) {
            builder.recebidoPorId(cautela.getRecebidoPor().getId())
                   .recebidoPorNome(cautela.getRecebidoPor().getNome())
                   .recebidoPorLogin(cautela.getRecebidoPor().getLogin());
        }

        // Lote de municao
        if (cautela.getLoteMunicao() != null) {
            builder.loteMunicaoId(cautela.getLoteMunicao().getId())
                   .loteMunicaoIdentificacao(cautela.getLoteMunicao().getIdentificacao())
                   .loteMunicaoCalibre(cautela.getLoteMunicao().getMunicao() != null ?
                                      cautela.getLoteMunicao().getMunicao().getCalibreDescricao() : null);
        }

        CautelaDetalheDTO dto = builder.build();
        dto.construirTimeline(cautela);

        return dto;
    }

    /**
     * Constroi a timeline de eventos da cautela.
     */
    private void construirTimeline(CautelaArma cautela) {
        timeline = new ArrayList<>();

        // Evento: Criacao
        if (cautela.getCreatedAt() != null) {
            timeline.add(EventoTimeline.builder()
                    .data(cautela.getCreatedAt())
                    .titulo("Cautela Registrada")
                    .descricao("Registro criado por " + (cautela.getCreatedBy() != null ? cautela.getCreatedBy() : "sistema"))
                    .icone("fa-file-signature")
                    .badge("primary")
                    .build());
        }

        // Evento: Saida
        if (cautela.getDataSaida() != null) {
            String entregue = entreguePorNome != null ? " por " + entreguePorNome : "";
            timeline.add(EventoTimeline.builder()
                    .data(cautela.getDataSaida())
                    .titulo("Arma Entregue")
                    .descricao("Arma entregue ao GCM" + entregue)
                    .icone("fa-hand-holding")
                    .badge("info")
                    .build());
        }

        // Evento: Confirmacao GCM
        if (Boolean.TRUE.equals(cautela.getConfirmadoGcm()) && cautela.getDataConfirmacaoGcm() != null) {
            timeline.add(EventoTimeline.builder()
                    .data(cautela.getDataConfirmacaoGcm())
                    .titulo("Confirmado pelo GCM")
                    .descricao("GCM confirmou o recebimento")
                    .icone("fa-user-check")
                    .badge("success")
                    .build());
        }

        // Evento: Devolucao
        if (cautela.getDataDevolucao() != null) {
            String recebido = recebidoPorNome != null ? " por " + recebidoPorNome : "";
            String municaoInfo = "";
            if (cautela.getMunicaoQuantidade() != null && cautela.getMunicaoQuantidade() > 0) {
                municaoInfo = String.format(". Municao: %d/%d devolvida",
                    cautela.getMunicaoDevolvida() != null ? cautela.getMunicaoDevolvida() : 0,
                    cautela.getMunicaoQuantidade());
            }
            timeline.add(EventoTimeline.builder()
                    .data(cautela.getDataDevolucao())
                    .titulo("Arma Devolvida")
                    .descricao("Arma recebida" + recebido + municaoInfo)
                    .icone("fa-undo")
                    .badge("success")
                    .build());
        }

        // Evento: Confirmacao Devolucao
        if (Boolean.TRUE.equals(cautela.getConfirmadoDevolucao()) && cautela.getDataConfirmacaoDevolucao() != null) {
            timeline.add(EventoTimeline.builder()
                    .data(cautela.getDataConfirmacaoDevolucao())
                    .titulo("Devolucao Confirmada")
                    .descricao("Conferencia concluida")
                    .icone("fa-check-double")
                    .badge("success")
                    .build());
        }

        // Ordenar por data
        timeline.sort((a, b) -> a.getData().compareTo(b.getData()));
    }

    // === Metodos de Formatacao ===

    public String getDataSaidaFormatada() {
        return dataSaida != null ? dataSaida.format(DATE_TIME_FORMATTER) : "-";
    }

    public String getDataDevolucaoFormatada() {
        return dataDevolucao != null ? dataDevolucao.format(DATE_TIME_FORMATTER) : "-";
    }

    public String getDataPrevistaDevolucaoFormatada() {
        return dataPrevistaDevolucao != null ? dataPrevistaDevolucao.format(DATE_TIME_FORMATTER) : "-";
    }

    public String getCreatedAtFormatada() {
        return createdAt != null ? createdAt.format(DATE_TIME_FORMATTER) : "-";
    }

    public String getUpdatedAtFormatada() {
        return updatedAt != null ? updatedAt.format(DATE_TIME_FORMATTER) : "-";
    }

    /**
     * Calcula duracao total da cautela.
     */
    public long getHorasEmCautela() {
        if (dataSaida == null) return 0;
        LocalDateTime fim = dataDevolucao != null ? dataDevolucao : LocalDateTime.now();
        return ChronoUnit.HOURS.between(dataSaida, fim);
    }

    public String getTempoFormatado() {
        long horas = getHorasEmCautela();
        if (horas < 24) return horas + " hora(s)";
        long dias = horas / 24;
        long horasRestantes = horas % 24;
        if (horasRestantes == 0) return dias + " dia(s)";
        return dias + " dia(s) e " + horasRestantes + " hora(s)";
    }

    // === Metodos de Status ===

    public boolean podeDevolver() {
        return status != null && status.podeDevolver();
    }

    public boolean podeCancelar() {
        return status != null && status.podeCancelar();
    }

    public boolean isFinalizada() {
        return status != null && status.isFinalizada();
    }

    public boolean temAlerta() {
        return atrasada || (ativa && temMunicaoPendente);
    }

    public String getAlertaTexto() {
        if (atrasada) return "Devolucao Atrasada";
        if (ativa && temMunicaoPendente) return "Municao Pendente";
        return null;
    }

    public String getAlertaBadge() {
        if (atrasada) return "danger";
        if (ativa && temMunicaoPendente) return "warning";
        return null;
    }

    // === Classe Interna para Timeline ===

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventoTimeline {
        private LocalDateTime data;
        private String titulo;
        private String descricao;
        private String icone;
        private String badge;

        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        public String getDataFormatada() {
            return data != null ? data.format(FORMATTER) : "-";
        }
    }
}
