package com.demo.MVPGCM.modules.efetivo.repository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;

import com.demo.MVPGCM.modules.efetivo.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EscalaOcorrenciaRepository extends JpaRepository<EscalaOcorrencia, Long> {

    // Por escala
    List<EscalaOcorrencia> findByEscalaOrderByDataDescCriadoEmDesc(Escala escala);

    List<EscalaOcorrencia> findByEscalaAndDataOrderByCriadoEmDesc(Escala escala, LocalDate data);

    // Por GCM
    List<EscalaOcorrencia> findByGcmOriginalOrderByDataDesc(Gcm gcm);

    List<EscalaOcorrencia> findByGcmSubstitutoOrderByDataDesc(Gcm gcm);

    @Query("SELECT o FROM EscalaOcorrencia o WHERE o.gcmOriginal = :gcm OR o.gcmSubstituto = :gcm ORDER BY o.data DESC")
    List<EscalaOcorrencia> findByGcmEnvolvido(@Param("gcm") Gcm gcm);

    // Por tipo
    List<EscalaOcorrencia> findByEscalaAndTipoOrderByDataDesc(Escala escala, TipoOcorrencia tipo);

    // Por periodo
    @Query("SELECT o FROM EscalaOcorrencia o WHERE o.data BETWEEN :inicio AND :fim ORDER BY o.data DESC")
    List<EscalaOcorrencia> findByPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    // Contagens
    @Query("SELECT COUNT(o) FROM EscalaOcorrencia o WHERE o.escala = :escala AND o.tipo = :tipo")
    long countByEscalaAndTipo(@Param("escala") Escala escala, @Param("tipo") TipoOcorrencia tipo);

    @Query("SELECT COUNT(o) FROM EscalaOcorrencia o WHERE o.escala = :escala")
    long countByEscala(@Param("escala") Escala escala);

    // Ausencias sem cobertura
    @Query("SELECT o FROM EscalaOcorrencia o WHERE o.escala = :escala AND o.tipo IN ('ATESTADO', 'FALTA', 'DISPENSA', 'LICENCA', 'FERIAS') AND o.gcmSubstituto IS NULL ORDER BY o.data")
    List<EscalaOcorrencia> findAusenciasSemCobertura(@Param("escala") Escala escala);

    // Trocas pendentes (para banco de horas)
    @Query("SELECT o FROM EscalaOcorrencia o WHERE o.tipo = 'TROCA' AND o.resolvida = false ORDER BY o.data")
    List<EscalaOcorrencia> findTrocasPendentes();

    // Coberturas por GCM (para calcular creditos/debitos)
    @Query("SELECT o.gcmSubstituto, COUNT(o) FROM EscalaOcorrencia o " +
           "WHERE o.escala = :escala AND o.gcmSubstituto IS NOT NULL " +
           "GROUP BY o.gcmSubstituto ORDER BY COUNT(o) DESC")
    List<Object[]> countCoberturasPorGcm(@Param("escala") Escala escala);

    // Ausencias por GCM
    @Query("SELECT o.gcmOriginal, COUNT(o) FROM EscalaOcorrencia o " +
           "WHERE o.escala = :escala AND o.tipo IN ('ATESTADO', 'FALTA', 'DISPENSA') " +
           "GROUP BY o.gcmOriginal ORDER BY COUNT(o) DESC")
    List<Object[]> countAusenciasPorGcm(@Param("escala") Escala escala);

    // Verificar se ja existe ocorrencia para GCM na data
    @Query("SELECT o FROM EscalaOcorrencia o WHERE o.escala = :escala AND o.gcmOriginal = :gcm AND o.data = :data")
    List<EscalaOcorrencia> findByEscalaAndGcmOriginalAndData(
            @Param("escala") Escala escala,
            @Param("gcm") Gcm gcm,
            @Param("data") LocalDate data);

    // Ocorrencias recentes (para dashboard)
    @Query("SELECT o FROM EscalaOcorrencia o ORDER BY o.criadoEm DESC")
    List<EscalaOcorrencia> findRecentesLimit(@Param("limit") int limit);

    // Por data especifica (todas as escalas)
    List<EscalaOcorrencia> findByDataOrderByCriadoEmDesc(LocalDate data);

    /**
     * Remove todas as ocorrencias de uma escala
     */
    @Modifying
    @Transactional
    void deleteByEscalaId(Long escalaId);
}
