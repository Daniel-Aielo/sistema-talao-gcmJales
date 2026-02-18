package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Gcm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GcmRepository extends JpaRepository<Gcm, Long> {
    List<Gcm> findByAtivoTrue();
    boolean existsByMatricula(String matricula);
}
