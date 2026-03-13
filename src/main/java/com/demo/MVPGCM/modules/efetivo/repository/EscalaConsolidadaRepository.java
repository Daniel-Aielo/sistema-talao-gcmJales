package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.EscalaConsolidada;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EscalaConsolidadaRepository extends JpaRepository<EscalaConsolidada, Long> {

    List<EscalaConsolidada> findAllByOrderByAnoDescMesDesc();

    List<EscalaConsolidada> findByAnoOrderByMesDesc(Integer ano);

    Optional<EscalaConsolidada> findByMesAndAno(Integer mes, Integer ano);

    List<EscalaConsolidada> findByStatusOrderByAnoDescMesDesc(StatusEscala status);

    boolean existsByMesAndAno(Integer mes, Integer ano);

    @Query("SELECT COUNT(e) FROM EscalaConsolidada e WHERE e.status = :status")
    long countByStatus(@Param("status") StatusEscala status);

    @Query("SELECT e FROM EscalaConsolidada e WHERE " +
           "(:ano IS NULL OR e.ano = :ano) AND " +
           "(:status IS NULL OR e.status = :status) " +
           "ORDER BY e.ano DESC, e.mes DESC")
    List<EscalaConsolidada> findComFiltros(@Param("ano") Integer ano,
                                            @Param("status") StatusEscala status);

    /**
     * Busca consolidadas com escalas carregadas (evita N+1).
     */
    @Query("SELECT DISTINCT c FROM EscalaConsolidada c " +
           "LEFT JOIN FETCH c.escalas e " +
           "LEFT JOIN FETCH e.turno " +
           "WHERE c.id = :id")
    Optional<EscalaConsolidada> findByIdComEscalas(@Param("id") Long id);

    /**
     * Lista consolidadas com contagem de turnos.
     */
    @Query("SELECT c FROM EscalaConsolidada c " +
           "LEFT JOIN FETCH c.escalas " +
           "WHERE c.ano = :ano " +
           "ORDER BY c.mes DESC")
    List<EscalaConsolidada> findByAnoComEscalas(@Param("ano") Integer ano);

    /**
     * Busca consolidadas recentes (mes atual e proximos).
     */
    @Query("SELECT c FROM EscalaConsolidada c WHERE " +
           "((c.ano = :anoAtual AND c.mes >= :mesAtual) OR (c.ano > :anoAtual)) " +
           "ORDER BY c.ano ASC, c.mes ASC")
    List<EscalaConsolidada> findConsolidadasRecentes(@Param("mesAtual") Integer mesAtual,
                                                      @Param("anoAtual") Integer anoAtual);
}
