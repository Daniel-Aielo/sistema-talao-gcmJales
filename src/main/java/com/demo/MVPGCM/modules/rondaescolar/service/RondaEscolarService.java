package com.demo.MVPGCM.modules.rondaescolar.service;
import com.demo.MVPGCM.modules.rondaescolar.model.OcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoLocal;
import com.demo.MVPGCM.modules.rondaescolar.model.TipoOcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.GravidadeOcorrencia;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.rondaescolar.service.RondaEscolarService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.rondaescolar.model.Escola;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import com.demo.MVPGCM.modules.rondaescolar.model.*;
import com.demo.MVPGCM.modules.rondaescolar.repository.EscolaRepository;
import com.demo.MVPGCM.modules.rondaescolar.repository.RondaEscolarRepository;
import com.demo.MVPGCM.modules.rondaescolar.repository.OcorrenciaEscolarRepository;
import com.demo.MVPGCM.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RondaEscolarService {
    private static final double DISTANCIA_SEM_JUSTIFICATIVA_METROS = 100.0;
    private static final double DISTANCIA_MAXIMA_METROS = 250.0;

    @Autowired
    private EscolaRepository escolaRepository;

    @Autowired
    private RondaEscolarRepository rondaRepository;

    @Autowired
    private OcorrenciaEscolarRepository ocorrenciaRepository;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private ViaturaService viaturaService;

    // ============================================
    // CRUD - ESCOLA
    // ============================================

    public List<Escola> listarEscolas() {
        return escolaRepository.findAllByOrderByNomeAsc();
    }

    public List<Escola> listarEscolasAtivas() {
        return escolaRepository.findByAtivaTrueOrderByNomeAsc();
    }

    public Page<Escola> listarEscolasPaginado(Pageable pageable) {
        return escolaRepository.findByAtivaTrueOrderByNomeAsc(pageable);
    }

    public Page<Escola> buscarEscolasComFiltros(Boolean ativa, TipoEscola tipo, String bairro, String texto, Pageable pageable) {
        String tipoStr = tipo != null ? tipo.name() : null;
        return escolaRepository.buscarComFiltrosPaginado(ativa, tipoStr, bairro, texto, pageable);
    }

    public Optional<Escola> buscarEscolaPorId(Long id) {
        return escolaRepository.findById(id);
    }

    @Transactional
    public Escola salvarEscola(Escola escola) {
        return escolaRepository.save(escola);
    }

    @Transactional
    public void excluirEscola(Long id) {
        escolaRepository.deleteById(id);
    }

    @Transactional
    public void ativarDesativarEscola(Long id) {
        Escola escola = escolaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Escola nao encontrada"));
        escola.setAtiva(!escola.getAtiva());
        escolaRepository.save(escola);
    }

    public List<String> listarBairros() {
        return escolaRepository.findBairrosDistintos();
    }

    public List<Escola> buscarEscolasPorTexto(String texto) {
        return escolaRepository.buscarPorTexto(texto);
    }

    public List<Escola> listarEscolasComCoordenadas() {
        return escolaRepository.findComCoordenadas();
    }

    public List<Escola> listarEscolasSemCoordenadas() {
        return escolaRepository.findSemCoordenadas();
    }

    // ============================================
    // CRUD - RONDA ESCOLAR
    // ============================================

    public List<RondaEscolar> listarRondas() {
        return rondaRepository.findAllByOrderByDataHoraDesc();
    }

    public Page<RondaEscolar> listarRondasPaginado(Pageable pageable) {
        return rondaRepository.findAllByOrderByDataHoraDesc(pageable);
    }

    public Page<RondaEscolar> buscarRondasComFiltros(StatusRonda status, Long escolaId, Long gcmId,
                                                     LocalDateTime dataInicio, LocalDateTime dataFim,
                                                     Pageable pageable) {
        String statusStr = status != null ? status.name() : null;
        return rondaRepository.buscarComFiltrosPaginado(statusStr, escolaId, gcmId, dataInicio, dataFim, pageable);
    }

    public Optional<RondaEscolar> buscarRondaPorId(Long id) {
        return rondaRepository.findById(id);
    }

    public List<RondaEscolar> listarRondasPorEscola(Long escolaId) {
        return rondaRepository.findByEscolaIdOrderByDataHoraDesc(escolaId);
    }

    public List<RondaEscolar> listarRondasPorGcm(Long gcmId) {
        return rondaRepository.findByGcmIdOrderByDataHoraDesc(gcmId);
    }

    public List<RondaEscolar> listarRondasPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.plusDays(1).atStartOfDay();
        return rondaRepository.findByData(inicio, fim);
    }

    public List<RondaEscolar> listarRondasPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return rondaRepository.findByPeriodo(inicio, fim);
    }

    public List<RondaEscolar> listarRondasHoje() {
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        LocalDateTime fimHoje = LocalDate.now().plusDays(1).atStartOfDay();
        return rondaRepository.findHoje(inicioHoje, fimHoje);
    }

    public List<RondaEscolar> listarRondasRecentes(int dias) {
        LocalDateTime dataInicio = LocalDateTime.now().minusDays(dias);
        return rondaRepository.findRecentes(dataInicio);
    }

    @Transactional
    public RondaEscolar salvarRonda(RondaEscolar ronda) {
        // Calcular distancia da escola se houver coordenadas
        ronda.calcularDistanciaEscola();
        // Calcular duracao se houver hora chegada e saida
        ronda.calcularDuracao();
        validarGeofenceRonda(ronda);
        return rondaRepository.save(ronda);
    }

    @Transactional
    public RondaEscolar iniciarRonda(Long escolaId, Long gcmId, Long viaturaId,
                                      Double latitude, Double longitude, Double precisao) {
        Escola escola = escolaRepository.findById(escolaId)
            .orElseThrow(() -> new RuntimeException("Escola nao encontrada"));

        Gcm gcm = gcmService.buscarPorId(gcmId)
            .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

        Viatura viatura = null;
        if (viaturaId != null) {
            viatura = viaturaService.buscarPorId(viaturaId).orElse(null);
        }

        RondaEscolar ronda = new RondaEscolar();
        ronda.setEscola(escola);
        ronda.setGcm(gcm);
        ronda.setViatura(viatura);
        ronda.setDataHora(LocalDateTime.now());
        ronda.setHoraChegada(LocalDateTime.now());
        ronda.setStatus(StatusRonda.PENDENTE);

        if (latitude != null && longitude != null) {
            ronda.setLatitudeCheckin(latitude);
            ronda.setLongitudeCheckin(longitude);
            ronda.setPrecisaoGps(precisao);
            ronda.calcularDistanciaEscola();
        }

        return rondaRepository.save(ronda);
    }

    @Transactional
    public RondaEscolar finalizarRonda(Long rondaId, String observacoes, SituacaoLocal situacaoLocal,
                                        MultipartFile foto) throws IOException {
        RondaEscolar ronda = rondaRepository.findById(rondaId)
            .orElseThrow(() -> new RuntimeException("Ronda nao encontrada"));

        ronda.setHoraSaida(LocalDateTime.now());
        ronda.setObservacoes(observacoes);
        ronda.setSituacaoLocal(situacaoLocal);
        ronda.setStatus(StatusRonda.REALIZADA);
        ronda.calcularDuracao();

        if (foto != null && !foto.isEmpty()) {
            ronda.setFoto(foto.getBytes());
            ronda.setFotoTipo(foto.getContentType());
        }

        return rondaRepository.save(ronda);
    }

    @Transactional
    public void cancelarRonda(Long rondaId, String motivo) {
        RondaEscolar ronda = rondaRepository.findById(rondaId)
            .orElseThrow(() -> new RuntimeException("Ronda nao encontrada"));

        ronda.setStatus(StatusRonda.CANCELADA);
        ronda.setObservacoes(motivo);
        rondaRepository.save(ronda);
    }

    @Transactional
    public void excluirRonda(Long id) {
        rondaRepository.deleteById(id);
    }

    public Optional<RondaEscolar> buscarUltimaRondaEscola(Long escolaId) {
        return rondaRepository.findUltimaRondaPorEscola(escolaId);
    }

    // ============================================
    // CRUD - OCORRENCIA ESCOLAR
    // ============================================

    public List<OcorrenciaEscolar> listarOcorrencias() {
        return ocorrenciaRepository.findAllByOrderByDataHoraDesc();
    }

    public Page<OcorrenciaEscolar> listarOcorrenciasPaginado(Pageable pageable) {
        return ocorrenciaRepository.findAllByOrderByDataHoraDesc(pageable);
    }

    public Page<OcorrenciaEscolar> buscarOcorrenciasComFiltros(TipoOcorrenciaEscolar tipo, Long escolaId,
                                                               String gravidade, LocalDateTime dataInicio,
                                                               LocalDateTime dataFim, Pageable pageable) {
        String tipoStr = tipo != null ? tipo.name() : null;
        return ocorrenciaRepository.buscarComFiltrosPaginado(tipoStr, escolaId, gravidade, dataInicio, dataFim, pageable);
    }

    public Optional<OcorrenciaEscolar> buscarOcorrenciaPorId(Long id) {
        return ocorrenciaRepository.findById(id);
    }

    public List<OcorrenciaEscolar> listarOcorrenciasPorRonda(Long rondaId) {
        return ocorrenciaRepository.findByRondaIdOrderByDataHoraAsc(rondaId);
    }

    public List<OcorrenciaEscolar> listarOcorrenciasPorEscola(Long escolaId) {
        return ocorrenciaRepository.findByEscolaId(escolaId);
    }

    public List<OcorrenciaEscolar> listarOcorrenciasGraves() {
        return ocorrenciaRepository.findGraves();
    }

    public List<OcorrenciaEscolar> listarOcorrenciasPendentesAcompanhamento() {
        return ocorrenciaRepository.findPendentesAcompanhamento();
    }

    @Transactional
    public OcorrenciaEscolar salvarOcorrencia(OcorrenciaEscolar ocorrencia) {
        if (ocorrencia.getDataHora() == null) {
            ocorrencia.setDataHora(LocalDateTime.now());
        }
        return ocorrenciaRepository.save(ocorrencia);
    }

    @Transactional
    public OcorrenciaEscolar registrarOcorrencia(Long rondaId, TipoOcorrenciaEscolar tipo,
                                                  String descricao, String providencias,
                                                  GravidadeOcorrencia gravidade, String envolvidos,
                                                  MultipartFile foto1, MultipartFile foto2) throws IOException {
        RondaEscolar ronda = rondaRepository.findById(rondaId)
            .orElseThrow(() -> new RuntimeException("Ronda nao encontrada"));

        OcorrenciaEscolar ocorrencia = new OcorrenciaEscolar();
        ocorrencia.setRonda(ronda);
        ocorrencia.setTipo(tipo);
        ocorrencia.setDataHora(LocalDateTime.now());
        ocorrencia.setDescricao(descricao);
        ocorrencia.setProvidencias(providencias);
        ocorrencia.setGravidade(gravidade);
        ocorrencia.setEnvolvidos(envolvidos);

        if (gravidade == GravidadeOcorrencia.GRAVE) {
            ocorrencia.setRequerAcompanhamento(true);
            ocorrencia.setAcompanhamentoConcluido(false);
        }

        if (foto1 != null && !foto1.isEmpty()) {
            ocorrencia.setFoto1(foto1.getBytes());
            ocorrencia.setFoto1Tipo(foto1.getContentType());
        }
        if (foto2 != null && !foto2.isEmpty()) {
            ocorrencia.setFoto2(foto2.getBytes());
            ocorrencia.setFoto2Tipo(foto2.getContentType());
        }

        return ocorrenciaRepository.save(ocorrencia);
    }

    @Transactional
    public void concluirAcompanhamento(Long ocorrenciaId, String observacoes) {
        OcorrenciaEscolar ocorrencia = ocorrenciaRepository.findById(ocorrenciaId)
            .orElseThrow(() -> new RuntimeException("Ocorrencia nao encontrada"));

        ocorrencia.setAcompanhamentoConcluido(true);
        ocorrencia.setObservacoesAcompanhamento(observacoes);
        ocorrenciaRepository.save(ocorrencia);
    }

    @Transactional
    public void excluirOcorrencia(Long id) {
        ocorrenciaRepository.deleteById(id);
    }

    // ============================================
    // ALERTAS E ESCOLAS SEM RONDA
    // ============================================

    public List<Escola> listarEscolasSemRondaRecente(int dias) {
        LocalDateTime dataLimite = LocalDateTime.now().minusDays(dias);
        return escolaRepository.findSemRondaDesde(dataLimite);
    }

    public List<Escola> listarEscolasSemNenhumaRonda() {
        return escolaRepository.findSemNenhumaRonda();
    }

    public List<Map<String, Object>> listarEscolasComUltimaRonda() {
        List<Object[]> resultado = escolaRepository.findEscolasComUltimaRonda();
        List<Map<String, Object>> lista = new ArrayList<>();

        for (Object[] row : resultado) {
            Map<String, Object> item = new HashMap<>();
            item.put("escola", row[0]);
            item.put("ultimaRonda", row[1]);
            lista.add(item);
        }

        return lista;
    }

    // ============================================
    // KPIs E ESTATISTICAS
    // ============================================

    public Map<String, Object> getKPIs() {
        Map<String, Object> kpis = new LinkedHashMap<>();

        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).with(LocalTime.MIN);
        LocalDateTime fimMes = LocalDateTime.now();
        LocalDateTime inicioSemana = LocalDateTime.now().minusDays(7);
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        LocalDateTime fimHoje = LocalDate.now().plusDays(1).atStartOfDay();

        // Escolas
        long escolasAtivas = escolaRepository.countByAtivaTrue();
        kpis.put("totalEscolas", escolasAtivas);
        kpis.put("escolasAtivas", escolasAtivas);
        kpis.put("escolasSemCoordenadas", escolaRepository.findSemCoordenadas().size());
        kpis.put("escolasPrioritarias", escolaRepository.countByAtivaTrueAndPrioridadeRonda(3));

        // Rondas
        long rondasMes = rondaRepository.countRealizadasPorPeriodo(inicioMes, fimMes);
        kpis.put("rondasHoje", rondaRepository.countRealizadasHoje(inicioHoje, fimHoje));
        kpis.put("rondasSemana", rondaRepository.countRealizadasPorPeriodo(inicioSemana, fimMes));
        kpis.put("rondasMes", rondasMes);
        kpis.put("escolasVisitadasMes", rondaRepository.countEscolasVisitadasPorPeriodo(inicioMes, fimMes));

        // Media de rondas por dia no mes
        int diasNoMes = LocalDate.now().getDayOfMonth();
        double mediaRondasDia = diasNoMes > 0 ? (double) rondasMes / diasNoMes : 0;
        kpis.put("mediaRondasDia", String.format("%.1f", mediaRondasDia));

        // Escolas sem ronda recente (7 dias)
        kpis.put("escolasSemRonda7Dias", listarEscolasSemRondaRecente(7).size());

        // Ocorrencias
        kpis.put("ocorrenciasHoje", ocorrenciaRepository.countHoje(inicioHoje, fimHoje));
        kpis.put("ocorrenciasMes", ocorrenciaRepository.countPorPeriodo(inicioMes, fimMes));
        kpis.put("ocorrenciasPendentes", ocorrenciaRepository.countByRequerAcompanhamentoTrueAndAcompanhamentoConcluidoFalse());

        // Media de duracao
        Double mediaDuracao = rondaRepository.mediaDuracaoMinutos();
        kpis.put("mediaDuracaoRonda", mediaDuracao != null ? String.format("%.0f min", mediaDuracao) : "-");

        return kpis;
    }

    public Map<TipoEscola, Long> getContagemPorTipoEscola() {
        List<Object[]> resultado = escolaRepository.countByTipo();
        Map<TipoEscola, Long> contagem = new LinkedHashMap<>();
        for (Object[] row : resultado) {
            contagem.put((TipoEscola) row[0], (Long) row[1]);
        }
        return contagem;
    }

    public Map<String, Long> getContagemPorBairro() {
        List<Object[]> resultado = escolaRepository.countByBairro();
        Map<String, Long> contagem = new LinkedHashMap<>();
        for (Object[] row : resultado) {
            contagem.put((String) row[0], (Long) row[1]);
        }
        return contagem;
    }

    public Map<TipoOcorrenciaEscolar, Long> getContagemOcorrenciasPorTipo() {
        List<Object[]> resultado = ocorrenciaRepository.countByTipoAgrupado();
        Map<TipoOcorrenciaEscolar, Long> contagem = new LinkedHashMap<>();
        for (Object[] row : resultado) {
            contagem.put((TipoOcorrenciaEscolar) row[0], (Long) row[1]);
        }
        return contagem;
    }

    public Map<LocalDate, Long> getRondasPorDia(int dias) {
        LocalDateTime inicio = LocalDateTime.now().minusDays(dias).with(LocalTime.MIN);
        LocalDateTime fim = LocalDateTime.now();

        List<Object[]> resultado = rondaRepository.countPorDia(inicio, fim);
        Map<LocalDate, Long> contagem = new LinkedHashMap<>();
        for (Object[] row : resultado) {
            contagem.put((LocalDate) row[0], (Long) row[1]);
        }
        return contagem;
    }

    public Map<String, Long> getRondasPorHora() {
        List<Object[]> resultado = rondaRepository.countPorHora();
        Map<String, Long> contagem = new LinkedHashMap<>();
        for (Object[] row : resultado) {
            contagem.put((String) row[0] + "h", (Long) row[1]);
        }
        return contagem;
    }

    // ============================================
    // DADOS PARA MAPA
    // ============================================

    public List<Map<String, Object>> getEscolasParaMapa() {
        List<Escola> escolas = escolaRepository.findComCoordenadas();
        List<Map<String, Object>> lista = new ArrayList<>();

        for (Escola escola : escolas) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", escola.getId());
            item.put("nome", escola.getNome());
            item.put("tipo", escola.getTipo().getDescricao());
            item.put("endereco", escola.getEndereco());
            item.put("latitude", escola.getLatitude());
            item.put("longitude", escola.getLongitude());
            item.put("prioridade", escola.getPrioridadeRonda());

            // Buscar ultima ronda
            Optional<RondaEscolar> ultimaRonda = buscarUltimaRondaEscola(escola.getId());
            if (ultimaRonda.isPresent()) {
                item.put("ultimaRonda", ultimaRonda.get().getDataHoraFormatada());
                item.put("temRondaRecente", ultimaRonda.get().getDataHora()
                    .isAfter(LocalDateTime.now().minusDays(7)));
            } else {
                item.put("ultimaRonda", "Nunca visitada");
                item.put("temRondaRecente", false);
            }

            lista.add(item);
        }

        return lista;
    }

    public List<Map<String, Object>> getRondasParaMapa(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.plusDays(1).atStartOfDay();
        List<RondaEscolar> rondas = rondaRepository.findByData(inicio, fim);
        List<Map<String, Object>> lista = new ArrayList<>();

        for (RondaEscolar ronda : rondas) {
            if (ronda.temCoordenadas()) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", ronda.getId());
                item.put("escola", ronda.getEscola().getNome());
                item.put("gcm", ronda.getGcm().getNome());
                item.put("hora", ronda.getHoraFormatada());
                item.put("status", ronda.getStatus().getDescricao());
                item.put("latitude", ronda.getLatitudeCheckin());
                item.put("longitude", ronda.getLongitudeCheckin());
                item.put("temOcorrencia", ronda.temOcorrencias());
                lista.add(item);
            }
        }

        return lista;
    }

    // ============================================
    // AUXILIARES
    // ============================================

    public List<TipoEscola> getTiposEscola() {
        return Arrays.asList(TipoEscola.values());
    }

    public List<TipoOcorrenciaEscolar> getTiposOcorrencia() {
        return Arrays.asList(TipoOcorrenciaEscolar.values());
    }

    public List<StatusRonda> getStatusRonda() {
        return Arrays.asList(StatusRonda.values());
    }

    public List<GravidadeOcorrencia> getGravidades() {
        return Arrays.asList(GravidadeOcorrencia.values());
    }

    public List<Integer> getPrioridades() {
        return Arrays.asList(1, 2, 3);
    }

    // ============================================
    // METODOS PARA RELATORIOS
    // ============================================

    public List<Escola> listarTodasEscolas() {
        return escolaRepository.findAllByOrderByNomeAsc();
    }

    public List<RondaEscolar> listarTodasRondas() {
        return rondaRepository.findAllByOrderByDataHoraDesc();
    }

    public List<OcorrenciaEscolar> listarTodasOcorrencias() {
        return ocorrenciaRepository.findAllByOrderByDataHoraDesc();
    }

    public Map<String, Object> gerarRelatorioMensal(int mes, int ano) {
        Map<String, Object> relatorio = new LinkedHashMap<>();

        LocalDateTime inicioMes = LocalDateTime.of(ano, mes, 1, 0, 0);
        LocalDateTime fimMes = inicioMes.plusMonths(1);

        // KPIs do mes
        long totalRondas = rondaRepository.countRealizadasPorPeriodo(inicioMes, fimMes);
        long totalOcorrencias = ocorrenciaRepository.countPorPeriodo(inicioMes, fimMes);
        long escolasVisitadas = rondaRepository.countEscolasVisitadasPorPeriodo(inicioMes, fimMes);
        long totalEscolas = escolaRepository.countByAtivaTrue();

        relatorio.put("mes", mes);
        relatorio.put("ano", ano);
        relatorio.put("totalRondas", totalRondas);
        relatorio.put("totalOcorrencias", totalOcorrencias);
        relatorio.put("escolasVisitadas", escolasVisitadas);
        relatorio.put("totalEscolas", totalEscolas);
        relatorio.put("percentualCobertura", totalEscolas > 0 ?
                String.format("%.1f%%", (escolasVisitadas * 100.0 / totalEscolas)) : "0%");

        // Media de rondas por dia
        int diasNoMes = inicioMes.toLocalDate().lengthOfMonth();
        relatorio.put("mediaRondasPorDia", String.format("%.1f", totalRondas * 1.0 / diasNoMes));

        // Rondas por status
        Map<String, Long> rondasPorStatus = new LinkedHashMap<>();
        for (StatusRonda status : StatusRonda.values()) {
            long count = rondaRepository.findAllByOrderByDataHoraDesc().stream()
                    .filter(r -> r.getDataHora().isAfter(inicioMes) && r.getDataHora().isBefore(fimMes))
                    .filter(r -> status.equals(r.getStatus()))
                    .count();
            rondasPorStatus.put(status.getDescricao(), count);
        }
        relatorio.put("rondasPorStatus", rondasPorStatus);

        // Ocorrencias por tipo
        Map<String, Long> ocorrenciasPorTipo = new LinkedHashMap<>();
        for (TipoOcorrenciaEscolar tipo : TipoOcorrenciaEscolar.values()) {
            long count = ocorrenciaRepository.findAllByOrderByDataHoraDesc().stream()
                    .filter(o -> o.getDataHora().isAfter(inicioMes) && o.getDataHora().isBefore(fimMes))
                    .filter(o -> tipo.equals(o.getTipo()))
                    .count();
            if (count > 0) {
                ocorrenciasPorTipo.put(tipo.getDescricao(), count);
            }
        }
        relatorio.put("ocorrenciasPorTipo", ocorrenciasPorTipo);

        // Ocorrencias por gravidade
        Map<String, Long> ocorrenciasPorGravidade = new LinkedHashMap<>();
        for (GravidadeOcorrencia gravidade : GravidadeOcorrencia.values()) {
            long count = ocorrenciaRepository.findAllByOrderByDataHoraDesc().stream()
                    .filter(o -> o.getDataHora().isAfter(inicioMes) && o.getDataHora().isBefore(fimMes))
                    .filter(o -> gravidade.equals(o.getGravidade()))
                    .count();
            if (count > 0) {
                ocorrenciasPorGravidade.put(gravidade.getDescricao(), count);
            }
        }
        relatorio.put("ocorrenciasPorGravidade", ocorrenciasPorGravidade);

        // Escolas mais visitadas
        List<Map<String, Object>> escolasMaisVisitadas = new ArrayList<>();
        Map<Long, Long> contagemPorEscola = rondaRepository.findAllByOrderByDataHoraDesc().stream()
                .filter(r -> r.getDataHora().isAfter(inicioMes) && r.getDataHora().isBefore(fimMes))
                .filter(r -> r.getEscola() != null)
                .collect(Collectors.groupingBy(r -> r.getEscola().getId(), Collectors.counting()));

        contagemPorEscola.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> {
                    Escola escola = escolaRepository.findById(e.getKey()).orElse(null);
                    if (escola != null) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("nome", escola.getNome());
                        item.put("tipo", escola.getTipo().getDescricao());
                        item.put("quantidade", e.getValue());
                        escolasMaisVisitadas.add(item);
                    }
                });
        relatorio.put("escolasMaisVisitadas", escolasMaisVisitadas);

        // Escolas sem ronda no periodo
        List<Escola> escolasSemRonda = escolaRepository.findByAtivaTrueOrderByNomeAsc().stream()
                .filter(e -> !contagemPorEscola.containsKey(e.getId()))
                .limit(20)
                .toList();
        relatorio.put("escolasSemRonda", escolasSemRonda.size());

        return relatorio;
    }

    private void validarGeofenceRonda(RondaEscolar ronda) {
        if (ronda == null || ronda.getStatus() != StatusRonda.REALIZADA || ronda.getEscola() == null) {
            return;
        }

        Escola escola = ronda.getEscola();
        if (!escola.temCoordenadas()) {
            return;
        }

        if (!ronda.temCoordenadas()) {
            throw new BusinessException("GPS obrigatorio para finalizar ronda em escola com coordenadas.");
        }

        double distancia = ronda.getDistanciaEscola() != null ? ronda.getDistanciaEscola() : Double.MAX_VALUE;
        int raioConfigurado = escola.getRaioValidacaoMetros() != null ? escola.getRaioValidacaoMetros() : (int) DISTANCIA_MAXIMA_METROS;
        double distanciaMaxima = Math.min(raioConfigurado, DISTANCIA_MAXIMA_METROS);

        if (distancia > distanciaMaxima) {
            throw new BusinessException(String.format(
                "Check-in fora da geofence: distancia %.0fm (maximo permitido: %.0fm).",
                distancia, distanciaMaxima
            ));
        }

        if (distancia > DISTANCIA_SEM_JUSTIFICATIVA_METROS && isBlank(ronda.getObservacoes())) {
            throw new BusinessException(
                "Check-in entre 101m e 250m exige justificativa em observacoes."
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
