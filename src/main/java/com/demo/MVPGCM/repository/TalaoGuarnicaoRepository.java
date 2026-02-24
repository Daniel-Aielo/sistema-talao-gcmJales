package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.TalaoGuarnicao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoGuarnicaoRepository extends JpaRepository<TalaoGuarnicao, Long> {

    List<TalaoGuarnicao> findByTalaoIdOrderByFuncaoAsc(Long talaoId);

    long countByTalaoId(Long talaoId);

    void deleteByTalaoId(Long talaoId);

    boolean existsByTalaoIdAndGcmId(Long talaoId, Long gcmId);
}
