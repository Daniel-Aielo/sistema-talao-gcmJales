package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "talao_templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TalaoTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String descricao;

    @ManyToOne
    @JoinColumn(name = "natureza_id")
    private Natureza natureza;

    @ManyToOne
    @JoinColumn(name = "viatura_id")
    private Viatura viatura;

    @ManyToOne
    @JoinColumn(name = "gcm_id")
    private Gcm gcmSolicitante;

    private String localPadrao;

    @ManyToOne
    @JoinColumn(name = "criado_por")
    private Usuario criadoPor;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    private Boolean ativo;

    @PrePersist
    public void prePersist() {
        if (dataCriacao == null) {
            dataCriacao = LocalDateTime.now();
        }
        if (ativo == null) {
            ativo = true;
        }
    }
}
