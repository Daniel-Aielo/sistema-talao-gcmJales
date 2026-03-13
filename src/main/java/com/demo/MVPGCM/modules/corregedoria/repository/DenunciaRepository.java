package com.demo.MVPGCM.modules.corregedoria.repository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.StatusDenuncia;
import com.demo.MVPGCM.modules.corregedoria.model.TipoDenuncia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DenunciaRepository extends JpaRepository<Denuncia, Long> {

    // === BUSCAS BASICAS ===

    Optional<Denuncia> findByProtocolo(String protocolo);

    List<Denuncia> findByStatusOrderByDataRecebimentoDesc(StatusDenuncia status);

    List<Denuncia> findByTipoOrderByDataRecebimentoDesc(TipoDenuncia tipo);

    List<Denuncia> findAllByOrderByDataRecebimentoDesc();

    // === QUERIES COM FETCH JOIN ===

    @Query("SELECT DISTINCT d FROM Denuncia d " +
           "LEFT JOIN FETCH d.gcmDenunciado " +
           "LEFT JOIN FETCH d.usuarioParecer " +
           "WHERE d.status = :status " +
           "ORDER BY d.dataRecebimento DESC")
    List<Denuncia> findByStatusWithRelations(@Param("status") StatusDenuncia status);

    @Query("SELECT DISTINCT d FROM Denuncia d " +
           "LEFT JOIN FETCH d.gcmDenunciado " +
           "LEFT JOIN FETCH d.usuarioParecer " +
           "ORDER BY d.dataRecebimento DESC")
    List<Denuncia> findAllWithRelations();

    @Query("SELECT DISTINCT d FROM Denuncia d " +
           "LEFT JOIN FETCH d.gcmDenunciado " +
           "LEFT JOIN FETCH d.usuarioParecer " +
           "LEFT JOIN FETCH d.sindicancia " +
           "LEFT JOIN FETCH d.pad " +
           "WHERE d.id = :id")
    Optional<Denuncia> findByIdWithRelations(@Param("id") Long id);

    // === BUSCAS POR GCM ===

    List<Denuncia> findByGcmDenunciadoIdOrderByDataRecebimentoDesc(Long gcmId);

    @Query("SELECT d FROM Denuncia d WHERE d.gcmDenunciado.id = :gcmId " +
           "AND d.status NOT IN ('IMPROCEDENTE', 'ARQUIVADA') " +
           "ORDER BY d.dataRecebimento DESC")
    List<Denuncia> findPendentesporGcm(@Param("gcmId") Long gcmId);

    long countByGcmDenunciadoId(Long gcmId);

    // === BUSCAS POR PERIODO ===

    List<Denuncia> findByDataRecebimentoBetweenOrderByDataRecebimentoDesc(
            LocalDateTime inicio, LocalDateTime fim);

    @Query("SELECT d FROM Denuncia d WHERE d.dataRecebimento >= :inicio " +
           "AND d.status = :status ORDER BY d.dataRecebimento DESC")
    List<Denuncia> findByPeriodoEStatus(
            @Param("inicio") LocalDateTime inicio,
            @Param("status") StatusDenuncia status);

    // === CONTAGENS ===

    long countByStatus(StatusDenuncia status);

    long countByTipo(TipoDenuncia tipo);

    long countByDataRecebimentoAfter(LocalDateTime data);

    @Query("SELECT COUNT(d) FROM Denuncia d WHERE d.dataRecebimento >= :inicio AND d.status = :status")
    long countByPeriodoEStatus(@Param("inicio") LocalDateTime inicio, @Param("status") StatusDenuncia status);

    // === ESTATISTICAS ===

    @Query("SELECT d.tipo, COUNT(d) FROM Denuncia d " +
           "WHERE d.dataRecebimento >= :inicio " +
           "GROUP BY d.tipo ORDER BY COUNT(d) DESC")
    List<Object[]> countByTipoAfter(@Param("inicio") LocalDateTime inicio);

    @Query("SELECT d.status, COUNT(d) FROM Denuncia d " +
           "WHERE d.dataRecebimento >= :inicio " +
           "GROUP BY d.status ORDER BY COUNT(d) DESC")
    List<Object[]> countByStatusAfter(@Param("inicio") LocalDateTime inicio);

    @Query("SELECT d.gcmDenunciado.nome, COUNT(d) as total FROM Denuncia d " +
           "WHERE d.dataRecebimento >= :inicio " +
           "GROUP BY d.gcmDenunciado.nome ORDER BY total DESC")
    List<Object[]> countByGcmAfter(@Param("inicio") LocalDateTime inicio);

    // === PAGINACAO ===

    Page<Denuncia> findByStatusOrderByDataRecebimentoDesc(StatusDenuncia status, Pageable pageable);

    @Query(value = "SELECT d.* FROM denuncias d WHERE " +
           "(:status IS NULL OR d.status = CAST(:status AS VARCHAR)) AND " +
           "(:tipo IS NULL OR d.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:gcmId IS NULL OR d.gcm_denunciado_id = :gcmId) AND " +
           "d.data_recebimento BETWEEN :inicio AND :fim " +
           "ORDER BY d.data_recebimento DESC",
           countQuery = "SELECT COUNT(*) FROM denuncias d WHERE " +
           "(:status IS NULL OR d.status = CAST(:status AS VARCHAR)) AND " +
           "(:tipo IS NULL OR d.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:gcmId IS NULL OR d.gcm_denunciado_id = :gcmId) AND " +
           "d.data_recebimento BETWEEN :inicio AND :fim",
           nativeQuery = true)
    Page<Denuncia> findComFiltros(
            @Param("status") String status,
            @Param("tipo") String tipo,
            @Param("gcmId") Long gcmId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            Pageable pageable);

    // === GERACAO DE PROTOCOLO ===

    @Query("SELECT COUNT(d) FROM Denuncia d WHERE d.dataRecebimento BETWEEN :inicio AND :fim")
    long countByDataRecebimentoBetween(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT COALESCE(MAX(d.id), 0) FROM Denuncia d")
    Long findMaxId();

    // === BUSCA TEXTUAL ===

    @Query("SELECT d FROM Denuncia d WHERE " +
           "LOWER(d.protocolo) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(d.descricao) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(d.denuncianteNome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(d.gcmDenunciado.nome) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY d.dataRecebimento DESC")
    List<Denuncia> buscarGeral(@Param("texto") String texto);

    // === ALERTAS ===

    // Denuncias pendentes de analise ha mais de X dias
    @Query("SELECT d FROM Denuncia d WHERE d.status = 'RECEBIDA' " +
           "AND d.dataRecebimento < :limite ORDER BY d.dataRecebimento ASC")
    List<Denuncia> findPendentesAntigas(@Param("limite") LocalDateTime limite);

    // Denuncias em analise ha mais de X dias
    @Query("SELECT d FROM Denuncia d WHERE d.status = 'EM_ANALISE' " +
           "AND d.dataRecebimento < :limite ORDER BY d.dataRecebimento ASC")
    List<Denuncia> findEmAnaliseAntigas(@Param("limite") LocalDateTime limite);
}
