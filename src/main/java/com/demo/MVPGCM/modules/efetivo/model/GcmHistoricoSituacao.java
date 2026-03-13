package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "gcm_historico_situacao")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GcmHistoricoSituacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_anterior", length = 30)
    private SituacaoGcm situacaoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_nova", length = 30, nullable = false)
    private SituacaoGcm situacaoNova;

    @Column(length = 500)
    private String motivo;

    @Column(length = 500)
    private String observacao;

    @CreatedDate
    @Column(name = "data_alteracao", updatable = false)
    private LocalDateTime dataAlteracao;

    @CreatedBy
    @Column(name = "alterado_por", length = 100, updatable = false)
    private String alteradoPor;

    // Construtor conveniente
    public GcmHistoricoSituacao(Gcm gcm, SituacaoGcm situacaoAnterior, SituacaoGcm situacaoNova, String motivo) {
        this.gcm = gcm;
        this.situacaoAnterior = situacaoAnterior;
        this.situacaoNova = situacaoNova;
        this.motivo = motivo;
    }

    // Descricao formatada da mudanca
    public String getDescricaoMudanca() {
        if (situacaoAnterior == null) {
            return "Cadastrado como " + situacaoNova.getDescricao();
        }
        return situacaoAnterior.getDescricao() + " → " + situacaoNova.getDescricao();
    }
}
