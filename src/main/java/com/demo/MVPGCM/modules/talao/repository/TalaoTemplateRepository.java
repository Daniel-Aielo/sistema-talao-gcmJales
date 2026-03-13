package com.demo.MVPGCM.modules.talao.repository;
import com.demo.MVPGCM.modules.talao.model.Talao;

import com.demo.MVPGCM.modules.talao.model.TalaoTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoTemplateRepository extends JpaRepository<TalaoTemplate, Long> {

    List<TalaoTemplate> findByAtivoTrueOrderByNomeAsc();

    List<TalaoTemplate> findAllByOrderByNomeAsc();
}
