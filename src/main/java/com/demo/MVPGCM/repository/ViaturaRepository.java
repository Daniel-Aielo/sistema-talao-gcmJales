package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Viatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ViaturaRepository extends JpaRepository<Viatura, Long> {
    List<Viatura> findByAtivoTrue();
}
