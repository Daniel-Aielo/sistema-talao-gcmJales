package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.model.GrupoNatureza;
import com.demo.MVPGCM.repository.NaturezaRepository;
import com.demo.MVPGCM.repository.GrupoNaturezaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class NaturezaService {

    @Autowired
    private NaturezaRepository naturezaRepository;

    @Autowired
    private GrupoNaturezaRepository grupoNaturezaRepository;

    public List<Natureza> listarTodas() {
        return naturezaRepository.findAllComGrupo();
    }

    @Cacheable(value = "naturezas_ativas", unless = "#result.isEmpty()")
    public List<Natureza> listarAtivas() {
        return naturezaRepository.findAllAtivasComGrupo();
    }

    public List<Natureza> listarPorGrupo(Long grupoId) {
        return naturezaRepository.findByGrupoIdAndAtivoTrueOrderByCodigo(grupoId);
    }

    public Map<GrupoNatureza, List<Natureza>> listarAgrupadasPorGrupo() {
        List<Natureza> naturezas = naturezaRepository.findAllAtivasComGrupo();
        List<GrupoNatureza> grupos = grupoNaturezaRepository.findByAtivoTrueOrderByCodigo();

        Map<GrupoNatureza, List<Natureza>> mapa = new LinkedHashMap<>();
        for (GrupoNatureza grupo : grupos) {
            List<Natureza> naturezasDoGrupo = naturezas.stream()
                .filter(n -> n.getGrupo() != null && n.getGrupo().getId().equals(grupo.getId()))
                .collect(Collectors.toList());
            if (!naturezasDoGrupo.isEmpty()) {
                mapa.put(grupo, naturezasDoGrupo);
            }
        }
        return mapa;
    }

    public Optional<Natureza> buscarPorId(Long id) {
        return naturezaRepository.findById(id);
    }

    public Optional<Natureza> buscarPorCodigo(String codigo) {
        return naturezaRepository.findByCodigo(codigo);
    }

    @Transactional
    @CacheEvict(value = "naturezas_ativas", allEntries = true)
    public Natureza salvar(Natureza natureza) {
        return naturezaRepository.save(natureza);
    }

    @Transactional
    @CacheEvict(value = "naturezas_ativas", allEntries = true)
    public void desativar(Long id) {
        naturezaRepository.findById(id).ifPresent(natureza -> {
            natureza.setAtivo(false);
            naturezaRepository.save(natureza);
        });
    }

    @Transactional
    @CacheEvict(value = "naturezas_ativas", allEntries = true)
    public void ativar(Long id) {
        naturezaRepository.findById(id).ifPresent(natureza -> {
            natureza.setAtivo(true);
            naturezaRepository.save(natureza);
        });
    }

    public boolean existeCodigo(String codigo) {
        return naturezaRepository.existsByCodigo(codigo);
    }

    public long contarPorGrupo(Long grupoId) {
        return naturezaRepository.countByGrupoId(grupoId);
    }

    public long contarAtivasPorGrupo(Long grupoId) {
        return naturezaRepository.countAtivasByGrupoId(grupoId);
    }

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", naturezaRepository.count());
        stats.put("ativas", naturezaRepository.findByAtivoTrue().size());
        stats.put("grupos", grupoNaturezaRepository.count());
        return stats;
    }
}
