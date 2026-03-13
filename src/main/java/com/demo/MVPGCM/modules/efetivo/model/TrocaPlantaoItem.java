package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * Representa um dia especifico dentro de uma solicitacao de troca de plantao.
 * Permite que uma unica solicitacao contenha multiplas datas.
 */
@Entity
@Table(name = "troca_plantao_itens", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"troca_id", "data"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrocaPlantaoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "troca_id", nullable = false)
    private TrocaPlantao troca;

    @Column(nullable = false)
    private LocalDate data;

    // Status individual do item (para casos onde um dia falha e outros nao)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTrocaItem status = StatusTrocaItem.PENDENTE;

    // Observacao especifica deste dia
    @Column(length = 255)
    private String observacao;

    // Construtor conveniente
    public TrocaPlantaoItem(TrocaPlantao troca, LocalDate data) {
        this.troca = troca;
        this.data = data;
        this.status = StatusTrocaItem.PENDENTE;
    }

    // Metodos utilitarios

    public String getDataFormatada() {
        return String.format("%02d/%02d", data.getDayOfMonth(), data.getMonthValue());
    }

    public boolean isPendente() {
        return status == StatusTrocaItem.PENDENTE;
    }

    public boolean isEfetivado() {
        return status == StatusTrocaItem.EFETIVADO;
    }

    public boolean isFalhou() {
        return status == StatusTrocaItem.FALHOU;
    }
}
