package com.demo.MVPGCM.modules.talao.repository;
import com.demo.MVPGCM.modules.talao.model.Talao;

import com.demo.MVPGCM.modules.talao.model.TalaoAnexo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoAnexoRepository extends JpaRepository<TalaoAnexo, Long> {

    List<TalaoAnexo> findByTalaoIdOrderByDataUploadDesc(Long talaoId);

    long countByTalaoId(Long talaoId);
}
