package com.demo.MVPGCM.modules.talao.repository;
import com.demo.MVPGCM.modules.talao.model.Talao;

import com.demo.MVPGCM.modules.talao.model.TalaoVinculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoVinculoRepository extends JpaRepository<TalaoVinculo, Long> {

    // Busca vinculos onde o talao é origem ou destino
    @Query("SELECT v FROM TalaoVinculo v WHERE v.talaoOrigem.id = :talaoId OR v.talaoDestino.id = :talaoId ORDER BY v.dataCriacao DESC")
    List<TalaoVinculo> findByTalaoId(@Param("talaoId") Long talaoId);

    // Verifica se já existe vinculo entre dois taloes
    @Query("SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END FROM TalaoVinculo v " +
           "WHERE (v.talaoOrigem.id = :id1 AND v.talaoDestino.id = :id2) " +
           "OR (v.talaoOrigem.id = :id2 AND v.talaoDestino.id = :id1)")
    boolean existsVinculoEntre(@Param("id1") Long id1, @Param("id2") Long id2);
}
