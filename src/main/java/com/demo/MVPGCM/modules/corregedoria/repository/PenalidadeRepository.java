package com.demo.MVPGCM.modules.corregedoria.repository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

import com.demo.MVPGCM.modules.corregedoria.model.Penalidade;
import com.demo.MVPGCM.modules.corregedoria.model.TipoPenalidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PenalidadeRepository extends JpaRepository<Penalidade, Long> {

    // === BUSCAS BASICAS ===

    List<Penalidade> findByTipoOrderByDataAplicacaoDesc(TipoPenalidade tipo);

    List<Penalidade> findAllByOrderByDataAplicacaoDesc();

    // === BUSCAS POR GCM (HISTORICO DISCIPLINAR) ===

    List<Penalidade> findByGcmIdOrderByDataAplicacaoDesc(Long gcmId);

    @Query("SELECT p FROM Penalidade p " +
           "LEFT JOIN FETCH p.sindicancia " +
           "LEFT JOIN FETCH p.pad " +
           "WHERE p.gcm.id = :gcmId " +
           "ORDER BY p.dataAplicacao DESC")
    List<Penalidade> findByGcmWithRelations(@Param("gcmId") Long gcmId);

    long countByGcmId(Long gcmId);

    // Contar penalidades graves de um GCM
    @Query("SELECT COUNT(p) FROM Penalidade p WHERE p.gcm.id = :gcmId " +
           "AND p.tipo IN ('SUSPENSAO', 'DEMISSAO', 'CASSACAO_APOSENTADORIA')")
    long countGravesByGcmId(@Param("gcmId") Long gcmId);

    // === QUERIES COM FETCH JOIN ===

    @Query("SELECT DISTINCT p FROM Penalidade p " +
           "LEFT JOIN FETCH p.gcm " +
           "LEFT JOIN FETCH p.sindicancia " +
           "LEFT JOIN FETCH p.pad " +
           "ORDER BY p.dataAplicacao DESC")
    List<Penalidade> findAllWithRelations();

    @Query("SELECT DISTINCT p FROM Penalidade p " +
           "LEFT JOIN FETCH p.gcm " +
           "LEFT JOIN FETCH p.sindicancia " +
           "LEFT JOIN FETCH p.pad " +
           "WHERE p.id = :id")
    Optional<Penalidade> findByIdWithRelations(@Param("id") Long id);

    // === CONTROLE DE SUSPENSOES ===

    // Suspensoes em curso
    @Query("SELECT p FROM Penalidade p WHERE p.tipo = 'SUSPENSAO' " +
           "AND p.dataInicioSuspensao <= :hoje AND p.dataFimSuspensao >= :hoje " +
           "ORDER BY p.dataFimSuspensao ASC")
    List<Penalidade> findSuspensoesEmCurso(@Param("hoje") LocalDate hoje);

    // Suspensoes pendentes de cumprimento
    @Query("SELECT p FROM Penalidade p WHERE p.tipo = 'SUSPENSAO' " +
           "AND p.cumprida = false " +
           "ORDER BY p.dataAplicacao ASC")
    List<Penalidade> findSuspensoesPendentes();

    // === CONTAGENS ===

    long countByTipo(TipoPenalidade tipo);

    long countByDataAplicacaoAfter(LocalDate data);

    @Query("SELECT COUNT(p) FROM Penalidade p WHERE p.cumprida = false AND p.tipo = 'SUSPENSAO'")
    long countPendentesCumprimento();

    // === ESTATISTICAS ===

    @Query("SELECT p.tipo, COUNT(p) FROM Penalidade p " +
           "WHERE p.dataAplicacao >= :inicio " +
           "GROUP BY p.tipo ORDER BY COUNT(p) DESC")
    List<Object[]> countByTipoAfter(@Param("inicio") LocalDate inicio);

    @Query("SELECT p.gcm.nome, COUNT(p) as total FROM Penalidade p " +
           "GROUP BY p.gcm.nome ORDER BY total DESC")
    List<Object[]> countByGcm();

    // Total de dias de suspensao no periodo
    @Query("SELECT COALESCE(SUM(p.diasSuspensao), 0) FROM Penalidade p " +
           "WHERE p.tipo = 'SUSPENSAO' AND p.dataAplicacao >= :inicio")
    Long sumDiasSuspensaoAfter(@Param("inicio") LocalDate inicio);

    // === PAGINACAO ===

    Page<Penalidade> findByTipoOrderByDataAplicacaoDesc(TipoPenalidade tipo, Pageable pageable);

    @Query(value = "SELECT p.* FROM penalidades p WHERE " +
           "(:tipo IS NULL OR p.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:gcmId IS NULL OR p.gcm_id = :gcmId) AND " +
           "(CAST(:cumprida AS BOOLEAN) IS NULL OR p.cumprida = :cumprida) AND " +
           "p.data_aplicacao BETWEEN :inicio AND :fim " +
           "ORDER BY p.data_aplicacao DESC",
           countQuery = "SELECT COUNT(*) FROM penalidades p WHERE " +
           "(:tipo IS NULL OR p.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:gcmId IS NULL OR p.gcm_id = :gcmId) AND " +
           "(CAST(:cumprida AS BOOLEAN) IS NULL OR p.cumprida = :cumprida) AND " +
           "p.data_aplicacao BETWEEN :inicio AND :fim",
           nativeQuery = true)
    Page<Penalidade> findComFiltros(
            @Param("tipo") String tipo,
            @Param("gcmId") Long gcmId,
            @Param("cumprida") Boolean cumprida,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            Pageable pageable);

    // === VINCULOS ===

    Optional<Penalidade> findBySindicanciaId(Long sindicanciaId);

    Optional<Penalidade> findByPadId(Long padId);

    boolean existsBySindicanciaId(Long sindicanciaId);

    boolean existsByPadId(Long padId);

    // === BUSCA TEXTUAL ===

    @Query("SELECT p FROM Penalidade p WHERE " +
           "LOWER(p.fundamentacao) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(p.gcm.nome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(p.numeroPortaria) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY p.dataAplicacao DESC")
    List<Penalidade> buscarGeral(@Param("texto") String texto);
}
