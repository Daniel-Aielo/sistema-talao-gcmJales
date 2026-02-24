package com.demo.MVPGCM.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Entity
@Table(name = "grupos_natureza")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GrupoNatureza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 1)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "cor_texto", nullable = false, length = 7)
    private String corTexto = "#1D4ED8";

    @Column(name = "cor_fundo", nullable = false, length = 7)
    private String corFundo = "#EFF6FF";

    @Column(nullable = false)
    private Boolean ativo = true;

    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Natureza> naturezas;

    public GrupoNatureza(String codigo, String nome, String corTexto, String corFundo) {
        this.codigo = codigo;
        this.nome = nome;
        this.corTexto = corTexto;
        this.corFundo = corFundo;
        this.ativo = true;
    }

    public String getCodigoNome() {
        return this.codigo + " - " + this.nome;
    }
}
