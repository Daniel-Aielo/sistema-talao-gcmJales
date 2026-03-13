package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "talao_vinculos")
@Data
@NoArgsConstructor
public class TalaoVinculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "talao_origem_id", nullable = false)
    private Talao talaoOrigem;

    @ManyToOne
    @JoinColumn(name = "talao_destino_id", nullable = false)
    private Talao talaoDestino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoVinculo tipo;

    private String observacao;

    private LocalDateTime dataCriacao = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario criadoPor;

    public TalaoVinculo(Talao talaoOrigem, Talao talaoDestino, TipoVinculo tipo, String observacao, Usuario criadoPor) {
        this.talaoOrigem = talaoOrigem;
        this.talaoDestino = talaoDestino;
        this.tipo = tipo;
        this.observacao = observacao;
        this.criadoPor = criadoPor;
        this.dataCriacao = LocalDateTime.now();
    }
}
