package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Turno;
import com.demo.MVPGCM.model.RegimeTurno;
import com.demo.MVPGCM.repository.TurnoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TurnoService {

    @Autowired
    private TurnoRepository turnoRepository;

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

    public void excluir(Long id) {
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
