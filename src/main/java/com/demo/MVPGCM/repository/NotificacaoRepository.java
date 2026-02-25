package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Notificacao;
import com.demo.MVPGCM.model.TipoNotificacao;
import com.demo.MVPGCM.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    /**
     * Lista notificacoes de um usuario (mais recentes primeiro).
     */
    List<Notificacao> findByDestinatarioOrderByCriadoEmDesc(Usuario destinatario);

    /**
     * Lista notificacoes de um usuario com limite.
     */
    @Query("SELECT n FROM Notificacao n WHERE n.destinatario = :destinatario ORDER BY n.criadoEm DESC LIMIT :limite")
    List<Notificacao> findByDestinatarioComLimite(@Param("destinatario") Usuario destinatario, @Param("limite") int limite);

    /**
     * Lista notificacoes nao lidas de um usuario.
     */
    List<Notificacao> findByDestinatarioAndLidaFalseOrderByCriadoEmDesc(Usuario destinatario);

    /**
     * Conta notificacoes nao lidas de um usuario.
     */
    long countByDestinatarioAndLidaFalse(Usuario destinatario);

    /**
     * Marca todas as notificacoes de um usuario como lidas.
     */
    @Modifying
    @Transactional
    @Query("UPDATE Notificacao n SET n.lida = true, n.lidaEm = :agora WHERE n.destinatario = :destinatario AND n.lida = false")
    int marcarTodasComoLidas(@Param("destinatario") Usuario destinatario, @Param("agora") LocalDateTime agora);

    /**
     * Busca notificacoes por tipo.
     */
    List<Notificacao> findByDestinatarioAndTipoOrderByCriadoEmDesc(Usuario destinatario, TipoNotificacao tipo);

    /**
     * Verifica se ja existe notificacao identica recente (evita duplicatas).
     */
    @Query("SELECT COUNT(n) > 0 FROM Notificacao n " +
           "WHERE n.destinatario = :destinatario " +
           "AND n.tipo = :tipo " +
           "AND n.referenciaTipo = :refTipo " +
           "AND n.referenciaId = :refId " +
           "AND n.criadoEm >= :desde")
    boolean existeNotificacaoRecente(
        @Param("destinatario") Usuario destinatario,
        @Param("tipo") TipoNotificacao tipo,
        @Param("refTipo") String refTipo,
        @Param("refId") Long refId,
        @Param("desde") LocalDateTime desde);

    /**
     * Remove notificacoes antigas (mais de 30 dias e lidas).
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Notificacao n WHERE n.lida = true AND n.criadoEm < :limite")
    int removerAntigas(@Param("limite") LocalDateTime limite);

    /**
     * Lista notificacoes recentes do sistema (ultimas 24h).
     */
    @Query("SELECT n FROM Notificacao n WHERE n.criadoEm >= :desde ORDER BY n.criadoEm DESC")
    List<Notificacao> findRecentes(@Param("desde") LocalDateTime desde);
}
