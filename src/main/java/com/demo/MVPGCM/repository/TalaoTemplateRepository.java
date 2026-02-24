package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.TalaoTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoTemplateRepository extends JpaRepository<TalaoTemplate, Long> {

    List<TalaoTemplate> findByAtivoTrueOrderByNomeAsc();

    List<TalaoTemplate> findAllByOrderByNomeAsc();
}
