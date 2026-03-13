package com.demo.MVPGCM.modules.mariapenha.repository;
import com.demo.MVPGCM.modules.mariapenha.model.TipoOcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.OcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OcorrenciaMariaPenhaRepository extends JpaRepository<OcorrenciaMariaPenha, Long> {

    // === BUSCA BASICA ===

    List<OcorrenciaMariaPenha> findAllByOrderByDataHoraDesc();

    // === BUSCA POR VITIMA ===

    List<OcorrenciaMariaPenha> findByVitimaOrderByDataHoraDesc(VitimaMariaPenha vitima);

    List<OcorrenciaMariaPenha> findByVitimaIdOrderByDataHoraDesc(Long vitimaId);

    long countByVitimaId(Long vitimaId);

    // === BUSCA POR TIPO ===

    List<OcorrenciaMariaPenha> findByTipoOrderByDataHoraDesc(TipoOcorrenciaMariaPenha tipo);

    @Query("SELECT o.tipo, COUNT(o) FROM OcorrenciaMariaPenha o GROUP BY o.tipo ORDER BY COUNT(o) DESC")
    List<Object[]> countPorTipo();

    // === BUSCA POR PERIODO ===

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.dataHora >= :inicio AND o.dataHora < :fim ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.dataHora >= :inicioHoje AND o.dataHora < :fimHoje ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findHoje(@Param("inicioHoje") LocalDateTime inicioHoje, @Param("fimHoje") LocalDateTime fimHoje);

    @Query("SELECT COUNT(o) FROM OcorrenciaMariaPenha o WHERE o.dataHora >= :inicioHoje AND o.dataHora < :fimHoje")
    long countHoje(@Param("inicioHoje") LocalDateTime inicioHoje, @Param("fimHoje") LocalDateTime fimHoje);

    // === OCORRENCIAS GRAVES ===

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.tipo IN ('LESAO_CORPORAL', 'VIOLENCIA_SEXUAL', 'CARCERE_PRIVADO', 'EMERGENCIA') ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findGraves();

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.gravidade = 'GRAVE' ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findPorGravidadeGrave();

    // === DESCUMPRIMENTO DE MEDIDA ===

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.tipo = 'DESCUMPRIMENTO_MEDIDA' ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findDescumprimentosMedida();

    @Query("SELECT COUNT(o) FROM OcorrenciaMariaPenha o WHERE o.tipo = 'DESCUMPRIMENTO_MEDIDA'")
    long countDescumprimentosMedida();

    // === ACOMPANHAMENTO PENDENTE ===

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.requerAcompanhamento = true AND (o.acompanhamentoConcluido IS NULL OR o.acompanhamentoConcluido = false) ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findPendentesAcompanhamento();

    long countByRequerAcompanhamentoTrueAndAcompanhamentoConcluidoFalse();

    // === BUSCA PAGINADA ===

    Page<OcorrenciaMariaPenha> findAllByOrderByDataHoraDesc(Pageable pageable);

    @Query(value = "SELECT o.* FROM ocorrencias_maria_penha o WHERE " +
           "(:tipo IS NULL OR o.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:vitimaId IS NULL OR o.vitima_id = :vitimaId) AND " +
           "(CAST(:dataInicio AS TIMESTAMP) IS NULL OR o.data_hora >= :dataInicio) AND " +
           "(CAST(:dataFim AS TIMESTAMP) IS NULL OR o.data_hora <= :dataFim) " +
           "ORDER BY o.data_hora DESC",
           countQuery = "SELECT COUNT(*) FROM ocorrencias_maria_penha o WHERE " +
           "(:tipo IS NULL OR o.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:vitimaId IS NULL OR o.vitima_id = :vitimaId) AND " +
           "(CAST(:dataInicio AS TIMESTAMP) IS NULL OR o.data_hora >= :dataInicio) AND " +
           "(CAST(:dataFim AS TIMESTAMP) IS NULL OR o.data_hora <= :dataFim)",
           nativeQuery = true)
    Page<OcorrenciaMariaPenha> buscarComFiltrosPaginado(
        @Param("tipo") String tipo,
        @Param("vitimaId") Long vitimaId,
        @Param("dataInicio") LocalDateTime dataInicio,
        @Param("dataFim") LocalDateTime dataFim,
        Pageable pageable
    );

    // === COM COORDENADAS ===

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.latitude IS NOT NULL AND o.longitude IS NOT NULL ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findComCoordenadas();

    // === VINCULADAS A TALAO ===

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.talao IS NOT NULL ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findVinculadasATalao();

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.talao.id = :talaoId")
    List<OcorrenciaMariaPenha> findByTalaoId(@Param("talaoId") Long talaoId);

    // === PRISOES ===

    @Query("SELECT o FROM OcorrenciaMariaPenha o WHERE o.agressorPreso = true ORDER BY o.dataHora DESC")
    List<OcorrenciaMariaPenha> findComPrisao();

    @Query("SELECT COUNT(o) FROM OcorrenciaMariaPenha o WHERE o.agressorPreso = true")
    long countComPrisao();

    // === ESTATISTICAS ===

    @Query("SELECT COUNT(o) FROM OcorrenciaMariaPenha o WHERE o.dataHora >= :inicio AND o.dataHora < :fim")
    long countPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT o.tipo, COUNT(o) FROM OcorrenciaMariaPenha o WHERE o.dataHora >= :inicio AND o.dataHora < :fim GROUP BY o.tipo ORDER BY COUNT(o) DESC")
    List<Object[]> countPorTipoPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT CAST(o.dataHora AS LocalDate), COUNT(o) FROM OcorrenciaMariaPenha o WHERE o.dataHora >= :inicio AND o.dataHora < :fim GROUP BY CAST(o.dataHora AS LocalDate) ORDER BY CAST(o.dataHora AS LocalDate)")
    List<Object[]> countPorDia(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT COUNT(DISTINCT o.vitima) FROM OcorrenciaMariaPenha o WHERE o.dataHora >= :inicio AND o.dataHora < :fim")
    long countVitimasComOcorrenciaPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // === ENCAMINHAMENTOS ===

    @Query("SELECT COUNT(o) FROM OcorrenciaMariaPenha o WHERE o.encaminhadoDelegacia = true AND o.dataHora >= :inicio AND o.dataHora < :fim")
    long countEncaminhadosDelegaciaPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT COUNT(o) FROM OcorrenciaMariaPenha o WHERE o.encaminhadoHospital = true AND o.dataHora >= :inicio AND o.dataHora < :fim")
    long countEncaminhadosHospitalPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
