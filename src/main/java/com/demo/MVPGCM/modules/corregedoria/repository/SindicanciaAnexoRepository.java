package com.demo.MVPGCM.modules.corregedoria.repository;

import com.demo.MVPGCM.modules.corregedoria.model.SindicanciaAnexo;
import com.demo.MVPGCM.modules.corregedoria.model.TipoAnexoProcesso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SindicanciaAnexoRepository extends JpaRepository<SindicanciaAnexo, Long> {

    List<SindicanciaAnexo> findBySindicanciaIdOrderByCreatedAtDesc(Long sindicanciaId);

    List<SindicanciaAnexo> findBySindicanciaIdAndTipoAnexoOrderByCreatedAtDesc(
            Long sindicanciaId, TipoAnexoProcesso tipoAnexo);

    long countBySindicanciaId(Long sindicanciaId);

    void deleteBySindicanciaId(Long sindicanciaId);
}
