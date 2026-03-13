package com.demo.MVPGCM.modules.armamento.repository;
import com.demo.MVPGCM.modules.armamento.model.Municao;

import com.demo.MVPGCM.modules.armamento.model.LoteMunicao;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDate;

@Repository
public interface LoteMunicaoRepository extends JpaRepository<LoteMunicao, Long> {

    List<LoteMunicao> findByMunicaoIdAndAtivoTrueOrderByDataValidadeAsc(Long municaoId);

    List<LoteMunicao> findByAtivoTrueOrderByDataValidadeAsc();

    // Lotes com saldo disponiveis para um calibre
    @Query("SELECT l FROM LoteMunicao l WHERE l.municao.calibre = :calibre " +
           "AND l.ativo = true AND l.saldoAtual > 0 " +
           "AND l.dataValidade > :hoje " +
           "ORDER BY l.dataValidade ASC")
    List<LoteMunicao> findDisponiveisPorCalibre(
        @Param("calibre") CalibreArma calibre,
        @Param("hoje") LocalDate hoje
    );

    // Lotes vencidos ou proximos de vencer
    @Query("SELECT l FROM LoteMunicao l WHERE l.ativo = true " +
           "AND l.saldoAtual > 0 AND l.dataValidade <= :limite " +
           "ORDER BY l.dataValidade ASC")
    List<LoteMunicao> findVencendoAte(@Param("limite") LocalDate limite);

    // Lotes ja vencidos com saldo
    @Query("SELECT l FROM LoteMunicao l WHERE l.ativo = true " +
           "AND l.saldoAtual > 0 AND l.dataValidade < :hoje " +
           "ORDER BY l.dataValidade ASC")
    List<LoteMunicao> findVencidos(@Param("hoje") LocalDate hoje);

    // Saldo total por calibre
    @Query("SELECT COALESCE(SUM(l.saldoAtual), 0) FROM LoteMunicao l " +
           "WHERE l.municao.calibre = :calibre AND l.ativo = true")
    Integer sumSaldoByCalibre(@Param("calibre") CalibreArma calibre);

    // Estatisticas gerais - saldo por calibre
    @Query("SELECT l.municao.calibre, COALESCE(SUM(l.saldoAtual), 0) FROM LoteMunicao l " +
           "WHERE l.ativo = true GROUP BY l.municao.calibre")
    List<Object[]> sumSaldoPorCalibre();

    // Total de lotes ativos
    long countByAtivoTrue();

    // Lotes com saldo
    @Query("SELECT COUNT(l) FROM LoteMunicao l WHERE l.ativo = true AND l.saldoAtual > 0")
    long countComSaldo();
}
