package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.GrupoNatureza;
import com.demo.MVPGCM.repository.GrupoNaturezaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class GrupoNaturezaService {

    @Autowired
    private GrupoNaturezaRepository grupoNaturezaRepository;

    public List<GrupoNatureza> listarTodos() {
        return grupoNaturezaRepository.findAllByOrderByCodigo();
    }

    public List<GrupoNatureza> listarAtivos() {
        return grupoNaturezaRepository.findByAtivoTrueOrderByCodigo();
    }

    public List<GrupoNatureza> listarComNaturezas() {
        return grupoNaturezaRepository.findAllWithNaturezas();
    }

    public Optional<GrupoNatureza> buscarPorId(Long id) {
        return grupoNaturezaRepository.findById(id);
    }

    public Optional<GrupoNatureza> buscarPorCodigo(String codigo) {
        return grupoNaturezaRepository.findByCodigo(codigo);
    }

    public GrupoNatureza salvar(GrupoNatureza grupo) {
        return grupoNaturezaRepository.save(grupo);
    }

    public void desativar(Long id) {
        grupoNaturezaRepository.findById(id).ifPresent(grupo -> {
            grupo.setAtivo(false);
            grupoNaturezaRepository.save(grupo);
        });
    }

    public void ativar(Long id) {
        grupoNaturezaRepository.findById(id).ifPresent(grupo -> {
            grupo.setAtivo(true);
            grupoNaturezaRepository.save(grupo);
        });
    }

    public boolean existeCodigo(String codigo) {
        return grupoNaturezaRepository.existsByCodigo(codigo);
    }
}
