package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.model.RegimeTurno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TurnoRepository extends JpaRepository<Turno, Long> {

    List<Turno> findAllByOrderByNomeAsc();

    List<Turno> findByAtivoTrueOrderByNomeAsc();

    List<Turno> findByAtivoTrueOrderByHorarioInicioAsc();

    List<Turno> findByRegimeAndAtivoTrue(RegimeTurno regime);

    List<Turno> findBySetorAndAtivoTrue(String setor);

    Optional<Turno> findByNome(String nome);

    boolean existsByNome(String nome);

    boolean existsByNomeAndIdNot(String nome, Long id);

    @Query("SELECT DISTINCT t.setor FROM Turno t WHERE t.setor IS NOT NULL AND t.ativo = true ORDER BY t.setor")
    List<String> findSetoresDistintos();

    long countByAtivoTrue();
}
