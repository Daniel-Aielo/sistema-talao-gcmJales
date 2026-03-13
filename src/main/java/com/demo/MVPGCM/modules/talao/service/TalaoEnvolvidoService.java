package com.demo.MVPGCM.modules.talao.service;
import com.demo.MVPGCM.modules.talao.service.TalaoEnvolvidoService;

import com.demo.MVPGCM.modules.talao.model.TalaoEnvolvido;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.TipoEnvolvido;
import com.demo.MVPGCM.modules.talao.repository.TalaoEnvolvidoRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TalaoEnvolvidoService {

    @Autowired
    private TalaoEnvolvidoRepository envolvidoRepository;

    @Autowired
    private TalaoRepository talaoRepository;

    public List<TalaoEnvolvido> listarPorTalao(Long talaoId) {
        return envolvidoRepository.findByTalaoIdOrderByTipoAscNomeAsc(talaoId);
    }

    public Optional<TalaoEnvolvido> buscarPorId(Long id) {
        return envolvidoRepository.findById(id);
    }

    public TalaoEnvolvido salvar(Long talaoId, TipoEnvolvido tipo, String nome,
                                  String rg, String cpf, String telefone,
                                  String endereco, String observacao) {
        Talao talao = talaoRepository.findById(talaoId)
            .orElseThrow(() -> new RuntimeException("Talao nao encontrado"));

        TalaoEnvolvido envolvido = new TalaoEnvolvido();
        envolvido.setTalao(talao);
        envolvido.setTipo(tipo);
        envolvido.setNome(nome);
        envolvido.setRg(rg);
        envolvido.setCpf(cpf);
        envolvido.setTelefone(telefone);
        envolvido.setEndereco(endereco);
        envolvido.setObservacao(observacao);

        return envolvidoRepository.save(envolvido);
    }

    public TalaoEnvolvido atualizar(Long id, TipoEnvolvido tipo, String nome,
                                     String rg, String cpf, String telefone,
                                     String endereco, String observacao) {
        TalaoEnvolvido envolvido = envolvidoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Envolvido nao encontrado"));

        envolvido.setTipo(tipo);
        envolvido.setNome(nome);
        envolvido.setRg(rg);
        envolvido.setCpf(cpf);
        envolvido.setTelefone(telefone);
        envolvido.setEndereco(endereco);
        envolvido.setObservacao(observacao);

        return envolvidoRepository.save(envolvido);
    }

    public void excluir(Long id) {
        envolvidoRepository.deleteById(id);
    }

    public long contarPorTalao(Long talaoId) {
        return envolvidoRepository.countByTalaoId(talaoId);
    }

    /**
     * Busca histórico de envolvimento da pessoa em outros talões.
     * Usado para verificar reincidência.
     */
    public List<TalaoEnvolvido> buscarHistorico(String cpf, String rg, Long talaoAtualId) {
        // Limpar e validar documentos
        String cpfLimpo = cpf != null ? cpf.replaceAll("[^0-9]", "") : null;
        String rgLimpo = rg != null ? rg.replaceAll("[^0-9A-Za-z]", "") : null;

        // Buscar por CPF primeiro (mais confiável)
        if (cpfLimpo != null && !cpfLimpo.isEmpty() && cpfLimpo.length() >= 11) {
            List<TalaoEnvolvido> porCpf = envolvidoRepository.findByCpfIgnoreCaseAndTalaoIdNot(cpfLimpo, talaoAtualId);
            if (!porCpf.isEmpty()) {
                return porCpf;
            }
        }

        // Se não encontrou por CPF, buscar por RG
        if (rgLimpo != null && !rgLimpo.isEmpty() && rgLimpo.length() >= 5) {
            return envolvidoRepository.findByRgIgnoreCaseAndTalaoIdNot(rgLimpo, talaoAtualId);
        }

        return List.of();
    }
}
