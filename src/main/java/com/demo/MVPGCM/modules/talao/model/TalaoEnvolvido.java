package com.demo.MVPGCM.modules.talao.model;
import com.demo.MVPGCM.modules.talao.model.Talao;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "talao_envolvidos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TalaoEnvolvido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "talao_id", nullable = false)
    private Talao talao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEnvolvido tipo; // VITIMA, AUTOR, TESTEMUNHA, OUTRO

    @Column(nullable = false)
    private String nome;

    private String rg;

    private String cpf;

    private String telefone;

    private String endereco;

    @Column(columnDefinition = "TEXT")
    private String observacao;

    public TalaoEnvolvido(Talao talao, TipoEnvolvido tipo, String nome) {
        this.talao = talao;
        this.tipo = tipo;
        this.nome = nome;
    }

    // === DADOS MASCARADOS (para exibicao segura - LGPD) ===

    /**
     * Retorna CPF mascarado no formato ***.***.XXX-XX
     * Exibe apenas os ultimos 6 digitos
     */
    public String getCpfMascarado() {
        if (cpf == null || cpf.isEmpty()) return "-";
        String numeros = cpf.replaceAll("[^0-9]", "");
        if (numeros.length() < 11) return "***.***.***-**";
        return "***." + numeros.substring(3, 6) + "." + numeros.substring(6, 9) + "-" + numeros.substring(9);
    }

    /**
     * Retorna RG mascarado exibindo apenas os ultimos 4 digitos
     */
    public String getRgMascarado() {
        if (rg == null || rg.isEmpty()) return "-";
        String numeros = rg.replaceAll("[^0-9Xx]", "");
        if (numeros.length() <= 4) return "****";
        return "****" + numeros.substring(numeros.length() - 4);
    }
}
