package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.GcmRepository;
import com.demo.MVPGCM.repository.TurnoGcmRepository;
import com.demo.MVPGCM.repository.TurnoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TurnoGcmService {

    @Autowired
    private TurnoGcmRepository turnoGcmRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private GcmRepository gcmRepository;

    /**
     * Lista todos os GCMs alocados em um turno, separados por equipe.
     */
    public Map<TipoEquipe, List<Gcm>> listarEquipes(Long turnoId) {
        Map<TipoEquipe, List<Gcm>> equipes = new HashMap<>();
        equipes.put(TipoEquipe.EQUIPE_A, turnoGcmRepository.findGcmsByTurnoIdAndEquipe(turnoId, TipoEquipe.EQUIPE_A));
        equipes.put(TipoEquipe.EQUIPE_B, turnoGcmRepository.findGcmsByTurnoIdAndEquipe(turnoId, TipoEquipe.EQUIPE_B));
        return equipes;
    }

    /**
     * Lista GCMs de uma equipe específica.
     */
    public List<Gcm> listarGcmsPorEquipe(Long turnoId, TipoEquipe equipe) {
        return turnoGcmRepository.findGcmsByTurnoIdAndEquipe(turnoId, equipe);
    }

    /**
     * Lista GCMs que não estão alocados em nenhuma equipe do turno.
     */
    public List<Gcm> listarGcmsDisponiveis(Long turnoId) {
        return turnoGcmRepository.findGcmsNaoAlocados(turnoId);
    }

    /**
     * Adiciona um GCM a uma equipe do turno.
     */
    @Transactional
    public TurnoGcm adicionarGcmEquipe(Long turnoId, Long gcmId, TipoEquipe equipe, Usuario usuario) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new IllegalArgumentException("Turno nao encontrado"));
        Gcm gcm = gcmRepository.findById(gcmId)
                .orElseThrow(() -> new IllegalArgumentException("GCM nao encontrado"));

        // Verificar se já está em alguma equipe deste turno
        Optional<TurnoGcm> existente = turnoGcmRepository.findByTurnoAndGcm(turno, gcm);
        if (existente.isPresent()) {
            TurnoGcm tg = existente.get();
            if (tg.getAtivo()) {
                throw new IllegalArgumentException("GCM ja esta alocado na " + tg.getEquipe().getNome());
            } else {
                // Reativar com nova equipe
                tg.setEquipe(equipe);
                tg.setAtivo(true);
                return turnoGcmRepository.save(tg);
            }
        }

        // Criar novo relacionamento
        TurnoGcm turnoGcm = new TurnoGcm(turno, gcm, equipe);
        turnoGcm.setCriadoPor(usuario);
        return turnoGcmRepository.save(turnoGcm);
    }

    /**
     * Move um GCM para outra equipe.
     */
    @Transactional
    public TurnoGcm mudarEquipe(Long turnoId, Long gcmId, TipoEquipe novaEquipe) {
        TurnoGcm turnoGcm = turnoGcmRepository.findByTurnoIdAndGcmId(turnoId, gcmId)
                .orElseThrow(() -> new IllegalArgumentException("GCM nao esta alocado neste turno"));

        if (!turnoGcm.getAtivo()) {
            throw new IllegalArgumentException("GCM esta inativo neste turno");
        }

        turnoGcm.setEquipe(novaEquipe);
        return turnoGcmRepository.save(turnoGcm);
    }

    /**
     * Remove um GCM de uma equipe (desativa, não exclui).
     */
    @Transactional
    public void removerGcmEquipe(Long turnoId, Long gcmId) {
        TurnoGcm turnoGcm = turnoGcmRepository.findByTurnoIdAndGcmId(turnoId, gcmId)
                .orElseThrow(() -> new IllegalArgumentException("GCM nao esta alocado neste turno"));

        turnoGcm.setAtivo(false);
        turnoGcmRepository.save(turnoGcm);
    }

    /**
     * Retorna estatísticas das equipes de um turno.
     */
    public Map<String, Object> getEstatisticasEquipes(Long turnoId) {
        Map<String, Object> stats = new HashMap<>();

        long qtdEquipeA = turnoGcmRepository.countByTurnoIdAndEquipe(turnoId, TipoEquipe.EQUIPE_A);
        long qtdEquipeB = turnoGcmRepository.countByTurnoIdAndEquipe(turnoId, TipoEquipe.EQUIPE_B);

        stats.put("equipeA", qtdEquipeA);
        stats.put("equipeB", qtdEquipeB);
        stats.put("total", qtdEquipeA + qtdEquipeB);
        stats.put("equilibrado", Math.abs(qtdEquipeA - qtdEquipeB) <= 1);

        return stats;
    }

    /**
     * Verifica se um turno tem equipes configuradas.
     */
    public boolean turnoTemEquipes(Long turnoId) {
        long total = turnoGcmRepository.countByTurnoIdAndEquipe(turnoId, TipoEquipe.EQUIPE_A)
                   + turnoGcmRepository.countByTurnoIdAndEquipe(turnoId, TipoEquipe.EQUIPE_B);
        return total > 0;
    }

    /**
     * Busca a equipe de um GCM em um turno.
     */
    public Optional<TipoEquipe> getEquipeDoGcm(Long turnoId, Long gcmId) {
        return turnoGcmRepository.findByTurnoIdAndGcmId(turnoId, gcmId)
                .filter(TurnoGcm::getAtivo)
                .map(TurnoGcm::getEquipe);
    }

    /**
     * Lista todas as alocações de um turno.
     */
    public List<TurnoGcm> listarAlocacoes(Long turnoId) {
        return turnoGcmRepository.findByTurnoIdAndAtivoTrue(turnoId);
    }

    /**
     * Adiciona múltiplos GCMs a uma equipe do turno em lote.
     * @return quantidade de GCMs adicionados com sucesso
     */
    @Transactional
    public int adicionarGcmsEmLote(Long turnoId, List<Long> gcmIds, TipoEquipe equipe, Usuario usuario) {
        if (gcmIds == null || gcmIds.isEmpty()) {
            return 0;
        }

        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new IllegalArgumentException("Turno nao encontrado"));

        int adicionados = 0;
        for (Long gcmId : gcmIds) {
            try {
                Gcm gcm = gcmRepository.findById(gcmId).orElse(null);
                if (gcm == null) continue;

                // Verificar se já está em alguma equipe deste turno
                Optional<TurnoGcm> existente = turnoGcmRepository.findByTurnoAndGcm(turno, gcm);
                if (existente.isPresent()) {
                    TurnoGcm tg = existente.get();
                    if (!tg.getAtivo()) {
                        // Reativar com nova equipe
                        tg.setEquipe(equipe);
                        tg.setAtivo(true);
                        turnoGcmRepository.save(tg);
                        adicionados++;
                    }
                    // Se já está ativo, pula
                } else {
                    // Criar novo relacionamento
                    TurnoGcm turnoGcm = new TurnoGcm(turno, gcm, equipe);
                    turnoGcm.setCriadoPor(usuario);
                    turnoGcmRepository.save(turnoGcm);
                    adicionados++;
                }
            } catch (Exception e) {
                // Log e continua com os próximos
            }
        }

        return adicionados;
    }

    /**
     * Retorna estatísticas detalhadas das equipes de um turno.
     * Inclui contagem de motoristas e graduados por equipe.
     */
    public Map<String, Object> getEstatisticasEquipesDetalhadas(Long turnoId) {
        Map<String, Object> stats = getEstatisticasEquipes(turnoId);

        // Contar motoristas e graduados em cada equipe
        List<Gcm> gcmsEquipeA = listarGcmsPorEquipe(turnoId, TipoEquipe.EQUIPE_A);
        List<Gcm> gcmsEquipeB = listarGcmsPorEquipe(turnoId, TipoEquipe.EQUIPE_B);

        long motoristasA = gcmsEquipeA.stream().filter(Gcm::isPodeSerMotorista).count();
        long motoristasB = gcmsEquipeB.stream().filter(Gcm::isPodeSerMotorista).count();
        long graduadosA = gcmsEquipeA.stream().filter(Gcm::isGraduado).count();
        long graduadosB = gcmsEquipeB.stream().filter(Gcm::isGraduado).count();

        stats.put("motoristasA", motoristasA);
        stats.put("motoristasB", motoristasB);
        stats.put("graduadosA", graduadosA);
        stats.put("graduadosB", graduadosB);

        // Alertas
        stats.put("alertaSemMotoristaA", motoristasA == 0 && !gcmsEquipeA.isEmpty());
        stats.put("alertaSemMotoristaB", motoristasB == 0 && !gcmsEquipeB.isEmpty());
        stats.put("alertaSemGraduadoA", graduadosA == 0 && !gcmsEquipeA.isEmpty());
        stats.put("alertaSemGraduadoB", graduadosB == 0 && !gcmsEquipeB.isEmpty());

        return stats;
    }
}
