package com.demo.MVPGCM.modules.corregedoria.repository;

import com.demo.MVPGCM.modules.corregedoria.model.DenunciaAnexo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DenunciaAnexoRepository extends JpaRepository<DenunciaAnexo, Long> {

    List<DenunciaAnexo> findByDenunciaIdOrderByCreatedAtDesc(Long denunciaId);

    long countByDenunciaId(Long denunciaId);

    void deleteByDenunciaId(Long denunciaId);
}
