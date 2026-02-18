package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Natureza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NaturezaRepository extends JpaRepository<Natureza, Long> {
    List<Natureza> findByAtivoTrue();
}
