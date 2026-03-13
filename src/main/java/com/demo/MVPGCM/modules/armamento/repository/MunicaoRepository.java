package com.demo.MVPGCM.modules.armamento.repository;

import com.demo.MVPGCM.modules.armamento.model.Municao;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MunicaoRepository extends JpaRepository<Municao, Long> {

    List<Municao> findByAtivoTrueOrderByCalibreAsc();

    Optional<Municao> findByCalibre(CalibreArma calibre);

    Optional<Municao> findByCalibreAndAtivoTrue(CalibreArma calibre);

    long countByAtivoTrue();

    // Municoes com estoque baixo
    @Query("SELECT m FROM Municao m WHERE m.ativo = true AND m.quantidadeMinima IS NOT NULL")
    List<Municao> findAllParaVerificarEstoque();
}
