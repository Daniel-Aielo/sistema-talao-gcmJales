package com.demo.MVPGCM.modules.mariapenha.service;
import com.demo.MVPGCM.modules.mariapenha.repository.MedidaProtetivaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.VitimaMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.model.TipoOcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.repository.OcorrenciaMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.AgressorMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.VisitaMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.model.MedidaProtetiva;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.mariapenha.service.MariaPenhaService;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import com.demo.MVPGCM.model.Alerta;

import com.demo.MVPGCM.modules.mariapenha.model.*;
import com.demo.MVPGCM.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class MariaPenhaService {

    private static final Logger logger = LoggerFactory.getLogger(MariaPenhaService.class);

    @Autowired
    private VitimaMariaPenhaRepository vitimaRepository;

    @Autowired
    private AgressorMariaPenhaRepository agressorRepository;

    @Autowired
    private MedidaProtetivaRepository medidaRepository;

    @Autowired
    private VisitaMariaPenhaRepository visitaRepository;

    @Autowired
    private OcorrenciaMariaPenhaRepository ocorrenciaRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private ViaturaRepository viaturaRepository;

    // ============================================
    // VITIMAS - CRUD
    // ============================================

    public List<VitimaMariaPenha> listarVitimas() {
        return vitimaRepository.findAllByOrderByNomeAsc();
    }

    public List<VitimaMariaPenha> listarVitimasAtivas() {
        return vitimaRepository.findByAtivaOrderByNomeAsc(true);
    }

    public Page<VitimaMariaPenha> listarVitimasPaginado(Pageable pageable) {
        return vitimaRepository.findAllByOrderByNomeAsc(pageable);
    }

    public Page<VitimaMariaPenha> listarVitimasAtivasPaginado(Pageable pageable) {
        return vitimaRepository.findByAtivaOrderByNomeAsc(true, pageable);
    }

    public Page<VitimaMariaPenha> buscarVitimasComFiltros(Boolean ativa, String nome, String bairro, Pageable pageable) {
        return vitimaRepository.buscarComFiltrosPaginado(ativa, nome, bairro, pageable);
    }

    public Optional<VitimaMariaPenha> buscarVitimaPorId(Long id) {
        return vitimaRepository.findById(id);
    }

    public Optional<VitimaMariaPenha> buscarVitimaPorCpf(String cpf) {
        return vitimaRepository.findByCpf(cpf);
    }

    public List<VitimaMariaPenha> buscarVitimasPorNomeOuCpf(String termo) {
        return vitimaRepository.buscarPorNomeOuCpf(termo);
    }

    public VitimaMariaPenha salvarVitima(VitimaMariaPenha vitima) {
        logger.info("Salvando vitima: {}", vitima.getNome());
        return vitimaRepository.save(vitima);
    }

    public void ativarVitima(Long id) {
        vitimaRepository.findById(id).ifPresent(v -> {
            v.setAtiva(true);
            vitimaRepository.save(v);
            logger.info("Vitima ativada: {}", v.getNome());
        });
    }

    public void desativarVitima(Long id) {
        vitimaRepository.findById(id).ifPresent(v -> {
            v.setAtiva(false);
            vitimaRepository.save(v);
            logger.info("Vitima desativada: {}", v.getNome());
        });
    }

    public void marcarVisitaUrgente(Long id, String motivo) {
        vitimaRepository.findById(id).ifPresent(v -> {
            v.setRequerVisitaUrgente(true);
            v.setMotivoUrgencia(motivo);
            vitimaRepository.save(v);
            logger.info("Vitima marcada como urgente: {}", v.getNome());
        });
    }

    public void desmarcarVisitaUrgente(Long id) {
        vitimaRepository.findById(id).ifPresent(v -> {
            v.setRequerVisitaUrgente(false);
            v.setMotivoUrgencia(null);
            vitimaRepository.save(v);
        });
    }

    // ============================================
    // AGRESSORES - CRUD
    // ============================================

    public List<AgressorMariaPenha> listarAgressores() {
        return agressorRepository.findAllByOrderByNomeAsc();
    }

    public List<AgressorMariaPenha> listarAgressoresPorVitima(Long vitimaId) {
        return agressorRepository.findByVitimaIdOrderByNomeAsc(vitimaId);
    }

    public Optional<AgressorMariaPenha> buscarAgressorPorId(Long id) {
        return agressorRepository.findById(id);
    }

    public List<AgressorMariaPenha> buscarAgressoresPorNomeOuCpf(String termo) {
        return agressorRepository.buscarPorNomeOuCpf(termo);
    }

    public AgressorMariaPenha salvarAgressor(AgressorMariaPenha agressor) {
        logger.info("Salvando agressor: {} para vitima ID: {}", agressor.getNome(), agressor.getVitima().getId());
        return agressorRepository.save(agressor);
    }

    public void excluirAgressor(Long id) {
        agressorRepository.findById(id).ifPresent(a -> {
            logger.info("Excluindo agressor: {}", a.getNome());
            agressorRepository.delete(a);
        });
    }

    public List<AgressorMariaPenha> listarAgressoresPerigosos() {
        return agressorRepository.findPerigosos();
    }

    public List<AgressorMariaPenha> listarAgressoresPresos() {
        return agressorRepository.findPresos();
    }

    public List<AgressorMariaPenha> listarAgressoresEmLiberdade() {
        return agressorRepository.findEmLiberdade();
    }

    // ============================================
    // MEDIDAS PROTETIVAS - CRUD
    // ============================================

    public List<MedidaProtetiva> listarMedidasProtetivas() {
        return medidaRepository.findAll();
    }

    public List<MedidaProtetiva> listarMedidasVigentes() {
        return medidaRepository.findVigentes();
    }

    public List<MedidaProtetiva> listarMedidasPorVitima(Long vitimaId) {
        return medidaRepository.findByVitimaIdOrderByDataExpedicaoDesc(vitimaId);
    }

    public Page<MedidaProtetiva> listarMedidasPaginado(Pageable pageable) {
        return medidaRepository.findAllByOrderByDataExpedicaoDesc(pageable);
    }

    public Page<MedidaProtetiva> buscarMedidasComFiltros(StatusMedidaProtetiva status, TipoMedidaProtetiva tipo, Long vitimaId, String busca, Pageable pageable) {
        // Ordenado por urgencia: VENCIDA primeiro, PROXIMA_VENCER segundo, VIGENTE por ultimo
        LocalDate dataLimiteProxima = LocalDate.now().plusDays(30);
        String buscaTrim = (busca != null && !busca.trim().isEmpty()) ? busca.trim() : null;
        return medidaRepository.buscarComFiltrosOrdenadoPorUrgencia(status, tipo, vitimaId, buscaTrim, dataLimiteProxima, pageable);
    }

    /**
     * Retorna os KPIs especificos da tela de Medidas Protetivas
     * @return Map com vigentes, proximasVencer, vencidas e total
     */
    public Map<String, Long> getKPIsMedidasProtetivas() {
        Map<String, Long> kpis = new HashMap<>();

        LocalDate hoje = LocalDate.now();
        LocalDate dataLimite = hoje.plusDays(30);

        kpis.put("vigentes", medidaRepository.countVigentes());
        kpis.put("proximasVencer", medidaRepository.countProximasVencer(hoje, dataLimite));
        kpis.put("vencidas", medidaRepository.countVencidas());
        kpis.put("total", medidaRepository.count());

        return kpis;
    }

    public Optional<MedidaProtetiva> buscarMedidaPorId(Long id) {
        return medidaRepository.findById(id);
    }

    public MedidaProtetiva salvarMedida(MedidaProtetiva medida) {
        logger.info("Salvando medida protetiva: {} para vitima ID: {}", medida.getNumeroProcesso(), medida.getVitima().getId());
        return medidaRepository.save(medida);
    }

    public void excluirMedida(Long id) {
        medidaRepository.findById(id).ifPresent(m -> {
            logger.info("Excluindo medida: {}", m.getNumeroProcesso());
            medidaRepository.delete(m);
        });
    }

    public List<MedidaProtetiva> listarMedidasProximasVencer(int diasAntecedencia) {
        LocalDate hoje = LocalDate.now();
        LocalDate dataLimite = hoje.plusDays(diasAntecedencia);
        return medidaRepository.findProximasVencer(hoje, dataLimite);
    }

    public void atualizarStatusMedidasVencidas() {
        List<MedidaProtetiva> vencidas = medidaRepository.findVencidasNaoAtualizadas(LocalDate.now());
        for (MedidaProtetiva medida : vencidas) {
            medida.setStatus(StatusMedidaProtetiva.VENCIDA);
            medidaRepository.save(medida);
            logger.info("Medida {} marcada como vencida", medida.getNumeroProcesso());
        }
    }

    // ============================================
    // VISITAS - CRUD
    // ============================================

    public List<VisitaMariaPenha> listarVisitas() {
        return visitaRepository.findAllByOrderByDataHoraDesc();
    }

    public List<VisitaMariaPenha> listarVisitasPorVitima(Long vitimaId) {
        return visitaRepository.findByVitimaIdOrderByDataHoraDesc(vitimaId);
    }

    public List<VisitaMariaPenha> listarVisitasPorGcm(Long gcmId) {
        return visitaRepository.findByGcmIdOrderByDataHoraDesc(gcmId);
    }

    public Page<VisitaMariaPenha> listarVisitasPaginado(Pageable pageable) {
        return visitaRepository.findAllByOrderByDataHoraDesc(pageable);
    }

    public Page<VisitaMariaPenha> buscarVisitasComFiltros(SituacaoVisita situacao, Long vitimaId, Long gcmId, LocalDateTime dataInicio, LocalDateTime dataFim, Pageable pageable) {
        String situacaoStr = situacao != null ? situacao.name() : null;
        return visitaRepository.buscarComFiltrosPaginado(situacaoStr, vitimaId, gcmId, dataInicio, dataFim, pageable);
    }

    public Optional<VisitaMariaPenha> buscarVisitaPorId(Long id) {
        return visitaRepository.findById(id);
    }

    public VisitaMariaPenha salvarVisita(VisitaMariaPenha visita) {
        logger.info("Salvando visita para vitima: {} por GCM: {}", visita.getVitima().getNome(), visita.getGcm().getNome());

        visita.calcularDistanciaResidencia();

        VisitaMariaPenha visitaSalva = visitaRepository.save(visita);

        if (visita.getVitima().getRequerVisitaUrgente() != null && visita.getVitima().getRequerVisitaUrgente()) {
            desmarcarVisitaUrgente(visita.getVitima().getId());
        }

        return visitaSalva;
    }

    public List<VisitaMariaPenha> listarVisitasHoje() {
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        LocalDateTime fimHoje = LocalDate.now().plusDays(1).atStartOfDay();
        return visitaRepository.findHoje(inicioHoje, fimHoje);
    }

    public List<VisitaMariaPenha> listarVisitasPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return visitaRepository.findPorPeriodo(inicio, fim);
    }

    public List<VisitaMariaPenha> listarVisitasComAlerta() {
        return visitaRepository.findComAlerta();
    }

    // ============================================
    // OCORRENCIAS - CRUD
    // ============================================

    public List<OcorrenciaMariaPenha> listarOcorrencias() {
        return ocorrenciaRepository.findAllByOrderByDataHoraDesc();
    }

    public List<OcorrenciaMariaPenha> listarOcorrenciasPorVitima(Long vitimaId) {
        return ocorrenciaRepository.findByVitimaIdOrderByDataHoraDesc(vitimaId);
    }

    public Page<OcorrenciaMariaPenha> listarOcorrenciasPaginado(Pageable pageable) {
        return ocorrenciaRepository.findAllByOrderByDataHoraDesc(pageable);
    }

    public Page<OcorrenciaMariaPenha> buscarOcorrenciasComFiltros(TipoOcorrenciaMariaPenha tipo, Long vitimaId, LocalDateTime dataInicio, LocalDateTime dataFim, Pageable pageable) {
        String tipoStr = tipo != null ? tipo.name() : null;
        return ocorrenciaRepository.buscarComFiltrosPaginado(tipoStr, vitimaId, dataInicio, dataFim, pageable);
    }

    public Optional<OcorrenciaMariaPenha> buscarOcorrenciaPorId(Long id) {
        return ocorrenciaRepository.findById(id);
    }

    public OcorrenciaMariaPenha salvarOcorrencia(OcorrenciaMariaPenha ocorrencia) {
        logger.info("Salvando ocorrencia tipo {} para vitima: {}", ocorrencia.getTipo(), ocorrencia.getVitima().getNome());

        if (ocorrencia.getTipo().isGrave()) {
            ocorrencia.setGravidade("GRAVE");
            ocorrencia.setRequerAcompanhamento(true);
        }

        return ocorrenciaRepository.save(ocorrencia);
    }

    public List<OcorrenciaMariaPenha> listarOcorrenciasGraves() {
        return ocorrenciaRepository.findGraves();
    }

    public List<OcorrenciaMariaPenha> listarOcorrenciasPendentesAcompanhamento() {
        return ocorrenciaRepository.findPendentesAcompanhamento();
    }

    public void concluirAcompanhamento(Long id, String observacoes) {
        ocorrenciaRepository.findById(id).ifPresent(o -> {
            o.setAcompanhamentoConcluido(true);
            o.setObservacoesAcompanhamento(observacoes);
            ocorrenciaRepository.save(o);
            logger.info("Acompanhamento concluido para ocorrencia ID: {}", id);
        });
    }

    // ============================================
    // ALERTAS
    // ============================================

    public List<VitimaMariaPenha> listarVitimasComVisitaUrgente() {
        return vitimaRepository.findComVisitaUrgente();
    }

    public List<VitimaMariaPenha> listarVitimasComVisitaAtrasada(int diasTolerancia) {
        LocalDateTime dataLimite = LocalDateTime.now().minusDays(diasTolerancia);
        return vitimaRepository.findComVisitaAtrasada(dataLimite);
    }

    public List<Map<String, Object>> getAlertas() {
        List<Map<String, Object>> alertas = new ArrayList<>();

        List<VitimaMariaPenha> urgentes = listarVitimasComVisitaUrgente();
        for (VitimaMariaPenha v : urgentes) {
            Map<String, Object> alerta = new HashMap<>();
            alerta.put("tipo", "URGENTE");
            alerta.put("icone", "exclamation-triangle");
            alerta.put("cor", "danger");
            alerta.put("titulo", "Visita Urgente");
            alerta.put("mensagem", "Vitima " + v.getNome() + " requer visita urgente");
            alerta.put("motivo", v.getMotivoUrgencia());
            alerta.put("vitimaId", v.getId());
            alertas.add(alerta);
        }

        List<VitimaMariaPenha> atrasadas = listarVitimasComVisitaAtrasada(7);
        for (VitimaMariaPenha v : atrasadas) {
            if (!urgentes.contains(v)) {
                Map<String, Object> alerta = new HashMap<>();
                alerta.put("tipo", "ATRASADA");
                alerta.put("icone", "clock");
                alerta.put("cor", "warning");
                alerta.put("titulo", "Visita Atrasada");
                alerta.put("mensagem", "Vitima " + v.getNome() + " esta com visita atrasada");
                alerta.put("diasDesdeUltimaVisita", v.getDiasDesdeUltimaVisita());
                alerta.put("vitimaId", v.getId());
                alertas.add(alerta);
            }
        }

        List<MedidaProtetiva> proximasVencer = listarMedidasProximasVencer(15);
        for (MedidaProtetiva m : proximasVencer) {
            Map<String, Object> alerta = new HashMap<>();
            alerta.put("tipo", "MEDIDA_VENCENDO");
            alerta.put("icone", "file-contract");
            alerta.put("cor", "info");
            alerta.put("titulo", "Medida Protetiva Vencendo");
            alerta.put("mensagem", "Medida de " + m.getVitima().getNome() + " vence em " + m.getDiasRestantes() + " dias");
            alerta.put("dataValidade", m.getDataValidadeFormatada());
            alerta.put("medidaId", m.getId());
            alerta.put("vitimaId", m.getVitima().getId());
            alertas.add(alerta);
        }

        List<OcorrenciaMariaPenha> pendentes = listarOcorrenciasPendentesAcompanhamento();
        for (OcorrenciaMariaPenha o : pendentes) {
            Map<String, Object> alerta = new HashMap<>();
            alerta.put("tipo", "ACOMPANHAMENTO");
            alerta.put("icone", "clipboard-list");
            alerta.put("cor", "secondary");
            alerta.put("titulo", "Acompanhamento Pendente");
            alerta.put("mensagem", "Ocorrencia de " + o.getVitima().getNome() + " aguarda acompanhamento");
            alerta.put("ocorrenciaId", o.getId());
            alerta.put("vitimaId", o.getVitima().getId());
            alertas.add(alerta);
        }

        return alertas;
    }

    // ============================================
    // ESTATISTICAS E KPIs
    // ============================================

    public Map<String, Object> getKPIs() {
        Map<String, Object> kpis = new HashMap<>();

        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        LocalDateTime fimHoje = LocalDate.now().plusDays(1).atStartOfDay();
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        kpis.put("totalVitimas", vitimaRepository.countByAtiva(true));
        kpis.put("vitimasComMedida", vitimaRepository.countComMedidaVigente());
        kpis.put("medidasVigentes", medidaRepository.countVigentes());
        kpis.put("medidasProximasVencer", medidaRepository.countProximasVencer(LocalDate.now(), LocalDate.now().plusDays(15)));

        kpis.put("visitasHoje", visitaRepository.countHoje(inicioHoje, fimHoje));
        kpis.put("visitasMes", visitaRepository.countPorPeriodo(inicioMes, fimHoje));
        kpis.put("vitimasVisitadasMes", visitaRepository.countVitimasVisitadasPorPeriodo(inicioMes, fimHoje));

        kpis.put("ocorrenciasHoje", ocorrenciaRepository.countHoje(inicioHoje, fimHoje));
        kpis.put("ocorrenciasMes", ocorrenciaRepository.countPorPeriodo(inicioMes, fimHoje));
        kpis.put("descumprimentos", ocorrenciaRepository.countDescumprimentosMedida());
        kpis.put("prisoes", ocorrenciaRepository.countComPrisao());

        kpis.put("alertasUrgentes", vitimaRepository.findComVisitaUrgente().size());
        kpis.put("acompanhamentosPendentes", ocorrenciaRepository.countByRequerAcompanhamentoTrueAndAcompanhamentoConcluidoFalse());
        kpis.put("agressoresPerigosos", agressorRepository.countPerigosos());

        return kpis;
    }

    public List<Map<String, Object>> getEstatisticasPorBairro() {
        List<Object[]> dados = vitimaRepository.countPorBairro();
        List<Map<String, Object>> resultado = new ArrayList<>();

        for (Object[] row : dados) {
            Map<String, Object> item = new HashMap<>();
            item.put("bairro", row[0] != null ? row[0] : "Nao informado");
            item.put("quantidade", row[1]);
            resultado.add(item);
        }

        return resultado;
    }

    public List<Map<String, Object>> getEstatisticasVisitasPorDia(LocalDateTime inicio, LocalDateTime fim) {
        List<Object[]> dados = visitaRepository.countPorDia(inicio, fim);
        List<Map<String, Object>> resultado = new ArrayList<>();

        for (Object[] row : dados) {
            Map<String, Object> item = new HashMap<>();
            item.put("data", row[0]);
            item.put("quantidade", row[1]);
            resultado.add(item);
        }

        return resultado;
    }

    public List<Map<String, Object>> getEstatisticasOcorrenciasPorTipo() {
        List<Object[]> dados = ocorrenciaRepository.countPorTipo();
        List<Map<String, Object>> resultado = new ArrayList<>();

        for (Object[] row : dados) {
            Map<String, Object> item = new HashMap<>();
            TipoOcorrenciaMariaPenha tipo = (TipoOcorrenciaMariaPenha) row[0];
            item.put("tipo", tipo.getDescricao());
            item.put("quantidade", row[1]);
            resultado.add(item);
        }

        return resultado;
    }

    // ============================================
    // MAPA
    // ============================================

    public List<Map<String, Object>> getVitimasParaMapa() {
        List<VitimaMariaPenha> vitimas = vitimaRepository.findComCoordenadas();
        List<Map<String, Object>> lista = new ArrayList<>();

        for (VitimaMariaPenha v : vitimas) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", v.getId());
            item.put("nome", v.getNome());
            item.put("endereco", v.getEnderecoCompleto());
            item.put("latitude", v.getLatitude());
            item.put("longitude", v.getLongitude());
            item.put("temMedida", v.temMedidaVigente());
            item.put("statusVisita", v.getStatusVisita());
            item.put("statusVisitaDescricao", v.getStatusVisitaDescricao());
            item.put("prioridade", v.getPrioridadeVisita());

            LocalDateTime ultimaVisita = v.getDataUltimaVisita();
            if (ultimaVisita != null) {
                item.put("ultimaVisita", ultimaVisita.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }

            lista.add(item);
        }

        return lista;
    }

    public List<Map<String, Object>> getVisitasParaMapa(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.plusDays(1).atStartOfDay();
        List<VisitaMariaPenha> visitas = visitaRepository.findComCoordenadasPorPeriodo(inicio, fim);
        List<Map<String, Object>> lista = new ArrayList<>();

        for (VisitaMariaPenha v : visitas) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", v.getId());
            item.put("vitima", v.getVitima().getNome());
            item.put("gcm", v.getGcm().getNome());
            item.put("hora", v.getHoraFormatada());
            item.put("situacao", v.getSituacao().getDescricao());
            item.put("latitude", v.getLatitudeCheckin());
            item.put("longitude", v.getLongitudeCheckin());
            item.put("isAlerta", v.isAlerta());
            lista.add(item);
        }

        return lista;
    }

    // ============================================
    // AUXILIARES
    // ============================================

    public List<TipoMedidaProtetiva> getTiposMedidaProtetiva() {
        return Arrays.asList(TipoMedidaProtetiva.values());
    }

    public List<StatusMedidaProtetiva> getStatusMedidaProtetiva() {
        return Arrays.asList(StatusMedidaProtetiva.values());
    }

    public List<SituacaoVisita> getSituacoesVisita() {
        return Arrays.asList(SituacaoVisita.values());
    }

    public List<VinculoAgressor> getVinculosAgressor() {
        return Arrays.asList(VinculoAgressor.values());
    }

    public List<TipoOcorrenciaMariaPenha> getTiposOcorrencia() {
        return Arrays.asList(TipoOcorrenciaMariaPenha.values());
    }

    public List<Gcm> getGcmsAtivos() {
        return gcmRepository.findByAtivoTrueOrderByNomeAsc();
    }

    public List<Viatura> getViaturasAtivas() {
        return viaturaRepository.findByAtivoTrueOrderByPrefixoAsc();
    }

    public List<String> getBairros() {
        return vitimaRepository.findAllBairros();
    }

    public List<VitimaMariaPenha> listarVitimasPorPrioridade() {
        return vitimaRepository.findPorPrioridade();
    }

    // ============================================
    // VITIMAS - KPIs por Status de Visita
    // ============================================

    public Map<String, Long> getContadoresVitimasPorStatus() {
        List<VitimaMariaPenha> ativas = listarVitimasAtivas();
        Map<String, Long> contadores = new HashMap<>();

        long urgentes = ativas.stream().filter(VitimaMariaPenha::isUrgente).count();
        long atrasadas = ativas.stream().filter(VitimaMariaPenha::isAtrasada).count();
        long emDia = ativas.stream().filter(VitimaMariaPenha::isEmDia).count();
        long pendentes = ativas.stream().filter(v -> "PENDENTE".equals(v.getStatusVisita())).count();
        long proximas = ativas.stream().filter(v -> "PROXIMA".equals(v.getStatusVisita())).count();

        contadores.put("urgentes", urgentes);
        contadores.put("atrasadas", atrasadas);
        contadores.put("emDia", emDia + proximas);
        contadores.put("pendentes", pendentes);
        contadores.put("total", (long) ativas.size());

        return contadores;
    }

    public List<VitimaMariaPenha> listarVitimasAtivasOrdenadoPorPrioridade() {
        List<VitimaMariaPenha> vitimas = listarVitimasAtivas();

        vitimas.sort((v1, v2) -> {
            int prioridade1 = getPrioridadeStatus(v1.getStatusVisita());
            int prioridade2 = getPrioridadeStatus(v2.getStatusVisita());

            if (prioridade1 != prioridade2) {
                return Integer.compare(prioridade1, prioridade2);
            }

            long dias1 = v1.getDiasDesdeUltimaVisita();
            long dias2 = v2.getDiasDesdeUltimaVisita();
            return Long.compare(dias2, dias1);
        });

        return vitimas;
    }

    public List<VitimaMariaPenha> listarVitimasPorStatusFiltrado(String statusFiltro, String busca) {
        List<VitimaMariaPenha> vitimas = listarVitimasAtivasOrdenadoPorPrioridade();

        if (statusFiltro != null && !statusFiltro.isEmpty()) {
            vitimas = vitimas.stream()
                .filter(v -> {
                    String status = v.getStatusVisita();
                    if ("EM_DIA".equals(statusFiltro)) {
                        return "EM_DIA".equals(status) || "PROXIMA".equals(status);
                    }
                    return statusFiltro.equals(status);
                })
                .collect(java.util.stream.Collectors.toList());
        }

        if (busca != null && !busca.trim().isEmpty()) {
            String buscaLower = busca.toLowerCase().trim();
            vitimas = vitimas.stream()
                .filter(v ->
                    (v.getNome() != null && v.getNome().toLowerCase().contains(buscaLower)) ||
                    (v.getBairro() != null && v.getBairro().toLowerCase().contains(buscaLower)) ||
                    (v.getCpf() != null && v.getCpf().replace(".", "").replace("-", "").contains(buscaLower.replace(".", "").replace("-", "")))
                )
                .collect(java.util.stream.Collectors.toList());
        }

        return vitimas;
    }

    public Page<VitimaMariaPenha> listarVitimasPorStatusFiltradoPaginado(String statusFiltro, String busca, Pageable pageable) {
        List<VitimaMariaPenha> vitimas = listarVitimasPorStatusFiltrado(statusFiltro, busca);

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), vitimas.size());

        if (start > vitimas.size()) {
            return new org.springframework.data.domain.PageImpl<>(new ArrayList<>(), pageable, vitimas.size());
        }

        List<VitimaMariaPenha> pageContent = vitimas.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, vitimas.size());
    }

    private int getPrioridadeStatus(String status) {
        switch (status) {
            case "URGENTE": return 1;
            case "ATRASADA": return 2;
            case "PENDENTE": return 3;
            case "PROXIMA": return 4;
            case "EM_DIA": return 5;
            default: return 6;
        }
    }

    // ============================================
    // RELATORIOS
    // ============================================

    public Map<String, Object> gerarRelatorioMensal(int mes, int ano) {
        Map<String, Object> relatorio = new HashMap<>();

        LocalDateTime inicio = LocalDateTime.of(ano, mes, 1, 0, 0);
        LocalDateTime fim = inicio.plusMonths(1);

        relatorio.put("mes", mes);
        relatorio.put("ano", ano);
        relatorio.put("totalVisitas", visitaRepository.countPorPeriodo(inicio, fim));
        relatorio.put("vitimasVisitadas", visitaRepository.countVitimasVisitadasPorPeriodo(inicio, fim));
        relatorio.put("totalOcorrencias", ocorrenciaRepository.countPorPeriodo(inicio, fim));
        relatorio.put("alertas", visitaRepository.countAlertasPorPeriodo(inicio, fim));
        relatorio.put("medidasExpedidas", medidaRepository.countPorPeriodo(inicio, fim));
        relatorio.put("vitimasCadastradas", vitimaRepository.countCadastrosPorPeriodo(inicio, fim));
        relatorio.put("encaminhadosDelegacia", ocorrenciaRepository.countEncaminhadosDelegaciaPorPeriodo(inicio, fim));
        relatorio.put("encaminhadosHospital", ocorrenciaRepository.countEncaminhadosHospitalPorPeriodo(inicio, fim));

        relatorio.put("visitasPorDia", getEstatisticasVisitasPorDia(inicio, fim));
        relatorio.put("ocorrenciasPorTipo", ocorrenciaRepository.countPorTipoPorPeriodo(inicio, fim));
        relatorio.put("visitasPorSituacao", visitaRepository.countPorSituacaoPorPeriodo(inicio, fim));

        return relatorio;
    }
}
