package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.TalaoHistorico;
import com.demo.MVPGCM.model.Talao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoHistoricoRepository extends JpaRepository<TalaoHistorico, Long> {

    List<TalaoHistorico> findByTalaoOrderByDataHoraDesc(Talao talao);

    List<TalaoHistorico> findByTalaoIdOrderByDataHoraDesc(Long talaoId);

    void deleteByTalaoId(Long talaoId);
}
