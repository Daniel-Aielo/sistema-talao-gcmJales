package com.demo.MVPGCM.modules.frota.repository;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;

import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {

    List<Manutencao> findByViaturaOrderByDataDesc(Viatura viatura);

    List<Manutencao> findByViaturaIdOrderByDataDesc(Long viaturaId);

    List<Manutencao> findAllByOrderByDataDesc();

    List<Manutencao> findByConcluidaFalseOrderByDataAsc();

    List<Manutencao> findByConcluidaTrueOrderByDataDesc();

    // Filtros combinados
    @Query(value = "SELECT m.* FROM manutencoes m WHERE " +
           "(:viaturaId IS NULL OR m.viatura_id = :viaturaId) AND " +
           "(:tipo IS NULL OR m.tipo = :tipo) AND " +
           "(:categoria IS NULL OR m.categoria = :categoria) AND " +
           "(CAST(:concluida AS BOOLEAN) IS NULL OR m.concluida = :concluida) AND " +
           "(CAST(:dataInicio AS DATE) IS NULL OR m.data >= :dataInicio) AND " +
           "(CAST(:dataFim AS DATE) IS NULL OR m.data <= :dataFim) " +
           "ORDER BY m.data DESC",
           nativeQuery = true)
    List<Manutencao> findComFiltros(
        @Param("viaturaId") Long viaturaId,
        @Param("tipo") String tipo,
        @Param("categoria") String categoria,
        @Param("concluida") Boolean concluida,
        @Param("dataInicio") LocalDate dataInicio,
        @Param("dataFim") LocalDate dataFim
    );

    // Total gasto por viatura
    @Query("SELECT m.viatura.id, SUM(m.custo) FROM Manutencao m " +
           "WHERE m.data >= :dataInicio GROUP BY m.viatura.id")
    List<Object[]> sumCustoByViaturaAfter(@Param("dataInicio") LocalDate dataInicio);

    // Contagem por tipo
    @Query("SELECT m.tipo, COUNT(m) FROM Manutencao m " +
           "WHERE m.data >= :dataInicio GROUP BY m.tipo ORDER BY COUNT(m) DESC")
    List<Object[]> countByTipoAfter(@Param("dataInicio") LocalDate dataInicio);

    // Contagem por categoria
    @Query("SELECT m.categoria, COUNT(m) FROM Manutencao m " +
           "WHERE m.data >= :dataInicio GROUP BY m.categoria")
    List<Object[]> countByCategoriaAfter(@Param("dataInicio") LocalDate dataInicio);

    long countByViaturaId(Long viaturaId);

    long countByConcluidaFalse();

    long countByConcluidaTrue();

    // KPIs
    @Query("SELECT SUM(m.custo) FROM Manutencao m WHERE m.data >= :dataInicio")
    BigDecimal sumCustoAfter(@Param("dataInicio") LocalDate dataInicio);

    @Query("SELECT SUM(m.custo) FROM Manutencao m WHERE m.data >= :dataInicio AND m.data <= :dataFim")
    BigDecimal sumCustoBetween(@Param("dataInicio") LocalDate dataInicio, @Param("dataFim") LocalDate dataFim);

    @Query("SELECT AVG(m.custo) FROM Manutencao m WHERE m.data >= :dataInicio AND m.custo IS NOT NULL")
    BigDecimal avgCustoAfter(@Param("dataInicio") LocalDate dataInicio);

    // Agendamentos
    @Query("SELECT m FROM Manutencao m WHERE m.concluida = false AND m.dataPrevisao IS NOT NULL ORDER BY m.dataPrevisao ASC")
    List<Manutencao> findAgendadas();

    @Query("SELECT m FROM Manutencao m WHERE m.concluida = false AND m.dataPrevisao < :hoje ORDER BY m.dataPrevisao ASC")
    List<Manutencao> findAtrasadas(@Param("hoje") LocalDate hoje);

    @Query("SELECT m FROM Manutencao m WHERE m.concluida = false AND m.dataPrevisao >= :hoje AND m.dataPrevisao <= :limite ORDER BY m.dataPrevisao ASC")
    List<Manutencao> findProximasVencer(@Param("hoje") LocalDate hoje, @Param("limite") LocalDate limite);

    // Por KM
    @Query("SELECT m FROM Manutencao m WHERE m.concluida = false AND m.kmPrevisao IS NOT NULL AND m.kmPrevisao <= :kmAtual ORDER BY m.kmPrevisao ASC")
    List<Manutencao> findPorKmAtingido(@Param("kmAtual") Integer kmAtual);

    // Últimas manutenções por tipo para uma viatura
    @Query("SELECT m FROM Manutencao m WHERE m.viatura.id = :viaturaId AND m.tipo = :tipo AND m.concluida = true ORDER BY m.data DESC")
    List<Manutencao> findUltimasPorTipo(@Param("viaturaId") Long viaturaId, @Param("tipo") String tipo);

    // Viaturas sem manutenção recente
    @Query("SELECT DISTINCT v FROM Viatura v WHERE v.id NOT IN " +
           "(SELECT m.viatura.id FROM Manutencao m WHERE m.data >= :dataLimite)")
    List<Viatura> findViaturasSemManutencaoRecente(@Param("dataLimite") LocalDate dataLimite);

    // Custo total por tipo no período
    @Query("SELECT m.tipo, SUM(m.custo) FROM Manutencao m " +
           "WHERE m.data >= :dataInicio GROUP BY m.tipo ORDER BY SUM(m.custo) DESC")
    List<Object[]> sumCustoByTipoAfter(@Param("dataInicio") LocalDate dataInicio);

    // Para relatórios - manutenções em um período
    @Query("SELECT m FROM Manutencao m WHERE m.data >= :dataInicio AND m.data <= :dataFim ORDER BY m.data DESC")
    List<Manutencao> findByPeriodo(@Param("dataInicio") LocalDate dataInicio, @Param("dataFim") LocalDate dataFim);

    // Custos mensais de manutenção (últimos 12 meses)
    @Query(value = "SELECT TO_CHAR(m.data, 'YYYY-MM') as mes, COALESCE(SUM(m.custo), 0) as total " +
           "FROM manutencoes m " +
           "WHERE m.data >= :inicio " +
           "GROUP BY TO_CHAR(m.data, 'YYYY-MM') " +
           "ORDER BY mes", nativeQuery = true)
    List<Object[]> custoMensalAfter(@Param("inicio") LocalDate inicio);

    // Contagem mensal de manutenções
    @Query(value = "SELECT TO_CHAR(m.data, 'YYYY-MM') as mes, COUNT(*) as total " +
           "FROM manutencoes m " +
           "WHERE m.data >= :inicio " +
           "GROUP BY TO_CHAR(m.data, 'YYYY-MM') " +
           "ORDER BY mes", nativeQuery = true)
    List<Object[]> contagemMensalAfter(@Param("inicio") LocalDate inicio);

    // Últimas manutenções (para histórico)
    @Query("SELECT m FROM Manutencao m ORDER BY m.data DESC")
    List<Manutencao> findUltimasManutencoes(org.springframework.data.domain.Pageable pageable);
}
