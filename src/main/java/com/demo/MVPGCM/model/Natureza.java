package com.demo.MVPGCM.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "naturezas", indexes = {
    @Index(name = "idx_naturezas_codigo", columnList = "codigo"),
    @Index(name = "idx_naturezas_grupo", columnList = "grupo_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Natureza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_id")
    private GrupoNatureza grupo;

    @Pattern(regexp = "^[A-Za-z]\\d{2,3}$", message = "Codigo deve estar no formato X00 ou X000 (letra + 2 ou 3 digitos)")
    @Column(unique = true, length = 4)
    private String codigo;

    @NotBlank(message = "Nome e obrigatorio")
    @Size(min = 3, max = 200, message = "Nome deve ter entre 3 e 200 caracteres")
    @Column(nullable = false, length = 200)
    private String nome;

    @Size(max = 300, message = "Descricao deve ter no maximo 300 caracteres")
    @Column(nullable = false, length = 300)
    private String descricao;

    @Column(nullable = false)
    private Boolean ativo = true;

    public Natureza(GrupoNatureza grupo, String codigo, String nome) {
        this.grupo = grupo;
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = codigo + " - " + nome;
        this.ativo = true;
    }

    public String getCodigoNome() {
        if (codigo != null && nome != null) {
            return this.codigo + " - " + this.nome;
        }
        return this.descricao;
    }

    public String getCorTexto() {
        return grupo != null ? grupo.getCorTexto() : "#1D4ED8";
    }

    public String getCorFundo() {
        return grupo != null ? grupo.getCorFundo() : "#EFF6FF";
    }

    @PrePersist
    @PreUpdate
    private void preSave() {
        // Normalizar codigo para maiusculas
        if (codigo != null) {
            this.codigo = codigo.toUpperCase().trim();
        }
        // Atualizar descricao
        if (codigo != null && nome != null) {
            this.descricao = codigo + " - " + nome;
        }
    }
}
