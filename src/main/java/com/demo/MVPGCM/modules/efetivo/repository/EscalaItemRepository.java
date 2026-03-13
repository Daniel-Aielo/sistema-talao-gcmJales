package com.demo.MVPGCM.modules.efetivo.repository;
import com.demo.MVPGCM.modules.efetivo.model.Turno;

import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.TipoEscalaItem;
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

    List<EscalaItem> findByEscalaAndGcm(Escala escala, Gcm gcm);

    List<EscalaItem> findByGcmAndDataBetweenOrderByDataAsc(Gcm gcm, LocalDate inicio, LocalDate fim);

    Optional<EscalaItem> findByEscalaAndGcmAndData(Escala escala, Gcm gcm, LocalDate data);

    @Query("SELECT ei FROM EscalaItem ei WHERE ei.gcm = :gcm AND ei.data = :data")
    List<EscalaItem> findByGcmAndData(@Param("gcm") Gcm gcm, @Param("data") LocalDate data);

    @Query("SELECT ei FROM EscalaItem ei WHERE ei.escala = :escala AND ei.tipo = :tipo ORDER BY ei.data, ei.gcm.nome")
    List<EscalaItem> findByEscalaAndTipo(@Param("escala") Escala escala, @Param("tipo") TipoEscalaItem tipo);

    @Query("SELECT ei FROM EscalaItem ei WHERE ei.escala = :escala AND ei.gcm = :gcm AND ei.tipo = :tipo ORDER BY ei.data")
    List<EscalaItem> findByEscalaAndGcmAndTipo(@Param("escala") Escala escala, @Param("gcm") Gcm gcm, @Param("tipo") TipoEscalaItem tipo);

    @Query("SELECT COUNT(ei) FROM EscalaItem ei WHERE ei.escala = :escala AND ei.data = :data AND ei.tipo = 'SERVICO'")
    long countServicosNaData(@Param("escala") Escala escala, @Param("data") LocalDate data);

    @Query("SELECT ei.data, COUNT(ei) FROM EscalaItem ei WHERE ei.escala = :escala AND ei.tipo = 'SERVICO' GROUP BY ei.data ORDER BY ei.data")
    List<Object[]> countServicosPorDia(@Param("escala") Escala escala);

    @Query("SELECT DISTINCT ei.gcm FROM EscalaItem ei WHERE ei.escala = :escala ORDER BY ei.gcm.nome")
    List<Gcm> findGcmsNaEscala(@Param("escala") Escala escala);

    @Query("SELECT COUNT(DISTINCT ei.gcm) FROM EscalaItem ei WHERE ei.escala = :escala")
    long countGcmsNaEscala(@Param("escala") Escala escala);

    int countByEscala(Escala escala);

    @Modifying
    @Transactional
    void deleteByEscala(Escala escala);

    @Modifying
    @Transactional
    void deleteByEscalaId(Long escalaId);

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
    List<EscalaItem> findServicosNoTurnoNaData(@Param("turno") com.demo.MVPGCM.modules.efetivo.model.Turno turno, @Param("data") LocalDate data);

    // === VALIDACAO DE CONFLITO ENTRE TURNOS ===

    /**
     * Busca se o GCM tem SERVICO em outra escala (diferente turno) na mesma data.
     * Considera apenas escalas PUBLICADAS para evitar conflitos reais.
     * Exclui a escala atual para permitir edicao.
     */
    @Query("SELECT ei FROM EscalaItem ei " +
           "JOIN FETCH ei.escala e " +
           "JOIN FETCH e.turno t " +
           "WHERE ei.gcm = :gcm " +
           "AND ei.data = :data " +
           "AND ei.tipo = 'SERVICO' " +
           "AND e.status = 'PUBLICADA' " +
           "AND e.id <> :escalaAtualId")
    List<EscalaItem> findConflitosEmOutrasEscalas(
        @Param("gcm") Gcm gcm,
        @Param("data") LocalDate data,
        @Param("escalaAtualId") Long escalaAtualId);

    /**
     * Busca conflitos em qualquer escala publicada (usado quando nao tem escala atual).
     */
    @Query("SELECT ei FROM EscalaItem ei " +
           "JOIN FETCH ei.escala e " +
           "JOIN FETCH e.turno t " +
           "WHERE ei.gcm = :gcm " +
           "AND ei.data = :data " +
           "AND ei.tipo = 'SERVICO' " +
           "AND e.status = 'PUBLICADA'")
    List<EscalaItem> findConflitosEmEscalasPublicadas(
        @Param("gcm") Gcm gcm,
        @Param("data") LocalDate data);

    // === VALIDACAO DE DESCANSO MINIMO 11 HORAS (CLT Art. 66) ===

    /**
     * Busca servicos do GCM em dias adjacentes (anterior e posterior) a uma data.
     * Usado para validar o intervalo minimo de 11 horas entre jornadas.
     * Considera todas as escalas (RASCUNHO e PUBLICADA) para validacao completa.
     */
    @Query("SELECT ei FROM EscalaItem ei " +
           "JOIN FETCH ei.escala e " +
           "JOIN FETCH e.turno t " +
           "WHERE ei.gcm = :gcm " +
           "AND ei.tipo = 'SERVICO' " +
           "AND ei.data IN (:dataAnterior, :dataPosterior)")
    List<EscalaItem> findServicosEmDiasAdjacentes(
        @Param("gcm") Gcm gcm,
        @Param("dataAnterior") LocalDate dataAnterior,
        @Param("dataPosterior") LocalDate dataPosterior);

    /**
     * Busca servicos do GCM em dias adjacentes, excluindo uma escala especifica.
     * Usado durante edicao de uma escala para nao conflitar consigo mesma.
     */
    @Query("SELECT ei FROM EscalaItem ei " +
           "JOIN FETCH ei.escala e " +
           "JOIN FETCH e.turno t " +
           "WHERE ei.gcm = :gcm " +
           "AND ei.tipo = 'SERVICO' " +
           "AND ei.data IN (:dataAnterior, :dataPosterior) " +
           "AND e.id <> :escalaAtualId")
    List<EscalaItem> findServicosEmDiasAdjacentesExcluindoEscala(
        @Param("gcm") Gcm gcm,
        @Param("dataAnterior") LocalDate dataAnterior,
        @Param("dataPosterior") LocalDate dataPosterior,
        @Param("escalaAtualId") Long escalaAtualId);

    // === QUERIES MOBILE ===

    /**
     * Busca proximos servicos de um GCM a partir de uma data (para dashboard mobile).
     */
    @Query("SELECT ei FROM EscalaItem ei " +
           "JOIN FETCH ei.escala e " +
           "JOIN FETCH e.turno t " +
           "WHERE ei.gcm.id = :gcmId " +
           "AND ei.data >= :dataInicio " +
           "AND ei.tipo = :tipo " +
           "AND e.status = 'PUBLICADA' " +
           "ORDER BY ei.data ASC")
    List<EscalaItem> findProximosServicosPorGcm(
        @Param("gcmId") Long gcmId,
        @Param("dataInicio") LocalDate dataInicio,
        @Param("tipo") TipoEscalaItem tipo);

    /**
     * Busca servicos de um GCM em um mes/ano especifico (para escala mobile).
     */
    @Query("SELECT ei FROM EscalaItem ei " +
           "JOIN FETCH ei.escala e " +
           "JOIN FETCH e.turno t " +
           "WHERE ei.gcm.id = :gcmId " +
           "AND e.mes = :mes " +
           "AND e.ano = :ano " +
           "AND e.status = 'PUBLICADA' " +
           "ORDER BY ei.data ASC")
    List<EscalaItem> findByGcmIdAndMesAno(
        @Param("gcmId") Long gcmId,
        @Param("mes") int mes,
        @Param("ano") int ano);
}
