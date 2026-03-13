package com.demo.MVPGCM.modules.corregedoria.model;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.model.TipoAcaoAuditoria;
import com.demo.MVPGCM.model.TipoEntidadeAuditoria;
import com.demo.MVPGCM.model.Usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * Entidade para auditoria de todas as acoes no modulo Corregedoria.
 * Registra quem fez o que, quando e quais foram as alteracoes.
 */
@Entity
@Table(name = "auditoria_corregedoria", indexes = {
    @Index(name = "idx_auditoria_entidade", columnList = "tipo_entidade, entidade_id"),
    @Index(name = "idx_auditoria_usuario", columnList = "usuario_id"),
    @Index(name = "idx_auditoria_data", columnList = "data_hora"),
    @Index(name = "idx_auditoria_acao", columnList = "tipo_acao")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaCorregedoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === IDENTIFICACAO DA ENTIDADE ===

    @NotNull(message = "Tipo de entidade e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_entidade", nullable = false, length = 30)
    private TipoEntidadeAuditoria tipoEntidade;

    @NotNull(message = "ID da entidade e obrigatorio")
    @Column(name = "entidade_id", nullable = false)
    private Long entidadeId;

    /**
     * Identificador legivel da entidade (ex: protocolo da denuncia, numero do PAD).
     */
    @Size(max = 50)
    @Column(name = "entidade_identificador", length = 50)
    private String entidadeIdentificador;

    // === TIPO DE ACAO ===

    @NotNull(message = "Tipo de acao e obrigatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_acao", nullable = false, length = 50)
    private TipoAcaoAuditoria tipoAcao;

    // === DESCRICAO ===

    /**
     * Descricao resumida da acao realizada.
     */
    @NotBlank(message = "Descricao e obrigatoria")
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String descricao;

    /**
     * Detalhes adicionais da acao (pode conter dados especificos).
     */
    @Column(columnDefinition = "TEXT")
    private String detalhes;

    // === VALORES ANTES E DEPOIS ===

    /**
     * Valores anteriores em formato JSON (para alteracoes).
     */
    @Column(name = "valores_anteriores", columnDefinition = "TEXT")
    private String valoresAnteriores;

    /**
     * Valores novos em formato JSON (para criacoes e alteracoes).
     */
    @Column(name = "valores_novos", columnDefinition = "TEXT")
    private String valoresNovos;

    /**
     * Lista de campos alterados (separados por virgula).
     */
    @Size(max = 500)
    @Column(name = "campos_alterados", length = 500)
    private String camposAlterados;

    // === STATUS (para mudancas de status) ===

    @Size(max = 50)
    @Column(name = "status_anterior", length = 50)
    private String statusAnterior;

    @Size(max = 50)
    @Column(name = "status_novo", length = 50)
    private String statusNovo;

    // === USUARIO E DATA ===

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Size(max = 100)
    @Column(name = "usuario_nome", length = 100)
    private String usuarioNome;

    @Size(max = 100)
    @Column(name = "usuario_login", length = 100)
    private String usuarioLogin;

    @NotNull(message = "Data/hora e obrigatoria")
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    // === INFORMACOES DE CONTEXTO ===

    /**
     * Endereco IP do usuario (opcional).
     */
    @Size(max = 45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    /**
     * User-Agent do navegador (opcional).
     */
    @Size(max = 500)
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    /**
     * ID da sessao (opcional).
     */
    @Size(max = 100)
    @Column(name = "session_id", length = 100)
    private String sessionId;

    // === RELACIONAMENTOS OPCIONAIS ===

    /**
     * Se a acao envolve um GCM especifico.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gcm_relacionado_id")
    private Gcm gcmRelacionado;

    // === METODOS UTILITARIOS ===

    /**
     * Retorna a URL para visualizar a entidade auditada.
     */
    public String getUrlEntidade() {
        return tipoEntidade.getUrlVisualizacao(entidadeId);
    }

    /**
     * Retorna se a acao foi critica.
     */
    public boolean isAcaoCritica() {
        return tipoAcao.isCritica();
    }

    /**
     * Retorna a cor CSS para exibicao.
     */
    public String getCor() {
        return tipoAcao.getCor();
    }

    /**
     * Retorna o icone para exibicao.
     */
    public String getIcone() {
        return tipoAcao.getIcone();
    }

    /**
     * Retorna uma descricao formatada para exibicao.
     */
    public String getDescricaoFormatada() {
        StringBuilder sb = new StringBuilder();
        sb.append(tipoAcao.getDescricao());

        if (entidadeIdentificador != null && !entidadeIdentificador.isEmpty()) {
            sb.append(" - ").append(entidadeIdentificador);
        }

        if (statusAnterior != null && statusNovo != null) {
            sb.append(" (").append(statusAnterior).append(" -> ").append(statusNovo).append(")");
        }

        return sb.toString();
    }

    /**
     * Retorna o tempo decorrido desde a acao em formato legivel.
     */
    public String getTempoDecorrido() {
        if (dataHora == null) return "";

        LocalDateTime agora = LocalDateTime.now();
        long minutos = java.time.Duration.between(dataHora, agora).toMinutes();

        if (minutos < 1) return "agora";
        if (minutos < 60) return minutos + " min atras";

        long horas = minutos / 60;
        if (horas < 24) return horas + "h atras";

        long dias = horas / 24;
        if (dias < 30) return dias + "d atras";

        long meses = dias / 30;
        if (meses < 12) return meses + " mes(es) atras";

        return (meses / 12) + " ano(s) atras";
    }

    // === BUILDER HELPERS ===

    public static AuditoriaCorregedoriaBuilder paraEntidade(TipoEntidadeAuditoria tipo, Long id, String identificador) {
        return AuditoriaCorregedoria.builder()
                .tipoEntidade(tipo)
                .entidadeId(id)
                .entidadeIdentificador(identificador)
                .dataHora(LocalDateTime.now());
    }
}
