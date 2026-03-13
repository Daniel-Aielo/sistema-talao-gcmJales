package com.demo.MVPGCM.modules.rondaescolar.repository;
import com.demo.MVPGCM.modules.rondaescolar.repository.RondaEscolarRepository;
import com.demo.MVPGCM.modules.rondaescolar.model.OcorrenciaEscolar;

import com.demo.MVPGCM.modules.rondaescolar.model.Escola;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import com.demo.MVPGCM.modules.rondaescolar.model.StatusRonda;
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
public interface RondaEscolarRepository extends JpaRepository<RondaEscolar, Long> {

    // === BUSCA BASICA ===

    List<RondaEscolar> findAllByOrderByDataHoraDesc();

    List<RondaEscolar> findByStatusOrderByDataHoraDesc(StatusRonda status);

    // === BUSCA PAGINADA ===

    Page<RondaEscolar> findAllByOrderByDataHoraDesc(Pageable pageable);

    @Query(value = "SELECT r.* FROM rondas_escolares r WHERE " +
           "(:status IS NULL OR r.status = CAST(:status AS VARCHAR)) AND " +
           "(:escolaId IS NULL OR r.escola_id = :escolaId) AND " +
           "(:gcmId IS NULL OR r.gcm_id = :gcmId) AND " +
           "(CAST(:dataInicio AS TIMESTAMP) IS NULL OR r.data_hora >= :dataInicio) AND " +
           "(CAST(:dataFim AS TIMESTAMP) IS NULL OR r.data_hora <= :dataFim) " +
           "ORDER BY r.data_hora DESC",
           countQuery = "SELECT COUNT(*) FROM rondas_escolares r WHERE " +
           "(:status IS NULL OR r.status = CAST(:status AS VARCHAR)) AND " +
           "(:escolaId IS NULL OR r.escola_id = :escolaId) AND " +
           "(:gcmId IS NULL OR r.gcm_id = :gcmId) AND " +
           "(CAST(:dataInicio AS TIMESTAMP) IS NULL OR r.data_hora >= :dataInicio) AND " +
           "(CAST(:dataFim AS TIMESTAMP) IS NULL OR r.data_hora <= :dataFim)",
           nativeQuery = true)
    Page<RondaEscolar> buscarComFiltrosPaginado(
        @Param("status") String status,
        @Param("escolaId") Long escolaId,
        @Param("gcmId") Long gcmId,
        @Param("dataInicio") LocalDateTime dataInicio,
        @Param("dataFim") LocalDateTime dataFim,
        Pageable pageable
    );

    // === BUSCA POR ESCOLA ===

    List<RondaEscolar> findByEscolaOrderByDataHoraDesc(Escola escola);

    List<RondaEscolar> findByEscolaIdOrderByDataHoraDesc(Long escolaId);

    List<RondaEscolar> findByEscolaAndStatusOrderByDataHoraDesc(Escola escola, StatusRonda status);

    Optional<RondaEscolar> findFirstByEscolaAndStatusOrderByDataHoraDesc(Escola escola, StatusRonda status);

    // === BUSCA POR GCM ===

    List<RondaEscolar> findByGcmOrderByDataHoraDesc(Gcm gcm);

    List<RondaEscolar> findByGcmIdOrderByDataHoraDesc(Long gcmId);

    List<RondaEscolar> findByGcmAndStatusOrderByDataHoraDesc(Gcm gcm, StatusRonda status);

    // === BUSCA POR DATA ===

    @Query("SELECT r FROM RondaEscolar r WHERE r.dataHora >= :inicio AND r.dataHora < :fim ORDER BY r.dataHora DESC")
    List<RondaEscolar> findByData(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT r FROM RondaEscolar r WHERE r.dataHora BETWEEN :inicio AND :fim ORDER BY r.dataHora DESC")
    List<RondaEscolar> findByPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT r FROM RondaEscolar r WHERE r.dataHora >= :dataInicio ORDER BY r.dataHora DESC")
    List<RondaEscolar> findRecentes(@Param("dataInicio") LocalDateTime dataInicio);

    // === BUSCA POR STATUS ===

    List<RondaEscolar> findByStatus(StatusRonda status);

    long countByStatus(StatusRonda status);

    // === BUSCA COMBINADA ===

    @Query("SELECT r FROM RondaEscolar r WHERE " +
           "r.escola.id = :escolaId AND " +
           "r.dataHora BETWEEN :inicio AND :fim " +
           "ORDER BY r.dataHora DESC")
    List<RondaEscolar> findByEscolaEPeriodo(
        @Param("escolaId") Long escolaId,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );

    @Query("SELECT r FROM RondaEscolar r WHERE " +
           "r.gcm.id = :gcmId AND " +
           "r.dataHora BETWEEN :inicio AND :fim " +
           "ORDER BY r.dataHora DESC")
    List<RondaEscolar> findByGcmEPeriodo(
        @Param("gcmId") Long gcmId,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );

    // === RONDAS COM OCORRENCIA ===

    @Query("SELECT r FROM RondaEscolar r WHERE EXISTS (SELECT o FROM OcorrenciaEscolar o WHERE o.ronda = r) ORDER BY r.dataHora DESC")
    List<RondaEscolar> findComOcorrencias();

    @Query("SELECT r FROM RondaEscolar r WHERE " +
           "EXISTS (SELECT o FROM OcorrenciaEscolar o WHERE o.ronda = r) AND " +
           "r.dataHora BETWEEN :inicio AND :fim ORDER BY r.dataHora DESC")
    List<RondaEscolar> findComOcorrenciasPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // === ESTATISTICAS ===

    @Query("SELECT COUNT(r) FROM RondaEscolar r WHERE r.status = 'REALIZADA' AND r.dataHora BETWEEN :inicio AND :fim")
    long countRealizadasPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT r.escola.id, COUNT(r) FROM RondaEscolar r WHERE r.status = 'REALIZADA' GROUP BY r.escola.id")
    List<Object[]> countPorEscola();

    @Query("SELECT r.gcm.id, COUNT(r) FROM RondaEscolar r WHERE r.status = 'REALIZADA' GROUP BY r.gcm.id")
    List<Object[]> countPorGcm();

    @Query("SELECT CAST(r.dataHora AS LocalDate), COUNT(r) FROM RondaEscolar r WHERE r.status = 'REALIZADA' AND r.dataHora BETWEEN :inicio AND :fim GROUP BY CAST(r.dataHora AS LocalDate) ORDER BY CAST(r.dataHora AS LocalDate)")
    List<Object[]> countPorDia(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT HOUR(r.dataHora), COUNT(r) FROM RondaEscolar r WHERE r.status = 'REALIZADA' GROUP BY HOUR(r.dataHora) ORDER BY HOUR(r.dataHora)")
    List<Object[]> countPorHora();

    // === MEDIA DE DURACAO ===

    @Query("SELECT AVG(r.duracaoMinutos) FROM RondaEscolar r WHERE r.status = 'REALIZADA' AND r.duracaoMinutos IS NOT NULL")
    Double mediaDuracaoMinutos();

    @Query("SELECT AVG(r.duracaoMinutos) FROM RondaEscolar r WHERE r.status = 'REALIZADA' AND r.duracaoMinutos IS NOT NULL AND r.escola.id = :escolaId")
    Double mediaDuracaoMinutosPorEscola(@Param("escolaId") Long escolaId);

    // === ULTIMA RONDA ===

    @Query("SELECT r FROM RondaEscolar r WHERE r.escola.id = :escolaId AND r.status = 'REALIZADA' ORDER BY r.dataHora DESC LIMIT 1")
    Optional<RondaEscolar> findUltimaRondaPorEscola(@Param("escolaId") Long escolaId);

    @Query("SELECT r FROM RondaEscolar r WHERE r.gcm.id = :gcmId AND r.status = 'REALIZADA' ORDER BY r.dataHora DESC LIMIT 1")
    Optional<RondaEscolar> findUltimaRondaPorGcm(@Param("gcmId") Long gcmId);

    // === RONDAS HOJE ===

    @Query("SELECT r FROM RondaEscolar r WHERE r.dataHora >= :inicioHoje AND r.dataHora < :fimHoje ORDER BY r.dataHora DESC")
    List<RondaEscolar> findHoje(@Param("inicioHoje") LocalDateTime inicioHoje, @Param("fimHoje") LocalDateTime fimHoje);

    @Query("SELECT COUNT(r) FROM RondaEscolar r WHERE r.dataHora >= :inicioHoje AND r.dataHora < :fimHoje AND r.status = 'REALIZADA'")
    long countRealizadasHoje(@Param("inicioHoje") LocalDateTime inicioHoje, @Param("fimHoje") LocalDateTime fimHoje);

    // === KPIs ===

    @Query("SELECT COUNT(DISTINCT r.escola) FROM RondaEscolar r WHERE r.status = 'REALIZADA' AND r.dataHora BETWEEN :inicio AND :fim")
    long countEscolasVisitadasPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
