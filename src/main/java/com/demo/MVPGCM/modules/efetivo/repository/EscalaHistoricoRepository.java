package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.EscalaHistorico;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.TipoAlteracaoEscala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EscalaHistoricoRepository extends JpaRepository<EscalaHistorico, Long> {

    /**
     * Lista historico de uma escala (mais recente primeiro)
     */
    List<EscalaHistorico> findByEscalaOrderByCriadoEmDesc(Escala escala);

    /**
     * Lista historico de uma escala com limite
     */
    @Query("SELECT h FROM EscalaHistorico h WHERE h.escala = :escala ORDER BY h.criadoEm DESC LIMIT :limite")
    List<EscalaHistorico> findByEscalaComLimite(@Param("escala") Escala escala, @Param("limite") int limite);

    /**
     * Lista alteracoes de um GCM especifico
     */
    List<EscalaHistorico> findByGcmAfetadoOrderByCriadoEmDesc(Gcm gcm);

    /**
     * Lista alteracoes por tipo
     */
    List<EscalaHistorico> findByEscalaAndTipoOrderByCriadoEmDesc(Escala escala, TipoAlteracaoEscala tipo);

    /**
     * Conta alteracoes de uma escala
     */
    long countByEscala(Escala escala);

    /**
     * Lista alteracoes recentes (ultimas 24h)
     */
    @Query("SELECT h FROM EscalaHistorico h WHERE h.criadoEm >= :desde ORDER BY h.criadoEm DESC")
    List<EscalaHistorico> findAlteracoesRecentes(@Param("desde") LocalDateTime desde);

    /**
     * Lista alteracoes recentes de uma escala
     */
    @Query("SELECT h FROM EscalaHistorico h WHERE h.escala = :escala AND h.criadoEm >= :desde ORDER BY h.criadoEm DESC")
    List<EscalaHistorico> findAlteracoesRecentesPorEscala(@Param("escala") Escala escala, @Param("desde") LocalDateTime desde);

    /**
     * Remove todos os historicos de uma escala
     */
    @Modifying
    @Transactional
    void deleteByEscalaId(Long escalaId);
}
