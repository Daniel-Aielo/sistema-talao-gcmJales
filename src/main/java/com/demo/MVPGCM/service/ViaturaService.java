package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Viatura;
import com.demo.MVPGCM.repository.ViaturaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ViaturaService {

    @Autowired
    private ViaturaRepository viaturaRepository;

    public List<Viatura> listarTodas() {
        return viaturaRepository.findAll();
    }

    public List<Viatura> listarAtivas() {
        return viaturaRepository.findByAtivoTrue();
    }

    public Optional<Viatura> buscarPorId(Long id) {
        return viaturaRepository.findById(id);
    }

    public Viatura salvar(Viatura viatura) {
        return viaturaRepository.save(viatura);
    }

    public void desativar(Long id) {
        viaturaRepository.findById(id).ifPresent(viatura -> {
            viatura.setAtivo(false);
            viaturaRepository.save(viatura);
        });
    }
}
