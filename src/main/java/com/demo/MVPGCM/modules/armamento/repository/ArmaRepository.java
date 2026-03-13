package com.demo.MVPGCM.modules.armamento.repository;
import com.demo.MVPGCM.modules.armamento.repository.ArmaRepository;

import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

@Repository
public interface ArmaRepository extends JpaRepository<Arma, Long> {

    // === LISTAGENS BASICAS ===

    List<Arma> findByAtivoTrueOrderByModeloAsc();

    List<Arma> findByStatusAndAtivoTrue(StatusArma status);

    List<Arma> findByCalibreAndAtivoTrue(CalibreArma calibre);

    // === BUSCAS POR IDENTIFICADOR ===

    Optional<Arma> findByNumeroSerie(String numeroSerie);

    Optional<Arma> findByNumeroPatrimonio(String numeroPatrimonio);

    // Verificar duplicidade (excluindo o proprio registro em edicao)
    @Query("SELECT COUNT(a) > 0 FROM Arma a WHERE a.numeroSerie = :numeroSerie AND (:id IS NULL OR a.id <> :id)")
    boolean existsByNumeroSerieAndIdNot(@Param("numeroSerie") String numeroSerie, @Param("id") Long id);

    @Query("SELECT COUNT(a) > 0 FROM Arma a WHERE a.numeroPatrimonio = :numeroPatrimonio AND (:id IS NULL OR a.id <> :id)")
    boolean existsByNumeroPatrimonioAndIdNot(@Param("numeroPatrimonio") String numeroPatrimonio, @Param("id") Long id);

    // === QUERIES COM FETCH JOIN (evita N+1) ===

    @Query("SELECT DISTINCT a FROM Arma a " +
           "LEFT JOIN FETCH a.manutencoes " +
           "WHERE a.id = :id")
    Optional<Arma> findByIdWithManutencoes(@Param("id") Long id);

    @Query("SELECT DISTINCT a FROM Arma a " +
           "LEFT JOIN FETCH a.cautelas " +
           "WHERE a.id = :id")
    Optional<Arma> findByIdWithCautelas(@Param("id") Long id);

    @Query("SELECT DISTINCT a FROM Arma a " +
           "LEFT JOIN FETCH a.manutencoes " +
           "LEFT JOIN FETCH a.cautelas " +
           "WHERE a.id = :id")
    Optional<Arma> findByIdComRelacionamentos(@Param("id") Long id);

    // === ARMAS DISPONIVEIS PARA CAUTELA ===

    @Query("SELECT a FROM Arma a WHERE a.ativo = true AND a.status = :status ORDER BY a.modelo ASC")
    List<Arma> findDisponiveisByStatus(@Param("status") StatusArma status);

    default List<Arma> findDisponiveisParaCautela() {
        return findDisponiveisByStatus(StatusArma.OPERACIONAL);
    }

    // === ALERTAS - REGISTRO VENCENDO ===

    @Query("SELECT a FROM Arma a WHERE a.ativo = true " +
           "AND a.validadeRegistro IS NOT NULL AND a.validadeRegistro <= :limite " +
           "ORDER BY a.validadeRegistro ASC")
    List<Arma> findComRegistroVencendo(@Param("limite") LocalDate limite);

    @Query("SELECT a FROM Arma a WHERE a.ativo = true " +
           "AND a.validadeRegistro IS NOT NULL AND a.validadeRegistro < :hoje " +
           "ORDER BY a.validadeRegistro ASC")
    List<Arma> findComRegistroVencido(@Param("hoje") LocalDate hoje);

    // === CONTAGENS ===

    long countByStatus(StatusArma status);

    long countByAtivoTrue();

    long countByStatusAndAtivoTrue(StatusArma status);

    // Contagem por calibre (para estatisticas)
    @Query("SELECT a.calibre, COUNT(a) FROM Arma a WHERE a.ativo = true GROUP BY a.calibre ORDER BY COUNT(a) DESC")
    List<Object[]> countByCalibreAtivo();

    // Contagem por status (para estatisticas)
    @Query("SELECT a.status, COUNT(a) FROM Arma a WHERE a.ativo = true GROUP BY a.status")
    List<Object[]> countByStatusAtivo();

    // === BUSCA COM FILTROS ===

    @Query("SELECT a FROM Arma a WHERE " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:calibre IS NULL OR a.calibre = :calibre) AND " +
           "(:ativo IS NULL OR a.ativo = :ativo) AND " +
           "(:busca IS NULL OR :busca = '' OR " +
           " LOWER(a.modelo) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           " LOWER(a.fabricante) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           " LOWER(a.numeroSerie) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           " LOWER(a.numeroPatrimonio) LIKE LOWER(CONCAT('%', :busca, '%'))) " +
           "ORDER BY a.modelo ASC")
    List<Arma> findComFiltros(
        @Param("status") StatusArma status,
        @Param("calibre") CalibreArma calibre,
        @Param("ativo") Boolean ativo,
        @Param("busca") String busca
    );

    // === BUSCA COM FILTROS E PAGINACAO ===

    @Query("SELECT a FROM Arma a WHERE " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:calibre IS NULL OR a.calibre = :calibre) AND " +
           "(:ativo IS NULL OR a.ativo = :ativo) AND " +
           "(:busca IS NULL OR :busca = '' OR " +
           " LOWER(a.modelo) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           " LOWER(a.fabricante) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           " LOWER(a.numeroSerie) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           " LOWER(a.numeroPatrimonio) LIKE LOWER(CONCAT('%', :busca, '%')))")
    Page<Arma> findComFiltrosPaginado(
        @Param("status") StatusArma status,
        @Param("calibre") CalibreArma calibre,
        @Param("ativo") Boolean ativo,
        @Param("busca") String busca,
        Pageable pageable
    );

    // Paginacao simples
    Page<Arma> findByAtivoTrueOrderByModeloAsc(Pageable pageable);
}
