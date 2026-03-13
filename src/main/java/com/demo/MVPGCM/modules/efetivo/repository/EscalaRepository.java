package com.demo.MVPGCM.modules.efetivo.repository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository;

import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EscalaRepository extends JpaRepository<Escala, Long> {

    List<Escala> findAllByOrderByAnoDescMesDescTurnoNomeAsc();

    List<Escala> findByAnoOrderByMesDescTurnoNomeAsc(Integer ano);

    List<Escala> findByMesAndAnoOrderByTurnoNomeAsc(Integer mes, Integer ano);

    List<Escala> findByMesAndAno(Integer mes, Integer ano);

    Optional<Escala> findByMesAndAnoAndTurno(Integer mes, Integer ano, Turno turno);

    List<Escala> findByStatusOrderByAnoDescMesDesc(StatusEscala status);

    List<Escala> findByTurnoOrderByAnoDescMesDesc(Turno turno);

    List<Escala> findByTurnoAndAnoOrderByMesDesc(Turno turno, Integer ano);

    List<Escala> findByTurnoIdOrderByAnoDescMesDesc(Long turnoId);

    @Query("SELECT e FROM Escala e WHERE e.ano = :ano ORDER BY e.mes DESC, e.turno.nome")
    List<Escala> findEscalasAno(@Param("ano") Integer ano);

    @Query("SELECT e FROM Escala e WHERE e.status = 'PUBLICADA' AND e.ano = :ano AND e.mes = :mes ORDER BY e.turno.nome")
    List<Escala> findEscalasPublicadasMes(@Param("ano") Integer ano, @Param("mes") Integer mes);

    boolean existsByMesAndAnoAndTurno(Integer mes, Integer ano, Turno turno);

    @Query("SELECT COUNT(e) FROM Escala e WHERE e.status = :status")
    long countByStatus(@Param("status") StatusEscala status);

    @Query("SELECT e FROM Escala e WHERE " +
           "(:ano IS NULL OR e.ano = :ano) AND " +
           "(:mes IS NULL OR e.mes = :mes) AND " +
           "(:turnoId IS NULL OR e.turno.id = :turnoId) " +
           "ORDER BY e.ano DESC, e.mes DESC, e.turno.nome")
    List<Escala> findComFiltros(@Param("ano") Integer ano,
                                 @Param("mes") Integer mes,
                                 @Param("turnoId") Long turnoId);

    /**
     * Busca escalas publicadas recentes (mes atual e proximo) para solicitar trocas.
     */
    @Query("SELECT e FROM Escala e WHERE e.status = 'PUBLICADA' AND " +
           "((e.ano = :anoAtual AND e.mes >= :mesAtual) OR (e.ano > :anoAtual)) " +
           "ORDER BY e.ano ASC, e.mes ASC, e.turno.nome")
    List<Escala> findEscalasPublicadasRecentes(@Param("mesAtual") Integer mesAtual,
                                                @Param("anoAtual") Integer anoAtual);

    /**
     * Busca escalas publicadas recentes usando data atual.
     */
    default List<Escala> findEscalasPublicadasRecentes() {
        java.time.LocalDate hoje = java.time.LocalDate.now();
        return findEscalasPublicadasRecentes(hoje.getMonthValue(), hoje.getYear());
    }

    /**
     * Conta quantas escalas existem para um turno.
     */
    long countByTurnoId(Long turnoId);

    /**
     * Busca escalas órfãs (sem escala consolidada vinculada).
     */
    List<Escala> findByConsolidadaIsNull();
}
