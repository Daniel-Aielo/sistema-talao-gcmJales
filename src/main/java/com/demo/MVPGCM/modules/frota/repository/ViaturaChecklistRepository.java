package com.demo.MVPGCM.modules.frota.repository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaChecklistRepository;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.model.StatusItem;

import com.demo.MVPGCM.modules.frota.model.ViaturaChecklist;
import com.demo.MVPGCM.modules.frota.model.TipoChecklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Repository
public interface ViaturaChecklistRepository extends JpaRepository<ViaturaChecklist, Long> {

    // Listar por viatura ordenado por data
    List<ViaturaChecklist> findByViaturaIdOrderByDataHoraDesc(Long viaturaId);

    // Listar por responsavel
    List<ViaturaChecklist> findByResponsavelIdOrderByDataHoraDesc(Long responsavelId);

    // Listar por tipo
    List<ViaturaChecklist> findByTipoOrderByDataHoraDesc(TipoChecklist tipo);

    // Ultimo checklist de uma viatura
    Optional<ViaturaChecklist> findFirstByViaturaIdOrderByDataHoraDesc(Long viaturaId);

    // Ultimo checklist de saida de uma viatura
    Optional<ViaturaChecklist> findFirstByViaturaIdAndTipoOrderByDataHoraDesc(Long viaturaId, TipoChecklist tipo);

    // Checklists do dia - usando between com parametros
    @Query("SELECT c FROM ViaturaChecklist c WHERE c.dataHora BETWEEN :inicioDia AND :fimDia ORDER BY c.dataHora DESC")
    List<ViaturaChecklist> findByDataHoraBetween(@Param("inicioDia") LocalDateTime inicioDia, @Param("fimDia") LocalDateTime fimDia);

    // Checklists com problemas
    @Query("SELECT c FROM ViaturaChecklist c WHERE c.possuiAvaria = true OR " +
           "c.pneus = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.farois = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.lanternas = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.giroflex = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.sirene = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.extintor = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.documentos = com.demo.MVPGCM.model.StatusItem.PROBLEMA ORDER BY c.dataHora DESC")
    List<ViaturaChecklist> findComProblemas();

    // Checklists por periodo
    @Query("SELECT c FROM ViaturaChecklist c WHERE c.dataHora BETWEEN :inicio AND :fim ORDER BY c.dataHora DESC")
    List<ViaturaChecklist> findByPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // Contar checklists por periodo
    @Query("SELECT COUNT(c) FROM ViaturaChecklist c WHERE c.dataHora BETWEEN :inicioDia AND :fimDia")
    long countByDataHoraBetween(@Param("inicioDia") LocalDateTime inicioDia, @Param("fimDia") LocalDateTime fimDia);

    // Contar problemas por periodo
    @Query("SELECT COUNT(c) FROM ViaturaChecklist c WHERE c.dataHora BETWEEN :inicioDia AND :fimDia AND " +
           "(c.possuiAvaria = true OR c.pneus = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.farois = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.lanternas = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.giroflex = com.demo.MVPGCM.model.StatusItem.PROBLEMA OR " +
           "c.sirene = com.demo.MVPGCM.model.StatusItem.PROBLEMA)")
    long countProblemasByDataHoraBetween(@Param("inicioDia") LocalDateTime inicioDia, @Param("fimDia") LocalDateTime fimDia);

    // Listar todos ordenado por data desc
    List<ViaturaChecklist> findAllByOrderByDataHoraDesc();

    // Buscar por viatura e periodo
    @Query("SELECT c FROM ViaturaChecklist c WHERE c.viatura.id = :viaturaId " +
           "AND c.dataHora BETWEEN :inicio AND :fim ORDER BY c.dataHora DESC")
    List<ViaturaChecklist> findByViaturaAndPeriodo(@Param("viaturaId") Long viaturaId,
                                                    @Param("inicio") LocalDateTime inicio,
                                                    @Param("fim") LocalDateTime fim);
}
