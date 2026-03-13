package com.demo.MVPGCM.modules.frota.repository;
import com.demo.MVPGCM.modules.frota.repository.AbastecimentoRepository;

import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Repository
public interface AbastecimentoRepository extends JpaRepository<Abastecimento, Long> {

    List<Abastecimento> findByViaturaOrderByDataHoraDesc(Viatura viatura);

    List<Abastecimento> findByViaturaIdOrderByDataHoraDesc(Long viaturaId);

    List<Abastecimento> findAllByOrderByDataHoraDesc();

    // Último abastecimento da viatura
    Optional<Abastecimento> findFirstByViaturaIdOrderByDataHoraDesc(Long viaturaId);

    // Abastecimento anterior (para cálculo de consumo)
    @Query("SELECT a FROM Abastecimento a WHERE a.viatura.id = :viaturaId AND a.id < :abastecimentoId ORDER BY a.dataHora DESC")
    List<Abastecimento> findAnterior(@Param("viaturaId") Long viaturaId, @Param("abastecimentoId") Long abastecimentoId);

    // Total de litros por viatura no período
    @Query("SELECT a.viatura.id, SUM(a.litros) FROM Abastecimento a " +
           "WHERE a.dataHora >= :inicio GROUP BY a.viatura.id")
    List<Object[]> sumLitrosByViaturaAfter(@Param("inicio") LocalDateTime inicio);

    // Total de valor por viatura no período
    @Query("SELECT a.viatura.id, SUM(a.valorTotal) FROM Abastecimento a " +
           "WHERE a.dataHora >= :inicio GROUP BY a.viatura.id")
    List<Object[]> sumValorByViaturaAfter(@Param("inicio") LocalDateTime inicio);

    // Total gasto no período
    @Query("SELECT COALESCE(SUM(a.valorTotal), 0) FROM Abastecimento a WHERE a.dataHora >= :inicio")
    BigDecimal sumValorTotalAfter(@Param("inicio") LocalDateTime inicio);

    // Total litros no período
    @Query("SELECT COALESCE(SUM(a.litros), 0) FROM Abastecimento a WHERE a.dataHora >= :inicio")
    BigDecimal sumLitrosAfter(@Param("inicio") LocalDateTime inicio);

    // Contagem por viatura
    long countByViaturaId(Long viaturaId);

    // Média de consumo por viatura (km/litro)
    @Query(value = "SELECT a.viatura_id, " +
           "AVG(CASE WHEN prev.km_atual IS NOT NULL AND (a.km_atual - prev.km_atual) > 0 " +
           "THEN CAST((a.km_atual - prev.km_atual) AS DECIMAL) / a.litros ELSE NULL END) as media " +
           "FROM abastecimentos a " +
           "LEFT JOIN LATERAL (SELECT km_atual FROM abastecimentos WHERE viatura_id = a.viatura_id " +
           "AND data_hora < a.data_hora ORDER BY data_hora DESC LIMIT 1) prev ON true " +
           "WHERE a.data_hora >= :inicio " +
           "GROUP BY a.viatura_id", nativeQuery = true)
    List<Object[]> calcularMediaConsumoByViatura(@Param("inicio") LocalDateTime inicio);

    // Abastecimentos no período
    List<Abastecimento> findByDataHoraBetweenOrderByDataHoraDesc(LocalDateTime inicio, LocalDateTime fim);

    // Custos mensais de abastecimento (últimos 12 meses)
    @Query(value = "SELECT TO_CHAR(a.data_hora, 'YYYY-MM') as mes, COALESCE(SUM(a.valor_total), 0) as total " +
           "FROM abastecimentos a " +
           "WHERE a.data_hora >= :inicio " +
           "GROUP BY TO_CHAR(a.data_hora, 'YYYY-MM') " +
           "ORDER BY mes", nativeQuery = true)
    List<Object[]> custoMensalAfter(@Param("inicio") LocalDateTime inicio);

    // Total de litros mensais
    @Query(value = "SELECT TO_CHAR(a.data_hora, 'YYYY-MM') as mes, COALESCE(SUM(a.litros), 0) as total " +
           "FROM abastecimentos a " +
           "WHERE a.data_hora >= :inicio " +
           "GROUP BY TO_CHAR(a.data_hora, 'YYYY-MM') " +
           "ORDER BY mes", nativeQuery = true)
    List<Object[]> litrosMensalAfter(@Param("inicio") LocalDateTime inicio);

    // Mobile: buscar abastecimentos do responsavel
    List<Abastecimento> findByResponsavelIdOrderByDataHoraDesc(Long responsavelId);
}
