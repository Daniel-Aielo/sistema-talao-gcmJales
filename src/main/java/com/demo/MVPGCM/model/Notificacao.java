package com.demo.MVPGCM.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidade que representa uma notificacao para um usuario/GCM.
 * Notificacoes sao geradas automaticamente pelo sistema em eventos relevantes.
 */
@Entity
@Table(name = "notificacao", indexes = {
    @Index(name = "idx_notif_destinatario", columnList = "destinatario_id"),
    @Index(name = "idx_notif_lida", columnList = "lida"),
    @Index(name = "idx_notif_criado", columnList = "criado_em")
})
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoNotificacao tipo;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String mensagem;

    /**
     * Usuario que recebera a notificacao (pode ser null para notificacoes globais).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinatario_id")
    private Usuario destinatario;

    /**
     * GCM relacionado a notificacao (se aplicavel).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_id")
    private Gcm gcm;

    /**
     * Link para navegacao quando clicar na notificacao.
     */
    @Column(length = 255)
    private String link;

    /**
     * Indica se a notificacao foi lida.
     */
    @Column(nullable = false)
    private boolean lida = false;

    /**
     * Data/hora que foi lida.
     */
    @Column(name = "lida_em")
    private LocalDateTime lidaEm;

    /**
     * Data/hora de criacao.
     */
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    /**
     * Referencia a entidade relacionada (ex: escala_id, troca_id).
     */
    @Column(name = "referencia_tipo", length = 50)
    private String referenciaTipo;

    @Column(name = "referencia_id")
    private Long referenciaId;

    // === CONSTRUTORES ===

    public Notificacao() {
        this.criadoEm = LocalDateTime.now();
    }

    public Notificacao(TipoNotificacao tipo, String mensagem, Usuario destinatario) {
        this();
        this.tipo = tipo;
        this.titulo = tipo.getTitulo();
        this.mensagem = mensagem;
        this.destinatario = destinatario;
    }

    public Notificacao(TipoNotificacao tipo, String titulo, String mensagem, Usuario destinatario) {
        this();
        this.tipo = tipo;
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.destinatario = destinatario;
    }

    // === METODOS DE NEGOCIO ===

    /**
     * Marca a notificacao como lida.
     */
    public void marcarComoLida() {
        if (!this.lida) {
            this.lida = true;
            this.lidaEm = LocalDateTime.now();
        }
    }

    /**
     * Retorna o tempo decorrido desde a criacao em formato legivel.
     */
    public String getTempoDecorrido() {
        LocalDateTime agora = LocalDateTime.now();
        long minutos = java.time.Duration.between(criadoEm, agora).toMinutes();

        if (minutos < 1) {
            return "agora";
        } else if (minutos < 60) {
            return minutos + " min atras";
        } else if (minutos < 1440) { // 24 horas
            long horas = minutos / 60;
            return horas + "h atras";
        } else {
            long dias = minutos / 1440;
            return dias + " dia" + (dias > 1 ? "s" : "") + " atras";
        }
    }

    // === GETTERS E SETTERS ===

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipoNotificacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoNotificacao tipo) {
        this.tipo = tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public Usuario getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(Usuario destinatario) {
        this.destinatario = destinatario;
    }

    public Gcm getGcm() {
        return gcm;
    }

    public void setGcm(Gcm gcm) {
        this.gcm = gcm;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public boolean isLida() {
        return lida;
    }

    public void setLida(boolean lida) {
        this.lida = lida;
    }

    public LocalDateTime getLidaEm() {
        return lidaEm;
    }

    public void setLidaEm(LocalDateTime lidaEm) {
        this.lidaEm = lidaEm;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public String getReferenciaTipo() {
        return referenciaTipo;
    }

    public void setReferenciaTipo(String referenciaTipo) {
        this.referenciaTipo = referenciaTipo;
    }

    public Long getReferenciaId() {
        return referenciaId;
    }

    public void setReferenciaId(Long referenciaId) {
        this.referenciaId = referenciaId;
    }
}
