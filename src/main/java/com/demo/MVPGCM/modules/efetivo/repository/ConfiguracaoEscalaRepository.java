package com.demo.MVPGCM.modules.efetivo.repository;

import com.demo.MVPGCM.modules.efetivo.model.ConfiguracaoEscala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfiguracaoEscalaRepository extends JpaRepository<ConfiguracaoEscala, Long> {

    /**
     * Busca a configuracao singleton (id=1).
     */
    default Optional<ConfiguracaoEscala> findConfiguracao() {
        return findById(1L);
    }

    /**
     * Verifica se a configuracao existe.
     */
    default boolean existeConfiguracao() {
        return existsById(1L);
    }
}
