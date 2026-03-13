package com.demo.MVPGCM.modules.mariapenha.repository;
import com.demo.MVPGCM.modules.mariapenha.repository.VisitaMariaPenhaRepository;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoVisita;
import com.demo.MVPGCM.modules.mariapenha.model.VisitaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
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
public interface VisitaMariaPenhaRepository extends JpaRepository<VisitaMariaPenha, Long> {

    // === BUSCA BASICA ===

    List<VisitaMariaPenha> findAllByOrderByDataHoraDesc();

    // === BUSCA POR VITIMA ===

    List<VisitaMariaPenha> findByVitimaOrderByDataHoraDesc(VitimaMariaPenha vitima);

    List<VisitaMariaPenha> findByVitimaIdOrderByDataHoraDesc(Long vitimaId);

    long countByVitimaId(Long vitimaId);

    Optional<VisitaMariaPenha> findFirstByVitimaOrderByDataHoraDesc(VitimaMariaPenha vitima);

    Optional<VisitaMariaPenha> findFirstByVitimaIdOrderByDataHoraDesc(Long vitimaId);

    // === BUSCA POR GCM ===

    List<VisitaMariaPenha> findByGcmOrderByDataHoraDesc(Gcm gcm);

    List<VisitaMariaPenha> findByGcmIdOrderByDataHoraDesc(Long gcmId);

    long countByGcmId(Long gcmId);

    // === BUSCA POR SITUACAO ===

    List<VisitaMariaPenha> findBySituacaoOrderByDataHoraDesc(SituacaoVisita situacao);

    @Query("SELECT v FROM VisitaMariaPenha v WHERE v.situacao IN ('CONTATO_AGRESSOR', 'DESCUMPRIMENTO', 'EMERGENCIA', 'AMEACA', 'AGRESSAO') ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findComAlerta();

    @Query("SELECT v FROM VisitaMariaPenha v WHERE v.situacao IN ('EMERGENCIA', 'AGRESSAO') ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findGraves();

    // === BUSCA POR PERIODO ===

    @Query("SELECT v FROM VisitaMariaPenha v WHERE v.dataHora >= :inicio AND v.dataHora < :fim ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT v FROM VisitaMariaPenha v WHERE v.dataHora >= :inicioHoje AND v.dataHora < :fimHoje ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findHoje(@Param("inicioHoje") LocalDateTime inicioHoje, @Param("fimHoje") LocalDateTime fimHoje);

    @Query("SELECT COUNT(v) FROM VisitaMariaPenha v WHERE v.dataHora >= :inicioHoje AND v.dataHora < :fimHoje")
    long countHoje(@Param("inicioHoje") LocalDateTime inicioHoje, @Param("fimHoje") LocalDateTime fimHoje);

    // === BUSCA POR VITIMA E PERIODO ===

    @Query("SELECT v FROM VisitaMariaPenha v WHERE v.vitima.id = :vitimaId AND v.dataHora >= :inicio AND v.dataHora < :fim ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findByVitimaEPeriodo(
        @Param("vitimaId") Long vitimaId,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );

    // === BUSCA POR GCM E PERIODO ===

    @Query("SELECT v FROM VisitaMariaPenha v WHERE v.gcm.id = :gcmId AND v.dataHora >= :inicio AND v.dataHora < :fim ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findByGcmEPeriodo(
        @Param("gcmId") Long gcmId,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );

    // === BUSCA PAGINADA ===

    Page<VisitaMariaPenha> findAllByOrderByDataHoraDesc(Pageable pageable);

    @Query(value = "SELECT v.* FROM visitas_maria_penha v WHERE " +
           "(:situacao IS NULL OR v.situacao = CAST(:situacao AS VARCHAR)) AND " +
           "(:vitimaId IS NULL OR v.vitima_id = :vitimaId) AND " +
           "(:gcmId IS NULL OR v.gcm_id = :gcmId) AND " +
           "(CAST(:dataInicio AS TIMESTAMP) IS NULL OR v.data_hora >= :dataInicio) AND " +
           "(CAST(:dataFim AS TIMESTAMP) IS NULL OR v.data_hora <= :dataFim) " +
           "ORDER BY v.data_hora DESC",
           countQuery = "SELECT COUNT(*) FROM visitas_maria_penha v WHERE " +
           "(:situacao IS NULL OR v.situacao = CAST(:situacao AS VARCHAR)) AND " +
           "(:vitimaId IS NULL OR v.vitima_id = :vitimaId) AND " +
           "(:gcmId IS NULL OR v.gcm_id = :gcmId) AND " +
           "(CAST(:dataInicio AS TIMESTAMP) IS NULL OR v.data_hora >= :dataInicio) AND " +
           "(CAST(:dataFim AS TIMESTAMP) IS NULL OR v.data_hora <= :dataFim)",
           nativeQuery = true)
    Page<VisitaMariaPenha> buscarComFiltrosPaginado(
        @Param("situacao") String situacao,
        @Param("vitimaId") Long vitimaId,
        @Param("gcmId") Long gcmId,
        @Param("dataInicio") LocalDateTime dataInicio,
        @Param("dataFim") LocalDateTime dataFim,
        Pageable pageable
    );

    // === COM COORDENADAS ===

    @Query("SELECT v FROM VisitaMariaPenha v WHERE v.latitudeCheckin IS NOT NULL AND v.longitudeCheckin IS NOT NULL ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findComCoordenadas();

    @Query("SELECT v FROM VisitaMariaPenha v WHERE " +
           "v.latitudeCheckin IS NOT NULL AND v.longitudeCheckin IS NOT NULL AND " +
           "v.dataHora >= :inicio AND v.dataHora < :fim " +
           "ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findComCoordenadasPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // === VISITAS COM OCORRENCIA ===

    @Query("SELECT v FROM VisitaMariaPenha v WHERE v.ocorrenciaGerada IS NOT NULL ORDER BY v.dataHora DESC")
    List<VisitaMariaPenha> findComOcorrencia();

    // === ESTATISTICAS ===

    @Query("SELECT v.situacao, COUNT(v) FROM VisitaMariaPenha v GROUP BY v.situacao ORDER BY COUNT(v) DESC")
    List<Object[]> countPorSituacao();

    @Query("SELECT v.situacao, COUNT(v) FROM VisitaMariaPenha v WHERE v.dataHora >= :inicio AND v.dataHora < :fim GROUP BY v.situacao ORDER BY COUNT(v) DESC")
    List<Object[]> countPorSituacaoPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT v.gcm.id, v.gcm.nome, COUNT(v) FROM VisitaMariaPenha v GROUP BY v.gcm.id, v.gcm.nome ORDER BY COUNT(v) DESC")
    List<Object[]> countPorGcm();

    @Query("SELECT CAST(v.dataHora AS LocalDate), COUNT(v) FROM VisitaMariaPenha v WHERE v.dataHora >= :inicio AND v.dataHora < :fim GROUP BY CAST(v.dataHora AS LocalDate) ORDER BY CAST(v.dataHora AS LocalDate)")
    List<Object[]> countPorDia(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT COUNT(v) FROM VisitaMariaPenha v WHERE v.dataHora >= :inicio AND v.dataHora < :fim")
    long countPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT COUNT(DISTINCT v.vitima) FROM VisitaMariaPenha v WHERE v.dataHora >= :inicio AND v.dataHora < :fim")
    long countVitimasVisitadasPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // === ALERTAS ===

    @Query("SELECT COUNT(v) FROM VisitaMariaPenha v WHERE v.situacao IN ('CONTATO_AGRESSOR', 'DESCUMPRIMENTO', 'EMERGENCIA', 'AMEACA', 'AGRESSAO') AND v.dataHora >= :inicio AND v.dataHora < :fim")
    long countAlertasPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
