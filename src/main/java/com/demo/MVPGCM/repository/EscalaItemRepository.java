package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Escala;
import com.demo.MVPGCM.model.EscalaItem;
import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.model.TipoEscalaItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EscalaItemRepository extends JpaRepository<EscalaItem, Long> {

    List<EscalaItem> findByEscalaOrderByDataAscGcmNomeAsc(Escala escala);

    List<EscalaItem> findByEscalaAndDataOrderByGcmNomeAsc(Escala escala, LocalDate data);

    List<EscalaItem> findByEscalaAndGcmOrderByDataAsc(Escala escala, Gcm gcm);

    List<EscalaItem> findByGcmAndDataBetweenOrderByDataAsc(Gcm gcm, LocalDate inicio, LocalDate fim);

    Optional<EscalaItem> findByEscalaAndGcmAndData(Escala escala, Gcm gcm, LocalDate data);

    @Query("SELECT ei FROM EscalaItem ei WHERE ei.gcm = :gcm AND ei.data = :data")
    List<EscalaItem> findByGcmAndData(@Param("gcm") Gcm gcm, @Param("data") LocalDate data);

    @Query("SELECT ei FROM EscalaItem ei WHERE ei.escala = :escala AND ei.tipo = :tipo ORDER BY ei.data, ei.gcm.nome")
    List<EscalaItem> findByEscalaAndTipo(@Param("escala") Escala escala, @Param("tipo") TipoEscalaItem tipo);

    @Query("SELECT COUNT(ei) FROM EscalaItem ei WHERE ei.escala = :escala AND ei.data = :data AND ei.tipo = 'SERVICO'")
    long countServicosNaData(@Param("escala") Escala escala, @Param("data") LocalDate data);

    @Query("SELECT ei.data, COUNT(ei) FROM EscalaItem ei WHERE ei.escala = :escala AND ei.tipo = 'SERVICO' GROUP BY ei.data ORDER BY ei.data")
    List<Object[]> countServicosPorDia(@Param("escala") Escala escala);

    @Query("SELECT DISTINCT ei.gcm FROM EscalaItem ei WHERE ei.escala = :escala ORDER BY ei.gcm.nome")
    List<Gcm> findGcmsNaEscala(@Param("escala") Escala escala);

    @Query("SELECT COUNT(DISTINCT ei.gcm) FROM EscalaItem ei WHERE ei.escala = :escala")
    long countGcmsNaEscala(@Param("escala") Escala escala);

    @Modifying
    @Transactional
    void deleteByEscala(Escala escala);

    @Modifying
    @Transactional
    void deleteByEscalaAndGcm(Escala escala, Gcm gcm);

    // === QUERIES PARA DASHBOARD DE EFETIVO ===

    // Buscar todos os itens de serviço para uma data específica (todos os turnos)
    @Query("SELECT ei FROM EscalaItem ei " +
           "JOIN FETCH ei.gcm g " +
           "JOIN FETCH ei.escala e " +
           "JOIN FETCH e.turno t " +
           "WHERE ei.data = :data AND ei.tipo = 'SERVICO' AND e.status = 'PUBLICADA' " +
           "ORDER BY t.horarioInicio, g.nome")
    List<EscalaItem> findServicosNaData(@Param("data") LocalDate data);

    // Contar agentes em serviço em uma data
    @Query("SELECT COUNT(DISTINCT ei.gcm) FROM EscalaItem ei " +
           "WHERE ei.data = :data AND ei.tipo = 'SERVICO' AND ei.escala.status = 'PUBLICADA'")
    long countAgentesEmServicoNaData(@Param("data") LocalDate data);

    // Buscar itens de serviço por turno em uma data
    @Query("SELECT ei FROM EscalaItem ei " +
           "JOIN FETCH ei.gcm g " +
           "WHERE ei.escala.turno = :turno AND ei.data = :data AND ei.tipo = 'SERVICO' AND ei.escala.status = 'PUBLICADA' " +
           "ORDER BY g.nome")
    List<EscalaItem> findServicosNoTurnoNaData(@Param("turno") com.demo.MVPGCM.model.Turno turno, @Param("data") LocalDate data);
}
