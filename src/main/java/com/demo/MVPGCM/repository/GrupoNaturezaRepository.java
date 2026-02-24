package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.GrupoNatureza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GrupoNaturezaRepository extends JpaRepository<GrupoNatureza, Long> {

    List<GrupoNatureza> findByAtivoTrueOrderByCodigo();

    List<GrupoNatureza> findAllByOrderByCodigo();

    Optional<GrupoNatureza> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("SELECT g FROM GrupoNatureza g LEFT JOIN FETCH g.naturezas WHERE g.ativo = true ORDER BY g.codigo")
    List<GrupoNatureza> findAllWithNaturezas();
}
