package com.demo.MVPGCM.modules.rondaescolar.repository;
import com.demo.MVPGCM.modules.rondaescolar.model.TipoOcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.GravidadeOcorrencia;
import com.demo.MVPGCM.modules.rondaescolar.model.Escola;
import com.demo.MVPGCM.modules.rondaescolar.model.OcorrenciaEscolar;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OcorrenciaEscolarRepository extends JpaRepository<OcorrenciaEscolar, Long> {

    // === BUSCA BASICA ===

    List<OcorrenciaEscolar> findAllByOrderByDataHoraDesc();

    List<OcorrenciaEscolar> findByTipoOrderByDataHoraDesc(TipoOcorrenciaEscolar tipo);

    // === BUSCA PAGINADA ===

    Page<OcorrenciaEscolar> findAllByOrderByDataHoraDesc(Pageable pageable);

    @Query(value = "SELECT o.* FROM ocorrencias_escolares o " +
           "LEFT JOIN rondas_escolares r ON o.ronda_id = r.id WHERE " +
           "(:tipo IS NULL OR o.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:escolaId IS NULL OR r.escola_id = :escolaId) AND " +
           "(:gravidade IS NULL OR o.gravidade = :gravidade) AND " +
           "(CAST(:dataInicio AS TIMESTAMP) IS NULL OR o.data_hora >= :dataInicio) AND " +
           "(CAST(:dataFim AS TIMESTAMP) IS NULL OR o.data_hora <= :dataFim) " +
           "ORDER BY o.data_hora DESC",
           countQuery = "SELECT COUNT(*) FROM ocorrencias_escolares o " +
           "LEFT JOIN rondas_escolares r ON o.ronda_id = r.id WHERE " +
           "(:tipo IS NULL OR o.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:escolaId IS NULL OR r.escola_id = :escolaId) AND " +
           "(:gravidade IS NULL OR o.gravidade = :gravidade) AND " +
           "(CAST(:dataInicio AS TIMESTAMP) IS NULL OR o.data_hora >= :dataInicio) AND " +
           "(CAST(:dataFim AS TIMESTAMP) IS NULL OR o.data_hora <= :dataFim)",
           nativeQuery = true)
    Page<OcorrenciaEscolar> buscarComFiltrosPaginado(
        @Param("tipo") String tipo,
        @Param("escolaId") Long escolaId,
        @Param("gravidade") String gravidade,
        @Param("dataInicio") LocalDateTime dataInicio,
        @Param("dataFim") LocalDateTime dataFim,
        Pageable pageable
    );

    // === BUSCA POR RONDA ===

    List<OcorrenciaEscolar> findByRondaOrderByDataHoraAsc(RondaEscolar ronda);

    List<OcorrenciaEscolar> findByRondaIdOrderByDataHoraAsc(Long rondaId);

    long countByRondaId(Long rondaId);

    // === BUSCA POR ESCOLA ===

    @Query("SELECT o FROM OcorrenciaEscolar o WHERE o.ronda.escola.id = :escolaId ORDER BY o.dataHora DESC")
    List<OcorrenciaEscolar> findByEscolaId(@Param("escolaId") Long escolaId);

    @Query("SELECT o FROM OcorrenciaEscolar o WHERE o.ronda.escola.id = :escolaId AND o.dataHora BETWEEN :inicio AND :fim ORDER BY o.dataHora DESC")
    List<OcorrenciaEscolar> findByEscolaIdEPeriodo(
        @Param("escolaId") Long escolaId,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );

    // === BUSCA POR TIPO ===

    List<OcorrenciaEscolar> findByTipo(TipoOcorrenciaEscolar tipo);

    long countByTipo(TipoOcorrenciaEscolar tipo);

    // === BUSCA POR GRAVIDADE ===

    List<OcorrenciaEscolar> findByGravidadeOrderByDataHoraDesc(String gravidade);

    @Query("SELECT o FROM OcorrenciaEscolar o WHERE o.gravidade = com.demo.MVPGCM.modules.mariapenha.model.GravidadeOcorrencia.GRAVE ORDER BY o.dataHora DESC")
    List<OcorrenciaEscolar> findGraves();

    // === BUSCA POR PERIODO ===

    @Query("SELECT o FROM OcorrenciaEscolar o WHERE o.dataHora BETWEEN :inicio AND :fim ORDER BY o.dataHora DESC")
    List<OcorrenciaEscolar> findByPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT o FROM OcorrenciaEscolar o WHERE o.dataHora >= :dataInicio ORDER BY o.dataHora DESC")
    List<OcorrenciaEscolar> findRecentes(@Param("dataInicio") LocalDateTime dataInicio);

    // === OCORRENCIAS PENDENTES ACOMPANHAMENTO ===

    @Query("SELECT o FROM OcorrenciaEscolar o WHERE o.requerAcompanhamento = true AND (o.acompanhamentoConcluido IS NULL OR o.acompanhamentoConcluido = false) ORDER BY o.dataHora DESC")
    List<OcorrenciaEscolar> findPendentesAcompanhamento();

    long countByRequerAcompanhamentoTrueAndAcompanhamentoConcluidoFalse();

    // === ESTATISTICAS ===

    @Query("SELECT o.tipo, COUNT(o) FROM OcorrenciaEscolar o GROUP BY o.tipo ORDER BY COUNT(o) DESC")
    List<Object[]> countByTipoAgrupado();

    @Query("SELECT o.tipo, COUNT(o) FROM OcorrenciaEscolar o WHERE o.dataHora BETWEEN :inicio AND :fim GROUP BY o.tipo ORDER BY COUNT(o) DESC")
    List<Object[]> countByTipoAgrupadoPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT o.gravidade, COUNT(o) FROM OcorrenciaEscolar o GROUP BY o.gravidade")
    List<Object[]> countByGravidade();

    @Query("SELECT o.ronda.escola.id, o.ronda.escola.nome, COUNT(o) FROM OcorrenciaEscolar o GROUP BY o.ronda.escola.id, o.ronda.escola.nome ORDER BY COUNT(o) DESC")
    List<Object[]> countByEscola();

    @Query("SELECT CAST(o.dataHora AS LocalDate), COUNT(o) FROM OcorrenciaEscolar o WHERE o.dataHora BETWEEN :inicio AND :fim GROUP BY CAST(o.dataHora AS LocalDate) ORDER BY CAST(o.dataHora AS LocalDate)")
    List<Object[]> countPorDia(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // === OCORRENCIAS HOJE ===

    @Query("SELECT o FROM OcorrenciaEscolar o WHERE o.dataHora >= :inicioHoje AND o.dataHora < :fimHoje ORDER BY o.dataHora DESC")
    List<OcorrenciaEscolar> findHoje(@Param("inicioHoje") LocalDateTime inicioHoje, @Param("fimHoje") LocalDateTime fimHoje);

    @Query("SELECT COUNT(o) FROM OcorrenciaEscolar o WHERE o.dataHora >= :inicioHoje AND o.dataHora < :fimHoje")
    long countHoje(@Param("inicioHoje") LocalDateTime inicioHoje, @Param("fimHoje") LocalDateTime fimHoje);

    // === KPIs ===

    @Query("SELECT COUNT(o) FROM OcorrenciaEscolar o WHERE o.dataHora BETWEEN :inicio AND :fim")
    long countPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT COUNT(DISTINCT o.ronda.escola) FROM OcorrenciaEscolar o WHERE o.dataHora BETWEEN :inicio AND :fim")
    long countEscolasComOcorrenciaPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
