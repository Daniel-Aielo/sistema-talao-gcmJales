package com.demo.MVPGCM.modules.frota.model;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "viatura_equipamentos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViaturaEquipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "viatura_id", nullable = false)
    private Viatura viatura;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEquipamento tipo;

    @Column(nullable = false)
    private String descricao;

    private String patrimonio;

    private String numeroSerie;

    private LocalDate dataInstalacao;

    private LocalDate dataValidade; // Para coletes, extintores, etc.

    @Column(nullable = false)
    private Boolean operacional = true;

    @Column(length = 500)
    private String observacao;

    public ViaturaEquipamento(Viatura viatura, TipoEquipamento tipo, String descricao) {
        this.viatura = viatura;
        this.tipo = tipo;
        this.descricao = descricao;
        this.operacional = true;
    }

    public boolean isVencido() {
        return dataValidade != null && dataValidade.isBefore(LocalDate.now());
    }

    public boolean getVencido() {
        return isVencido();
    }

    public boolean isProximoVencer() {
        if (dataValidade == null) return false;
        LocalDate limite = LocalDate.now().plusDays(30);
        return dataValidade.isBefore(limite) && !isVencido();
    }

    public boolean getProximoVencer() {
        return isProximoVencer();
    }

    public boolean isTemAlerta() {
        return !operacional || isVencido() || isProximoVencer();
    }

    public boolean getTemAlerta() {
        return isTemAlerta();
    }
}
