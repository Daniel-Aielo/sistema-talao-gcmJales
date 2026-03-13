package com.demo.MVPGCM.modules.efetivo.service;

import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.model.RegimeTurno;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoGcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.ConfiguracaoEscalaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TurnoService {

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private EscalaRepository escalaRepository;

    @Autowired
    private TurnoGcmRepository turnoGcmRepository;

    @Autowired
    private ConfiguracaoEscalaRepository configuracaoEscalaRepository;

    // === CRUD ===

    public List<Turno> listarTodos() {
        return turnoRepository.findAllByOrderByNomeAsc();
    }

    public List<Turno> listarAtivos() {
        return turnoRepository.findByAtivoTrueOrderByNomeAsc();
    }

    public Optional<Turno> buscarPorId(Long id) {
        return turnoRepository.findById(id);
    }

    public Optional<Turno> buscarPorNome(String nome) {
        return turnoRepository.findByNome(nome);
    }

    public Turno salvar(Turno turno) {
        return turnoRepository.save(turno);
    }

    @Transactional
    public void excluir(Long id) {
        // Verificar se existem escalas vinculadas
        long escalasVinculadas = escalaRepository.countByTurnoId(id);
        if (escalasVinculadas > 0) {
            throw new IllegalStateException(
                "Não é possível excluir esta equipe. Existem " + escalasVinculadas +
                " escala(s) vinculada(s). Exclua as escalas primeiro ou desative a equipe."
            );
        }

        // Limpar referências na configuração de escala
        configuracaoEscalaRepository.findConfiguracao().ifPresent(config -> {
            boolean alterou = false;
            if (config.getTurnoDiurnoPar1() != null && config.getTurnoDiurnoPar1().getId().equals(id)) {
                config.setTurnoDiurnoPar1(null);
                alterou = true;
            }
            if (config.getTurnoNoturnoPar1() != null && config.getTurnoNoturnoPar1().getId().equals(id)) {
                config.setTurnoNoturnoPar1(null);
                alterou = true;
            }
            if (config.getTurnoDiurnoPar2() != null && config.getTurnoDiurnoPar2().getId().equals(id)) {
                config.setTurnoDiurnoPar2(null);
                alterou = true;
            }
            if (config.getTurnoNoturnoPar2() != null && config.getTurnoNoturnoPar2().getId().equals(id)) {
                config.setTurnoNoturnoPar2(null);
                alterou = true;
            }
            if (alterou) {
                configuracaoEscalaRepository.save(config);
            }
        });

        // Remover GCMs vinculados ao turno
        turnoGcmRepository.deleteByTurnoId(id);

        // Excluir o turno
        turnoRepository.deleteById(id);
    }

    public void desativar(Long id) {
        turnoRepository.findById(id).ifPresent(turno -> {
            turno.setAtivo(false);
            turnoRepository.save(turno);
        });
    }

    public void ativar(Long id) {
        turnoRepository.findById(id).ifPresent(turno -> {
            turno.setAtivo(true);
            turnoRepository.save(turno);
        });
    }

    // === Filtros ===

    public List<Turno> listarPorRegime(RegimeTurno regime) {
        return turnoRepository.findByRegimeAndAtivoTrue(regime);
    }

    public List<Turno> listarPorSetor(String setor) {
        return turnoRepository.findBySetorAndAtivoTrue(setor);
    }

    public List<String> listarSetores() {
        return turnoRepository.findSetoresDistintos();
    }

    // === Validacoes ===

    public boolean existeNome(String nome) {
        return turnoRepository.existsByNome(nome);
    }

    public boolean existeNomeOutroTurno(String nome, Long id) {
        return turnoRepository.existsByNomeAndIdNot(nome, id);
    }

    // === Estatisticas ===

    public long contarAtivos() {
        return turnoRepository.countByAtivoTrue();
    }

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalTurnos", turnoRepository.count());
        stats.put("turnosAtivos", contarAtivos());
        return stats;
    }

    // === Listas auxiliares ===

    public RegimeTurno[] getRegimesDisponiveis() {
        return RegimeTurno.values();
    }
}
