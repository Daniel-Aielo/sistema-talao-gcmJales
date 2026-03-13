package com.demo.MVPGCM.modules.armamento.repository;
import com.demo.MVPGCM.modules.armamento.model.ManutencaoArma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDate;

@Repository
public interface ManutencaoArmaRepository extends JpaRepository<ManutencaoArma, Long> {

    List<ManutencaoArma> findByArmaIdOrderByDataEntradaDesc(Long armaId);

    List<ManutencaoArma> findByConcluidaFalseOrderByDataEntradaAsc();

    List<ManutencaoArma> findByConcluidaTrueOrderByDataSaidaDesc();

    List<ManutencaoArma> findTop20ByOrderByDataEntradaDesc();

    // Manutencoes atrasadas
    @Query("SELECT m FROM ManutencaoArma m WHERE m.concluida = false " +
           "AND m.dataPrevisao IS NOT NULL AND m.dataPrevisao < :hoje " +
           "ORDER BY m.dataPrevisao ASC")
    List<ManutencaoArma> findAtrasadas(@Param("hoje") LocalDate hoje);

    long countByConcluidaFalse();

    long countByConcluidaTrue();

    // Manutencoes por tipo
    @Query("SELECT m.tipo, COUNT(m) FROM ManutencaoArma m GROUP BY m.tipo ORDER BY COUNT(m) DESC")
    List<Object[]> countByTipo();

    // Contagem de manutencoes pendentes por arma
    @Query("SELECT COUNT(m) FROM ManutencaoArma m WHERE m.arma.id = :armaId AND m.concluida = false")
    long countPendentesByArmaId(@Param("armaId") Long armaId);
}
