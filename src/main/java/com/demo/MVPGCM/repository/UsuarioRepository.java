package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);
    List<Usuario> findByAtivoTrue();
    boolean existsByLogin(String login);

    // Buscar usuario por GCM vinculado
    Optional<Usuario> findByGcm(Gcm gcm);
    Optional<Usuario> findByGcmId(Long gcmId);

    // Verificar se GCM ja esta vinculado a outro usuario
    boolean existsByGcmId(Long gcmId);

    // Verificar se GCM esta vinculado a outro usuario (exceto o atual)
    @Query("SELECT COUNT(u) > 0 FROM Usuario u WHERE u.gcm.id = :gcmId AND u.id <> :usuarioId")
    boolean existsByGcmIdAndIdNot(@Param("gcmId") Long gcmId, @Param("usuarioId") Long usuarioId);

    // Listar usuarios com GCM vinculado
    @Query("SELECT u FROM Usuario u WHERE u.gcm IS NOT NULL")
    List<Usuario> findAllWithGcm();

    // Listar usuarios sem GCM vinculado
    @Query("SELECT u FROM Usuario u WHERE u.gcm IS NULL")
    List<Usuario> findAllWithoutGcm();
}
