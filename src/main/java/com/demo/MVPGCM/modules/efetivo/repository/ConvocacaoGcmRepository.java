package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.Convocacao;
import com.demo.MVPGCM.modules.efetivo.model.ConvocacaoGcm;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.StatusConvocacaoGcm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para ConvocacaoGcm.
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
@Repository
public interface ConvocacaoGcmRepository extends JpaRepository<ConvocacaoGcm, Long> {

    List<ConvocacaoGcm> findByConvocacaoOrderByGcm_Nome(Convocacao convocacao);

    List<ConvocacaoGcm> findByGcmOrderByConvocacao_DataInicioDesc(Gcm gcm);

    List<ConvocacaoGcm> findByConvocacaoAndStatus(Convocacao convocacao, StatusConvocacaoGcm status);

    Optional<ConvocacaoGcm> findByConvocacaoAndGcm(Convocacao convocacao, Gcm gcm);

    boolean existsByConvocacaoAndGcm(Convocacao convocacao, Gcm gcm);

    // Convocacoes pendentes de um GCM
    @Query("SELECT cg FROM ConvocacaoGcm cg " +
           "JOIN cg.convocacao c " +
           "WHERE cg.gcm = :gcm AND cg.status = 'PENDENTE' " +
           "AND c.status IN ('PUBLICADA', 'EM_ANDAMENTO') " +
           "ORDER BY c.dataInicio ASC")
    List<ConvocacaoGcm> findPendentesParaGcm(@Param("gcm") Gcm gcm);

    // Convocacoes aceitas de um GCM (para mostrar no perfil)
    @Query("SELECT cg FROM ConvocacaoGcm cg " +
           "JOIN cg.convocacao c " +
           "WHERE cg.gcm = :gcm AND cg.status IN ('ACEITA', 'PRESENTE') " +
           "ORDER BY c.dataInicio DESC")
    List<ConvocacaoGcm> findAceitasParaGcm(@Param("gcm") Gcm gcm);

    // Contagens por status em uma convocacao
    long countByConvocacaoAndStatus(Convocacao convocacao, StatusConvocacaoGcm status);

    // Remover todos de uma convocacao
    void deleteByConvocacao(Convocacao convocacao);

    // Soma de creditos de um GCM em um periodo
    @Query("SELECT COALESCE(SUM(cg.creditosGerados), 0) FROM ConvocacaoGcm cg " +
           "JOIN cg.convocacao c " +
           "WHERE cg.gcm = :gcm " +
           "AND cg.status = 'PRESENTE' " +
           "AND c.dataInicio BETWEEN :inicio AND :fim")
    int sumCreditosPorGcmNoPeriodo(
        @Param("gcm") Gcm gcm,
        @Param("inicio") java.time.LocalDate inicio,
        @Param("fim") java.time.LocalDate fim);
}
