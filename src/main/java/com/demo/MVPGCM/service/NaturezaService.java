package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.repository.NaturezaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class NaturezaService {

    @Autowired
    private NaturezaRepository naturezaRepository;

    public List<Natureza> listarTodas() {
        return naturezaRepository.findAll();
    }

    public List<Natureza> listarAtivas() {
        return naturezaRepository.findByAtivoTrue();
    }

    public Optional<Natureza> buscarPorId(Long id) {
        return naturezaRepository.findById(id);
    }

    public Natureza salvar(Natureza natureza) {
        return naturezaRepository.save(natureza);
    }

    public void desativar(Long id) {
        naturezaRepository.findById(id).ifPresent(natureza -> {
            natureza.setAtivo(false);
            naturezaRepository.save(natureza);
        });
    }
}
