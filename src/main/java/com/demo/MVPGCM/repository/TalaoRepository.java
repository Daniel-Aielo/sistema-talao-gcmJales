package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.model.Talao;
import com.demo.MVPGCM.model.StatusTalao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface TalaoRepository extends JpaRepository<Talao, Long> {
    List<Talao> findByStatus(StatusTalao status);
    List<Talao> findByStatusOrderByDataHoraAberturaDesc(StatusTalao status);
    List<Talao> findAllByOrderByDataHoraAberturaDesc();

    @Query("SELECT COALESCE(MAX(t.id), 0) FROM Talao t")
    Long findMaxId();

    List<Talao> findByDataHoraAberturaBetween(LocalDateTime inicio, LocalDateTime fim);

    // Contagem por status e periodo
    long countByStatusAndDataHoraAberturaAfter(StatusTalao status, LocalDateTime dataInicio);
    long countByDataHoraAberturaAfter(LocalDateTime dataInicio);
    long countByStatus(StatusTalao status);

    // Natureza mais frequente
    @Query("SELECT t.natureza.descricao, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura >= ?1 GROUP BY t.natureza.descricao ORDER BY total DESC")
    List<Object[]> countByNaturezaAfter(LocalDateTime dataInicio);

    // Viatura mais utilizada
    @Query("SELECT t.viatura.prefixo, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura >= ?1 GROUP BY t.viatura.prefixo ORDER BY total DESC")
    List<Object[]> countByViaturaAfter(LocalDateTime dataInicio);

    // GCM com mais atendimentos
    @Query("SELECT t.gcmSolicitante.nome, COUNT(t) as total FROM Talao t " +
           "WHERE t.dataHoraAbertura >= ?1 GROUP BY t.gcmSolicitante.nome ORDER BY total DESC")
    List<Object[]> countByGcmAfter(LocalDateTime dataInicio);

    // Taloes por dia da semana
    @Query("SELECT FUNCTION('DAYOFWEEK', t.dataHoraAbertura), COUNT(t) FROM Talao t " +
           "WHERE t.dataHoraAbertura >= ?1 GROUP BY FUNCTION('DAYOFWEEK', t.dataHoraAbertura)")
    List<Object[]> countByDiaSemanaAfter(LocalDateTime dataInicio);

    // Ultimos taloes fechados
    List<Talao> findTop10ByStatusOrderByDataHoraFechamentoDesc(StatusTalao status);
}
