package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.TalaoAnexo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoAnexoRepository extends JpaRepository<TalaoAnexo, Long> {

    List<TalaoAnexo> findByTalaoIdOrderByDataUploadDesc(Long talaoId);

    long countByTalaoId(Long talaoId);
}
