package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.Convocacao;
import com.demo.MVPGCM.modules.efetivo.model.StatusConvocacao;
import com.demo.MVPGCM.modules.efetivo.model.TipoConvocacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository para Convocacao.
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
@Repository
public interface ConvocacaoRepository extends JpaRepository<Convocacao, Long> {

    List<Convocacao> findByStatusOrderByDataInicioDesc(StatusConvocacao status);

    List<Convocacao> findByTipoOrderByDataInicioDesc(TipoConvocacao tipo);

    @Query("SELECT c FROM Convocacao c WHERE c.status IN :statuses ORDER BY c.dataInicio DESC")
    List<Convocacao> findByStatusIn(@Param("statuses") List<StatusConvocacao> statuses);

    // Convocacoes ativas (PUBLICADA ou EM_ANDAMENTO)
    @Query("SELECT c FROM Convocacao c WHERE c.status IN ('PUBLICADA', 'EM_ANDAMENTO') ORDER BY c.dataInicio ASC")
    List<Convocacao> findAtivas();

    // Convocacoes por periodo
    @Query("SELECT c FROM Convocacao c WHERE " +
           "(c.dataInicio BETWEEN :inicio AND :fim) OR " +
           "(c.dataFim BETWEEN :inicio AND :fim) OR " +
           "(c.dataInicio <= :inicio AND c.dataFim >= :fim) " +
           "ORDER BY c.dataInicio ASC")
    List<Convocacao> findByPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    // Convocacoes proximas (proximos 30 dias)
    @Query("SELECT c FROM Convocacao c WHERE c.dataInicio BETWEEN :hoje AND :limite " +
           "AND c.status IN ('PUBLICADA', 'EM_ANDAMENTO') ORDER BY c.dataInicio ASC")
    List<Convocacao> findProximas(@Param("hoje") LocalDate hoje, @Param("limite") LocalDate limite);

    // Paginacao com filtros
    @Query(value = "SELECT * FROM convocacoes c WHERE " +
           "(:status IS NULL OR c.status = CAST(:status AS VARCHAR)) AND " +
           "(:tipo IS NULL OR c.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:busca IS NULL OR LOWER(CAST(c.nome AS VARCHAR)) LIKE LOWER(CONCAT('%', :busca, '%'))) " +
           "ORDER BY c.data_inicio DESC",
           countQuery = "SELECT COUNT(*) FROM convocacoes c WHERE " +
           "(:status IS NULL OR c.status = CAST(:status AS VARCHAR)) AND " +
           "(:tipo IS NULL OR c.tipo = CAST(:tipo AS VARCHAR)) AND " +
           "(:busca IS NULL OR LOWER(CAST(c.nome AS VARCHAR)) LIKE LOWER(CONCAT('%', :busca, '%')))",
           nativeQuery = true)
    Page<Convocacao> findComFiltros(
        @Param("status") String status,
        @Param("tipo") String tipo,
        @Param("busca") String busca,
        Pageable pageable);

    // Contagens por status
    long countByStatus(StatusConvocacao status);

    @Query("SELECT COUNT(c) FROM Convocacao c WHERE c.status IN ('PUBLICADA', 'EM_ANDAMENTO')")
    long countAtivas();

    // Verificar conflitos de periodo
    @Query("SELECT COUNT(c) > 0 FROM Convocacao c WHERE c.id <> :id AND c.nome = :nome")
    boolean existsByNomeAndIdNot(@Param("nome") String nome, @Param("id") Long id);
}
