package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.ViaturaEquipamento;
import com.demo.MVPGCM.model.TipoEquipamento;
import com.demo.MVPGCM.repository.ViaturaEquipamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;

@Service
public class ViaturaEquipamentoService {

    @Autowired
    private ViaturaEquipamentoRepository equipamentoRepository;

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

    public ViaturaEquipamento salvar(ViaturaEquipamento equipamento) {
        return equipamentoRepository.save(equipamento);
    }

    public void excluir(Long id) {
        equipamentoRepository.deleteById(id);
    }

    public void marcarOperacional(Long id, boolean operacional) {
        equipamentoRepository.findById(id).ifPresent(e -> {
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
