package com.demo.MVPGCM.modules.efetivo.service;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.GcmHistoricoSituacao;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaItemRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Optional;
import java.util.Arrays;

@Service
@Transactional
public class GcmService {

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private GcmHistoricoSituacaoService historicoService;

    @Autowired
    private EscalaItemRepository escalaItemRepository;

    @Autowired
    private TalaoRepository talaoRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    private static final int PAGE_SIZE = 15;

    // === LISTAGEM ===

    public List<Gcm> listarTodos() {
        return gcmRepository.findAllByOrderByNomeAsc();
    }

    @Cacheable(value = "gcms_ativos", unless = "#result.isEmpty()")
    public List<Gcm> listarAtivos() {
        return gcmRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @Cacheable(value = "gcms_ativos", key = "'disponiveis'", unless = "#result.isEmpty()")
    public List<Gcm> listarDisponiveis() {
        return gcmRepository.findDisponiveis();
    }

    // === LISTAGEM PAGINADA ===

    public Page<Gcm> listarTodosPaginado(int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("nome").ascending());
        return gcmRepository.findAllByOrderByNomeAsc(pageable);
    }

    public Page<Gcm> listarAtivosPaginado(int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("nome").ascending());
        return gcmRepository.findByAtivoTrueOrderByNomeAsc(pageable);
    }

    public Page<Gcm> buscarComFiltrosPaginado(Boolean ativo, SituacaoGcm situacao,
                                               PostoGcm posto, String lotacao, String texto, int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("nome").ascending());
        String situacaoStr = situacao != null ? situacao.name() : null;
        String postoStr = posto != null ? posto.name() : null;
        return gcmRepository.buscarComFiltrosPaginado(ativo, situacaoStr, postoStr, lotacao, texto, pageable);
    }

    public Optional<Gcm> buscarPorId(Long id) {
        return gcmRepository.findById(id);
    }

    public Optional<Gcm> buscarPorMatricula(String matricula) {
        return gcmRepository.findByMatricula(matricula);
    }

    public Optional<Gcm> buscarPorCpf(String cpf) {
        return gcmRepository.findByCpf(cpf);
    }

    /**
     * Busca GCM pelo ID do usuario vinculado.
     * Usado para identificar o GCM do usuario logado.
     */
    public Optional<Gcm> buscarPorUsuarioId(Long usuarioId) {
        return gcmRepository.findByUsuarioId(usuarioId);
    }

    // === FILTROS ===

    /**
     * Lista GCMs graduados (Inspetor ou superior) ativos
     * Usado para selecionar sindicantes, presidentes de comissão, etc.
     */
    public List<Gcm> listarGraduados() {
        return listarAtivos().stream()
            .filter(g -> g.getPosto() != null && g.getPosto().isGraduado())
            .toList();
    }

    public List<Gcm> listarPorSituacao(SituacaoGcm situacao) {
        return gcmRepository.findBySituacaoAndAtivoTrue(situacao);
    }

    public List<Gcm> listarPorPosto(PostoGcm posto) {
        return gcmRepository.findByPostoAndAtivoTrue(posto);
    }

    public List<Gcm> listarPorLotacao(String lotacao) {
        return gcmRepository.findByLotacaoAndAtivoTrue(lotacao);
    }

    public List<Gcm> buscarPorTexto(String texto) {
        return gcmRepository.buscarPorTexto(texto);
    }

    public List<Gcm> buscarComFiltros(Boolean ativo, SituacaoGcm situacao,
                                       PostoGcm posto, String lotacao, String texto) {
        String situacaoStr = situacao != null ? situacao.name() : null;
        String postoStr = posto != null ? posto.name() : null;
        return gcmRepository.buscarComFiltros(ativo, situacaoStr, postoStr, lotacao, texto);
    }

    @Cacheable(value = "lotacoes_distintas", unless = "#result.isEmpty()")
    public List<String> listarLotacoes() {
        return gcmRepository.findLotacoesDistintas();
    }

    // === CRUD ===

    @Caching(evict = {
        @CacheEvict(value = "gcms_ativos", allEntries = true),
        @CacheEvict(value = "lotacoes_distintas", allEntries = true)
    })
    public Gcm salvar(Gcm gcm) {
        // Definir valores padrao se nulos
        if (gcm.getSituacao() == null) {
            gcm.setSituacao(SituacaoGcm.ATIVO);
        }
        if (gcm.getPosto() == null) {
            gcm.setPosto(PostoGcm.GCM);
        }
        if (gcm.getAtivo() == null) {
            gcm.setAtivo(true);
        }
        if (gcm.getPossuiPorteArma() == null) {
            gcm.setPossuiPorteArma(false);
        }
        if (gcm.getAptoServicoArmado() == null) {
            gcm.setAptoServicoArmado(false);
        }
        return gcmRepository.save(gcm);
    }

    public Gcm salvarComFoto(Gcm gcm, MultipartFile foto) throws IOException {
        if (foto != null && !foto.isEmpty()) {
            gcm.setFoto(foto.getBytes());
            gcm.setFotoTipo(foto.getContentType());
        }
        return salvar(gcm);
    }

    public void desativar(Long id) {
        desativar(id, "Desativacao do cadastro");
    }

    @Caching(evict = {
        @CacheEvict(value = "gcms_ativos", allEntries = true),
        @CacheEvict(value = "lotacoes_distintas", allEntries = true)
    })
    public void desativar(Long id, String motivo) {
        gcmRepository.findById(id).ifPresent(gcm -> {
            SituacaoGcm situacaoAnterior = gcm.getSituacao();
            gcm.setAtivo(false);
            gcm.setSituacao(SituacaoGcm.DEMITIDO);
            gcmRepository.save(gcm);
            historicoService.registrarMudanca(gcm, situacaoAnterior, SituacaoGcm.DEMITIDO, motivo);
        });
    }

    public void ativar(Long id) {
        ativar(id, "Reativacao do cadastro");
    }

    @Caching(evict = {
        @CacheEvict(value = "gcms_ativos", allEntries = true),
        @CacheEvict(value = "lotacoes_distintas", allEntries = true)
    })
    public void ativar(Long id, String motivo) {
        gcmRepository.findById(id).ifPresent(gcm -> {
            SituacaoGcm situacaoAnterior = gcm.getSituacao();
            gcm.setAtivo(true);
            gcm.setSituacao(SituacaoGcm.ATIVO);
            gcmRepository.save(gcm);
            historicoService.registrarMudanca(gcm, situacaoAnterior, SituacaoGcm.ATIVO, motivo);
        });
    }

    @CacheEvict(value = "gcms_ativos", allEntries = true)
    public void alterarSituacao(Long id, SituacaoGcm situacao) {
        alterarSituacao(id, situacao, "Alteracao de situacao");
    }

    @CacheEvict(value = "gcms_ativos", allEntries = true)
    public void alterarSituacao(Long id, SituacaoGcm situacao, String motivo) {
        gcmRepository.findById(id).ifPresent(gcm -> {
            SituacaoGcm situacaoAnterior = gcm.getSituacao();
            gcm.setSituacao(situacao);
            gcmRepository.save(gcm);
            historicoService.registrarMudanca(gcm, situacaoAnterior, situacao, motivo);
        });
    }

    @CacheEvict(value = "gcms_ativos", allEntries = true)
    public void alterarSituacao(Long id, SituacaoGcm situacao, String motivo, String observacao) {
        gcmRepository.findById(id).ifPresent(gcm -> {
            SituacaoGcm situacaoAnterior = gcm.getSituacao();
            gcm.setSituacao(situacao);
            gcmRepository.save(gcm);
            historicoService.registrarMudanca(gcm, situacaoAnterior, situacao, motivo, observacao);
        });
    }

    // === HISTORICO DE SITUACAO ===

    @Transactional(readOnly = true)
    public List<GcmHistoricoSituacao> buscarHistoricoSituacao(Long gcmId) {
        return historicoService.buscarHistoricoPorGcm(gcmId);
    }

    @Transactional(readOnly = true)
    public List<GcmHistoricoSituacao> buscarUltimasAlteracoesSituacao(Long gcmId, int quantidade) {
        return historicoService.buscarUltimasAlteracoes(gcmId, quantidade);
    }

    // === VALIDACOES ===

    public boolean existeMatricula(String matricula) {
        return gcmRepository.existsByMatricula(matricula);
    }

    public boolean existeMatriculaOutroGcm(String matricula, Long id) {
        Optional<Gcm> gcm = gcmRepository.findByMatricula(matricula);
        return gcm.isPresent() && !gcm.get().getId().equals(id);
    }

    public boolean existeCpfOutroGcm(String cpf, Long id) {
        if (cpf == null || cpf.trim().isEmpty()) return false;
        Optional<Gcm> gcm = gcmRepository.findByCpf(cpf);
        return gcm.isPresent() && !gcm.get().getId().equals(id);
    }

    // === ALERTAS ===

    public List<Gcm> listarComPorteVencendo() {
        return listarComPorteVencendo(60);
    }

    public List<Gcm> listarComPorteVencendo(int dias) {
        LocalDate dataLimite = LocalDate.now().plusDays(dias);
        return gcmRepository.findComPorteVencendo(dataLimite);
    }

    public List<Gcm> listarComCnhVencendo() {
        return listarComCnhVencendo(30);
    }

    public List<Gcm> listarComCnhVencendo(int dias) {
        LocalDate dataLimite = LocalDate.now().plusDays(dias);
        return gcmRepository.findComCnhVencendo(dataLimite);
    }

    public List<Gcm> listarComAvaliacaoVencendo() {
        return listarComAvaliacaoVencendo(30);
    }

    public List<Gcm> listarComAvaliacaoVencendo(int dias) {
        LocalDate dataLimite = LocalDate.now().plusDays(dias);
        return gcmRepository.findComAvaliacaoPsicologicaVencendo(dataLimite);
    }

    public List<Gcm> listarComTreinamentoTiroVencendo() {
        return listarComTreinamentoTiroVencendo(30);
    }

    public List<Gcm> listarComTreinamentoTiroVencendo(int dias) {
        LocalDate dataLimite = LocalDate.now().plusDays(dias);
        return gcmRepository.findComTreinamentoTiroVencendo(dataLimite);
    }

    public List<Gcm> listarComAlertas() {
        List<Gcm> todos = listarAtivos();
        return todos.stream()
            .filter(Gcm::temAlerta)
            .toList();
    }

    // === ESTATISTICAS ===

    public long contarAtivos() {
        return gcmRepository.countByAtivoTrue();
    }

    public long contarPorSituacao(SituacaoGcm situacao) {
        return gcmRepository.countBySituacaoAndAtivoTrue(situacao);
    }

    public long contarDisponiveis() {
        return gcmRepository.countBySituacaoAndAtivoTrue(SituacaoGcm.ATIVO);
    }

    public long contarArmados() {
        return gcmRepository.countByPossuiPorteArmaAndAtivoTrue(true);
    }

    public Map<String, Long> estatisticasPorSituacao() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        List<Object[]> dados = gcmRepository.countBySituacao();
        for (Object[] d : dados) {
            SituacaoGcm situacao = (SituacaoGcm) d[0];
            Long count = (Long) d[1];
            resultado.put(situacao.getDescricao(), count);
        }
        return resultado;
    }

    public Map<String, Long> estatisticasPorPosto() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        List<Object[]> dados = gcmRepository.countByPosto();
        for (Object[] d : dados) {
            PostoGcm posto = (PostoGcm) d[0];
            Long count = (Long) d[1];
            resultado.put(posto.getDescricao(), count);
        }
        return resultado;
    }

    public Map<String, Long> estatisticasPorLotacao() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        List<Object[]> dados = gcmRepository.countByLotacao();
        for (Object[] d : dados) {
            String lotacao = (String) d[0];
            Long count = (Long) d[1];
            resultado.put(lotacao, count);
        }
        return resultado;
    }

    public Map<String, Object> getEstatisticasGerais() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalAtivos", contarAtivos());
        stats.put("disponiveis", contarDisponiveis());
        stats.put("armados", contarArmados());
        stats.put("comAlertas", listarComAlertas().size());
        stats.put("afastados", contarPorSituacao(SituacaoGcm.AFASTADO) +
                               contarPorSituacao(SituacaoGcm.LICENCA_MEDICA) +
                               contarPorSituacao(SituacaoGcm.FERIAS));
        return stats;
    }

    // === LISTAS AUXILIARES ===

    public SituacaoGcm[] getSituacoesDisponiveis() {
        return SituacaoGcm.values();
    }

    public PostoGcm[] getPostosDisponiveis() {
        return PostoGcm.values();
    }

    public List<String> getCnhCategorias() {
        return Arrays.asList("A", "B", "AB", "C", "D", "E", "AC", "AD", "AE");
    }

    public List<String> getTiposSanguineos() {
        return Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    }

    // ========== DASHBOARD DE GESTÃO DE EFETIVO ==========

    /**
     * Retorna estatísticas completas para o dashboard de gestão de efetivo (padrão 30 dias)
     */
    public Map<String, Object> getEstatisticasGestaoEfetivo() {
        return getEstatisticasGestaoEfetivo(30);
    }

    /**
     * Retorna estatísticas completas para o dashboard de gestão de efetivo
     * @param periodoDias Dias para análise de alertas (próximos X dias)
     */
    public Map<String, Object> getEstatisticasGestaoEfetivo(int periodoDias) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("periodoDias", periodoDias);

        // === SITUAÇÃO DO EFETIVO ===
        long totalAtivos = contarAtivos();
        long disponiveis = contarDisponiveis();
        long armados = contarArmados();

        stats.put("totalAtivos", totalAtivos);
        stats.put("disponiveis", disponiveis);
        stats.put("armados", armados);

        // Afastados por categoria
        long afastados = contarPorSituacao(SituacaoGcm.AFASTADO);
        long licencaMedica = contarPorSituacao(SituacaoGcm.LICENCA_MEDICA);
        long ferias = contarPorSituacao(SituacaoGcm.FERIAS);
        long cedidos = contarPorSituacao(SituacaoGcm.CEDIDO);
        long totalAfastados = afastados + licencaMedica + ferias + cedidos;

        stats.put("afastados", afastados);
        stats.put("licencaMedica", licencaMedica);
        stats.put("ferias", ferias);
        stats.put("cedidos", cedidos);
        stats.put("totalAfastados", totalAfastados);

        // Taxa de disponibilidade
        stats.put("taxaDisponibilidade", totalAtivos > 0 ? Math.round((disponiveis * 100.0) / totalAtivos) : 0);
        stats.put("taxaArmados", totalAtivos > 0 ? Math.round((armados * 100.0) / totalAtivos) : 0);

        // === ALERTAS (próximos X dias) ===
        List<Gcm> cnhVencendo = listarComCnhVencendo(periodoDias);
        List<Gcm> porteVencendo = listarComPorteVencendo(periodoDias);
        List<Gcm> avaliacaoVencendo = listarComAvaliacaoVencendo(periodoDias);
        List<Gcm> treinamentoVencendo = listarComTreinamentoTiroVencendo(periodoDias);
        List<Gcm> comAlertas = listarComAlertas();

        stats.put("alertasCnh", cnhVencendo.size());
        stats.put("alertasPorte", porteVencendo.size());
        stats.put("alertasAvaliacao", avaliacaoVencendo.size());
        stats.put("alertasTreinamento", treinamentoVencendo.size());
        stats.put("totalAlertas", comAlertas.size());

        // Listas detalhadas para alertas críticos
        stats.put("gcmsCnhVencendo", cnhVencendo);
        stats.put("gcmsPorteVencendo", porteVencendo);
        stats.put("gcmsAvaliacaoVencendo", avaliacaoVencendo);
        stats.put("gcmsTreinamentoVencendo", treinamentoVencendo);
        stats.put("gcmsComAlertas", comAlertas);

        // Alertas críticos (próximos 7 dias)
        LocalDate proximaSemana = LocalDate.now().plusDays(7);
        long alertasCriticos = cnhVencendo.stream()
            .filter(g -> g.getCnhValidade() != null && g.getCnhValidade().isBefore(proximaSemana))
            .count();
        alertasCriticos += porteVencendo.stream()
            .filter(g -> g.getValidadePorte() != null && g.getValidadePorte().isBefore(proximaSemana))
            .count();
        stats.put("alertasCriticos", alertasCriticos);

        // === DISTRIBUIÇÕES ===
        stats.put("porSituacao", estatisticasPorSituacao());
        stats.put("porPosto", estatisticasPorPosto());
        stats.put("porLotacao", estatisticasPorLotacao());

        // === INDICADORES CALCULADOS ===
        // Média de agentes por lotação
        Map<String, Long> porLotacao = estatisticasPorLotacao();
        if (!porLotacao.isEmpty()) {
            long total = porLotacao.values().stream().mapToLong(Long::longValue).sum();
            stats.put("mediaAgentesLotacao", Math.round((double) total / porLotacao.size()));
        } else {
            stats.put("mediaAgentesLotacao", 0);
        }

        // Lotação com mais agentes
        if (!porLotacao.isEmpty()) {
            Map.Entry<String, Long> maiorLotacao = porLotacao.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
            if (maiorLotacao != null) {
                stats.put("maiorLotacao", maiorLotacao.getKey());
                stats.put("maiorLotacaoQtd", maiorLotacao.getValue());
            }
        }

        // Posto predominante
        Map<String, Long> porPosto = estatisticasPorPosto();
        if (!porPosto.isEmpty()) {
            Map.Entry<String, Long> maiorPosto = porPosto.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
            if (maiorPosto != null) {
                stats.put("postoPredominante", maiorPosto.getKey());
                stats.put("postoPredominanteQtd", maiorPosto.getValue());
            }
        }

        // === ATIVIDADE EM TEMPO REAL ===
        Map<String, Object> atividadeTempoReal = getAtividadeTempoReal();
        stats.putAll(atividadeTempoReal);

        return stats;
    }

    // ========== ATIVIDADE EM TEMPO REAL ==========

    /**
     * Retorna dados de atividade em tempo real para o dashboard
     */
    public Map<String, Object> getAtividadeTempoReal() {
        Map<String, Object> atividade = new LinkedHashMap<>();
        LocalDate hoje = LocalDate.now();
        LocalTime agora = LocalTime.now();
        LocalDateTime inicioHoje = hoje.atStartOfDay();

        // === AGENTES ESCALADOS HOJE ===
        try {
            List<EscalaItem> escaladosHoje = escalaItemRepository.findServicosNaData(hoje);
            atividade.put("totalEscaladosHoje", escaladosHoje.size());
            atividade.put("escaladosHoje", escaladosHoje);

            // Agrupar por turno
            Map<String, List<EscalaItem>> porTurno = new LinkedHashMap<>();
            for (EscalaItem item : escaladosHoje) {
                String turnoNome = item.getEscala().getTurno().getNome();
                porTurno.computeIfAbsent(turnoNome, k -> new ArrayList<>()).add(item);
            }
            atividade.put("escaladosPorTurno", porTurno);

            // Identificar turno atual baseado no horário
            Turno turnoAtual = identificarTurnoAtual(agora);
            atividade.put("turnoAtual", turnoAtual);

            // Agentes no turno atual
            if (turnoAtual != null) {
                List<EscalaItem> noTurnoAtual = escalaItemRepository.findServicosNoTurnoNaData(turnoAtual, hoje);
                atividade.put("agentesNoTurnoAtual", noTurnoAtual);
                atividade.put("totalNoTurnoAtual", noTurnoAtual.size());
            } else {
                atividade.put("agentesNoTurnoAtual", new ArrayList<>());
                atividade.put("totalNoTurnoAtual", 0);
            }
        } catch (Exception e) {
            atividade.put("totalEscaladosHoje", 0);
            atividade.put("escaladosHoje", new ArrayList<>());
            atividade.put("escaladosPorTurno", new LinkedHashMap<>());
            atividade.put("turnoAtual", null);
            atividade.put("agentesNoTurnoAtual", new ArrayList<>());
            atividade.put("totalNoTurnoAtual", 0);
        }

        // === ATIVIDADE OPERACIONAL ===
        try {
            // Talões em aberto (atendendo agora)
            List<Talao> taloesAbertos = talaoRepository.findTaloesEmAberto();
            atividade.put("taloesEmAberto", taloesAbertos);
            atividade.put("totalEmAtendimento", taloesAbertos.size());

            // GCMs atendendo agora (com talão aberto)
            List<Gcm> gcmsAtendendo = taloesAbertos.stream()
                .map(Talao::getGcmSolicitante)
                .filter(g -> g != null)
                .distinct()
                .toList();
            atividade.put("gcmsAtendendoAgora", gcmsAtendendo);
            atividade.put("totalAtendendoAgora", gcmsAtendendo.size());

            // Viaturas em operação (com talão aberto)
            long viaturasEmOperacao = taloesAbertos.stream()
                .map(Talao::getViatura)
                .filter(v -> v != null)
                .distinct()
                .count();
            atividade.put("viaturasEmOperacao", viaturasEmOperacao);

            // Atividade do dia
            List<Object[]> atividadePorGcm = talaoRepository.countAtividadePorGcmHoje(inicioHoje);
            List<Map<String, Object>> rankingAtividade = new ArrayList<>();
            for (Object[] row : atividadePorGcm) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("gcmId", row[0]);
                item.put("nome", row[1]);
                item.put("atendimentos", ((Number) row[2]).intValue());
                rankingAtividade.add(item);
            }
            atividade.put("rankingAtividadeHoje", rankingAtividade);
            atividade.put("totalGcmsComAtividade", rankingAtividade.size());

            // Últimos movimentos (últimas 2 horas)
            LocalDateTime ultimas2Horas = LocalDateTime.now().minusHours(2);
            List<Talao> ultimosTaloes = talaoRepository.findUltimosTaloes(ultimas2Horas);
            atividade.put("ultimosMovimentos", ultimosTaloes.size() > 10 ? ultimosTaloes.subList(0, 10) : ultimosTaloes);

            // Estatísticas do dia
            long totalHoje = talaoRepository.countByDataHoraAberturaAfter(inicioHoje);
            long fechadosHoje = talaoRepository.countByStatusAndDataHoraAberturaAfter(
                com.demo.MVPGCM.modules.talao.model.StatusTalao.FECHADO, inicioHoje);
            atividade.put("totalAtendimentosHoje", totalHoje);
            atividade.put("fechadosHoje", fechadosHoje);

        } catch (Exception e) {
            atividade.put("taloesEmAberto", new ArrayList<>());
            atividade.put("totalEmAtendimento", 0);
            atividade.put("gcmsAtendendoAgora", new ArrayList<>());
            atividade.put("totalAtendendoAgora", 0);
            atividade.put("viaturasEmOperacao", 0L);
            atividade.put("rankingAtividadeHoje", new ArrayList<>());
            atividade.put("totalGcmsComAtividade", 0);
            atividade.put("ultimosMovimentos", new ArrayList<>());
            atividade.put("totalAtendimentosHoje", 0L);
            atividade.put("fechadosHoje", 0L);
        }

        return atividade;
    }

    /**
     * Identifica o turno ativo no horário especificado
     */
    private Turno identificarTurnoAtual(LocalTime horario) {
        try {
            List<Turno> turnos = turnoRepository.findByAtivoTrueOrderByHorarioInicioAsc();
            for (Turno turno : turnos) {
                LocalTime inicio = turno.getHorarioInicio();
                LocalTime fim = turno.getHorarioFim();

                if (fim.isAfter(inicio)) {
                    // Turno normal (ex: 06:00-18:00)
                    if (!horario.isBefore(inicio) && horario.isBefore(fim)) {
                        return turno;
                    }
                } else {
                    // Turno noturno que passa da meia-noite (ex: 18:00-06:00)
                    if (!horario.isBefore(inicio) || horario.isBefore(fim)) {
                        return turno;
                    }
                }
            }
        } catch (Exception e) {
            // Se não conseguir identificar, retorna null
        }
        return null;
    }
}
