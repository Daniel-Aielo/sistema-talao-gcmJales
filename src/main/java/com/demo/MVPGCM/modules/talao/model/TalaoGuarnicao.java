package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.talao.model.Talao;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "talao_guarnicao")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TalaoGuarnicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "talao_id", nullable = false)
    private Talao talao;

    @ManyToOne
    @JoinColumn(name = "gcm_id", nullable = false)
    private Gcm gcm;

    private String funcao; // Motorista, Patrulheiro, Comandante da Guarnicao, etc.

    public TalaoGuarnicao(Talao talao, Gcm gcm, String funcao) {
        this.talao = talao;
        this.gcm = gcm;
        this.funcao = funcao;
    }

    public TalaoGuarnicao(Talao talao, Gcm gcm) {
        this.talao = talao;
        this.gcm = gcm;
    }
}
