package com.demo.MVPGCM.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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

    // Aprovacao do supervisor
    @ManyToOne
    @JoinColumn(name = "aprovado_por")
    private Usuario aprovadoPor;

    private LocalDateTime dataAprovacao;

    @Column(length = 255)
    private String observacaoAprovador;

    @PrePersist
    protected void onCreate() {
        dataSolicitacao = LocalDateTime.now();
    }

    // Metodos utilitarios

    public boolean isPendente() {
        return status == StatusTroca.PENDENTE;
    }

    public boolean isAguardandoAprovacao() {
        return status == StatusTroca.ACEITA_SUBSTITUTO;
    }

    public boolean isAprovada() {
        return status == StatusTroca.APROVADA;
    }

    public boolean isRejeitada() {
        return status == StatusTroca.REJEITADA_SUBSTITUTO || status == StatusTroca.REJEITADA_SUPERVISOR;
    }

    public boolean isCancelada() {
        return status == StatusTroca.CANCELADA;
    }

    public boolean isPodeAceitar() {
        return status == StatusTroca.PENDENTE;
    }

    public boolean isPodeAprovar() {
        return status == StatusTroca.ACEITA_SUBSTITUTO;
    }

    public boolean isPodeCancelar() {
        return status == StatusTroca.PENDENTE || status == StatusTroca.ACEITA_SUBSTITUTO;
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
}
