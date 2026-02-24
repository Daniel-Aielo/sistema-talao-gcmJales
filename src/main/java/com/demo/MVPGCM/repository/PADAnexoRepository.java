package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.PADAnexo;
import com.demo.MVPGCM.model.TipoAnexoProcesso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PADAnexoRepository extends JpaRepository<PADAnexo, Long> {

    List<PADAnexo> findByPadIdOrderByCreatedAtDesc(Long padId);

    List<PADAnexo> findByPadIdAndTipoAnexoOrderByCreatedAtDesc(Long padId, TipoAnexoProcesso tipoAnexo);

    long countByPadId(Long padId);

    void deleteByPadId(Long padId);
}
