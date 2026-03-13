package com.demo.MVPGCM.modules.corregedoria.service;
import com.demo.MVPGCM.modules.corregedoria.service.PenalidadeService;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.repository.PADRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.corregedoria.model.*;
import com.demo.MVPGCM.modules.corregedoria.repository.PenalidadeRepository;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PenalidadeService {

    @Autowired
    private PenalidadeRepository penalidadeRepository;

    @Autowired
    private SindicanciaRepository sindicanciaRepository;

    @Autowired
    private PADRepository padRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private AuditoriaCorregedoriaService auditoriaService;

    // === LISTAGENS ===

    public List<Penalidade> listarTodas() {
        return penalidadeRepository.findAllWithRelations();
    }

    public List<Penalidade> listarPorTipo(TipoPenalidade tipo) {
        return penalidadeRepository.findByTipoOrderByDataAplicacaoDesc(tipo);
    }

    public Page<Penalidade> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return penalidadeRepository.findByTipoOrderByDataAplicacaoDesc(null, pageable);
    }

    public Page<Penalidade> listarComFiltros(TipoPenalidade tipo, Long gcmId,
                                              Boolean cumprida, LocalDate dataInicio,
                                              LocalDate dataFim, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDate inicio = dataInicio != null ? dataInicio : LocalDate.of(2000, 1, 1);
        LocalDate fim = dataFim != null ? dataFim : LocalDate.now();
        String tipoStr = tipo != null ? tipo.name() : null;
        return penalidadeRepository.findComFiltros(tipoStr, gcmId, cumprida, inicio, fim, pageable);
    }

    // === BUSCAS ===

    public Optional<Penalidade> buscarPorId(Long id) {
        return penalidadeRepository.findByIdWithRelations(id);
    }

    // Historico disciplinar de um GCM
    public List<Penalidade> buscarPorGcm(Long gcmId) {
        return penalidadeRepository.findByGcmWithRelations(gcmId);
    }

    public List<Penalidade> buscarGeral(String texto) {
        return penalidadeRepository.buscarGeral(texto);
    }

    // === OPERACOES ===

    @Transactional
    public Penalidade aplicar(Penalidade penalidade) {
        return aplicar(penalidade, null);
    }

    @Transactional
    public Penalidade aplicar(Penalidade penalidade, Usuario usuarioLogado) {
        // Validacoes
        if (penalidade.getGcm() == null) {
            throw new RuntimeException("GCM e obrigatorio");
        }

        if (penalidade.getTipo() == null) {
            throw new RuntimeException("Tipo de penalidade e obrigatorio");
        }

        // Se for suspensao, calcular datas
        if (penalidade.getTipo() == TipoPenalidade.SUSPENSAO) {
            if (penalidade.getDiasSuspensao() == null || penalidade.getDiasSuspensao() <= 0) {
                throw new RuntimeException("Dias de suspensao e obrigatorio para este tipo");
            }

            if (penalidade.getDataInicioSuspensao() != null) {
                penalidade.setDataFimSuspensao(
                    penalidade.getDataInicioSuspensao().plusDays(penalidade.getDiasSuspensao() - 1)
                );
            }
        }

        // Definir data de aplicacao
        if (penalidade.getDataAplicacao() == null) {
            penalidade.setDataAplicacao(LocalDate.now());
        }

        penalidade.setCumprida(false);

        Penalidade salva = penalidadeRepository.save(penalidade);

        // Atualizar sindicancia se houver
        if (penalidade.getSindicancia() != null) {
            Sindicancia sindicancia = penalidade.getSindicancia();
            sindicancia.setStatus(StatusSindicancia.ADVERTENCIA_APLICADA);
            sindicancia.setDataConclusao(LocalDate.now());
            sindicanciaRepository.save(sindicancia);
        }

        // Atualizar PAD se houver
        if (penalidade.getPad() != null) {
            PAD pad = penalidade.getPad();
            pad.setStatus(StatusPAD.CONDENADO);
            pad.setDataConclusao(LocalDate.now());
            padRepository.save(pad);
        }

        // Se for demissao, atualizar situacao do GCM
        if (penalidade.getTipo() == TipoPenalidade.DEMISSAO ||
            penalidade.getTipo() == TipoPenalidade.CASSACAO_APOSENTADORIA) {
            Gcm gcm = penalidade.getGcm();
            gcm.setSituacao(SituacaoGcm.DEMITIDO);
            gcmRepository.save(gcm);
        }

        // Se for suspensao com data de inicio, atualizar situacao do GCM
        if (penalidade.getTipo() == TipoPenalidade.SUSPENSAO &&
            penalidade.getDataInicioSuspensao() != null &&
            !penalidade.getDataInicioSuspensao().isAfter(LocalDate.now())) {
            Gcm gcm = penalidade.getGcm();
            gcm.setSituacao(SituacaoGcm.SUSPENSO);
            gcmRepository.save(gcm);
        }

        // Registrar auditoria
        auditoriaService.registrarAplicacaoPenalidade(salva, usuarioLogado);

        return salva;
    }

    @Transactional
    public Penalidade aplicarDeSindicancia(Long sindicanciaId, TipoPenalidade tipo,
                                            String fundamentacao, Integer diasSuspensao) {
        Sindicancia sindicancia = sindicanciaRepository.findById(sindicanciaId)
                .orElseThrow(() -> new RuntimeException("Sindicancia nao encontrada"));

        Penalidade penalidade = new Penalidade();
        penalidade.setSindicancia(sindicancia);
        penalidade.setGcm(sindicancia.getGcmSindicado());
        penalidade.setTipo(tipo);
        penalidade.setFundamentacao(fundamentacao);
        penalidade.setDiasSuspensao(diasSuspensao);

        return aplicar(penalidade);
    }

    @Transactional
    public Penalidade aplicarDePAD(Long padId, TipoPenalidade tipo,
                                    String fundamentacao, Integer diasSuspensao) {
        PAD pad = padRepository.findById(padId)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        Penalidade penalidade = new Penalidade();
        penalidade.setPad(pad);
        penalidade.setSindicancia(pad.getSindicancia());
        penalidade.setGcm(pad.getGcmAcusado());
        penalidade.setTipo(tipo);
        penalidade.setFundamentacao(fundamentacao);
        penalidade.setTransgressao(pad.getTransgressao());
        penalidade.setDiasSuspensao(diasSuspensao);

        return aplicar(penalidade);
    }

    @Transactional
    public Penalidade atualizar(Penalidade penalidade) {
        Penalidade existente = penalidadeRepository.findById(penalidade.getId())
                .orElseThrow(() -> new RuntimeException("Penalidade nao encontrada"));

        existente.setFundamentacao(penalidade.getFundamentacao());
        existente.setTransgressao(penalidade.getTransgressao());
        existente.setNumeroPortaria(penalidade.getNumeroPortaria());
        existente.setDataPortaria(penalidade.getDataPortaria());
        existente.setPublicacaoDiarioOficial(penalidade.getPublicacaoDiarioOficial());
        existente.setDataPublicacao(penalidade.getDataPublicacao());
        existente.setObservacoes(penalidade.getObservacoes());

        return penalidadeRepository.save(existente);
    }

    @Transactional
    public Penalidade definirDatasSuspensao(Long id, LocalDate dataInicio) {
        Penalidade penalidade = penalidadeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Penalidade nao encontrada"));

        if (penalidade.getTipo() != TipoPenalidade.SUSPENSAO) {
            throw new RuntimeException("Esta penalidade nao e uma suspensao");
        }

        penalidade.setDataInicioSuspensao(dataInicio);
        penalidade.setDataFimSuspensao(dataInicio.plusDays(penalidade.getDiasSuspensao() - 1));

        // Se a suspensao comecou, atualizar situacao do GCM
        if (!dataInicio.isAfter(LocalDate.now())) {
            Gcm gcm = penalidade.getGcm();
            gcm.setSituacao(SituacaoGcm.SUSPENSO);
            gcmRepository.save(gcm);
        }

        return penalidadeRepository.save(penalidade);
    }

    @Transactional
    public Penalidade marcarComoCumprida(Long id, String observacoes) {
        return marcarComoCumprida(id, observacoes, null);
    }

    @Transactional
    public Penalidade marcarComoCumprida(Long id, String observacoes, Usuario usuarioLogado) {
        Penalidade penalidade = penalidadeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Penalidade nao encontrada"));

        penalidade.setCumprida(true);
        penalidade.setDataCumprimento(LocalDate.now());
        penalidade.setObservacoesCumprimento(observacoes);

        // Se for suspensao, reativar GCM
        if (penalidade.getTipo() == TipoPenalidade.SUSPENSAO) {
            Gcm gcm = penalidade.getGcm();
            if (gcm.getSituacao() == SituacaoGcm.SUSPENSO) {
                gcm.setSituacao(SituacaoGcm.ATIVO);
                gcmRepository.save(gcm);
            }
        }

        Penalidade salva = penalidadeRepository.save(penalidade);

        // Registrar auditoria
        auditoriaService.registrarCumprimentoPenalidade(salva, usuarioLogado);

        return salva;
    }

    @Transactional
    public Penalidade registrarRecurso(Long id, String resultado, boolean provido) {
        return registrarRecurso(id, resultado, provido, null);
    }

    @Transactional
    public Penalidade registrarRecurso(Long id, String resultado, boolean provido, Usuario usuarioLogado) {
        Penalidade penalidade = penalidadeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Penalidade nao encontrada"));

        penalidade.setHouveRecurso(true);
        penalidade.setDataRecurso(LocalDate.now());
        penalidade.setResultadoRecurso(resultado);
        penalidade.setRecursoProvido(provido);

        // Se recurso foi provido, reverter penalidade
        if (provido) {
            penalidade.setCumprida(true);
            penalidade.setObservacoesCumprimento("Penalidade anulada por recurso provido");

            // Reativar GCM se necessario
            Gcm gcm = penalidade.getGcm();
            if (gcm.getSituacao() == SituacaoGcm.SUSPENSO ||
                gcm.getSituacao() == SituacaoGcm.DEMITIDO) {
                gcm.setSituacao(SituacaoGcm.ATIVO);
                gcmRepository.save(gcm);
            }
        }

        Penalidade salva = penalidadeRepository.save(penalidade);

        // Registrar auditoria
        auditoriaService.registrarRecursoPenalidade(salva, provido, usuarioLogado);

        return salva;
    }

    @Transactional
    public void excluir(Long id) {
        Penalidade penalidade = penalidadeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Penalidade nao encontrada"));

        if (penalidade.isCumprida()) {
            throw new RuntimeException("Penalidade ja cumprida nao pode ser excluida");
        }

        penalidadeRepository.delete(penalidade);
    }

    // === ESTATISTICAS ===

    public long contarPorTipo(TipoPenalidade tipo) {
        return penalidadeRepository.countByTipo(tipo);
    }

    public long contarPorGcm(Long gcmId) {
        return penalidadeRepository.countByGcmId(gcmId);
    }

    public long contarGravesPorGcm(Long gcmId) {
        return penalidadeRepository.countGravesByGcmId(gcmId);
    }

    public long contarTotal() {
        return penalidadeRepository.count();
    }

    public long contarPendentesCumprimento() {
        return penalidadeRepository.countPendentesCumprimento();
    }

    public Long totalDiasSuspensaoNoAno() {
        LocalDate inicioAno = LocalDate.now().withDayOfYear(1);
        return penalidadeRepository.sumDiasSuspensaoAfter(inicioAno);
    }

    public List<Object[]> estatisticasPorTipo(LocalDate inicio) {
        return penalidadeRepository.countByTipoAfter(inicio);
    }

    // === ALERTAS ===

    public List<Penalidade> listarSuspensoesEmCurso() {
        return penalidadeRepository.findSuspensoesEmCurso(LocalDate.now());
    }

    public List<Penalidade> listarSuspensoesPendentes() {
        return penalidadeRepository.findSuspensoesPendentes();
    }

    public long contarAlertas() {
        return listarSuspensoesPendentes().size();
    }

    // === VERIFICACOES DE GCM ===

    public boolean gcmTemPenalidadesGraves(Long gcmId) {
        return penalidadeRepository.countGravesByGcmId(gcmId) > 0;
    }

    public boolean gcmEstaSuspenso(Long gcmId) {
        List<Penalidade> suspensoes = penalidadeRepository.findSuspensoesEmCurso(LocalDate.now());
        return suspensoes.stream().anyMatch(p -> p.getGcm().getId().equals(gcmId));
    }
}
