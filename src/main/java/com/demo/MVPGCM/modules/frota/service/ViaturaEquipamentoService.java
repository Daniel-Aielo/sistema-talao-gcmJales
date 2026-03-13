package com.demo.MVPGCM.modules.frota.service;
import com.demo.MVPGCM.modules.frota.service.ViaturaEquipamentoService;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import com.demo.MVPGCM.modules.frota.model.ViaturaEquipamento;
import com.demo.MVPGCM.modules.frota.model.TipoEquipamento;
import com.demo.MVPGCM.modules.frota.repository.ViaturaEquipamentoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class ViaturaEquipamentoService {

    private final ViaturaEquipamentoRepository equipamentoRepository;

    public List<ViaturaEquipamento> listarTodos() {
        return equipamentoRepository.findAll();
    }

    public List<ViaturaEquipamento> listarPorViatura(Long viaturaId) {
        return equipamentoRepository.findByViaturaIdOrderByTipoAsc(viaturaId);
    }

    public List<ViaturaEquipamento> listarOperacionaisPorViatura(Long viaturaId) {
        return equipamentoRepository.findByViaturaIdAndOperacionalTrue(viaturaId);
    }

    public Optional<ViaturaEquipamento> buscarPorId(Long id) {
        return equipamentoRepository.findById(id);
    }

    @Transactional
    public ViaturaEquipamento salvar(ViaturaEquipamento equipamento) {
        log.info("Salvando equipamento: {}", equipamento.getTipo());
        return equipamentoRepository.save(equipamento);
    }

    @Transactional
    public void excluir(Long id) {
        log.info("Excluindo equipamento ID: {}", id);
        equipamentoRepository.deleteById(id);
    }

    @Transactional
    public void marcarOperacional(Long id, boolean operacional) {
        equipamentoRepository.findById(id).ifPresent(e -> {
            log.info("Alterando status operacional do equipamento {}: {}", e.getTipo(), operacional);
            e.setOperacional(operacional);
            equipamentoRepository.save(e);
        });
    }

    // Equipamentos vencidos
    public List<ViaturaEquipamento> listarVencidos() {
        return equipamentoRepository.findVencidos(LocalDate.now());
    }

    // Equipamentos próximos de vencer (30 dias)
    public List<ViaturaEquipamento> listarProximosVencer() {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(30);
        return equipamentoRepository.findProximosVencer(hoje, limite);
    }

    // Equipamentos não operacionais
    public List<ViaturaEquipamento> listarNaoOperacionais() {
        return equipamentoRepository.findByOperacionalFalse();
    }

    // Todos os equipamentos com algum problema
    public List<ViaturaEquipamento> listarComProblemas() {
        List<ViaturaEquipamento> problemas = new java.util.ArrayList<>();
        problemas.addAll(listarVencidos());
        problemas.addAll(listarProximosVencer());
        problemas.addAll(listarNaoOperacionais());
        // Remover duplicatas
        return problemas.stream().distinct().toList();
    }

    // Contagem de problemas por viatura
    public Map<Long, Long> getProblemasPorViatura() {
        List<Object[]> resultados = equipamentoRepository.countProblemasPorViatura(LocalDate.now());
        Map<Long, Long> mapa = new HashMap<>();
        for (Object[] r : resultados) {
            Long viaturaId = (Long) r[0];
            Long count = (Long) r[1];
            mapa.put(viaturaId, count);
        }
        return mapa;
    }

    // Contagem por viatura
    public long contarPorViatura(Long viaturaId) {
        return equipamentoRepository.countByViaturaId(viaturaId);
    }

    // Lista de tipos de equipamento
    public TipoEquipamento[] getTipos() {
        return TipoEquipamento.values();
    }

    // Estatísticas de alertas
    public Map<String, Object> getAlertas() {
        Map<String, Object> alertas = new HashMap<>();
        alertas.put("vencidos", listarVencidos().size());
        alertas.put("proximosVencer", listarProximosVencer().size());
        alertas.put("naoOperacionais", listarNaoOperacionais().size());
        alertas.put("total", listarComProblemas().size());
        return alertas;
    }
}
