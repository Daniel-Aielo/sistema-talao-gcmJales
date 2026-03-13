package com.demo.MVPGCM.modules.mariapenha.repository;
import com.demo.MVPGCM.modules.mariapenha.repository.AgressorMariaPenhaRepository;

import com.demo.MVPGCM.modules.mariapenha.model.AgressorMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.VinculoAgressor;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgressorMariaPenhaRepository extends JpaRepository<AgressorMariaPenha, Long> {

    // === BUSCA POR VITIMA ===

    List<AgressorMariaPenha> findByVitimaOrderByNomeAsc(VitimaMariaPenha vitima);

    List<AgressorMariaPenha> findByVitimaIdOrderByNomeAsc(Long vitimaId);

    long countByVitimaId(Long vitimaId);

    // === BUSCA POR CPF ===

    Optional<AgressorMariaPenha> findByCpf(String cpf);

    List<AgressorMariaPenha> findByCpfContaining(String cpf);

    boolean existsByCpf(String cpf);

    // === BUSCA POR NOME ===

    @Query("SELECT a FROM AgressorMariaPenha a WHERE " +
           "LOWER(a.nome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "a.cpf LIKE CONCAT('%', :termo, '%') " +
           "ORDER BY a.nome ASC")
    List<AgressorMariaPenha> buscarPorNomeOuCpf(@Param("termo") String termo);

    List<AgressorMariaPenha> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    // === BUSCA POR VINCULO ===

    List<AgressorMariaPenha> findByVinculoOrderByNomeAsc(VinculoAgressor vinculo);

    @Query("SELECT a.vinculo, COUNT(a) FROM AgressorMariaPenha a GROUP BY a.vinculo ORDER BY COUNT(a) DESC")
    List<Object[]> countPorVinculo();

    // === PERICULOSIDADE ===

    @Query("SELECT a FROM AgressorMariaPenha a WHERE " +
           "a.portaArma = true OR a.historicoDrogas = true OR " +
           "a.historicoAlcool = true OR a.historicoViolencia = true " +
           "ORDER BY a.nome ASC")
    List<AgressorMariaPenha> findPerigosos();

    @Query("SELECT a FROM AgressorMariaPenha a WHERE a.portaArma = true ORDER BY a.nome ASC")
    List<AgressorMariaPenha> findComArma();

    @Query("SELECT a FROM AgressorMariaPenha a WHERE a.preso = true ORDER BY a.nome ASC")
    List<AgressorMariaPenha> findPresos();

    @Query("SELECT a FROM AgressorMariaPenha a WHERE a.preso = false OR a.preso IS NULL ORDER BY a.nome ASC")
    List<AgressorMariaPenha> findEmLiberdade();

    // === ESTATISTICAS ===

    @Query("SELECT COUNT(a) FROM AgressorMariaPenha a WHERE a.portaArma = true")
    long countComArma();

    @Query("SELECT COUNT(a) FROM AgressorMariaPenha a WHERE a.preso = true")
    long countPresos();

    @Query("SELECT COUNT(a) FROM AgressorMariaPenha a WHERE " +
           "a.portaArma = true OR a.historicoDrogas = true OR " +
           "a.historicoAlcool = true OR a.historicoViolencia = true")
    long countPerigosos();

    // === BUSCA GERAL ===

    List<AgressorMariaPenha> findAllByOrderByNomeAsc();
}
