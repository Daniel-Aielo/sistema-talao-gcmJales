package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantaoItem;
import com.demo.MVPGCM.modules.efetivo.model.StatusTrocaItem;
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
public interface TrocaPlantaoItemRepository extends JpaRepository<TrocaPlantaoItem, Long> {

    List<TrocaPlantaoItem> findByTroca(TrocaPlantao troca);

    List<TrocaPlantaoItem> findByTrocaOrderByDataAsc(TrocaPlantao troca);

    Optional<TrocaPlantaoItem> findByTrocaAndData(TrocaPlantao troca, LocalDate data);

    List<TrocaPlantaoItem> findByTrocaAndStatus(TrocaPlantao troca, StatusTrocaItem status);

    @Query("SELECT i FROM TrocaPlantaoItem i WHERE i.troca = :troca AND i.status = 'PENDENTE' ORDER BY i.data")
    List<TrocaPlantaoItem> findPendentesByTroca(@Param("troca") TrocaPlantao troca);

    long countByTrocaAndStatus(TrocaPlantao troca, StatusTrocaItem status);

    /**
     * Remove todos os itens de uma troca.
     */
    @Modifying
    @Transactional
    void deleteByTrocaId(Long trocaId);
}
