package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.model.Notificacao;
import com.demo.MVPGCM.model.TipoNotificacao;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.repository.NotificacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servico para gerenciamento de notificacoes do sistema.
 */
@Service
public class NotificacaoService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);

    @Autowired
    private NotificacaoRepository notificacaoRepository;

    // === CONSULTAS ===

    /**
     * Lista notificacoes de um usuario (mais recentes primeiro).
     */
    public List<Notificacao> listarPorUsuario(Usuario usuario) {
        return notificacaoRepository.findByDestinatarioOrderByCriadoEmDesc(usuario);
    }

    /**
     * Lista ultimas notificacoes de um usuario (para dropdown).
     */
    public List<Notificacao> listarUltimas(Usuario usuario, int limite) {
        return notificacaoRepository.findByDestinatarioComLimite(usuario, limite);
    }

    /**
     * Lista notificacoes nao lidas.
     */
    public List<Notificacao> listarNaoLidas(Usuario usuario) {
        return notificacaoRepository.findByDestinatarioAndLidaFalseOrderByCriadoEmDesc(usuario);
    }

    /**
     * Conta notificacoes nao lidas.
     */
    public long contarNaoLidas(Usuario usuario) {
        return notificacaoRepository.countByDestinatarioAndLidaFalse(usuario);
    }

    // === ACOES ===

    /**
     * Marca uma notificacao como lida.
     */
    @Transactional
    public void marcarComoLida(Long notificacaoId) {
        notificacaoRepository.findById(notificacaoId).ifPresent(n -> {
            n.marcarComoLida();
            notificacaoRepository.save(n);
        });
    }

    /**
     * Marca todas as notificacoes do usuario como lidas.
     */
    @Transactional
    public int marcarTodasComoLidas(Usuario usuario) {
        return notificacaoRepository.marcarTodasComoLidas(usuario, LocalDateTime.now());
    }

    // === CRIAR NOTIFICACOES ===

    /**
     * Cria uma notificacao generica.
     */
    @Transactional
    public Notificacao criar(TipoNotificacao tipo, String mensagem, Usuario destinatario) {
        Notificacao n = new Notificacao(tipo, mensagem, destinatario);
        return notificacaoRepository.save(n);
    }

    /**
     * Cria notificacao com link.
     */
    @Transactional
    public Notificacao criar(TipoNotificacao tipo, String mensagem, Usuario destinatario, String link) {
        Notificacao n = new Notificacao(tipo, mensagem, destinatario);
        n.setLink(link);
        return notificacaoRepository.save(n);
    }

    /**
     * Cria notificacao com referencia a entidade.
     */
    @Transactional
    public Notificacao criar(TipoNotificacao tipo, String mensagem, Usuario destinatario,
                             String link, String referenciaTipo, Long referenciaId) {
        // Evita duplicatas nos ultimos 5 minutos
        if (notificacaoRepository.existeNotificacaoRecente(
                destinatario, tipo, referenciaTipo, referenciaId, LocalDateTime.now().minusMinutes(5))) {
            log.debug("Notificacao duplicada ignorada: {} para {}", tipo, destinatario.getNome());
            return null;
        }

        Notificacao n = new Notificacao(tipo, mensagem, destinatario);
        n.setLink(link);
        n.setReferenciaTipo(referenciaTipo);
        n.setReferenciaId(referenciaId);
        return notificacaoRepository.save(n);
    }

    // === NOTIFICACOES DE ESCALA ===

    /**
     * Notifica GCMs quando uma escala e publicada.
     */
    @Transactional
    public void notificarEscalaPublicada(Escala escala, List<Gcm> gcmsNaEscala) {
        String link = "/efetivo/escalas/" + escala.getId();
        String mensagem = "Escala de " + escala.getMesAnoFormatado() + " - " +
                          escala.getTurno().getNome() + " foi publicada.";

        for (Gcm gcm : gcmsNaEscala) {
            if (gcm.getUsuario() != null) {
                criar(TipoNotificacao.ESCALA_PUBLICADA, mensagem, gcm.getUsuario(),
                      link, "escala", escala.getId());
            }
        }
        log.info("Notificacoes de escala publicada enviadas para {} GCMs", gcmsNaEscala.size());
    }

    /**
     * Notifica GCM quando foi escalado para servico.
     */
    @Transactional
    public void notificarEscaladoServico(Escala escala, Gcm gcm, java.time.LocalDate data) {
        if (gcm.getUsuario() == null) return;

        String link = "/efetivo/escalas/" + escala.getId();
        String mensagem = "Voce foi escalado para SERVICO em " +
                          data.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                          " no turno " + escala.getTurno().getNome() + ".";

        criar(TipoNotificacao.ESCALADO_SERVICO, mensagem, gcm.getUsuario(),
              link, "escala", escala.getId());
    }

    /**
     * Notifica GCM quando foi removido da escala.
     */
    @Transactional
    public void notificarRemovidoEscala(Escala escala, Gcm gcm, java.time.LocalDate data) {
        if (gcm.getUsuario() == null) return;

        String link = "/efetivo/escalas/" + escala.getId();
        String mensagem = "Voce foi removido da escala de " +
                          data.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                          " no turno " + escala.getTurno().getNome() + ".";

        criar(TipoNotificacao.REMOVIDO_ESCALA, mensagem, gcm.getUsuario(),
              link, "escala", escala.getId());
    }

    /**
     * Notifica GCM quando houve alteracao na escala dele.
     */
    @Transactional
    public void notificarAlteracaoEscala(Escala escala, Gcm gcm, String descricaoAlteracao) {
        if (gcm.getUsuario() == null) return;

        String link = "/efetivo/escalas/" + escala.getId();
        String mensagem = "Alteracao na sua escala de " + escala.getMesAnoFormatado() +
                          ": " + descricaoAlteracao;

        criar(TipoNotificacao.ESCALA_ALTERADA, mensagem, gcm.getUsuario(),
              link, "escala", escala.getId());
    }

    // === NOTIFICACOES DE TROCA DE PLANTAO ===

    /**
     * Notifica GCM que recebeu solicitacao de troca.
     */
    @Transactional
    public void notificarSolicitacaoTroca(TrocaPlantao troca) {
        if (troca.getSubstituto() == null || troca.getSubstituto().getUsuario() == null) return;

        String link = "/efetivo/trocas/" + troca.getId();
        String mensagem = troca.getSolicitante().getNome() + " solicitou troca de plantao para " +
                          troca.getData().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".";

        criar(TipoNotificacao.TROCA_SOLICITADA, mensagem, troca.getSubstituto().getUsuario(),
              link, "troca", troca.getId());
    }

    /**
     * Notifica GCM que sua troca foi aprovada.
     */
    @Transactional
    public void notificarTrocaAprovada(TrocaPlantao troca) {
        if (troca.getSolicitante().getUsuario() == null) return;

        String link = "/efetivo/trocas/" + troca.getId();
        String mensagem = "Sua troca de plantao para " +
                          troca.getData().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                          " foi APROVADA.";

        criar(TipoNotificacao.TROCA_APROVADA, mensagem, troca.getSolicitante().getUsuario(),
              link, "troca", troca.getId());
    }

    /**
     * Notifica GCM que sua troca foi recusada.
     */
    @Transactional
    public void notificarTrocaRecusada(TrocaPlantao troca, String motivo) {
        if (troca.getSolicitante().getUsuario() == null) return;

        String link = "/efetivo/trocas/" + troca.getId();
        String mensagem = "Sua troca de plantao para " +
                          troca.getData().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                          " foi RECUSADA." + (motivo != null ? " Motivo: " + motivo : "");

        criar(TipoNotificacao.TROCA_RECUSADA, mensagem, troca.getSolicitante().getUsuario(),
              link, "troca", troca.getId());
    }

    // === NOTIFICACOES DE BANCO DE HORAS ===

    /**
     * Notifica GCM sobre credito no banco de horas.
     */
    @Transactional
    public void notificarHorasCreditadas(Gcm gcm, int horas, String motivo) {
        if (gcm.getUsuario() == null) return;

        String link = "/efetivo/banco-horas";
        String mensagem = horas + " hora(s) foram CREDITADAS no seu banco de horas. Motivo: " + motivo;

        criar(TipoNotificacao.HORAS_CREDITADAS, mensagem, gcm.getUsuario(), link, "banco_horas", gcm.getId());
    }

    /**
     * Notifica GCM sobre debito no banco de horas.
     */
    @Transactional
    public void notificarHorasDebitadas(Gcm gcm, int horas, String motivo) {
        if (gcm.getUsuario() == null) return;

        String link = "/efetivo/banco-horas";
        String mensagem = horas + " hora(s) foram DEBITADAS do seu banco de horas. Motivo: " + motivo;

        criar(TipoNotificacao.HORAS_DEBITADAS, mensagem, gcm.getUsuario(), link, "banco_horas", gcm.getId());
    }

    // === MANUTENCAO ===

    /**
     * Remove notificacoes antigas (mais de 30 dias e ja lidas).
     * Deve ser chamado periodicamente (ex: job diario).
     */
    @Transactional
    public int limparNotificacoesAntigas() {
        LocalDateTime limite = LocalDateTime.now().minusDays(30);
        int removidas = notificacaoRepository.removerAntigas(limite);
        if (removidas > 0) {
            log.info("Removidas {} notificacoes antigas", removidas);
        }
        return removidas;
    }
}
