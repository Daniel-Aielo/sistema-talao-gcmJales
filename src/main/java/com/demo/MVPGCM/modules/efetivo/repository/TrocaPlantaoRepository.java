package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.StatusTroca;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TrocaPlantaoRepository extends JpaRepository<TrocaPlantao, Long> {

    // Listar por escala
    List<TrocaPlantao> findByEscalaOrderByDataSolicitacaoDesc(Escala escala);

    // Listar por status
    List<TrocaPlantao> findByStatusOrderByDataSolicitacaoDesc(StatusTroca status);

    // Listar pendentes para um GCM (onde ele e substituto)
    @Query("SELECT t FROM TrocaPlantao t WHERE t.substituto = :gcm AND t.status = 'PENDENTE' ORDER BY t.dataSolicitacao DESC")
    List<TrocaPlantao> findPendentesParaGcm(@Param("gcm") Gcm gcm);

    // Listar solicitacoes de um GCM (onde ele e solicitante)
    @Query("SELECT t FROM TrocaPlantao t WHERE t.solicitante = :gcm ORDER BY t.dataSolicitacao DESC")
    List<TrocaPlantao> findByGcmSolicitante(@Param("gcm") Gcm gcm);

    // Listar aguardando aprovacao (para supervisores)
    @Query("SELECT t FROM TrocaPlantao t WHERE t.status = 'ACEITA_SUBSTITUTO' ORDER BY t.data ASC")
    List<TrocaPlantao> findAguardandoAprovacao();

    // Listar trocas de uma data especifica
    List<TrocaPlantao> findByDataAndEscalaOrderByDataSolicitacaoDesc(LocalDate data, Escala escala);

    // Verificar se ja existe troca pendente/aprovada para mesma data e GCM
    @Query("SELECT COUNT(t) > 0 FROM TrocaPlantao t WHERE t.solicitante = :gcm AND t.data = :data " +
           "AND t.status IN ('PENDENTE', 'ACEITA_SUBSTITUTO', 'APROVADA')")
    boolean existsTrocaAtivaParaGcmNaData(@Param("gcm") Gcm gcm, @Param("data") LocalDate data);

    // Contar por status
    long countByStatus(StatusTroca status);

    // Contar pendentes para aprovacao
    @Query("SELECT COUNT(t) FROM TrocaPlantao t WHERE t.status = 'ACEITA_SUBSTITUTO'")
    long countAguardandoAprovacao();

    // Listar trocas recentes (ultimos 30 dias)
    @Query("SELECT t FROM TrocaPlantao t WHERE t.dataSolicitacao >= :dataLimite ORDER BY t.dataSolicitacao DESC")
    List<TrocaPlantao> findRecentes(@Param("dataLimite") java.time.LocalDateTime dataLimite);

    // === QUERIES COM PAGINACAO ===

    /**
     * Lista trocas com filtros e paginacao.
     * Filtra por: status, periodo (mes/ano), busca por nome de GCM.
     * Por padrao, mostra trocas dos ultimos 60 dias OU pendentes (independente da data).
     */
    @Query(value = "SELECT t.* FROM trocas_plantao t " +
           "LEFT JOIN gcms gs ON t.solicitante_id = gs.id " +
           "LEFT JOIN gcms gsu ON t.substituto_id = gsu.id " +
           "WHERE (:status IS NULL OR t.status = CAST(:status AS VARCHAR)) " +
           "AND (:mes IS NULL OR EXTRACT(MONTH FROM t.data) = :mes) " +
           "AND (:ano IS NULL OR EXTRACT(YEAR FROM t.data) = :ano) " +
           "AND (:busca IS NULL OR :busca = '' " +
           "     OR LOWER(gs.nome) LIKE LOWER(CONCAT('%', :busca, '%')) " +
           "     OR LOWER(gsu.nome) LIKE LOWER(CONCAT('%', :busca, '%'))) " +
           "ORDER BY t.data_solicitacao DESC",
           countQuery = "SELECT COUNT(*) FROM trocas_plantao t " +
           "LEFT JOIN gcms gs ON t.solicitante_id = gs.id " +
           "LEFT JOIN gcms gsu ON t.substituto_id = gsu.id " +
           "WHERE (:status IS NULL OR t.status = CAST(:status AS VARCHAR)) " +
           "AND (:mes IS NULL OR EXTRACT(MONTH FROM t.data) = :mes) " +
           "AND (:ano IS NULL OR EXTRACT(YEAR FROM t.data) = :ano) " +
           "AND (:busca IS NULL OR :busca = '' " +
           "     OR LOWER(gs.nome) LIKE LOWER(CONCAT('%', :busca, '%')) " +
           "     OR LOWER(gsu.nome) LIKE LOWER(CONCAT('%', :busca, '%')))",
           nativeQuery = true)
    Page<TrocaPlantao> findComFiltros(
        @Param("status") String status,
        @Param("mes") Integer mes,
        @Param("ano") Integer ano,
        @Param("busca") String busca,
        Pageable pageable);

    /**
     * Lista trocas recentes (ultimos N dias) OU pendentes/aguardando aprovacao.
     * Usado como visualizacao padrao.
     */
    @Query("SELECT t FROM TrocaPlantao t " +
           "WHERE t.dataSolicitacao >= :dataLimite " +
           "   OR t.status IN ('PENDENTE', 'ACEITA_SUBSTITUTO') " +
           "ORDER BY " +
           "  CASE WHEN t.status IN ('PENDENTE', 'ACEITA_SUBSTITUTO') THEN 0 ELSE 1 END, " +
           "  t.dataSolicitacao DESC")
    Page<TrocaPlantao> findRecentesOuPendentes(
        @Param("dataLimite") LocalDateTime dataLimite,
        Pageable pageable);

    /**
     * Lista trocas por status com paginacao.
     */
    Page<TrocaPlantao> findByStatusOrderByDataSolicitacaoDesc(StatusTroca status, Pageable pageable);

    /**
     * Lista aguardando aprovacao com paginacao.
     */
    @Query("SELECT t FROM TrocaPlantao t WHERE t.status = 'ACEITA_SUBSTITUTO' ORDER BY t.data ASC")
    Page<TrocaPlantao> findAguardandoAprovacaoPaginado(Pageable pageable);

    /**
     * Busca por nome de GCM (solicitante ou substituto).
     */
    @Query("SELECT t FROM TrocaPlantao t " +
           "WHERE LOWER(t.solicitante.nome) LIKE LOWER(CONCAT('%', :busca, '%')) " +
           "   OR LOWER(t.substituto.nome) LIKE LOWER(CONCAT('%', :busca, '%')) " +
           "ORDER BY t.dataSolicitacao DESC")
    Page<TrocaPlantao> findByBusca(@Param("busca") String busca, Pageable pageable);

    /**
     * Lista trocas de um periodo especifico (mes/ano).
     */
    @Query("SELECT t FROM TrocaPlantao t " +
           "WHERE MONTH(t.data) = :mes AND YEAR(t.data) = :ano " +
           "ORDER BY t.dataSolicitacao DESC")
    Page<TrocaPlantao> findByPeriodo(
        @Param("mes") int mes,
        @Param("ano") int ano,
        Pageable pageable);

    /**
     * Anos disponiveis para filtro.
     */
    @Query("SELECT DISTINCT YEAR(t.data) FROM TrocaPlantao t ORDER BY YEAR(t.data) DESC")
    List<Integer> findAnosDisponiveis();

    // === METODOS MEU PERFIL ===

    /**
     * Busca trocas onde o GCM e solicitante ou substituto.
     */
    @Query("SELECT t FROM TrocaPlantao t WHERE t.solicitante.id = :gcmId OR t.substituto.id = :gcmId ORDER BY t.dataSolicitacao DESC")
    List<TrocaPlantao> findBySolicitanteIdOrSubstitutoId(@Param("gcmId") Long gcmId);

    /**
     * Busca trocas pendentes onde o GCM e o substituto.
     */
    @Query("SELECT t FROM TrocaPlantao t WHERE t.substituto.id = :gcmId AND t.status = :status ORDER BY t.dataSolicitacao DESC")
    List<TrocaPlantao> findBySubstitutoIdAndStatus(@Param("gcmId") Long gcmId, @Param("status") StatusTroca status);

    // === VISIBILIDADE DE TALOES POR TURNO ===

    /**
     * Busca trocas aprovadas onde o GCM e o SOLICITANTE na data especificada.
     * Usado para identificar quando o GCM foi substituido (esta de folga).
     */
    @Query("SELECT DISTINCT t FROM TrocaPlantao t LEFT JOIN t.itens i WHERE t.solicitante.id = :gcmId " +
           "AND (t.data = :data OR i.data = :data) AND t.status = 'APROVADA'")
    List<TrocaPlantao> findAprovadasComoSolicitanteNaData(@Param("gcmId") Long gcmId, @Param("data") LocalDate data);

    /**
     * Busca trocas aprovadas onde o GCM e o SUBSTITUTO na data especificada.
     * Usado para identificar quando o GCM esta cobrindo outro turno.
     */
    @Query("SELECT DISTINCT t FROM TrocaPlantao t LEFT JOIN t.itens i WHERE t.substituto.id = :gcmId " +
           "AND (t.data = :data OR i.data = :data) AND t.status = 'APROVADA'")
    List<TrocaPlantao> findAprovadasComoSubstitutoNaData(@Param("gcmId") Long gcmId, @Param("data") LocalDate data);

    /**
     * Busca trocas de uma escala especifica.
     */
    List<TrocaPlantao> findByEscalaId(Long escalaId);

    /**
     * Remove todas as trocas de uma escala.
     */
    @Modifying
    @Transactional
    void deleteByEscalaId(Long escalaId);
}
