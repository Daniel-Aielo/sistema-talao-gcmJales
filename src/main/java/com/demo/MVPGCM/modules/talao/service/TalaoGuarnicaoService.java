package com.demo.MVPGCM.modules.talao.service;
import com.demo.MVPGCM.modules.talao.service.TalaoGuarnicaoService;

import com.demo.MVPGCM.modules.talao.model.TalaoGuarnicao;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.talao.repository.TalaoGuarnicaoRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TalaoGuarnicaoService {

    @Autowired
    private TalaoGuarnicaoRepository guarnicaoRepository;

    @Autowired
    private TalaoRepository talaoRepository;

    @Autowired
    private GcmRepository gcmRepository;

    public List<TalaoGuarnicao> listarPorTalao(Long talaoId) {
        return guarnicaoRepository.findByTalaoIdOrderByFuncaoAsc(talaoId);
    }

    public TalaoGuarnicao adicionar(Long talaoId, Long gcmId, String funcao) {
        Talao talao = talaoRepository.findById(talaoId)
            .orElseThrow(() -> new RuntimeException("Talao nao encontrado"));

        Gcm gcm = gcmRepository.findById(gcmId)
            .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

        // Verificar se já está na guarnição
        if (guarnicaoRepository.existsByTalaoIdAndGcmId(talaoId, gcmId)) {
            throw new RuntimeException("GCM ja esta na guarnicao deste talao");
        }

        TalaoGuarnicao guarnicao = new TalaoGuarnicao(talao, gcm, funcao);
        return guarnicaoRepository.save(guarnicao);
    }

    public void remover(Long id) {
        guarnicaoRepository.deleteById(id);
    }

    public long contarPorTalao(Long talaoId) {
        return guarnicaoRepository.countByTalaoId(talaoId);
    }
}
