package com.demo.MVPGCM.modules.talao.service;
import com.demo.MVPGCM.modules.talao.service.TalaoTemplateService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.NaturezaService;

import com.demo.MVPGCM.modules.talao.model.*;
import com.demo.MVPGCM.modules.talao.repository.TalaoTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TalaoTemplateService {

    @Autowired
    private TalaoTemplateRepository templateRepository;

    @Autowired
    private NaturezaService naturezaService;

    @Autowired
    private ViaturaService viaturaService;

    @Autowired
    private GcmService gcmService;

    public List<TalaoTemplate> listarAtivos() {
        return templateRepository.findByAtivoTrueOrderByNomeAsc();
    }

    public List<TalaoTemplate> listarTodos() {
        return templateRepository.findAllByOrderByNomeAsc();
    }

    public Optional<TalaoTemplate> buscarPorId(Long id) {
        return templateRepository.findById(id);
    }

    public TalaoTemplate salvar(String nome, String descricao, Long naturezaId, Long viaturaId,
                                 Long gcmId, String localPadrao, Usuario usuario) {
        TalaoTemplate template = new TalaoTemplate();
        template.setNome(nome);
        template.setDescricao(descricao);
        template.setLocalPadrao(localPadrao);
        template.setCriadoPor(usuario);

        if (naturezaId != null) {
            template.setNatureza(naturezaService.buscarPorId(naturezaId).orElse(null));
        }
        if (viaturaId != null) {
            template.setViatura(viaturaService.buscarPorId(viaturaId).orElse(null));
        }
        if (gcmId != null) {
            template.setGcmSolicitante(gcmService.buscarPorId(gcmId).orElse(null));
        }

        return templateRepository.save(template);
    }

    public TalaoTemplate atualizar(Long id, String nome, String descricao, Long naturezaId,
                                    Long viaturaId, Long gcmId, String localPadrao) {
        TalaoTemplate template = templateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Template nao encontrado"));

        template.setNome(nome);
        template.setDescricao(descricao);
        template.setLocalPadrao(localPadrao);

        if (naturezaId != null) {
            template.setNatureza(naturezaService.buscarPorId(naturezaId).orElse(null));
        } else {
            template.setNatureza(null);
        }
        if (viaturaId != null) {
            template.setViatura(viaturaService.buscarPorId(viaturaId).orElse(null));
        } else {
            template.setViatura(null);
        }
        if (gcmId != null) {
            template.setGcmSolicitante(gcmService.buscarPorId(gcmId).orElse(null));
        } else {
            template.setGcmSolicitante(null);
        }

        return templateRepository.save(template);
    }

    public void ativar(Long id) {
        TalaoTemplate template = templateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Template nao encontrado"));
        template.setAtivo(true);
        templateRepository.save(template);
    }

    public void desativar(Long id) {
        TalaoTemplate template = templateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Template nao encontrado"));
        template.setAtivo(false);
        templateRepository.save(template);
    }

    public void excluir(Long id) {
        templateRepository.deleteById(id);
    }
}
