package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.model.GrupoNatureza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NaturezaRepository extends JpaRepository<Natureza, Long> {

    List<Natureza> findByAtivoTrue();

    List<Natureza> findByAtivoTrueOrderByCodigo();

    List<Natureza> findAllByOrderByCodigo();

    List<Natureza> findByGrupoOrderByCodigo(GrupoNatureza grupo);

    List<Natureza> findByGrupoAndAtivoTrueOrderByCodigo(GrupoNatureza grupo);

    List<Natureza> findByGrupoIdOrderByCodigo(Long grupoId);

    List<Natureza> findByGrupoIdAndAtivoTrueOrderByCodigo(Long grupoId);

    Optional<Natureza> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("SELECT n FROM Natureza n LEFT JOIN FETCH n.grupo WHERE n.ativo = true ORDER BY n.codigo")
    List<Natureza> findAllAtivasComGrupo();

    @Query("SELECT n FROM Natureza n LEFT JOIN FETCH n.grupo ORDER BY n.codigo")
    List<Natureza> findAllComGrupo();

    @Query("SELECT n FROM Natureza n LEFT JOIN FETCH n.grupo WHERE n.grupo.id = :grupoId AND n.ativo = true ORDER BY n.codigo")
    List<Natureza> findByGrupoIdComGrupo(@Param("grupoId") Long grupoId);

    @Query("SELECT COUNT(n) FROM Natureza n WHERE n.grupo.id = :grupoId")
    long countByGrupoId(@Param("grupoId") Long grupoId);

    @Query("SELECT COUNT(n) FROM Natureza n WHERE n.grupo.id = :grupoId AND n.ativo = true")
    long countAtivasByGrupoId(@Param("grupoId") Long grupoId);
}
