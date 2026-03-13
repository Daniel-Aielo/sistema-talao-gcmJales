package com.demo.MVPGCM.modules.frota.service;
import com.demo.MVPGCM.modules.frota.service.ViaturaChecklistService;

import com.demo.MVPGCM.modules.frota.model.ViaturaChecklist;
import com.demo.MVPGCM.modules.frota.model.TipoChecklist;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.repository.ViaturaChecklistRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class ViaturaChecklistService {

    private final ViaturaChecklistRepository checklistRepository;
    private final ViaturaRepository viaturaRepository;

    public List<ViaturaChecklist> listarTodos() {
        return checklistRepository.findAllByOrderByDataHoraDesc();
    }

    public List<ViaturaChecklist> listarPorViatura(Long viaturaId) {
        return checklistRepository.findByViaturaIdOrderByDataHoraDesc(viaturaId);
    }

    public List<ViaturaChecklist> listarPorResponsavel(Long responsavelId) {
        return checklistRepository.findByResponsavelIdOrderByDataHoraDesc(responsavelId);
    }

    public List<ViaturaChecklist> listarHoje() {
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        LocalDateTime fimDia = LocalDate.now().atTime(23, 59, 59);
        return checklistRepository.findByDataHoraBetween(inicioDia, fimDia);
    }

    public List<ViaturaChecklist> listarComProblemas() {
        return checklistRepository.findComProblemas();
    }

    public Optional<ViaturaChecklist> buscarPorId(Long id) {
        return checklistRepository.findById(id);
    }

    public Optional<ViaturaChecklist> buscarUltimoPorViatura(Long viaturaId) {
        return checklistRepository.findFirstByViaturaIdOrderByDataHoraDesc(viaturaId);
    }

    public Optional<ViaturaChecklist> buscarUltimaSaida(Long viaturaId) {
        return checklistRepository.findFirstByViaturaIdAndTipoOrderByDataHoraDesc(viaturaId, TipoChecklist.SAIDA);
    }

    @Transactional
    public ViaturaChecklist salvar(ViaturaChecklist checklist) {
        // Atualizar KM da viatura se for maior
        if (checklist.getViatura() != null && checklist.getKmRegistrado() != null) {
            Viatura viatura = checklist.getViatura();
            if (viatura.getKmAtual() == null || checklist.getKmRegistrado() > viatura.getKmAtual()) {
                viatura.setKmAtual(checklist.getKmRegistrado());
                viaturaRepository.save(viatura);
            }
        }
        return checklistRepository.save(checklist);
    }

    public void excluir(Long id) {
        checklistRepository.deleteById(id);
    }

    // Estatisticas
    public Map<String, Object> getEstatisticasHoje() {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        LocalDateTime fimDia = LocalDate.now().atTime(23, 59, 59);

        stats.put("total", checklistRepository.countByDataHoraBetween(inicioDia, fimDia));
        stats.put("problemas", checklistRepository.countProblemasByDataHoraBetween(inicioDia, fimDia));

        List<ViaturaChecklist> hoje = checklistRepository.findByDataHoraBetween(inicioDia, fimDia);
        long saidas = hoje.stream().filter(c -> c.getTipo() == TipoChecklist.SAIDA).count();
        long retornos = hoje.stream().filter(c -> c.getTipo() == TipoChecklist.RETORNO).count();
        stats.put("saidas", saidas);
        stats.put("retornos", retornos);

        return stats;
    }

    public List<ViaturaChecklist> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        LocalDateTime inicioDateTime = inicio.atStartOfDay();
        LocalDateTime fimDateTime = fim.atTime(23, 59, 59);
        return checklistRepository.findByPeriodo(inicioDateTime, fimDateTime);
    }

    // Verificar se viatura tem checklist de saida pendente de retorno
    public boolean temSaidaPendente(Long viaturaId) {
        Optional<ViaturaChecklist> ultimoChecklist = buscarUltimoPorViatura(viaturaId);
        return ultimoChecklist.isPresent() && ultimoChecklist.get().getTipo() == TipoChecklist.SAIDA;
    }

    // Sugerir tipo de checklist baseado no ultimo
    public TipoChecklist sugerirTipo(Long viaturaId) {
        if (temSaidaPendente(viaturaId)) {
            return TipoChecklist.RETORNO;
        }
        return TipoChecklist.SAIDA;
    }
}
