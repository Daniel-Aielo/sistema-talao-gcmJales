package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.repository.GcmRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class GcmService {

    @Autowired
    private GcmRepository gcmRepository;

    public List<Gcm> listarTodos() {
        return gcmRepository.findAll();
    }

    public List<Gcm> listarAtivos() {
        return gcmRepository.findByAtivoTrue();
    }

    public Optional<Gcm> buscarPorId(Long id) {
        return gcmRepository.findById(id);
    }

    public Gcm salvar(Gcm gcm) {
        return gcmRepository.save(gcm);
    }

    public void desativar(Long id) {
        gcmRepository.findById(id).ifPresent(gcm -> {
            gcm.setAtivo(false);
            gcmRepository.save(gcm);
        });
    }

    public boolean existeMatricula(String matricula) {
        return gcmRepository.existsByMatricula(matricula);
    }
}
