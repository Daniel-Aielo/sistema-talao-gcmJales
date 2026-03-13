package com.demo.MVPGCM.modules.talao.repository;

import com.demo.MVPGCM.modules.talao.model.TalaoHistorico;
import com.demo.MVPGCM.modules.talao.model.Talao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoHistoricoRepository extends JpaRepository<TalaoHistorico, Long> {

    List<TalaoHistorico> findByTalaoOrderByDataHoraDesc(Talao talao);

    List<TalaoHistorico> findByTalaoIdOrderByDataHoraDesc(Long talaoId);

    void deleteByTalaoId(Long talaoId);
}
