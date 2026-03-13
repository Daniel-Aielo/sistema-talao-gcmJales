package com.demo.MVPGCM.modules.armamento.repository;

import com.demo.MVPGCM.modules.armamento.model.MovimentacaoMunicao;
import com.demo.MVPGCM.modules.armamento.model.TipoMovimentacaoMunicao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface MovimentacaoMunicaoRepository extends JpaRepository<MovimentacaoMunicao, Long> {

    List<MovimentacaoMunicao> findByLoteIdOrderByDataMovimentacaoDesc(Long loteId);

    List<MovimentacaoMunicao> findTop50ByOrderByDataMovimentacaoDesc();

    // Movimentacoes por periodo
    @Query("SELECT m FROM MovimentacaoMunicao m " +
           "WHERE m.dataMovimentacao >= :inicio AND m.dataMovimentacao <= :fim " +
           "ORDER BY m.dataMovimentacao DESC")
    List<MovimentacaoMunicao> findByPeriodo(
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );

    // Total de entradas por periodo
    @Query("SELECT COALESCE(SUM(m.quantidade), 0) FROM MovimentacaoMunicao m " +
           "WHERE m.tipo IN ('ENTRADA_COMPRA', 'ENTRADA_DEVOLUCAO', 'ENTRADA_TRANSFERENCIA') " +
           "AND m.dataMovimentacao >= :inicio")
    Integer sumEntradasAfter(@Param("inicio") LocalDateTime inicio);

    // Total de saidas por periodo
    @Query("SELECT COALESCE(SUM(m.quantidade), 0) FROM MovimentacaoMunicao m " +
           "WHERE m.tipo IN ('SAIDA_DISTRIBUICAO', 'SAIDA_DESCARTE', 'SAIDA_TREINAMENTO', 'SAIDA_CAUTELA') " +
           "AND m.dataMovimentacao >= :inicio")
    Integer sumSaidasAfter(@Param("inicio") LocalDateTime inicio);

    // Movimentacoes por tipo
    @Query("SELECT m.tipo, COALESCE(SUM(m.quantidade), 0) FROM MovimentacaoMunicao m " +
           "WHERE m.dataMovimentacao >= :inicio " +
           "GROUP BY m.tipo ORDER BY SUM(m.quantidade) DESC")
    List<Object[]> sumPorTipoAfter(@Param("inicio") LocalDateTime inicio);

    // Contagem total
    long count();
}
