package com.demo.MVPGCM.modules.corregedoria.repository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.corregedoria.model.AuditoriaCorregedoria;
import com.demo.MVPGCM.model.TipoAcaoAuditoria;
import com.demo.MVPGCM.model.TipoEntidadeAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditoriaCorregedoriaRepository extends JpaRepository<AuditoriaCorregedoria, Long> {

    // === BUSCAS POR ENTIDADE ===

    /**
     * Lista historico de uma entidade especifica.
     */
    @Query("SELECT a FROM AuditoriaCorregedoria a " +
           "LEFT JOIN FETCH a.usuario " +
           "WHERE a.tipoEntidade = :tipo AND a.entidadeId = :id " +
           "ORDER BY a.dataHora DESC")
    List<AuditoriaCorregedoria> findByEntidade(
            @Param("tipo") TipoEntidadeAuditoria tipo,
            @Param("id") Long id);

    /**
     * Lista historico de uma entidade especifica (paginado).
     */
    Page<AuditoriaCorregedoria> findByTipoEntidadeAndEntidadeIdOrderByDataHoraDesc(
            TipoEntidadeAuditoria tipoEntidade,
            Long entidadeId,
            Pageable pageable);

    // === BUSCAS POR TIPO DE ENTIDADE ===

    /**
     * Lista todas as auditorias de um tipo de entidade.
     */
    List<AuditoriaCorregedoria> findByTipoEntidadeOrderByDataHoraDesc(TipoEntidadeAuditoria tipo);

    Page<AuditoriaCorregedoria> findByTipoEntidadeOrderByDataHoraDesc(
            TipoEntidadeAuditoria tipo, Pageable pageable);

    // === BUSCAS POR USUARIO ===

    /**
     * Lista acoes de um usuario especifico.
     */
    @Query("SELECT a FROM AuditoriaCorregedoria a " +
           "WHERE a.usuario.id = :usuarioId " +
           "ORDER BY a.dataHora DESC")
    List<AuditoriaCorregedoria> findByUsuarioId(@Param("usuarioId") Long usuarioId);

    Page<AuditoriaCorregedoria> findByUsuarioIdOrderByDataHoraDesc(Long usuarioId, Pageable pageable);

    @Query("SELECT a FROM AuditoriaCorregedoria a " +
           "WHERE a.usuarioLogin = :login " +
           "ORDER BY a.dataHora DESC")
    List<AuditoriaCorregedoria> findByUsuarioLogin(@Param("login") String login);

    // === BUSCAS POR TIPO DE ACAO ===

    List<AuditoriaCorregedoria> findByTipoAcaoOrderByDataHoraDesc(TipoAcaoAuditoria tipoAcao);

    Page<AuditoriaCorregedoria> findByTipoAcaoOrderByDataHoraDesc(
            TipoAcaoAuditoria tipoAcao, Pageable pageable);

    // === BUSCAS POR PERIODO ===

    @Query("SELECT a FROM AuditoriaCorregedoria a " +
           "WHERE a.dataHora BETWEEN :inicio AND :fim " +
           "ORDER BY a.dataHora DESC")
    List<AuditoriaCorregedoria> findByPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    Page<AuditoriaCorregedoria> findByDataHoraBetweenOrderByDataHoraDesc(
            LocalDateTime inicio, LocalDateTime fim, Pageable pageable);

    // === BUSCAS COMBINADAS ===

    @Query(value = "SELECT a.* FROM auditoria_corregedoria a " +
           "WHERE (:tipoEntidade IS NULL OR a.tipo_entidade = CAST(:tipoEntidade AS VARCHAR)) " +
           "AND (:tipoAcao IS NULL OR a.tipo_acao = CAST(:tipoAcao AS VARCHAR)) " +
           "AND (:usuarioId IS NULL OR a.usuario_id = :usuarioId) " +
           "AND a.data_hora BETWEEN :inicio AND :fim " +
           "ORDER BY a.data_hora DESC",
           countQuery = "SELECT COUNT(*) FROM auditoria_corregedoria a " +
           "WHERE (:tipoEntidade IS NULL OR a.tipo_entidade = CAST(:tipoEntidade AS VARCHAR)) " +
           "AND (:tipoAcao IS NULL OR a.tipo_acao = CAST(:tipoAcao AS VARCHAR)) " +
           "AND (:usuarioId IS NULL OR a.usuario_id = :usuarioId) " +
           "AND a.data_hora BETWEEN :inicio AND :fim",
           nativeQuery = true)
    Page<AuditoriaCorregedoria> findComFiltros(
            @Param("tipoEntidade") String tipoEntidade,
            @Param("tipoAcao") String tipoAcao,
            @Param("usuarioId") Long usuarioId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            Pageable pageable);

    // === BUSCAS POR GCM RELACIONADO ===

    @Query("SELECT a FROM AuditoriaCorregedoria a " +
           "LEFT JOIN FETCH a.usuario " +
           "WHERE a.gcmRelacionado.id = :gcmId " +
           "ORDER BY a.dataHora DESC")
    List<AuditoriaCorregedoria> findByGcmRelacionado(@Param("gcmId") Long gcmId);

    Page<AuditoriaCorregedoria> findByGcmRelacionadoIdOrderByDataHoraDesc(
            Long gcmId, Pageable pageable);

    // === ULTIMAS ACOES ===

    /**
     * Lista as ultimas N acoes (para dashboard).
     */
    @Query("SELECT a FROM AuditoriaCorregedoria a " +
           "LEFT JOIN FETCH a.usuario " +
           "ORDER BY a.dataHora DESC")
    List<AuditoriaCorregedoria> findUltimasAcoes(Pageable pageable);

    /**
     * Lista as ultimas acoes criticas.
     */
    @Query("SELECT a FROM AuditoriaCorregedoria a " +
           "LEFT JOIN FETCH a.usuario " +
           "WHERE a.tipoAcao IN ('EXCLUIR', 'JULGAR_PAD', 'APLICAR_PENALIDADE', " +
           "'ARQUIVAR_DENUNCIA', 'INDICIAR') " +
           "ORDER BY a.dataHora DESC")
    List<AuditoriaCorregedoria> findUltimasAcoesCriticas(Pageable pageable);

    // === ESTATISTICAS ===

    /**
     * Conta acoes por tipo de acao em um periodo.
     */
    @Query("SELECT a.tipoAcao, COUNT(a) FROM AuditoriaCorregedoria a " +
           "WHERE a.dataHora >= :inicio " +
           "GROUP BY a.tipoAcao ORDER BY COUNT(a) DESC")
    List<Object[]> countByTipoAcao(@Param("inicio") LocalDateTime inicio);

    /**
     * Conta acoes por tipo de entidade em um periodo.
     */
    @Query("SELECT a.tipoEntidade, COUNT(a) FROM AuditoriaCorregedoria a " +
           "WHERE a.dataHora >= :inicio " +
           "GROUP BY a.tipoEntidade ORDER BY COUNT(a) DESC")
    List<Object[]> countByTipoEntidade(@Param("inicio") LocalDateTime inicio);

    /**
     * Conta acoes por usuario em um periodo.
     */
    @Query("SELECT a.usuarioNome, COUNT(a) as total FROM AuditoriaCorregedoria a " +
           "WHERE a.dataHora >= :inicio " +
           "GROUP BY a.usuarioNome ORDER BY total DESC")
    List<Object[]> countByUsuario(@Param("inicio") LocalDateTime inicio);

    /**
     * Conta acoes por dia em um periodo.
     */
    @Query(value = "SELECT DATE(data_hora) as dia, COUNT(*) as total " +
           "FROM auditoria_corregedoria " +
           "WHERE data_hora >= :inicio " +
           "GROUP BY DATE(data_hora) ORDER BY dia DESC", nativeQuery = true)
    List<Object[]> countByDia(@Param("inicio") LocalDateTime inicio);

    // === CONTAGENS ===

    long countByTipoEntidade(TipoEntidadeAuditoria tipoEntidade);

    long countByTipoAcao(TipoAcaoAuditoria tipoAcao);

    long countByUsuarioId(Long usuarioId);

    long countByDataHoraAfter(LocalDateTime data);

    @Query("SELECT COUNT(a) FROM AuditoriaCorregedoria a " +
           "WHERE a.tipoEntidade = :tipo AND a.entidadeId = :id")
    long countByEntidade(
            @Param("tipo") TipoEntidadeAuditoria tipo,
            @Param("id") Long id);

    // === BUSCA TEXTUAL ===

    @Query("SELECT a FROM AuditoriaCorregedoria a " +
           "WHERE LOWER(a.descricao) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "OR LOWER(a.entidadeIdentificador) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "OR LOWER(a.usuarioNome) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY a.dataHora DESC")
    Page<AuditoriaCorregedoria> buscarGeral(@Param("texto") String texto, Pageable pageable);

    // === LIMPEZA ===

    /**
     * Remove registros antigos (para manutencao).
     */
    @Query("DELETE FROM AuditoriaCorregedoria a WHERE a.dataHora < :limite")
    void deleteAntigosDe(@Param("limite") LocalDateTime limite);
}
