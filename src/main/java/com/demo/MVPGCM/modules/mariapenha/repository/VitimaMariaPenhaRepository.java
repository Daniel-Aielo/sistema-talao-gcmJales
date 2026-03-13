package com.demo.MVPGCM.modules.mariapenha.repository;
import com.demo.MVPGCM.modules.mariapenha.repository.VitimaMariaPenhaRepository;

import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VitimaMariaPenhaRepository extends JpaRepository<VitimaMariaPenha, Long> {

    // === BUSCA BASICA ===

    List<VitimaMariaPenha> findAllByOrderByNomeAsc();

    List<VitimaMariaPenha> findByAtivaOrderByNomeAsc(Boolean ativa);

    Optional<VitimaMariaPenha> findByCpf(String cpf);

    boolean existsByCpf(String cpf);

    // === BUSCA PAGINADA ===

    Page<VitimaMariaPenha> findAllByOrderByNomeAsc(Pageable pageable);

    Page<VitimaMariaPenha> findByAtivaOrderByNomeAsc(Boolean ativa, Pageable pageable);

    @Query(value = "SELECT v.* FROM vitimas_maria_penha v WHERE " +
           "(CAST(:ativa AS BOOLEAN) IS NULL OR v.ativa = :ativa) AND " +
           "(:nome IS NULL OR LOWER(v.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) AND " +
           "(:bairro IS NULL OR LOWER(v.bairro) LIKE LOWER(CONCAT('%', :bairro, '%'))) " +
           "ORDER BY v.nome ASC",
           countQuery = "SELECT COUNT(*) FROM vitimas_maria_penha v WHERE " +
           "(CAST(:ativa AS BOOLEAN) IS NULL OR v.ativa = :ativa) AND " +
           "(:nome IS NULL OR LOWER(v.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) AND " +
           "(:bairro IS NULL OR LOWER(v.bairro) LIKE LOWER(CONCAT('%', :bairro, '%')))",
           nativeQuery = true)
    Page<VitimaMariaPenha> buscarComFiltrosPaginado(
        @Param("ativa") Boolean ativa,
        @Param("nome") String nome,
        @Param("bairro") String bairro,
        Pageable pageable
    );

    // === BUSCA POR NOME/CPF ===

    @Query("SELECT v FROM VitimaMariaPenha v WHERE " +
           "LOWER(v.nome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "v.cpf LIKE CONCAT('%', :termo, '%') " +
           "ORDER BY v.nome ASC")
    List<VitimaMariaPenha> buscarPorNomeOuCpf(@Param("termo") String termo);

    List<VitimaMariaPenha> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    // === BUSCA POR BAIRRO ===

    List<VitimaMariaPenha> findByBairroContainingIgnoreCaseAndAtivaOrderByNomeAsc(String bairro, Boolean ativa);

    @Query("SELECT DISTINCT v.bairro FROM VitimaMariaPenha v WHERE v.bairro IS NOT NULL ORDER BY v.bairro")
    List<String> findAllBairros();

    // === BUSCA COM COORDENADAS ===

    @Query("SELECT v FROM VitimaMariaPenha v WHERE v.latitude IS NOT NULL AND v.longitude IS NOT NULL AND v.ativa = true ORDER BY v.nome")
    List<VitimaMariaPenha> findComCoordenadas();

    // === VISITAS ATRASADAS ===

    @Query("SELECT v FROM VitimaMariaPenha v WHERE v.ativa = true AND v.requerVisitaUrgente = true ORDER BY v.nome")
    List<VitimaMariaPenha> findComVisitaUrgente();

    @Query("SELECT v FROM VitimaMariaPenha v LEFT JOIN v.visitas vis WHERE v.ativa = true " +
           "GROUP BY v HAVING MAX(vis.dataHora) IS NULL OR MAX(vis.dataHora) < :dataLimite " +
           "ORDER BY COALESCE(MAX(vis.dataHora), v.dataCadastro) ASC")
    List<VitimaMariaPenha> findComVisitaAtrasada(@Param("dataLimite") LocalDateTime dataLimite);

    // === MEDIDAS PROTETIVAS ===

    @Query("SELECT v FROM VitimaMariaPenha v JOIN v.medidasProtetivas m WHERE " +
           "m.status IN ('VIGENTE', 'RENOVADA') AND v.ativa = true ORDER BY v.nome")
    List<VitimaMariaPenha> findComMedidaVigente();

    @Query("SELECT v FROM VitimaMariaPenha v JOIN v.medidasProtetivas m WHERE " +
           "m.status = 'VIGENTE' AND m.dataValidade IS NOT NULL AND " +
           "m.dataValidade <= :dataLimite AND v.ativa = true ORDER BY m.dataValidade ASC")
    List<VitimaMariaPenha> findComMedidaProximaVencer(@Param("dataLimite") java.time.LocalDate dataLimite);

    // === ESTATISTICAS ===

    long countByAtiva(Boolean ativa);

    @Query("SELECT COUNT(DISTINCT v) FROM VitimaMariaPenha v JOIN v.medidasProtetivas m WHERE m.status IN ('VIGENTE', 'RENOVADA')")
    long countComMedidaVigente();

    @Query("SELECT v.bairro, COUNT(v) FROM VitimaMariaPenha v WHERE v.ativa = true AND v.bairro IS NOT NULL GROUP BY v.bairro ORDER BY COUNT(v) DESC")
    List<Object[]> countPorBairro();

    @Query("SELECT COUNT(v) FROM VitimaMariaPenha v WHERE v.dataCadastro >= :inicio AND v.dataCadastro < :fim")
    long countCadastrosPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    // === PRIORIDADE ===

    @Query("SELECT v FROM VitimaMariaPenha v WHERE v.ativa = true ORDER BY " +
           "CASE WHEN v.requerVisitaUrgente = true THEN 0 ELSE 1 END, " +
           "COALESCE(v.prioridadeVisita, 99) ASC, v.nome ASC")
    List<VitimaMariaPenha> findPorPrioridade();

    // === BUSCA POR PERIODO CADASTRO ===

    @Query("SELECT v FROM VitimaMariaPenha v WHERE v.dataCadastro >= :inicio AND v.dataCadastro < :fim ORDER BY v.dataCadastro DESC")
    List<VitimaMariaPenha> findCadastradasPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
