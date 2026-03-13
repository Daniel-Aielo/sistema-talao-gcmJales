package com.demo.MVPGCM.modules.rondaescolar.repository;
import com.demo.MVPGCM.modules.rondaescolar.repository.EscolaRepository;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;

import com.demo.MVPGCM.modules.rondaescolar.model.Escola;
import com.demo.MVPGCM.modules.rondaescolar.model.TipoEscola;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EscolaRepository extends JpaRepository<Escola, Long> {

    // === BUSCA BASICA ===

    List<Escola> findByAtivaTrue();

    List<Escola> findByAtivaTrueOrderByNomeAsc();

    List<Escola> findAllByOrderByNomeAsc();

    // === BUSCA PAGINADA ===

    Page<Escola> findByAtivaTrueOrderByNomeAsc(Pageable pageable);

    @Query(value = "SELECT e.* FROM escolas e WHERE " +
           "(CAST(:ativa AS BOOLEAN) IS NULL OR e.ativa = :ativa) AND " +
           "(:tipo IS NULL OR e.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:bairro IS NULL OR e.bairro = :bairro) AND " +
           "(:texto IS NULL OR :texto = '' OR " +
           "  LOWER(e.nome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "  LOWER(e.endereco) LIKE LOWER(CONCAT('%', :texto, '%'))) " +
           "ORDER BY e.nome",
           countQuery = "SELECT COUNT(*) FROM escolas e WHERE " +
           "(CAST(:ativa AS BOOLEAN) IS NULL OR e.ativa = :ativa) AND " +
           "(:tipo IS NULL OR e.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:bairro IS NULL OR e.bairro = :bairro) AND " +
           "(:texto IS NULL OR :texto = '' OR " +
           "  LOWER(e.nome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "  LOWER(e.endereco) LIKE LOWER(CONCAT('%', :texto, '%')))",
           nativeQuery = true)
    Page<Escola> buscarComFiltrosPaginado(
        @Param("ativa") Boolean ativa,
        @Param("tipo") String tipo,
        @Param("bairro") String bairro,
        @Param("texto") String texto,
        Pageable pageable
    );

    // === BUSCA POR TIPO ===

    List<Escola> findByTipoAndAtivaTrue(TipoEscola tipo);

    // === BUSCA POR BAIRRO ===

    List<Escola> findByBairroAndAtivaTrue(String bairro);

    @Query("SELECT DISTINCT e.bairro FROM Escola e WHERE e.bairro IS NOT NULL AND e.ativa = true ORDER BY e.bairro")
    List<String> findBairrosDistintos();

    // === BUSCA POR TEXTO ===

    @Query("SELECT e FROM Escola e WHERE e.ativa = true AND " +
           "(LOWER(e.nome) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(e.endereco) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(e.diretor) LIKE LOWER(CONCAT('%', :texto, '%')))")
    List<Escola> buscarPorTexto(@Param("texto") String texto);

    // === BUSCA POR COORDENADAS ===

    @Query("SELECT e FROM Escola e WHERE e.ativa = true AND e.latitude IS NOT NULL AND e.longitude IS NOT NULL")
    List<Escola> findComCoordenadas();

    @Query("SELECT e FROM Escola e WHERE e.ativa = true AND (e.latitude IS NULL OR e.longitude IS NULL)")
    List<Escola> findSemCoordenadas();

    // === BUSCA POR PRIORIDADE ===

    List<Escola> findByPrioridadeRondaAndAtivaTrue(Integer prioridade);

    @Query("SELECT e FROM Escola e WHERE e.ativa = true ORDER BY e.prioridadeRonda DESC, e.nome")
    List<Escola> findAtivasOrdenadasPorPrioridade();

    // === ESCOLAS SEM RONDA RECENTE ===

    @Query("SELECT e FROM Escola e WHERE e.ativa = true AND " +
           "NOT EXISTS (SELECT r FROM RondaEscolar r WHERE r.escola = e AND r.dataHora >= :dataLimite AND r.status = 'REALIZADA')")
    List<Escola> findSemRondaDesde(@Param("dataLimite") LocalDateTime dataLimite);

    @Query("SELECT e FROM Escola e WHERE e.ativa = true AND " +
           "NOT EXISTS (SELECT r FROM RondaEscolar r WHERE r.escola = e AND r.status = 'REALIZADA')")
    List<Escola> findSemNenhumaRonda();

    // === ESTATISTICAS ===

    long countByAtivaTrue();

    long countByAtivaTrueAndPrioridadeRonda(Integer prioridade);

    long countByTipoAndAtivaTrue(TipoEscola tipo);

    @Query("SELECT e.tipo, COUNT(e) FROM Escola e WHERE e.ativa = true GROUP BY e.tipo")
    List<Object[]> countByTipo();

    @Query("SELECT e.bairro, COUNT(e) FROM Escola e WHERE e.ativa = true AND e.bairro IS NOT NULL GROUP BY e.bairro ORDER BY COUNT(e) DESC")
    List<Object[]> countByBairro();

    @Query("SELECT e.prioridadeRonda, COUNT(e) FROM Escola e WHERE e.ativa = true GROUP BY e.prioridadeRonda")
    List<Object[]> countByPrioridade();

    // === ULTIMA RONDA POR ESCOLA ===

    @Query("SELECT e, MAX(r.dataHora) FROM Escola e " +
           "LEFT JOIN RondaEscolar r ON r.escola = e AND r.status = 'REALIZADA' " +
           "WHERE e.ativa = true GROUP BY e ORDER BY MAX(r.dataHora) NULLS FIRST")
    List<Object[]> findEscolasComUltimaRonda();
}
