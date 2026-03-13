package com.demo.MVPGCM.modules.efetivo.service;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.ConvocacaoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.ConvocacaoGcmRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service para gerenciamento de Convocacoes.
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
@Service
public class ConvocacaoService {

    private static final int ITENS_POR_PAGINA = 20;

    @Autowired
    private ConvocacaoRepository convocacaoRepository;

    @Autowired
    private ConvocacaoGcmRepository convocacaoGcmRepository;

    @Autowired
    private GcmService gcmService;


    // === CRUD ===

    public List<Convocacao> listarTodas() {
        return convocacaoRepository.findAll();
    }

    public List<Convocacao> listarAtivas() {
        return convocacaoRepository.findAtivas();
    }

    public List<Convocacao> listarPorStatus(StatusConvocacao status) {
        return convocacaoRepository.findByStatusOrderByDataInicioDesc(status);
    }

    public Optional<Convocacao> buscarPorId(Long id) {
        return convocacaoRepository.findById(id);
    }

    // === Criar Convocacao ===

    @Transactional
    public Convocacao criar(String nome, String descricao, TipoConvocacao tipo,
                            LocalDate dataInicio, LocalDate dataFim,
                            String local, Integer quantidadeMinima,
                            Integer creditosPorParticipacao, Usuario criadoPor) {

        if (dataFim.isBefore(dataInicio)) {
            throw new RuntimeException("Data fim deve ser igual ou posterior a data inicio");
        }

        Convocacao convocacao = new Convocacao();
        convocacao.setNome(nome);
        convocacao.setDescricao(descricao);
        convocacao.setTipo(tipo);
        convocacao.setDataInicio(dataInicio);
        convocacao.setDataFim(dataFim);
        convocacao.setLocal(local);
        convocacao.setQuantidadeMinima(quantidadeMinima);
        convocacao.setCreditosPorParticipacao(creditosPorParticipacao != null ? creditosPorParticipacao : 8);
        convocacao.setStatus(StatusConvocacao.PLANEJADA);
        convocacao.setCriadoPor(criadoPor);

        return convocacaoRepository.save(convocacao);
    }

    @Transactional
    public Convocacao atualizar(Long id, String nome, String descricao, TipoConvocacao tipo,
                                 LocalDate dataInicio, LocalDate dataFim,
                                 String local, Integer quantidadeMinima,
                                 Integer creditosPorParticipacao) {

        Convocacao convocacao = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Convocacao nao encontrada"));

        if (convocacao.getStatus() != StatusConvocacao.PLANEJADA) {
            throw new RuntimeException("Apenas convocacoes em planejamento podem ser editadas");
        }

        if (dataFim.isBefore(dataInicio)) {
            throw new RuntimeException("Data fim deve ser igual ou posterior a data inicio");
        }

        convocacao.setNome(nome);
        convocacao.setDescricao(descricao);
        convocacao.setTipo(tipo);
        convocacao.setDataInicio(dataInicio);
        convocacao.setDataFim(dataFim);
        convocacao.setLocal(local);
        convocacao.setQuantidadeMinima(quantidadeMinima);
        convocacao.setCreditosPorParticipacao(creditosPorParticipacao);

        return convocacaoRepository.save(convocacao);
    }

    // === Gerenciar GCMs Convocados ===

    @Transactional
    public ConvocacaoGcm adicionarGcm(Long convocacaoId, Long gcmId) {
        Convocacao convocacao = buscarPorId(convocacaoId)
            .orElseThrow(() -> new RuntimeException("Convocacao nao encontrada"));

        if (convocacao.getStatus() != StatusConvocacao.PLANEJADA) {
            throw new RuntimeException("Apenas convocacoes em planejamento podem ter GCMs adicionados");
        }

        Gcm gcm = gcmService.buscarPorId(gcmId)
            .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

        if (convocacaoGcmRepository.existsByConvocacaoAndGcm(convocacao, gcm)) {
            throw new RuntimeException("GCM ja esta convocado");
        }

        ConvocacaoGcm convocacaoGcm = new ConvocacaoGcm(convocacao, gcm);
        return convocacaoGcmRepository.save(convocacaoGcm);
    }

    @Transactional
    public void removerGcm(Long convocacaoId, Long gcmId) {
        Convocacao convocacao = buscarPorId(convocacaoId)
            .orElseThrow(() -> new RuntimeException("Convocacao nao encontrada"));

        if (convocacao.getStatus() != StatusConvocacao.PLANEJADA) {
            throw new RuntimeException("Apenas convocacoes em planejamento podem ter GCMs removidos");
        }

        Gcm gcm = gcmService.buscarPorId(gcmId)
            .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

        ConvocacaoGcm convocacaoGcm = convocacaoGcmRepository.findByConvocacaoAndGcm(convocacao, gcm)
            .orElseThrow(() -> new RuntimeException("GCM nao esta convocado"));

        convocacaoGcmRepository.delete(convocacaoGcm);
    }

    // === Publicar Convocacao ===

    @Transactional
    public Convocacao publicar(Long id, Usuario publicadoPor) {
        Convocacao convocacao = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Convocacao nao encontrada"));

        if (!convocacao.isPodePublicar()) {
            throw new RuntimeException("Esta convocacao nao pode ser publicada. Adicione pelo menos um GCM.");
        }

        convocacao.setStatus(StatusConvocacao.PUBLICADA);
        convocacao.setPublicadoPor(publicadoPor);
        convocacao.setDataPublicacao(LocalDateTime.now());

        return convocacaoRepository.save(convocacao);
    }

    // === Resposta do GCM ===

    @Transactional
    public ConvocacaoGcm aceitar(Long convocacaoGcmId, String observacao) {
        ConvocacaoGcm convocacaoGcm = convocacaoGcmRepository.findById(convocacaoGcmId)
            .orElseThrow(() -> new RuntimeException("Convocacao do GCM nao encontrada"));

        if (!convocacaoGcm.isPodeResponder()) {
            throw new RuntimeException("Este GCM nao pode responder a esta convocacao");
        }

        convocacaoGcm.setStatus(StatusConvocacaoGcm.ACEITA);
        convocacaoGcm.setDataResposta(LocalDateTime.now());
        convocacaoGcm.setObservacao(observacao);

        return convocacaoGcmRepository.save(convocacaoGcm);
    }

    @Transactional
    public ConvocacaoGcm recusar(Long convocacaoGcmId, String justificativa) {
        ConvocacaoGcm convocacaoGcm = convocacaoGcmRepository.findById(convocacaoGcmId)
            .orElseThrow(() -> new RuntimeException("Convocacao do GCM nao encontrada"));

        if (!convocacaoGcm.isPodeResponder()) {
            throw new RuntimeException("Este GCM nao pode responder a esta convocacao");
        }

        if (justificativa == null || justificativa.trim().isEmpty()) {
            throw new RuntimeException("Justificativa e obrigatoria para recusa");
        }

        convocacaoGcm.setStatus(StatusConvocacaoGcm.RECUSADA);
        convocacaoGcm.setDataResposta(LocalDateTime.now());
        convocacaoGcm.setJustificativaRecusa(justificativa);

        return convocacaoGcmRepository.save(convocacaoGcm);
    }

    // === Iniciar e Concluir Convocacao ===

    @Transactional
    public Convocacao iniciar(Long id) {
        Convocacao convocacao = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Convocacao nao encontrada"));

        if (!convocacao.isPodeIniciar()) {
            throw new RuntimeException("Esta convocacao nao pode ser iniciada");
        }

        convocacao.setStatus(StatusConvocacao.EM_ANDAMENTO);
        return convocacaoRepository.save(convocacao);
    }

    @Transactional
    public Convocacao concluir(Long id) {
        Convocacao convocacao = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Convocacao nao encontrada"));

        if (!convocacao.isPodeConcluir()) {
            throw new RuntimeException("Esta convocacao nao pode ser concluida");
        }

        // Registrar creditos para os presentes
        for (ConvocacaoGcm cg : convocacao.getGcmsConvocados()) {
            if (cg.getStatus() == StatusConvocacaoGcm.PRESENTE) {
                int creditos = cg.getCreditosGerados() != null ?
                    cg.getCreditosGerados() : convocacao.getCreditosPorParticipacao();
                cg.setCreditosGerados(creditos);
                convocacaoGcmRepository.save(cg);
            }
        }

        convocacao.setStatus(StatusConvocacao.CONCLUIDA);
        return convocacaoRepository.save(convocacao);
    }

    @Transactional
    public Convocacao cancelar(Long id) {
        Convocacao convocacao = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Convocacao nao encontrada"));

        if (!convocacao.isPodeCancelar()) {
            throw new RuntimeException("Esta convocacao nao pode ser cancelada");
        }

        convocacao.setStatus(StatusConvocacao.CANCELADA);
        return convocacaoRepository.save(convocacao);
    }

    // === Registro de Presenca ===

    @Transactional
    public ConvocacaoGcm registrarPresenca(Long convocacaoGcmId) {
        ConvocacaoGcm convocacaoGcm = convocacaoGcmRepository.findById(convocacaoGcmId)
            .orElseThrow(() -> new RuntimeException("Convocacao do GCM nao encontrada"));

        if (!convocacaoGcm.isPodeRegistrarPresenca()) {
            throw new RuntimeException("Nao e possivel registrar presenca para este GCM");
        }

        convocacaoGcm.setStatus(StatusConvocacaoGcm.PRESENTE);
        convocacaoGcm.setDataPresenca(LocalDateTime.now());

        return convocacaoGcmRepository.save(convocacaoGcm);
    }

    @Transactional
    public ConvocacaoGcm registrarAusencia(Long convocacaoGcmId, String observacao) {
        ConvocacaoGcm convocacaoGcm = convocacaoGcmRepository.findById(convocacaoGcmId)
            .orElseThrow(() -> new RuntimeException("Convocacao do GCM nao encontrada"));

        if (convocacaoGcm.getConvocacao().getStatus() != StatusConvocacao.EM_ANDAMENTO) {
            throw new RuntimeException("Convocacao nao esta em andamento");
        }

        convocacaoGcm.setStatus(StatusConvocacaoGcm.AUSENTE);
        convocacaoGcm.setObservacao(observacao);

        return convocacaoGcmRepository.save(convocacaoGcm);
    }

    // === Consultas ===

    public List<ConvocacaoGcm> listarGcmsConvocados(Long convocacaoId) {
        Convocacao convocacao = buscarPorId(convocacaoId)
            .orElseThrow(() -> new RuntimeException("Convocacao nao encontrada"));
        return convocacaoGcmRepository.findByConvocacaoOrderByGcm_Nome(convocacao);
    }

    public List<ConvocacaoGcm> listarConvocacoesPendentesParaGcm(Long gcmId) {
        Gcm gcm = gcmService.buscarPorId(gcmId)
            .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));
        return convocacaoGcmRepository.findPendentesParaGcm(gcm);
    }

    public List<Convocacao> listarProximas() {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(30);
        return convocacaoRepository.findProximas(hoje, limite);
    }

    // === Estatisticas ===

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("planejadas", convocacaoRepository.countByStatus(StatusConvocacao.PLANEJADA));
        stats.put("publicadas", convocacaoRepository.countByStatus(StatusConvocacao.PUBLICADA));
        stats.put("emAndamento", convocacaoRepository.countByStatus(StatusConvocacao.EM_ANDAMENTO));
        stats.put("concluidas", convocacaoRepository.countByStatus(StatusConvocacao.CONCLUIDA));
        stats.put("ativas", convocacaoRepository.countAtivas());
        return stats;
    }

    // === Paginacao ===

    public Page<Convocacao> listarComFiltros(StatusConvocacao status, TipoConvocacao tipo, String busca, int pagina) {
        Pageable pageable = PageRequest.of(pagina, ITENS_POR_PAGINA);
        String statusStr = status != null ? status.name() : null;
        String tipoStr = tipo != null ? tipo.name() : null;
        return convocacaoRepository.findComFiltros(statusStr, tipoStr, busca, pageable);
    }
}
