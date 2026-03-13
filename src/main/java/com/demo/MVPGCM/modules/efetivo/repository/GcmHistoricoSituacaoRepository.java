package com.demo.MVPGCM.modules.efetivo.repository;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.GcmHistoricoSituacao;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GcmHistoricoSituacaoRepository extends JpaRepository<GcmHistoricoSituacao, Long> {

    // Buscar historico por GCM ordenado por data (mais recente primeiro)
    List<GcmHistoricoSituacao> findByGcmOrderByDataAlteracaoDesc(Gcm gcm);

    // Buscar historico paginado por GCM
    Page<GcmHistoricoSituacao> findByGcmOrderByDataAlteracaoDesc(Gcm gcm, Pageable pageable);

    // Buscar historico por ID do GCM
    List<GcmHistoricoSituacao> findByGcmIdOrderByDataAlteracaoDesc(Long gcmId);

    // Buscar ultimas N alteracoes de um GCM
    @Query("SELECT h FROM GcmHistoricoSituacao h WHERE h.gcm.id = :gcmId ORDER BY h.dataAlteracao DESC")
    List<GcmHistoricoSituacao> findUltimasAlteracoes(@Param("gcmId") Long gcmId, Pageable pageable);

    // Buscar alteracoes em um periodo
    @Query("SELECT h FROM GcmHistoricoSituacao h WHERE h.gcm.id = :gcmId " +
           "AND h.dataAlteracao BETWEEN :inicio AND :fim ORDER BY h.dataAlteracao DESC")
    List<GcmHistoricoSituacao> findByGcmIdAndPeriodo(
            @Param("gcmId") Long gcmId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    // Buscar todas alteracoes para uma situacao especifica
    List<GcmHistoricoSituacao> findBySituacaoNovaOrderByDataAlteracaoDesc(SituacaoGcm situacao);

    // Contar alteracoes de um GCM
    long countByGcmId(Long gcmId);

    // Buscar historico recente de todos os GCMs (para relatorios)
    @Query("SELECT h FROM GcmHistoricoSituacao h ORDER BY h.dataAlteracao DESC")
    List<GcmHistoricoSituacao> findHistoricoRecente(Pageable pageable);

    // Buscar alteracoes feitas por um usuario
    List<GcmHistoricoSituacao> findByAlteradoPorOrderByDataAlteracaoDesc(String usuario);
}
