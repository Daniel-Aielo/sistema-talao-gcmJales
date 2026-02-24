package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.model.TipoEquipe;
import com.demo.MVPGCM.model.Turno;
import com.demo.MVPGCM.model.TurnoGcm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TurnoGcmRepository extends JpaRepository<TurnoGcm, Long> {

    // Buscar por turno
    List<TurnoGcm> findByTurnoAndAtivoTrue(Turno turno);

    List<TurnoGcm> findByTurnoIdAndAtivoTrue(Long turnoId);

    // Buscar por turno e equipe
    List<TurnoGcm> findByTurnoAndEquipeAndAtivoTrue(Turno turno, TipoEquipe equipe);

    List<TurnoGcm> findByTurnoIdAndEquipeAndAtivoTrue(Long turnoId, TipoEquipe equipe);

    // Buscar GCMs de uma equipe
    @Query("SELECT tg.gcm FROM TurnoGcm tg WHERE tg.turno.id = :turnoId AND tg.equipe = :equipe AND tg.ativo = true")
    List<Gcm> findGcmsByTurnoIdAndEquipe(@Param("turnoId") Long turnoId, @Param("equipe") TipoEquipe equipe);

    // Buscar por turno e GCM
    Optional<TurnoGcm> findByTurnoAndGcm(Turno turno, Gcm gcm);

    Optional<TurnoGcm> findByTurnoIdAndGcmId(Long turnoId, Long gcmId);

    // Verificar se GCM está em alguma equipe do turno
    boolean existsByTurnoAndGcmAndAtivoTrue(Turno turno, Gcm gcm);

    boolean existsByTurnoIdAndGcmIdAndAtivoTrue(Long turnoId, Long gcmId);

    // Contar por equipe
    @Query("SELECT COUNT(tg) FROM TurnoGcm tg WHERE tg.turno.id = :turnoId AND tg.equipe = :equipe AND tg.ativo = true")
    long countByTurnoIdAndEquipe(@Param("turnoId") Long turnoId, @Param("equipe") TipoEquipe equipe);

    // Buscar GCMs que NÃO estão em nenhuma equipe do turno
    @Query("SELECT g FROM Gcm g WHERE g.ativo = true AND g.id NOT IN " +
           "(SELECT tg.gcm.id FROM TurnoGcm tg WHERE tg.turno.id = :turnoId AND tg.ativo = true)")
    List<Gcm> findGcmsNaoAlocados(@Param("turnoId") Long turnoId);

    // Buscar todos os turnos de um GCM
    List<TurnoGcm> findByGcmAndAtivoTrue(Gcm gcm);

    List<TurnoGcm> findByGcmIdAndAtivoTrue(Long gcmId);
}
