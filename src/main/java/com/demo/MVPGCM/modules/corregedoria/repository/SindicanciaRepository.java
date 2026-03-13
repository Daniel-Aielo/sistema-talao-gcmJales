package com.demo.MVPGCM.modules.corregedoria.repository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.StatusSindicancia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SindicanciaRepository extends JpaRepository<Sindicancia, Long> {

    // === BUSCAS BASICAS ===

    Optional<Sindicancia> findByNumero(String numero);

    List<Sindicancia> findByStatusOrderByDataAberturaDesc(StatusSindicancia status);

    List<Sindicancia> findAllByOrderByDataAberturaDesc();

    // === QUERIES COM FETCH JOIN ===

    @Query("SELECT DISTINCT s FROM Sindicancia s " +
           "LEFT JOIN FETCH s.gcmSindicado " +
           "LEFT JOIN FETCH s.gcmSindicante " +
           "LEFT JOIN FETCH s.denuncia " +
           "WHERE s.status = :status " +
           "ORDER BY s.dataAbertura DESC")
    List<Sindicancia> findByStatusWithRelations(@Param("status") StatusSindicancia status);

    @Query("SELECT DISTINCT s FROM Sindicancia s " +
           "LEFT JOIN FETCH s.gcmSindicado " +
           "LEFT JOIN FETCH s.gcmSindicante " +
           "LEFT JOIN FETCH s.denuncia " +
           "ORDER BY s.dataAbertura DESC")
    List<Sindicancia> findAllWithRelations();

    @Query("SELECT DISTINCT s FROM Sindicancia s " +
           "LEFT JOIN FETCH s.gcmSindicado " +
           "LEFT JOIN FETCH s.gcmSindicante " +
           "LEFT JOIN FETCH s.denuncia " +
           "LEFT JOIN FETCH s.pad " +
           "LEFT JOIN FETCH s.penalidade " +
           "WHERE s.id = :id")
    Optional<Sindicancia> findByIdWithRelations(@Param("id") Long id);

    // === BUSCAS POR GCM ===

    List<Sindicancia> findByGcmSindicadoIdOrderByDataAberturaDesc(Long gcmId);

    List<Sindicancia> findByGcmSindicanteIdOrderByDataAberturaDesc(Long gcmId);

    @Query("SELECT s FROM Sindicancia s WHERE s.gcmSindicado.id = :gcmId " +
           "AND s.status IN ('EM_ANDAMENTO', 'PRORROGADA') " +
           "ORDER BY s.dataAbertura DESC")
    List<Sindicancia> findEmAndamentoPorGcm(@Param("gcmId") Long gcmId);

    long countByGcmSindicadoId(Long gcmId);

    // === CONTROLE DE PRAZOS ===

    // Sindicancias com prazo vencido
    @Query("SELECT s FROM Sindicancia s WHERE s.prazo < :hoje " +
           "AND s.status IN ('EM_ANDAMENTO', 'PRORROGADA') " +
           "ORDER BY s.prazo ASC")
    List<Sindicancia> findComPrazoVencido(@Param("hoje") LocalDate hoje);

    // Sindicancias com prazo proximo de vencer (5 dias)
    @Query("SELECT s FROM Sindicancia s WHERE s.prazo BETWEEN :hoje AND :limite " +
           "AND s.status IN ('EM_ANDAMENTO', 'PRORROGADA') " +
           "ORDER BY s.prazo ASC")
    List<Sindicancia> findComPrazoProximoVencer(
            @Param("hoje") LocalDate hoje,
            @Param("limite") LocalDate limite);

    // === CONTAGENS ===

    long countByStatus(StatusSindicancia status);

    long countByDataAberturaAfter(LocalDate data);

    @Query("SELECT COUNT(s) FROM Sindicancia s WHERE s.status IN ('EM_ANDAMENTO', 'PRORROGADA')")
    long countEmAndamento();

    // === ESTATISTICAS ===

    @Query("SELECT s.status, COUNT(s) FROM Sindicancia s " +
           "WHERE s.dataAbertura >= :inicio " +
           "GROUP BY s.status ORDER BY COUNT(s) DESC")
    List<Object[]> countByStatusAfter(@Param("inicio") LocalDate inicio);

    @Query("SELECT s.gcmSindicado.nome, COUNT(s) as total FROM Sindicancia s " +
           "GROUP BY s.gcmSindicado.nome ORDER BY total DESC")
    List<Object[]> countByGcmSindicado();

    @Query("SELECT s.gcmSindicante.nome, COUNT(s) as total FROM Sindicancia s " +
           "GROUP BY s.gcmSindicante.nome ORDER BY total DESC")
    List<Object[]> countByGcmSindicante();

    // Media de dias para conclusao
    @Query(value = "SELECT AVG(EXTRACT(DAY FROM (data_conclusao - data_abertura))) " +
           "FROM sindicancias WHERE status NOT IN ('EM_ANDAMENTO', 'PRORROGADA') " +
           "AND data_conclusao IS NOT NULL", nativeQuery = true)
    Double calcularMediaDiasConclusao();

    // === PAGINACAO ===

    Page<Sindicancia> findByStatusOrderByDataAberturaDesc(StatusSindicancia status, Pageable pageable);

    @Query(value = "SELECT s.* FROM sindicancias s WHERE " +
           "(:status IS NULL OR s.status = CAST(:status AS VARCHAR)) AND " +
           "(:gcmSindicadoId IS NULL OR s.gcm_sindicado_id = :gcmSindicadoId) AND " +
           "(:gcmSindicanteId IS NULL OR s.gcm_sindicante_id = :gcmSindicanteId) AND " +
           "s.data_abertura BETWEEN :inicio AND :fim " +
           "ORDER BY s.data_abertura DESC",
           countQuery = "SELECT COUNT(*) FROM sindicancias s WHERE " +
           "(:status IS NULL OR s.status = CAST(:status AS VARCHAR)) AND " +
           "(:gcmSindicadoId IS NULL OR s.gcm_sindicado_id = :gcmSindicadoId) AND " +
           "(:gcmSindicanteId IS NULL OR s.gcm_sindicante_id = :gcmSindicanteId) AND " +
           "s.data_abertura BETWEEN :inicio AND :fim",
           nativeQuery = true)
    Page<Sindicancia> findComFiltros(
            @Param("status") String status,
            @Param("gcmSindicadoId") Long gcmSindicadoId,
            @Param("gcmSindicanteId") Long gcmSindicanteId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            Pageable pageable);

    // === GERACAO DE NUMERO ===

    @Query("SELECT COUNT(s) FROM Sindicancia s WHERE YEAR(s.dataAbertura) = :ano")
    long countByAno(@Param("ano") int ano);

    @Query("SELECT COALESCE(MAX(s.id), 0) FROM Sindicancia s")
    Long findMaxId();

    // === BUSCA TEXTUAL ===

    @Query("SELECT s FROM Sindicancia s WHERE " +
           "LOWER(s.numero) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(s.fatos) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(s.gcmSindicado.nome) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY s.dataAbertura DESC")
    List<Sindicancia> buscarGeral(@Param("texto") String texto);

    // === VINCULO COM DENUNCIA ===

    Optional<Sindicancia> findByDenunciaId(Long denunciaId);

    boolean existsByDenunciaId(Long denunciaId);
}
