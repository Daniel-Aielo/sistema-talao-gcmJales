package com.demo.MVPGCM.modules.efetivo.service;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TrocaPlantaoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoGcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class TurnoGcmService {

    @Autowired
    private TurnoGcmRepository turnoGcmRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private TrocaPlantaoRepository trocaPlantaoRepository;

    /**
     * Lista todos os GCMs de um turno.
     */
    public List<Gcm> listarGcmsDoTurno(Long turnoId) {
        return turnoGcmRepository.findGcmsByTurnoId(turnoId);
    }

    /**
     * Lista GCMs que nao estao alocados no turno especificado.
     */
    public List<Gcm> listarGcmsDisponiveis(Long turnoId) {
        return turnoGcmRepository.findGcmsNaoAlocados(turnoId);
    }

    /**
     * Adiciona um GCM ao turno.
     */
    @Transactional
    public TurnoGcm adicionarGcmAoTurno(Long turnoId, Long gcmId, Usuario usuario) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new IllegalArgumentException("Turno nao encontrado"));
        Gcm gcm = gcmRepository.findById(gcmId)
                .orElseThrow(() -> new IllegalArgumentException("GCM nao encontrado"));

        // Verificar se ja esta no turno
        Optional<TurnoGcm> existente = turnoGcmRepository.findByTurnoAndGcm(turno, gcm);
        if (existente.isPresent()) {
            TurnoGcm tg = existente.get();
            if (tg.getAtivo()) {
                throw new IllegalArgumentException("GCM ja esta alocado neste turno");
            } else {
                // Reativar
                tg.setAtivo(true);
                return turnoGcmRepository.save(tg);
            }
        }

        // Criar novo relacionamento
        TurnoGcm turnoGcm = new TurnoGcm(turno, gcm);
        turnoGcm.setCriadoPor(usuario);
        return turnoGcmRepository.save(turnoGcm);
    }

    /**
     * Remove um GCM do turno (desativa, nao exclui).
     */
    @Transactional
    public void removerGcmDoTurno(Long turnoId, Long gcmId) {
        TurnoGcm turnoGcm = turnoGcmRepository.findByTurnoIdAndGcmId(turnoId, gcmId)
                .orElseThrow(() -> new IllegalArgumentException("GCM nao esta alocado neste turno"));

        turnoGcm.setAtivo(false);
        turnoGcmRepository.save(turnoGcm);
    }

    /**
     * Retorna estatisticas do turno.
     */
    public Map<String, Object> getEstatisticasTurno(Long turnoId) {
        Map<String, Object> stats = new HashMap<>();

        List<Gcm> gcms = listarGcmsDoTurno(turnoId);

        long totalGcms = gcms.size();
        long motoristas = gcms.stream().filter(Gcm::isPodeSerMotorista).count();
        long graduados = gcms.stream().filter(Gcm::isGraduado).count();

        stats.put("totalGcms", totalGcms);
        stats.put("motoristas", motoristas);
        stats.put("graduados", graduados);
        stats.put("alertaSemMotorista", totalGcms > 0 && motoristas == 0);
        stats.put("alertaSemGraduado", totalGcms > 0 && graduados == 0);

        return stats;
    }

    /**
     * Verifica se um turno tem GCMs alocados.
     */
    public boolean turnoTemGcms(Long turnoId) {
        return turnoGcmRepository.countByTurnoId(turnoId) > 0;
    }

    /**
     * Busca o turno de um GCM.
     */
    public Optional<Turno> getTurnoDoGcm(Long gcmId) {
        return turnoGcmRepository.findTurnoAtivoDoGcm(gcmId);
    }

    /**
     * Lista todas as alocacoes de um turno.
     */
    public List<TurnoGcm> listarAlocacoes(Long turnoId) {
        return turnoGcmRepository.findByTurnoIdAndAtivoTrue(turnoId);
    }

    /**
     * Adiciona multiplos GCMs ao turno em lote.
     * @return quantidade de GCMs adicionados com sucesso
     */
    @Transactional
    public int adicionarGcmsEmLote(Long turnoId, List<Long> gcmIds, Usuario usuario) {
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

                // Verificar se ja esta no turno
                Optional<TurnoGcm> existente = turnoGcmRepository.findByTurnoAndGcm(turno, gcm);
                if (existente.isPresent()) {
                    TurnoGcm tg = existente.get();
                    if (!tg.getAtivo()) {
                        // Reativar
                        tg.setAtivo(true);
                        turnoGcmRepository.save(tg);
                        adicionados++;
                    }
                    // Se ja esta ativo, pula
                } else {
                    // Criar novo relacionamento
                    TurnoGcm turnoGcm = new TurnoGcm(turno, gcm);
                    turnoGcm.setCriadoPor(usuario);
                    turnoGcmRepository.save(turnoGcm);
                    adicionados++;
                }
            } catch (Exception e) {
                // Log e continua com os proximos
            }
        }

        return adicionados;
    }

    /**
     * Conta quantos GCMs estao no turno.
     */
    public long contarGcmsNoTurno(Long turnoId) {
        return turnoGcmRepository.countByTurnoId(turnoId);
    }

    // === VISIBILIDADE DE TALOES POR TURNO ===

    /**
     * Retorna os IDs dos turnos que o GCM pode visualizar em uma data.
     * Considera:
     * - Turno fixo via TurnoGcm
     * - Turno de troca aprovada como substituto (adiciona)
     * - Turno fixo removido se tem troca aprovada como solicitante (remove)
     *
     * @param gcmId ID do GCM
     * @param data Data para verificar trocas
     * @return Set com IDs dos turnos visiveis
     */
    public Set<Long> getTurnosVisiveis(Long gcmId, LocalDate data) {
        Set<Long> turnosVisiveis = new HashSet<>();

        // 1. Turno fixo do GCM
        Optional<Turno> turnoFixo = turnoGcmRepository.findTurnoAtivoDoGcm(gcmId);
        Long turnoFixoId = turnoFixo.map(Turno::getId).orElse(null);

        // 2. Verificar se GCM foi substituido (solicitante de troca aprovada na data)
        // Se foi substituido, nao ve o turno fixo nesse dia
        List<TrocaPlantao> trocasComoSolicitante = trocaPlantaoRepository
            .findAprovadasComoSolicitanteNaData(gcmId, data);
        boolean foiSubstituido = !trocasComoSolicitante.isEmpty();

        // 3. Se nao foi substituido, adiciona turno fixo
        if (!foiSubstituido && turnoFixoId != null) {
            turnosVisiveis.add(turnoFixoId);
        }

        // 4. Verificar se GCM esta substituindo alguem (substituto de troca aprovada na data)
        // Se esta substituindo, ve o turno do solicitante
        List<TrocaPlantao> trocasComoSubstituto = trocaPlantaoRepository
            .findAprovadasComoSubstitutoNaData(gcmId, data);

        for (TrocaPlantao troca : trocasComoSubstituto) {
            // Buscar turno do solicitante
            Long solicitanteId = troca.getSolicitante().getId();
            Optional<Turno> turnoSolicitante = turnoGcmRepository.findTurnoAtivoDoGcm(solicitanteId);
            turnoSolicitante.ifPresent(t -> turnosVisiveis.add(t.getId()));
        }

        return turnosVisiveis;
    }

    /**
     * Retorna IDs dos usuarios vinculados aos GCMs de um turno.
     * Usado para filtrar taloes por turno.
     *
     * @param turnoId ID do turno
     * @return Lista de IDs de usuarios
     */
    public List<Long> getUsuariosDoTurno(Long turnoId) {
        return turnoGcmRepository.findUsuarioIdsByTurnoId(turnoId);
    }
}
