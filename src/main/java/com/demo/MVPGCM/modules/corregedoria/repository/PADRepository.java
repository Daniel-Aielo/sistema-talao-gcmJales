package com.demo.MVPGCM.modules.corregedoria.repository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.repository.PADRepository;

import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.modules.corregedoria.model.StatusPAD;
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
public interface PADRepository extends JpaRepository<PAD, Long> {

    // === BUSCAS BASICAS ===

    Optional<PAD> findByNumero(String numero);

    List<PAD> findByStatusOrderByDataInstauracaoDesc(StatusPAD status);

    List<PAD> findAllByOrderByDataInstauracaoDesc();

    // === QUERIES COM FETCH JOIN ===

    @Query("SELECT DISTINCT p FROM PAD p " +
           "LEFT JOIN FETCH p.gcmAcusado " +
           "LEFT JOIN FETCH p.gcmRelator " +
           "LEFT JOIN FETCH p.denuncia " +
           "LEFT JOIN FETCH p.sindicancia " +
           "WHERE p.status = :status " +
           "ORDER BY p.dataInstauracao DESC")
    List<PAD> findByStatusWithRelations(@Param("status") StatusPAD status);

    @Query("SELECT DISTINCT p FROM PAD p " +
           "LEFT JOIN FETCH p.gcmAcusado " +
           "LEFT JOIN FETCH p.gcmRelator " +
           "LEFT JOIN FETCH p.denuncia " +
           "LEFT JOIN FETCH p.sindicancia " +
           "ORDER BY p.dataInstauracao DESC")
    List<PAD> findAllWithRelations();

    @Query("SELECT DISTINCT p FROM PAD p " +
           "LEFT JOIN FETCH p.gcmAcusado " +
           "LEFT JOIN FETCH p.gcmRelator " +
           "LEFT JOIN FETCH p.denuncia " +
           "LEFT JOIN FETCH p.sindicancia " +
           "LEFT JOIN FETCH p.penalidade " +
           "WHERE p.id = :id")
    Optional<PAD> findByIdWithRelations(@Param("id") Long id);

    // === BUSCAS POR GCM ===

    List<PAD> findByGcmAcusadoIdOrderByDataInstauracaoDesc(Long gcmId);

    List<PAD> findByGcmRelatorIdOrderByDataInstauracaoDesc(Long gcmId);

    @Query("SELECT p FROM PAD p WHERE p.gcmAcusado.id = :gcmId " +
           "AND p.status NOT IN ('ARQUIVADO', 'ABSOLVIDO', 'CONDENADO') " +
           "ORDER BY p.dataInstauracao DESC")
    List<PAD> findEmAndamentoPorGcm(@Param("gcmId") Long gcmId);

    long countByGcmAcusadoId(Long gcmId);

    // === CONTROLE DE PRAZOS ===

    // PADs com prazo vencido
    @Query("SELECT p FROM PAD p WHERE p.prazo < :hoje " +
           "AND p.status NOT IN ('ARQUIVADO', 'ABSOLVIDO', 'CONDENADO', 'SUSPENSO') " +
           "ORDER BY p.prazo ASC")
    List<PAD> findComPrazoVencido(@Param("hoje") LocalDate hoje);

    // PADs com prazo proximo de vencer (10 dias)
    @Query("SELECT p FROM PAD p WHERE p.prazo BETWEEN :hoje AND :limite " +
           "AND p.status NOT IN ('ARQUIVADO', 'ABSOLVIDO', 'CONDENADO', 'SUSPENSO') " +
           "ORDER BY p.prazo ASC")
    List<PAD> findComPrazoProximoVencer(
            @Param("hoje") LocalDate hoje,
            @Param("limite") LocalDate limite);

    // PADs com prazo de defesa vencido
    @Query("SELECT p FROM PAD p WHERE p.prazoDefesa < :hoje " +
           "AND p.dataDefesa IS NULL " +
           "AND p.status IN ('INDICIADO', 'EM_DEFESA') " +
           "ORDER BY p.prazoDefesa ASC")
    List<PAD> findComPrazoDefesaVencido(@Param("hoje") LocalDate hoje);

    // === CONTAGENS ===

    long countByStatus(StatusPAD status);

    long countByDataInstauracaoAfter(LocalDate data);

    @Query("SELECT COUNT(p) FROM PAD p WHERE p.status NOT IN ('ARQUIVADO', 'ABSOLVIDO', 'CONDENADO', 'SUSPENSO')")
    long countEmAndamento();

    // === ESTATISTICAS ===

    @Query("SELECT p.status, COUNT(p) FROM PAD p " +
           "WHERE p.dataInstauracao >= :inicio " +
           "GROUP BY p.status ORDER BY COUNT(p) DESC")
    List<Object[]> countByStatusAfter(@Param("inicio") LocalDate inicio);

    @Query("SELECT p.gcmAcusado.nome, COUNT(p) as total FROM PAD p " +
           "GROUP BY p.gcmAcusado.nome ORDER BY total DESC")
    List<Object[]> countByGcmAcusado();

    // Taxa de condenacao
    @Query("SELECT COUNT(p) FROM PAD p WHERE p.status = 'CONDENADO' AND p.dataInstauracao >= :inicio")
    long countCondenados(@Param("inicio") LocalDate inicio);

    @Query("SELECT COUNT(p) FROM PAD p WHERE p.status IN ('ARQUIVADO', 'ABSOLVIDO', 'CONDENADO') AND p.dataInstauracao >= :inicio")
    long countFinalizados(@Param("inicio") LocalDate inicio);

    // Media de dias para conclusao
    @Query(value = "SELECT AVG(EXTRACT(DAY FROM (data_conclusao - data_instauracao))) " +
           "FROM pads WHERE status IN ('ARQUIVADO', 'ABSOLVIDO', 'CONDENADO') " +
           "AND data_conclusao IS NOT NULL", nativeQuery = true)
    Double calcularMediaDiasConclusao();

    // === PAGINACAO ===

    Page<PAD> findByStatusOrderByDataInstauracaoDesc(StatusPAD status, Pageable pageable);

    @Query(value = "SELECT p.* FROM pads p WHERE " +
           "(:status IS NULL OR p.status = CAST(:status AS VARCHAR)) AND " +
           "(:gcmAcusadoId IS NULL OR p.gcm_acusado_id = :gcmAcusadoId) AND " +
           "(:gcmRelatorId IS NULL OR p.gcm_relator_id = :gcmRelatorId) AND " +
           "p.data_instauracao BETWEEN :inicio AND :fim " +
           "ORDER BY p.data_instauracao DESC",
           countQuery = "SELECT COUNT(*) FROM pads p WHERE " +
           "(:status IS NULL OR p.status = CAST(:status AS VARCHAR)) AND " +
           "(:gcmAcusadoId IS NULL OR p.gcm_acusado_id = :gcmAcusadoId) AND " +
           "(:gcmRelatorId IS NULL OR p.gcm_relator_id = :gcmRelatorId) AND " +
           "p.data_instauracao BETWEEN :inicio AND :fim",
           nativeQuery = true)
    Page<PAD> findComFiltros(
            @Param("status") String status,
            @Param("gcmAcusadoId") Long gcmAcusadoId,
            @Param("gcmRelatorId") Long gcmRelatorId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            Pageable pageable);

    // === GERACAO DE NUMERO ===

    @Query("SELECT COUNT(p) FROM PAD p WHERE YEAR(p.dataInstauracao) = :ano")
    long countByAno(@Param("ano") int ano);

    @Query("SELECT COALESCE(MAX(p.id), 0) FROM PAD p")
    Long findMaxId();

    // === BUSCA TEXTUAL ===

    @Query("SELECT p FROM PAD p WHERE " +
           "LOWER(p.numero) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(p.fatos) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(p.gcmAcusado.nome) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY p.dataInstauracao DESC")
    List<PAD> buscarGeral(@Param("texto") String texto);

    // === VINCULOS ===

    Optional<PAD> findByDenunciaId(Long denunciaId);

    Optional<PAD> findBySindicanciaId(Long sindicanciaId);

    boolean existsByDenunciaId(Long denunciaId);

    boolean existsBySindicanciaId(Long sindicanciaId);
}
