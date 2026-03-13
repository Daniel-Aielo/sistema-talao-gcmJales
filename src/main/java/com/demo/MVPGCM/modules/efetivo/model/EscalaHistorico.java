package com.demo.MVPGCM.modules.efetivo.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Registro de auditoria para alteracoes em escalas.
 * Guarda quem fez o que e quando.
 */
@Entity
@Table(name = "escala_historico")
public class EscalaHistorico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escala_id", nullable = false)
    private Escala escala;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAlteracaoEscala tipo;

    /**
     * Descricao legivel da alteracao
     */
    @Column(nullable = false, length = 500)
    private String descricao;

    /**
     * GCM afetado pela alteracao (quando aplicavel)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id")
    private Gcm gcmAfetado;

    /**
     * Data do item afetado (quando aplicavel)
     */
    private java.time.LocalDate dataAfetada;

    /**
     * Usuario que fez a alteracao
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    /**
     * Dados anteriores (JSON para referencia)
     */
    @Column(length = 1000)
    private String dadosAnteriores;

    /**
     * Dados novos (JSON para referencia)
     */
    @Column(length = 1000)
    private String dadosNovos;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
    }

    // === CONSTRUTORES ===

    public EscalaHistorico() {}

    public EscalaHistorico(Escala escala, TipoAlteracaoEscala tipo, String descricao, Usuario usuario) {
        this.escala = escala;
        this.tipo = tipo;
        this.descricao = descricao;
        this.usuario = usuario;
    }

    // === GETTERS E SETTERS ===

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Escala getEscala() {
        return escala;
    }

    public void setEscala(Escala escala) {
        this.escala = escala;
    }

    public TipoAlteracaoEscala getTipo() {
        return tipo;
    }

    public void setTipo(TipoAlteracaoEscala tipo) {
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Gcm getGcmAfetado() {
        return gcmAfetado;
    }

    public void setGcmAfetado(Gcm gcmAfetado) {
        this.gcmAfetado = gcmAfetado;
    }

    public java.time.LocalDate getDataAfetada() {
        return dataAfetada;
    }

    public void setDataAfetada(java.time.LocalDate dataAfetada) {
        this.dataAfetada = dataAfetada;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public String getDadosAnteriores() {
        return dadosAnteriores;
    }

    public void setDadosAnteriores(String dadosAnteriores) {
        this.dadosAnteriores = dadosAnteriores;
    }

    public String getDadosNovos() {
        return dadosNovos;
    }

    public void setDadosNovos(String dadosNovos) {
        this.dadosNovos = dadosNovos;
    }

    // === METODOS UTILITARIOS ===

    public String getUsuarioNome() {
        return usuario != null ? usuario.getNome() : "Sistema";
    }

    public String getGcmNome() {
        return gcmAfetado != null ? gcmAfetado.getNome() : null;
    }

    public String getDataAfetadaFormatada() {
        if (dataAfetada == null) return null;
        return dataAfetada.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
    }

    public String getCriadoEmFormatado() {
        return criadoEm.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
