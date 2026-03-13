package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.StatusTroca;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.demo.MVPGCM.util.DiaUtilUtil;

@Entity
@Table(name = "trocas_plantao")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrocaPlantao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // GCM que solicita a troca (quer folgar neste dia)
    @ManyToOne
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Gcm solicitante;

    // GCM que vai cobrir (vai trabalhar no lugar)
    @ManyToOne
    @JoinColumn(name = "substituto_id", nullable = false)
    private Gcm substituto;

    // Data da troca (mantido para compatibilidade - representa a primeira data)
    @Column(nullable = false)
    private LocalDate data;

    // Lista de datas quando a troca envolve multiplos dias
    @OneToMany(mappedBy = "troca", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TrocaPlantaoItem> itens = new ArrayList<>();

    // Escala onde a troca ocorre
    @ManyToOne
    @JoinColumn(name = "escala_id", nullable = false)
    private Escala escala;

    // Motivo da solicitacao
    @Column(length = 500)
    private String motivo;

    // Status da troca
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTroca status = StatusTroca.PENDENTE;

    // Data/hora da solicitacao
    private LocalDateTime dataSolicitacao;

    // Usuario que criou a solicitacao
    @ManyToOne
    @JoinColumn(name = "criado_por")
    private Usuario criadoPor;

    // Resposta do substituto
    private LocalDateTime dataRespostaSubstituto;

    @Column(length = 255)
    private String observacaoSubstituto;

    // === Campos para aprovacao do inspetor (Mudanca 1 - Fluxo 3 niveis) ===

    // Inspetor que aprovou
    @ManyToOne
    @JoinColumn(name = "aprovado_inspetor_por")
    private Usuario aprovadoInspetorPor;

    @Column(name = "data_aprovacao_inspetor")
    private LocalDateTime dataAprovacaoInspetor;

    @Column(name = "observacao_inspetor", length = 255)
    private String observacaoInspetor;

    // Prazo limite para o Comando aprovar (apos aprovacao do inspetor)
    @Column(name = "data_limite_comando")
    private LocalDate dataLimiteComando;

    // === Aprovacao do Comando (supervisor final) ===

    @ManyToOne
    @JoinColumn(name = "aprovado_por")
    private Usuario aprovadoPor;

    private LocalDateTime dataAprovacao;

    @Column(length = 255)
    private String observacaoAprovador;

    // Prazo limite para aprovacao do supervisor (apos aceite do substituto)
    private LocalDate dataLimiteSupervisor;

    // === Campos para reposicao obrigatoria (Mudanca 3) ===

    // Data em que o solicitante vai repor o plantao (obrigatoria, no mesmo mes)
    @Column(name = "data_reposicao")
    private LocalDate dataReposicao;

    // Indica se a reposicao foi efetivamente cumprida
    @Column(name = "reposicao_efetivada")
    private Boolean reposicaoEfetivada = false;

    @PrePersist
    protected void onCreate() {
        dataSolicitacao = LocalDateTime.now();
    }

    // Metodos utilitarios

    public boolean isPendente() {
        return status == StatusTroca.PENDENTE;
    }

    public boolean isAguardandoAprovacao() {
        return status == StatusTroca.ACEITA_SUBSTITUTO || status == StatusTroca.APROVADA_INSPETOR;
    }

    public boolean isAguardandoInspetor() {
        return status == StatusTroca.ACEITA_SUBSTITUTO;
    }

    public boolean isAguardandoComando() {
        return status == StatusTroca.APROVADA_INSPETOR;
    }

    public boolean isAprovada() {
        return status == StatusTroca.APROVADA;
    }

    public boolean isRejeitada() {
        return status == StatusTroca.REJEITADA_SUBSTITUTO ||
               status == StatusTroca.REJEITADA_INSPETOR ||
               status == StatusTroca.REJEITADA_SUPERVISOR;
    }

    public boolean isCancelada() {
        return status == StatusTroca.CANCELADA;
    }

    public boolean isPodeAceitar() {
        return status == StatusTroca.PENDENTE;
    }

    public boolean isPodeAprovarInspetor() {
        return status == StatusTroca.ACEITA_SUBSTITUTO;
    }

    public boolean isPodeAprovarComando() {
        return status == StatusTroca.APROVADA_INSPETOR;
    }

    public boolean isPodeAprovar() {
        // Mantido para compatibilidade - agora considera ambos os status
        return status == StatusTroca.ACEITA_SUBSTITUTO || status == StatusTroca.APROVADA_INSPETOR;
    }

    public boolean isPodeCancelar() {
        return status == StatusTroca.PENDENTE ||
               status == StatusTroca.ACEITA_SUBSTITUTO ||
               status == StatusTroca.APROVADA_INSPETOR;
    }

    public String getStatusDescricao() {
        return status.getDescricao();
    }

    public String getResumo() {
        if (itens != null && !itens.isEmpty()) {
            return solicitante.getNome() + " -> " + substituto.getNome() + " (" +
                   itens.size() + " dia(s))";
        }
        return solicitante.getNome() + " -> " + substituto.getNome() + " (" +
               data.getDayOfMonth() + "/" + data.getMonthValue() + ")";
    }

    // === Metodos para multiplas datas ===

    /**
     * Retorna true se a troca envolve multiplos dias.
     */
    public boolean isMultiplasDatas() {
        return itens != null && itens.size() > 1;
    }

    /**
     * Retorna o total de dias da troca.
     */
    public int getTotalDias() {
        if (itens == null || itens.isEmpty()) {
            return 1; // Apenas a data principal
        }
        return itens.size();
    }

    /**
     * Retorna todas as datas da troca.
     */
    public List<LocalDate> getDatas() {
        if (itens == null || itens.isEmpty()) {
            return List.of(data);
        }
        return itens.stream()
            .map(TrocaPlantaoItem::getData)
            .sorted()
            .collect(Collectors.toList());
    }

    /**
     * Retorna as datas formatadas para exibicao.
     */
    public String getDatasFormatadas() {
        List<LocalDate> datas = getDatas();
        if (datas.size() == 1) {
            return String.format("%02d/%02d", datas.get(0).getDayOfMonth(), datas.get(0).getMonthValue());
        }
        return datas.stream()
            .map(d -> String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue()))
            .collect(Collectors.joining(", "));
    }

    /**
     * Adiciona uma data a troca.
     */
    public void adicionarData(LocalDate novaData) {
        TrocaPlantaoItem item = new TrocaPlantaoItem(this, novaData);
        if (itens == null) {
            itens = new ArrayList<>();
        }
        itens.add(item);
        // Atualiza a data principal para a primeira data
        if (data == null || novaData.isBefore(data)) {
            data = novaData;
        }
    }

    /**
     * Retorna quantos itens foram efetivados.
     */
    public long getItensEfetivados() {
        if (itens == null) return 0;
        return itens.stream().filter(TrocaPlantaoItem::isEfetivado).count();
    }

    /**
     * Retorna quantos itens falharam.
     */
    public long getItensFalharam() {
        if (itens == null) return 0;
        return itens.stream().filter(TrocaPlantaoItem::isFalhou).count();
    }

    // === Metodos para controle de prazo do supervisor ===

    /**
     * Verifica se o prazo do supervisor expirou.
     * So considera expirado se o status for ACEITA_SUBSTITUTO (aguardando aprovacao).
     */
    public boolean isPrazoSupervisorExpirado() {
        if (status != StatusTroca.ACEITA_SUBSTITUTO || dataLimiteSupervisor == null) {
            return false;
        }
        return LocalDate.now().isAfter(dataLimiteSupervisor);
    }

    /**
     * Retorna quantos dias uteis faltam para o prazo do supervisor.
     * Retorna -1 se nao houver prazo definido.
     * Retorna 0 se o prazo for hoje.
     * Retorna negativo se o prazo ja expirou.
     */
    public int getDiasRestantesSupervisor() {
        if (dataLimiteSupervisor == null) {
            return -1;
        }
        LocalDate hoje = LocalDate.now();
        if (hoje.equals(dataLimiteSupervisor)) {
            return 0;
        }
        if (hoje.isAfter(dataLimiteSupervisor)) {
            return -DiaUtilUtil.diasUteisEntre(dataLimiteSupervisor, hoje);
        }
        return DiaUtilUtil.diasUteisEntre(hoje, dataLimiteSupervisor);
    }

    /**
     * Verifica se o prazo do supervisor esta proximo de expirar (1 dia util ou menos).
     */
    public boolean isPrazoSupervisorProximo() {
        if (status != StatusTroca.ACEITA_SUBSTITUTO || dataLimiteSupervisor == null) {
            return false;
        }
        int diasRestantes = getDiasRestantesSupervisor();
        return diasRestantes >= 0 && diasRestantes <= 1;
    }

    // === Metodos para reposicao obrigatoria ===

    /**
     * Verifica se a troca tem data de reposicao definida.
     */
    public boolean hasDataReposicao() {
        return dataReposicao != null;
    }

    /**
     * Verifica se a reposicao foi efetivada.
     */
    public boolean isReposicaoEfetivada() {
        return Boolean.TRUE.equals(reposicaoEfetivada);
    }

    /**
     * Verifica se a data de reposicao esta no mesmo mes da data da troca.
     */
    public boolean isReposicaoNoMesmoMes() {
        if (dataReposicao == null || data == null) {
            return false;
        }
        return dataReposicao.getMonth() == data.getMonth() &&
               dataReposicao.getYear() == data.getYear();
    }

    /**
     * Retorna a data de reposicao formatada para exibicao.
     */
    public String getDataReposicaoFormatada() {
        if (dataReposicao == null) {
            return "-";
        }
        return String.format("%02d/%02d/%d",
            dataReposicao.getDayOfMonth(),
            dataReposicao.getMonthValue(),
            dataReposicao.getYear());
    }

    /**
     * Verifica se a reposicao esta pendente (troca aprovada mas reposicao nao efetivada).
     */
    public boolean isReposicaoPendente() {
        return status == StatusTroca.APROVADA &&
               dataReposicao != null &&
               !Boolean.TRUE.equals(reposicaoEfetivada);
    }
}
