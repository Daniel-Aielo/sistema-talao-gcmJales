package com.demo.MVPGCM.modules.armamento.model;
import com.demo.MVPGCM.modules.armamento.model.Municao;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "municoes", indexes = {
    @Index(name = "idx_municao_calibre", columnList = "calibre")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Municao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Calibre e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, unique = true)
    private CalibreArma calibre;

    @Size(max = 20, message = "Calibre especifico deve ter no maximo 20 caracteres")
    @Column(name = "calibre_especifico", length = 20)
    private String calibreEspecifico;

    @Size(max = 100, message = "Descricao deve ter no maximo 100 caracteres")
    @Column(length = 100)
    private String descricao;

    @Column(name = "quantidade_minima")
    private Integer quantidadeMinima = 100;

    @Column(nullable = false)
    private Boolean ativo = true;

    // === RELACIONAMENTOS ===

    @OneToMany(mappedBy = "municao", cascade = CascadeType.ALL)
    private List<LoteMunicao> lotes = new ArrayList<>();

    // === AUDITORIA ===

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // === METODOS UTILITARIOS ===

    public String getCalibreDescricao() {
        if (calibre == CalibreArma.OUTRO && calibreEspecifico != null && !calibreEspecifico.isBlank()) {
            return calibreEspecifico;
        }
        return calibre != null ? calibre.getDescricao() : "";
    }

    public int getSaldoTotal() {
        if (lotes == null) return 0;
        return lotes.stream()
            .filter(l -> l.getAtivo() != null && l.getAtivo())
            .mapToInt(l -> l.getSaldoAtual() != null ? l.getSaldoAtual() : 0)
            .sum();
    }

    public boolean isEstoqueBaixo() {
        return quantidadeMinima != null && getSaldoTotal() < quantidadeMinima;
    }
}
