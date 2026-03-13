package com.demo.MVPGCM.modules.frota.repository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaEquipamentoRepository;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import com.demo.MVPGCM.modules.frota.model.ViaturaEquipamento;
import com.demo.MVPGCM.modules.frota.model.TipoEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDate;

@Repository
public interface ViaturaEquipamentoRepository extends JpaRepository<ViaturaEquipamento, Long> {

    List<ViaturaEquipamento> findByViaturaIdOrderByTipoAsc(Long viaturaId);

    List<ViaturaEquipamento> findByViaturaIdAndOperacionalTrue(Long viaturaId);

    List<ViaturaEquipamento> findByTipo(TipoEquipamento tipo);

    // Equipamentos com validade vencida
    @Query("SELECT e FROM ViaturaEquipamento e WHERE e.dataValidade IS NOT NULL AND e.dataValidade < :hoje")
    List<ViaturaEquipamento> findVencidos(@Param("hoje") LocalDate hoje);

    // Equipamentos próximos de vencer (30 dias)
    @Query("SELECT e FROM ViaturaEquipamento e WHERE e.dataValidade IS NOT NULL " +
           "AND e.dataValidade >= :hoje AND e.dataValidade <= :limite")
    List<ViaturaEquipamento> findProximosVencer(@Param("hoje") LocalDate hoje, @Param("limite") LocalDate limite);

    // Equipamentos não operacionais
    List<ViaturaEquipamento> findByOperacionalFalse();

    // Contagem por viatura
    long countByViaturaId(Long viaturaId);

    // Contagem de equipamentos com problema por viatura
    @Query("SELECT e.viatura.id, COUNT(e) FROM ViaturaEquipamento e " +
           "WHERE e.operacional = false OR (e.dataValidade IS NOT NULL AND e.dataValidade < :hoje) " +
           "GROUP BY e.viatura.id")
    List<Object[]> countProblemasPorViatura(@Param("hoje") LocalDate hoje);

    // Todos os equipamentos de um tipo específico que precisam de atenção
    @Query("SELECT e FROM ViaturaEquipamento e WHERE e.tipo = :tipo " +
           "AND (e.operacional = false OR (e.dataValidade IS NOT NULL AND e.dataValidade <= :limite))")
    List<ViaturaEquipamento> findComAlertaPorTipo(@Param("tipo") TipoEquipamento tipo, @Param("limite") LocalDate limite);

    // Equipamentos com alertas pendentes (vencidos, proximos de vencer ou inoperantes)
    @Query("SELECT e FROM ViaturaEquipamento e " +
           "JOIN FETCH e.viatura v " +
           "WHERE v.ativo = true AND (" +
           "  e.operacional = false OR " +
           "  (e.dataValidade IS NOT NULL AND e.dataValidade <= :limite)" +
           ") ORDER BY e.dataValidade ASC NULLS LAST")
    List<ViaturaEquipamento> findComAlertasPendentes(@Param("limite") LocalDate limite);
}
