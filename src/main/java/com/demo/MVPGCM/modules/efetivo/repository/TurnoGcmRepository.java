package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.model.TurnoGcm;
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

    // Buscar GCMs de um turno
    @Query("SELECT tg.gcm FROM TurnoGcm tg WHERE tg.turno.id = :turnoId AND tg.ativo = true ORDER BY tg.gcm.nome")
    List<Gcm> findGcmsByTurnoId(@Param("turnoId") Long turnoId);

    // Buscar por turno e GCM
    Optional<TurnoGcm> findByTurnoAndGcm(Turno turno, Gcm gcm);

    Optional<TurnoGcm> findByTurnoIdAndGcmId(Long turnoId, Long gcmId);

    // Verificar se GCM esta no turno
    boolean existsByTurnoAndGcmAndAtivoTrue(Turno turno, Gcm gcm);

    boolean existsByTurnoIdAndGcmIdAndAtivoTrue(Long turnoId, Long gcmId);

    // Contar GCMs no turno
    @Query("SELECT COUNT(tg) FROM TurnoGcm tg WHERE tg.turno.id = :turnoId AND tg.ativo = true")
    long countByTurnoId(@Param("turnoId") Long turnoId);

    // Buscar GCMs que NAO estao em nenhum turno
    @Query("SELECT g FROM Gcm g WHERE g.ativo = true AND g.id NOT IN " +
           "(SELECT tg.gcm.id FROM TurnoGcm tg WHERE tg.turno.id = :turnoId AND tg.ativo = true) ORDER BY g.nome")
    List<Gcm> findGcmsNaoAlocados(@Param("turnoId") Long turnoId);

    // Buscar todos os turnos de um GCM
    List<TurnoGcm> findByGcmAndAtivoTrue(Gcm gcm);

    List<TurnoGcm> findByGcmIdAndAtivoTrue(Long gcmId);

    // Buscar o turno ativo de um GCM
    @Query("SELECT tg.turno FROM TurnoGcm tg WHERE tg.gcm.id = :gcmId AND tg.ativo = true")
    Optional<Turno> findTurnoAtivoDoGcm(@Param("gcmId") Long gcmId);

    // === VISIBILIDADE DE TALOES POR TURNO ===

    /**
     * Busca IDs dos usuarios vinculados aos GCMs de um turno.
     * Usado para filtrar taloes por turno.
     */
    @Query("SELECT tg.gcm.usuario.id FROM TurnoGcm tg " +
           "WHERE tg.turno.id = :turnoId AND tg.ativo = true " +
           "AND tg.gcm.usuario IS NOT NULL")
    List<Long> findUsuarioIdsByTurnoId(@Param("turnoId") Long turnoId);

    /**
     * Remove todos os vinculos de GCMs de um turno.
     * Usado ao excluir um turno.
     */
    void deleteByTurnoId(Long turnoId);
}
