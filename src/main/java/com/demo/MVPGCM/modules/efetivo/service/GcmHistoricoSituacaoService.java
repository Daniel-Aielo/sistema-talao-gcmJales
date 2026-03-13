package com.demo.MVPGCM.modules.efetivo.service;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.GcmHistoricoSituacao;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.efetivo.repository.GcmHistoricoSituacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class GcmHistoricoSituacaoService {

    @Autowired
    private GcmHistoricoSituacaoRepository historicoRepository;

    /**
     * Registra uma mudanca de situacao no historico
     */
    public GcmHistoricoSituacao registrarMudanca(Gcm gcm, SituacaoGcm situacaoAnterior,
                                                  SituacaoGcm situacaoNova, String motivo) {
        GcmHistoricoSituacao historico = new GcmHistoricoSituacao(gcm, situacaoAnterior, situacaoNova, motivo);
        return historicoRepository.save(historico);
    }

    /**
     * Registra uma mudanca de situacao com observacao adicional
     */
    public GcmHistoricoSituacao registrarMudanca(Gcm gcm, SituacaoGcm situacaoAnterior,
                                                  SituacaoGcm situacaoNova, String motivo, String observacao) {
        GcmHistoricoSituacao historico = new GcmHistoricoSituacao(gcm, situacaoAnterior, situacaoNova, motivo);
        historico.setObservacao(observacao);
        return historicoRepository.save(historico);
    }

    /**
     * Busca todo o historico de um GCM
     */
    @Transactional(readOnly = true)
    public List<GcmHistoricoSituacao> buscarHistoricoPorGcm(Long gcmId) {
        return historicoRepository.findByGcmIdOrderByDataAlteracaoDesc(gcmId);
    }

    /**
     * Busca historico paginado de um GCM
     */
    @Transactional(readOnly = true)
    public Page<GcmHistoricoSituacao> buscarHistoricoPaginado(Gcm gcm, int page) {
        Pageable pageable = PageRequest.of(page, 10);
        return historicoRepository.findByGcmOrderByDataAlteracaoDesc(gcm, pageable);
    }

    /**
     * Busca as ultimas N alteracoes de um GCM
     */
    @Transactional(readOnly = true)
    public List<GcmHistoricoSituacao> buscarUltimasAlteracoes(Long gcmId, int quantidade) {
        Pageable pageable = PageRequest.of(0, quantidade);
        return historicoRepository.findUltimasAlteracoes(gcmId, pageable);
    }

    /**
     * Busca alteracoes em um periodo especifico
     */
    @Transactional(readOnly = true)
    public List<GcmHistoricoSituacao> buscarPorPeriodo(Long gcmId, LocalDateTime inicio, LocalDateTime fim) {
        return historicoRepository.findByGcmIdAndPeriodo(gcmId, inicio, fim);
    }

    /**
     * Conta o total de alteracoes de um GCM
     */
    @Transactional(readOnly = true)
    public long contarAlteracoes(Long gcmId) {
        return historicoRepository.countByGcmId(gcmId);
    }

    /**
     * Busca historico recente de todas as alteracoes (para dashboard/relatorios)
     */
    @Transactional(readOnly = true)
    public List<GcmHistoricoSituacao> buscarHistoricoRecente(int quantidade) {
        Pageable pageable = PageRequest.of(0, quantidade);
        return historicoRepository.findHistoricoRecente(pageable);
    }

    /**
     * Busca alteracoes feitas por um usuario especifico
     */
    @Transactional(readOnly = true)
    public List<GcmHistoricoSituacao> buscarPorUsuario(String usuario) {
        return historicoRepository.findByAlteradoPorOrderByDataAlteracaoDesc(usuario);
    }

    /**
     * Busca todas alteracoes para uma situacao especifica
     */
    @Transactional(readOnly = true)
    public List<GcmHistoricoSituacao> buscarPorSituacao(SituacaoGcm situacao) {
        return historicoRepository.findBySituacaoNovaOrderByDataAlteracaoDesc(situacao);
    }
}
