package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "talao_historico")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TalaoHistorico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "talao_id", nullable = false)
    private Talao talao;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private String acao; // CRIACAO, EDICAO, FECHAMENTO

    @Column(columnDefinition = "TEXT")
    private String alteracoes; // JSON ou texto descritivo das mudancas

    public TalaoHistorico(Talao talao, Usuario usuario, String acao, String alteracoes) {
        this.talao = talao;
        this.usuario = usuario;
        this.acao = acao;
        this.alteracoes = alteracoes;
        this.dataHora = LocalDateTime.now();
    }
}
