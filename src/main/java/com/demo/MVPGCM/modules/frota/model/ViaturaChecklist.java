package com.demo.MVPGCM.modules.frota.model;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import com.demo.MVPGCM.model.StatusItem;
import com.demo.MVPGCM.model.Usuario;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "viatura_checklists")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViaturaChecklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "viatura_id", nullable = false)
    private Viatura viatura;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario responsavel;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoChecklist tipo;

    @Column(nullable = false)
    private Integer kmRegistrado;

    // === ITENS DO CHECKLIST ===

    // Parte Externa
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem pneus = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem farois = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem lanternas = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem retrovisores = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem lataria = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem frente = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem tras = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem direita = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem esquerda = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem teto = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem vidros = StatusItem.NAO_VERIFICADO;

    // Equipamentos de Sinalizacao
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem giroflex = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem sirene = StatusItem.NAO_VERIFICADO;

    // Itens Obrigatorios
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem estepe = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem macaco = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem triangulo = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem extintor = StatusItem.NAO_VERIFICADO;

    // Documentacao
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem documentos = StatusItem.NAO_VERIFICADO;

    // Interior
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem limpezaInterna = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem limpezaExterna = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem arCondicionado = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem radio = StatusItem.NAO_VERIFICADO;

    // Niveis
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem nivelCombustivel = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem nivelOleo = StatusItem.NAO_VERIFICADO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusItem nivelAgua = StatusItem.NAO_VERIFICADO;

    // === AVARIAS E OBSERVACOES ===

    @Column(nullable = false)
    private Boolean possuiAvaria = false;

    @Column(length = 1000)
    private String descricaoAvaria;

    // Foto de avaria armazenada no banco
    @Column(name = "foto_avaria", columnDefinition = "bytea")
    private byte[] fotoAvaria;

    @Column(length = 100)
    private String fotoNome;

    @Column(length = 50)
    private String fotoTipo;

    @Column(length = 500)
    private String observacoes;

    // === METODOS AUXILIARES ===

    public boolean temFoto() {
        return fotoAvaria != null && fotoAvaria.length > 0;
    }

    public int contarOk() {
        int count = 0;
        if (pneus == StatusItem.OK) count++;
        if (farois == StatusItem.OK) count++;
        if (lanternas == StatusItem.OK) count++;
        if (retrovisores == StatusItem.OK) count++;
        if (lataria == StatusItem.OK) count++;
        if (frente == StatusItem.OK) count++;
        if (tras == StatusItem.OK) count++;
        if (direita == StatusItem.OK) count++;
        if (esquerda == StatusItem.OK) count++;
        if (teto == StatusItem.OK) count++;
        if (vidros == StatusItem.OK) count++;
        if (giroflex == StatusItem.OK) count++;
        if (sirene == StatusItem.OK) count++;
        if (estepe == StatusItem.OK) count++;
        if (macaco == StatusItem.OK) count++;
        if (triangulo == StatusItem.OK) count++;
        if (extintor == StatusItem.OK) count++;
        if (documentos == StatusItem.OK) count++;
        if (limpezaInterna == StatusItem.OK) count++;
        if (limpezaExterna == StatusItem.OK) count++;
        if (arCondicionado == StatusItem.OK) count++;
        if (radio == StatusItem.OK) count++;
        if (nivelCombustivel == StatusItem.OK) count++;
        if (nivelOleo == StatusItem.OK) count++;
        if (nivelAgua == StatusItem.OK) count++;
        return count;
    }

    public int contarProblemas() {
        int count = 0;
        if (pneus == StatusItem.PROBLEMA) count++;
        if (farois == StatusItem.PROBLEMA) count++;
        if (lanternas == StatusItem.PROBLEMA) count++;
        if (retrovisores == StatusItem.PROBLEMA) count++;
        if (lataria == StatusItem.PROBLEMA) count++;
        if (frente == StatusItem.PROBLEMA) count++;
        if (tras == StatusItem.PROBLEMA) count++;
        if (direita == StatusItem.PROBLEMA) count++;
        if (esquerda == StatusItem.PROBLEMA) count++;
        if (teto == StatusItem.PROBLEMA) count++;
        if (vidros == StatusItem.PROBLEMA) count++;
        if (giroflex == StatusItem.PROBLEMA) count++;
        if (sirene == StatusItem.PROBLEMA) count++;
        if (estepe == StatusItem.PROBLEMA) count++;
        if (macaco == StatusItem.PROBLEMA) count++;
        if (triangulo == StatusItem.PROBLEMA) count++;
        if (extintor == StatusItem.PROBLEMA) count++;
        if (documentos == StatusItem.PROBLEMA) count++;
        if (limpezaInterna == StatusItem.PROBLEMA) count++;
        if (limpezaExterna == StatusItem.PROBLEMA) count++;
        if (arCondicionado == StatusItem.PROBLEMA) count++;
        if (radio == StatusItem.PROBLEMA) count++;
        if (nivelCombustivel == StatusItem.PROBLEMA) count++;
        if (nivelOleo == StatusItem.PROBLEMA) count++;
        if (nivelAgua == StatusItem.PROBLEMA) count++;
        return count;
    }

    public int contarAtencao() {
        int count = 0;
        if (pneus == StatusItem.ATENCAO) count++;
        if (farois == StatusItem.ATENCAO) count++;
        if (lanternas == StatusItem.ATENCAO) count++;
        if (retrovisores == StatusItem.ATENCAO) count++;
        if (lataria == StatusItem.ATENCAO) count++;
        if (frente == StatusItem.ATENCAO) count++;
        if (tras == StatusItem.ATENCAO) count++;
        if (direita == StatusItem.ATENCAO) count++;
        if (esquerda == StatusItem.ATENCAO) count++;
        if (teto == StatusItem.ATENCAO) count++;
        if (vidros == StatusItem.ATENCAO) count++;
        if (giroflex == StatusItem.ATENCAO) count++;
        if (sirene == StatusItem.ATENCAO) count++;
        if (estepe == StatusItem.ATENCAO) count++;
        if (macaco == StatusItem.ATENCAO) count++;
        if (triangulo == StatusItem.ATENCAO) count++;
        if (extintor == StatusItem.ATENCAO) count++;
        if (documentos == StatusItem.ATENCAO) count++;
        if (limpezaInterna == StatusItem.ATENCAO) count++;
        if (limpezaExterna == StatusItem.ATENCAO) count++;
        if (arCondicionado == StatusItem.ATENCAO) count++;
        if (radio == StatusItem.ATENCAO) count++;
        if (nivelCombustivel == StatusItem.ATENCAO) count++;
        if (nivelOleo == StatusItem.ATENCAO) count++;
        if (nivelAgua == StatusItem.ATENCAO) count++;
        return count;
    }

    public boolean temProblemasCriticos() {
        return contarProblemas() > 0 || possuiAvaria;
    }

    public String getStatusGeral() {
        if (contarProblemas() > 0 || possuiAvaria) return "PROBLEMA";
        if (contarAtencao() > 0) return "ATENCAO";
        return "OK";
    }

    public String getStatusGeralBadge() {
        String status = getStatusGeral();
        switch (status) {
            case "PROBLEMA": return "danger";
            case "ATENCAO": return "warning";
            default: return "success";
        }
    }
}
