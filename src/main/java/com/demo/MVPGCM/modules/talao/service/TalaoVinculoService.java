package com.demo.MVPGCM.modules.talao.service;
import com.demo.MVPGCM.modules.talao.service.TalaoVinculoService;

import com.demo.MVPGCM.modules.talao.model.TalaoVinculo;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.TipoVinculo;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.talao.repository.TalaoVinculoRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TalaoVinculoService {

    @Autowired
    private TalaoVinculoRepository vinculoRepository;

    @Autowired
    private TalaoRepository talaoRepository;

    public List<TalaoVinculo> listarPorTalao(Long talaoId) {
        return vinculoRepository.findByTalaoId(talaoId);
    }

    public TalaoVinculo vincular(Long talaoOrigemId, Long talaoDestinoId, TipoVinculo tipo,
                                  String observacao, Usuario usuario) {
        if (talaoOrigemId.equals(talaoDestinoId)) {
            throw new RuntimeException("Nao e possivel vincular um talao a ele mesmo");
        }

        if (vinculoRepository.existsVinculoEntre(talaoOrigemId, talaoDestinoId)) {
            throw new RuntimeException("Ja existe vinculo entre estes taloes");
        }

        Talao talaoOrigem = talaoRepository.findById(talaoOrigemId)
            .orElseThrow(() -> new RuntimeException("Talao origem nao encontrado"));

        Talao talaoDestino = talaoRepository.findById(talaoDestinoId)
            .orElseThrow(() -> new RuntimeException("Talao destino nao encontrado"));

        TalaoVinculo vinculo = new TalaoVinculo(talaoOrigem, talaoDestino, tipo, observacao, usuario);
        return vinculoRepository.save(vinculo);
    }

    public void remover(Long id) {
        vinculoRepository.deleteById(id);
    }
}
