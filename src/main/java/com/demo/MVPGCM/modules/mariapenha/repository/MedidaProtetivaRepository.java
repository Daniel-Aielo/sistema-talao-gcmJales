package com.demo.MVPGCM.modules.mariapenha.repository;
import com.demo.MVPGCM.modules.mariapenha.repository.MedidaProtetivaRepository;

import com.demo.MVPGCM.modules.mariapenha.model.MedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.StatusMedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.TipoMedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedidaProtetivaRepository extends JpaRepository<MedidaProtetiva, Long> {

    // === BUSCA POR VITIMA ===

    List<MedidaProtetiva> findByVitimaOrderByDataExpedicaoDesc(VitimaMariaPenha vitima);

    List<MedidaProtetiva> findByVitimaIdOrderByDataExpedicaoDesc(Long vitimaId);

    long countByVitimaId(Long vitimaId);

    // === BUSCA POR PROCESSO ===

    Optional<MedidaProtetiva> findByNumeroProcesso(String numeroProcesso);

    boolean existsByNumeroProcesso(String numeroProcesso);

    List<MedidaProtetiva> findByNumeroProcessoContainingIgnoreCase(String numeroProcesso);

    // === BUSCA POR STATUS ===

    List<MedidaProtetiva> findByStatusOrderByDataExpedicaoDesc(StatusMedidaProtetiva status);

    @Query("SELECT m FROM MedidaProtetiva m WHERE m.status IN :statusList ORDER BY m.dataExpedicao DESC")
    List<MedidaProtetiva> findByStatusIn(@Param("statusList") List<StatusMedidaProtetiva> statusList);

    // Metodo de conveniencia para medidas vigentes
    default List<MedidaProtetiva> findVigentes() {
        return findByStatusIn(List.of(StatusMedidaProtetiva.VIGENTE, StatusMedidaProtetiva.RENOVADA));
    }

    // Metodo de conveniencia para medidas vencidas
    default List<MedidaProtetiva> findVencidas() {
        return findByStatusOrderByDataExpedicaoDesc(StatusMedidaProtetiva.VENCIDA);
    }

    // === BUSCA POR TIPO ===

    List<MedidaProtetiva> findByTipoOrderByDataExpedicaoDesc(TipoMedidaProtetiva tipo);

    @Query("SELECT m.tipo, COUNT(m) FROM MedidaProtetiva m GROUP BY m.tipo ORDER BY COUNT(m) DESC")
    List<Object[]> countPorTipo();

    // === PROXIMAS A VENCER ===

    @Query("SELECT m FROM MedidaProtetiva m WHERE " +
           "m.status IN :statusList AND " +
           "m.dataValidade IS NOT NULL AND " +
           "m.dataValidade <= :dataLimite AND " +
           "m.dataValidade >= :hoje " +
           "ORDER BY m.dataValidade ASC")
    List<MedidaProtetiva> findProximasVencerByStatus(
        @Param("statusList") List<StatusMedidaProtetiva> statusList,
        @Param("hoje") LocalDate hoje,
        @Param("dataLimite") LocalDate dataLimite
    );

    default List<MedidaProtetiva> findProximasVencer(LocalDate hoje, LocalDate dataLimite) {
        return findProximasVencerByStatus(
            List.of(StatusMedidaProtetiva.VIGENTE, StatusMedidaProtetiva.RENOVADA),
            hoje, dataLimite
        );
    }

    @Query("SELECT m FROM MedidaProtetiva m WHERE " +
           "m.status IN :statusList AND " +
           "m.dataValidade IS NOT NULL AND " +
           "m.dataValidade < :hoje " +
           "ORDER BY m.dataValidade DESC")
    List<MedidaProtetiva> findVencidasNaoAtualizadasByStatus(
        @Param("statusList") List<StatusMedidaProtetiva> statusList,
        @Param("hoje") LocalDate hoje
    );

    default List<MedidaProtetiva> findVencidasNaoAtualizadas(LocalDate hoje) {
        return findVencidasNaoAtualizadasByStatus(
            List.of(StatusMedidaProtetiva.VIGENTE, StatusMedidaProtetiva.RENOVADA),
            hoje
        );
    }

    // === BUSCA POR PERIODO ===

    @Query("SELECT m FROM MedidaProtetiva m WHERE m.dataExpedicao BETWEEN :inicio AND :fim ORDER BY m.dataExpedicao DESC")
    List<MedidaProtetiva> findPorPeriodoExpedicao(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    // === BUSCA PAGINADA ===

    Page<MedidaProtetiva> findAllByOrderByDataExpedicaoDesc(Pageable pageable);

    @Query(value = "SELECT m FROM MedidaProtetiva m WHERE " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(:tipo IS NULL OR m.tipo = :tipo) AND " +
           "(:vitimaId IS NULL OR m.vitima.id = :vitimaId) " +
           "ORDER BY m.dataExpedicao DESC",
           countQuery = "SELECT COUNT(m) FROM MedidaProtetiva m WHERE " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(:tipo IS NULL OR m.tipo = :tipo) AND " +
           "(:vitimaId IS NULL OR m.vitima.id = :vitimaId)")
    Page<MedidaProtetiva> buscarComFiltrosPaginado(
        @Param("status") StatusMedidaProtetiva status,
        @Param("tipo") TipoMedidaProtetiva tipo,
        @Param("vitimaId") Long vitimaId,
        Pageable pageable
    );

    // Busca ordenada por urgencia (VENCIDA primeiro, PROXIMA_VENCER, depois VIGENTE)
    @Query(value = "SELECT m FROM MedidaProtetiva m WHERE " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(:tipo IS NULL OR m.tipo = :tipo) AND " +
           "(:vitimaId IS NULL OR m.vitima.id = :vitimaId) AND " +
           "(:busca IS NULL OR :busca = '' OR LOWER(m.vitima.nome) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           "LOWER(m.agressor.nome) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           "LOWER(m.numeroProcesso) LIKE LOWER(CONCAT('%', :busca, '%'))) " +
           "ORDER BY " +
           "CASE m.status " +
           "  WHEN com.demo.MVPGCM.modules.mariapenha.model.StatusMedidaProtetiva.VENCIDA THEN 1 " +
           "  WHEN com.demo.MVPGCM.modules.mariapenha.model.StatusMedidaProtetiva.VIGENTE THEN " +
           "    CASE WHEN m.dataValidade IS NOT NULL AND m.dataValidade <= :dataLimiteProxima THEN 2 ELSE 3 END " +
           "  WHEN com.demo.MVPGCM.modules.mariapenha.model.StatusMedidaProtetiva.RENOVADA THEN " +
           "    CASE WHEN m.dataValidade IS NOT NULL AND m.dataValidade <= :dataLimiteProxima THEN 2 ELSE 3 END " +
           "  ELSE 4 " +
           "END ASC, m.dataValidade ASC NULLS LAST",
           countQuery = "SELECT COUNT(m) FROM MedidaProtetiva m WHERE " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(:tipo IS NULL OR m.tipo = :tipo) AND " +
           "(:vitimaId IS NULL OR m.vitima.id = :vitimaId) AND " +
           "(:busca IS NULL OR :busca = '' OR LOWER(m.vitima.nome) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           "LOWER(m.agressor.nome) LIKE LOWER(CONCAT('%', :busca, '%')) OR " +
           "LOWER(m.numeroProcesso) LIKE LOWER(CONCAT('%', :busca, '%')))")
    Page<MedidaProtetiva> buscarComFiltrosOrdenadoPorUrgencia(
        @Param("status") StatusMedidaProtetiva status,
        @Param("tipo") TipoMedidaProtetiva tipo,
        @Param("vitimaId") Long vitimaId,
        @Param("busca") String busca,
        @Param("dataLimiteProxima") LocalDate dataLimiteProxima,
        Pageable pageable
    );

    // Contagem de vencidas
    default long countVencidas() {
        return countByStatus(StatusMedidaProtetiva.VENCIDA);
    }

    // === ESTATISTICAS ===

    long countByStatus(StatusMedidaProtetiva status);

    @Query("SELECT COUNT(m) FROM MedidaProtetiva m WHERE m.status IN :statusList")
    long countByStatusIn(@Param("statusList") List<StatusMedidaProtetiva> statusList);

    default long countVigentes() {
        return countByStatusIn(List.of(StatusMedidaProtetiva.VIGENTE, StatusMedidaProtetiva.RENOVADA));
    }

    @Query("SELECT COUNT(m) FROM MedidaProtetiva m WHERE " +
           "m.status IN :statusList AND " +
           "m.dataValidade IS NOT NULL AND " +
           "m.dataValidade <= :dataLimite AND " +
           "m.dataValidade >= :hoje")
    long countProximasVencerByStatus(
        @Param("statusList") List<StatusMedidaProtetiva> statusList,
        @Param("hoje") LocalDate hoje,
        @Param("dataLimite") LocalDate dataLimite
    );

    default long countProximasVencer(LocalDate hoje, LocalDate dataLimite) {
        return countProximasVencerByStatus(
            List.of(StatusMedidaProtetiva.VIGENTE, StatusMedidaProtetiva.RENOVADA),
            hoje, dataLimite
        );
    }

    @Query("SELECT COUNT(m) FROM MedidaProtetiva m WHERE m.dataCadastro >= :inicio AND m.dataCadastro < :fim")
    long countPorPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT m.status, COUNT(m) FROM MedidaProtetiva m GROUP BY m.status")
    List<Object[]> countPorStatus();

    // === JUIZO/VARA ===

    @Query("SELECT DISTINCT m.juizo FROM MedidaProtetiva m WHERE m.juizo IS NOT NULL ORDER BY m.juizo")
    List<String> findAllJuizos();

    @Query("SELECT DISTINCT m.vara FROM MedidaProtetiva m WHERE m.vara IS NOT NULL ORDER BY m.vara")
    List<String> findAllVaras();
}
