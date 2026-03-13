package com.demo.MVPGCM.modules.armamento.repository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.Arma;

import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.model.StatusCautela;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Repository
public interface CautelaArmaRepository extends JpaRepository<CautelaArma, Long> {

    List<CautelaArma> findByStatusOrderByDataSaidaDesc(StatusCautela status);

    List<CautelaArma> findByGcmIdOrderByDataSaidaDesc(Long gcmId);

    List<CautelaArma> findByArmaIdOrderByDataSaidaDesc(Long armaId);

    List<CautelaArma> findTop50ByOrderByDataSaidaDesc();

    // Metodo de conveniencia para buscar ativas (usa findByStatusOrderByDataSaidaDesc)
    default List<CautelaArma> findAtivas() {
        return findByStatusOrderByDataSaidaDesc(StatusCautela.ATIVA);
    }

    // Cautela ativa de uma arma
    Optional<CautelaArma> findByArmaIdAndStatus(Long armaId, StatusCautela status);

    // Metodo de conveniencia
    default Optional<CautelaArma> findAtivaByArmaId(Long armaId) {
        return findByArmaIdAndStatus(armaId, StatusCautela.ATIVA);
    }

    // Cautelas atrasadas
    @Query("SELECT c FROM CautelaArma c WHERE c.status = :status " +
           "AND c.dataPrevistaDevolucao IS NOT NULL " +
           "AND c.dataPrevistaDevolucao < :agora " +
           "ORDER BY c.dataPrevistaDevolucao ASC")
    List<CautelaArma> findAtrasadasByStatus(
        @Param("status") StatusCautela status,
        @Param("agora") LocalDateTime agora);

    // Metodo de conveniencia para atrasadas
    default List<CautelaArma> findAtrasadas(LocalDateTime agora) {
        return findAtrasadasByStatus(StatusCautela.ATIVA, agora);
    }

    // Historico por periodo
    @Query("SELECT c FROM CautelaArma c WHERE c.dataSaida >= :inicio AND c.dataSaida <= :fim " +
           "ORDER BY c.dataSaida DESC")
    List<CautelaArma> findByPeriodo(
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );

    // Estatisticas
    long countByStatus(StatusCautela status);

    @Query("SELECT COUNT(c) FROM CautelaArma c WHERE c.dataSaida >= :inicio")
    long countCautelasAfter(@Param("inicio") LocalDateTime inicio);

    // Historico por GCM com filtros - JPQL
    @Query("SELECT c FROM CautelaArma c WHERE c.gcm.id = :gcmId " +
           "AND (:status IS NULL OR c.status = :status) " +
           "ORDER BY c.dataSaida DESC")
    List<CautelaArma> findByGcmIdComFiltros(
        @Param("gcmId") Long gcmId,
        @Param("status") StatusCautela status
    );

    // Busca com filtros gerais - JPQL
    @Query("SELECT c FROM CautelaArma c WHERE " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:gcmId IS NULL OR c.gcm.id = :gcmId) AND " +
           "(:armaId IS NULL OR c.arma.id = :armaId) " +
           "ORDER BY c.dataSaida DESC")
    List<CautelaArma> findComFiltros(
        @Param("status") StatusCautela status,
        @Param("gcmId") Long gcmId,
        @Param("armaId") Long armaId
    );

    // Contagem de cautelas ativas por arma
    @Query("SELECT COUNT(c) FROM CautelaArma c WHERE c.arma.id = :armaId AND c.status = 'ATIVA'")
    long countAtivasByArmaId(@Param("armaId") Long armaId);

    // Contagem de cautelas ativas por GCM
    @Query("SELECT COUNT(c) FROM CautelaArma c WHERE c.gcm.id = :gcmId AND c.status = 'ATIVA'")
    long countAtivasByGcmId(@Param("gcmId") Long gcmId);
}
