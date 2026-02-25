package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.BancoHoras;
import com.demo.MVPGCM.model.EscalaOcorrencia;
import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.model.StatusBancoHoras;
import com.demo.MVPGCM.model.TrocaPlantao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BancoHorasRepository extends JpaRepository<BancoHoras, Long> {

    // === CONSULTAS POR GCM ===

    /**
     * Lista debitos pendentes de um GCM (o que ele deve aos outros)
     * Filtra apenas registros que realmente geram debito (geraDebito = true)
     */
    @Query("SELECT bh FROM BancoHoras bh WHERE bh.devedor = :devedor AND bh.status = :status AND bh.geraDebito = true ORDER BY bh.dataCriacao ASC")
    List<BancoHoras> findDebitosPendentes(@Param("devedor") Gcm devedor, @Param("status") StatusBancoHoras status);

    /**
     * Lista todos os registros onde o GCM é devedor (para historico)
     */
    List<BancoHoras> findByDevedorAndStatusOrderByDataCriacaoAsc(Gcm devedor, StatusBancoHoras status);

    /**
     * Lista creditos pendentes de um GCM (o que outros devem a ele)
     */
    List<BancoHoras> findByCredorAndStatusOrderByDataCriacaoAsc(Gcm credor, StatusBancoHoras status);

    /**
     * Historico completo de um GCM (como devedor ou credor)
     */
    @Query("SELECT bh FROM BancoHoras bh WHERE bh.devedor = :gcm OR bh.credor = :gcm ORDER BY bh.dataCriacao DESC")
    List<BancoHoras> findHistoricoByGcm(@Param("gcm") Gcm gcm);

    // === SALDOS ===

    /**
     * Conta quantos dias o GCM deve (debitos pendentes que realmente geram debito)
     */
    @Query("SELECT COALESCE(SUM(bh.quantidade), 0) FROM BancoHoras bh WHERE bh.devedor = :gcm AND bh.status = 'PENDENTE' AND bh.geraDebito = true")
    int countDebitosPendentes(@Param("gcm") Gcm gcm);

    /**
     * Conta quantos dias o GCM tem a receber (creditos pendentes)
     */
    @Query("SELECT COALESCE(SUM(bh.quantidade), 0) FROM BancoHoras bh WHERE bh.credor = :gcm AND bh.status = 'PENDENTE'")
    int countCreditosPendentes(@Param("gcm") Gcm gcm);

    // === RELACOES ENTRE GCMs ===

    /**
     * Verifica se GCM A deve a GCM B (para sugerir compensacao)
     */
    @Query("SELECT COALESCE(SUM(bh.quantidade), 0) FROM BancoHoras bh " +
           "WHERE bh.devedor = :devedor AND bh.credor = :credor AND bh.status = 'PENDENTE' AND bh.geraDebito = true")
    int countDebitoEntre(@Param("devedor") Gcm devedor, @Param("credor") Gcm credor);

    /**
     * Lista debitos pendentes entre dois GCMs (para compensacao automatica)
     */
    @Query("SELECT bh FROM BancoHoras bh " +
           "WHERE bh.devedor = :devedor AND bh.credor = :credor AND bh.status = 'PENDENTE' AND bh.geraDebito = true " +
           "ORDER BY bh.dataCriacao ASC")
    List<BancoHoras> findDebitosPendentesEntre(@Param("devedor") Gcm devedor, @Param("credor") Gcm credor);

    /**
     * Lista GCMs que devem ao GCM informado (para sugestao de troca)
     */
    @Query("SELECT DISTINCT bh.devedor FROM BancoHoras bh WHERE bh.credor = :credor AND bh.status = 'PENDENTE' AND bh.geraDebito = true")
    List<Gcm> findDevedores(@Param("credor") Gcm credor);

    /**
     * Lista GCMs que o GCM informado deve (para sugestao de troca)
     */
    @Query("SELECT DISTINCT bh.credor FROM BancoHoras bh WHERE bh.devedor = :devedor AND bh.status = 'PENDENTE' AND bh.geraDebito = true")
    List<Gcm> findCredores(@Param("devedor") Gcm devedor);

    // === CONSULTAS POR TROCA ===

    /**
     * Busca registros de banco de horas criados por uma troca
     */
    List<BancoHoras> findByTrocaOrigem(TrocaPlantao trocaOrigem);

    /**
     * Verifica se ja existe registro para esta troca (evitar duplicidade)
     */
    boolean existsByTrocaOrigem(TrocaPlantao trocaOrigem);

    // === CONSULTAS POR OCORRENCIA ===

    /**
     * Busca registros de banco de horas criados por uma ocorrencia
     */
    List<BancoHoras> findByOcorrenciaOrigem(EscalaOcorrencia ocorrenciaOrigem);

    /**
     * Verifica se ja existe registro para esta ocorrencia (evitar duplicidade)
     */
    boolean existsByOcorrenciaOrigem(EscalaOcorrencia ocorrenciaOrigem);

    // === DASHBOARD/RELATORIOS ===

    /**
     * Ranking de GCMs com mais creditos pendentes
     */
    @Query("SELECT bh.credor, SUM(bh.quantidade) as total FROM BancoHoras bh " +
           "WHERE bh.status = 'PENDENTE' " +
           "GROUP BY bh.credor " +
           "ORDER BY total DESC")
    List<Object[]> rankingCredores();

    /**
     * Ranking de GCMs com mais debitos pendentes (apenas registros que geram debito)
     */
    @Query("SELECT bh.devedor, SUM(bh.quantidade) as total FROM BancoHoras bh " +
           "WHERE bh.status = 'PENDENTE' AND bh.geraDebito = true " +
           "GROUP BY bh.devedor " +
           "ORDER BY total DESC")
    List<Object[]> rankingDevedores();

    /**
     * Total de dias pendentes no sistema
     */
    @Query("SELECT COALESCE(SUM(bh.quantidade), 0) FROM BancoHoras bh WHERE bh.status = 'PENDENTE'")
    int countTotalPendentes();
}
