package com.demo.MVPGCM.modules.talao.repository;
import com.demo.MVPGCM.modules.talao.model.Talao;

import com.demo.MVPGCM.modules.talao.model.TalaoEnvolvido;
import com.demo.MVPGCM.modules.talao.model.TipoEnvolvido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TalaoEnvolvidoRepository extends JpaRepository<TalaoEnvolvido, Long> {

    List<TalaoEnvolvido> findByTalaoIdOrderByTipoAscNomeAsc(Long talaoId);

    List<TalaoEnvolvido> findByTalaoIdAndTipo(Long talaoId, TipoEnvolvido tipo);

    long countByTalaoId(Long talaoId);

    void deleteByTalaoId(Long talaoId);

    // Busca por CPF (para verificar reincidência)
    List<TalaoEnvolvido> findByCpfIgnoreCaseAndTalaoIdNot(String cpf, Long talaoId);

    // Busca por RG (para verificar reincidência)
    List<TalaoEnvolvido> findByRgIgnoreCaseAndTalaoIdNot(String rg, Long talaoId);

    // Busca por CPF ou RG
    List<TalaoEnvolvido> findByCpfIgnoreCase(String cpf);
    List<TalaoEnvolvido> findByRgIgnoreCase(String rg);
}
