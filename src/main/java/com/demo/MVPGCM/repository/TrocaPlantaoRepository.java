package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Escala;
import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.model.StatusTroca;
import com.demo.MVPGCM.model.TrocaPlantao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TrocaPlantaoRepository extends JpaRepository<TrocaPlantao, Long> {

    // Listar por escala
    List<TrocaPlantao> findByEscalaOrderByDataSolicitacaoDesc(Escala escala);

    // Listar por status
    List<TrocaPlantao> findByStatusOrderByDataSolicitacaoDesc(StatusTroca status);

    // Listar pendentes para um GCM (onde ele e substituto)
    @Query("SELECT t FROM TrocaPlantao t WHERE t.substituto = :gcm AND t.status = 'PENDENTE' ORDER BY t.dataSolicitacao DESC")
    List<TrocaPlantao> findPendentesParaGcm(@Param("gcm") Gcm gcm);

    // Listar solicitacoes de um GCM (onde ele e solicitante)
    @Query("SELECT t FROM TrocaPlantao t WHERE t.solicitante = :gcm ORDER BY t.dataSolicitacao DESC")
    List<TrocaPlantao> findByGcmSolicitante(@Param("gcm") Gcm gcm);

    // Listar aguardando aprovacao (para supervisores)
    @Query("SELECT t FROM TrocaPlantao t WHERE t.status = 'ACEITA_SUBSTITUTO' ORDER BY t.data ASC")
    List<TrocaPlantao> findAguardandoAprovacao();

    // Listar trocas de uma data especifica
    List<TrocaPlantao> findByDataAndEscalaOrderByDataSolicitacaoDesc(LocalDate data, Escala escala);

    // Verificar se ja existe troca pendente/aprovada para mesma data e GCM
    @Query("SELECT COUNT(t) > 0 FROM TrocaPlantao t WHERE t.solicitante = :gcm AND t.data = :data " +
           "AND t.status IN ('PENDENTE', 'ACEITA_SUBSTITUTO', 'APROVADA')")
    boolean existsTrocaAtivaParaGcmNaData(@Param("gcm") Gcm gcm, @Param("data") LocalDate data);

    // Contar por status
    long countByStatus(StatusTroca status);

    // Contar pendentes para aprovacao
    @Query("SELECT COUNT(t) FROM TrocaPlantao t WHERE t.status = 'ACEITA_SUBSTITUTO'")
    long countAguardandoAprovacao();

    // Listar trocas recentes (ultimos 30 dias)
    @Query("SELECT t FROM TrocaPlantao t WHERE t.dataSolicitacao >= :dataLimite ORDER BY t.dataSolicitacao DESC")
    List<TrocaPlantao> findRecentes(@Param("dataLimite") java.time.LocalDateTime dataLimite);
}
