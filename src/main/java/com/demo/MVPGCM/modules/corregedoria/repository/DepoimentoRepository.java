package com.demo.MVPGCM.modules.corregedoria.repository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;

import com.demo.MVPGCM.modules.corregedoria.model.Depoimento;
import com.demo.MVPGCM.modules.corregedoria.model.TipoDepoente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepoimentoRepository extends JpaRepository<Depoimento, Long> {

    // === BUSCAS POR SINDICANCIA ===

    List<Depoimento> findBySindicanciaIdOrderByDataHoraDesc(Long sindicanciaId);

    List<Depoimento> findBySindicanciaIdAndTipoDepoenteOrderByDataHoraDesc(
            Long sindicanciaId, TipoDepoente tipoDepoente);

    long countBySindicanciaId(Long sindicanciaId);

    // === BUSCAS POR PAD ===

    List<Depoimento> findByPadIdOrderByDataHoraDesc(Long padId);

    List<Depoimento> findByPadIdAndTipoDepoenteOrderByDataHoraDesc(
            Long padId, TipoDepoente tipoDepoente);

    long countByPadId(Long padId);

    // === BUSCAS POR GCM DEPOENTE ===

    List<Depoimento> findByGcmDepoenteIdOrderByDataHoraDesc(Long gcmId);

    // === QUERIES COM FETCH JOIN ===

    @Query("SELECT DISTINCT d FROM Depoimento d " +
           "LEFT JOIN FETCH d.gcmDepoente " +
           "LEFT JOIN FETCH d.responsavel " +
           "WHERE d.sindicancia.id = :sindicanciaId " +
           "ORDER BY d.dataHora DESC")
    List<Depoimento> findBySindicanciaWithRelations(@Param("sindicanciaId") Long sindicanciaId);

    @Query("SELECT DISTINCT d FROM Depoimento d " +
           "LEFT JOIN FETCH d.gcmDepoente " +
           "LEFT JOIN FETCH d.responsavel " +
           "WHERE d.pad.id = :padId " +
           "ORDER BY d.dataHora DESC")
    List<Depoimento> findByPadWithRelations(@Param("padId") Long padId);

    // === DELETES ===

    void deleteBySindicanciaId(Long sindicanciaId);

    void deleteByPadId(Long padId);
}
