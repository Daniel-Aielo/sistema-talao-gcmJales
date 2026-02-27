package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Talao;
import com.demo.MVPGCM.model.TalaoHistorico;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.model.StatusTalao;
import com.demo.MVPGCM.model.ClassificacaoTalao;
import com.demo.MVPGCM.model.TipoResultado;
import com.demo.MVPGCM.repository.TalaoRepository;
import com.demo.MVPGCM.repository.TalaoHistoricoRepository;
import com.demo.MVPGCM.repository.NaturezaRepository;
import com.demo.MVPGCM.repository.ViaturaRepository;
import com.demo.MVPGCM.repository.GcmRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class TalaoService {

    private final TalaoRepository talaoRepository;
    private final TalaoHistoricoRepository historicoRepository;
    private final NaturezaRepository naturezaRepository;
    private final ViaturaRepository viaturaRepository;
    private final GcmRepository gcmRepository;

    public List<Talao> listarTodos() {
        return talaoRepository.findAllByOrderByDataHoraAberturaDesc();
    }

    @Transactional
    public Talao salvar(Talao talao) {
        return talaoRepository.save(talao);
    }

    public List<Talao> listarAbertos() {
        // Usa FETCH JOIN para evitar N+1 queries
        return talaoRepository.findByStatusWithRelations(StatusTalao.ABERTO);
    }

    public List<Talao> listarFechados() {
        // Usa FETCH JOIN para evitar N+1 queries
        return talaoRepository.findByStatusWithRelations(StatusTalao.FECHADO);
    }

    public Optional<Talao> buscarPorId(Long id) {
        return talaoRepository.findById(id);
    }

    @Transactional
    public Talao abrir(Talao talao) {
        talao.setNumero(gerarNumero());
        talao.setDataHoraAbertura(LocalDateTime.now());
        talao.setStatus(StatusTalao.ABERTO);
        Talao salvo = talaoRepository.save(talao);

        // Registrar historico
        registrarHistorico(salvo, salvo.getOperador(), "CRIACAO",
            "Talao criado - Natureza: " + salvo.getNatureza().getDescricao() +
            ", Local: " + salvo.getLocal() +
            ", Viatura: " + salvo.getViatura().getPrefixo());

        return salvo;
    }

    @Transactional
    public Talao fechar(Long id, Integer kmFinal, String observacoes) {
        Talao talao = talaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Talão não encontrado"));

        talao.setStatus(StatusTalao.FECHADO);
        talao.setDataHoraFechamento(LocalDateTime.now());
        talao.setKmFinal(kmFinal);
        talao.setObservacoes(observacoes);

        Talao salvo = talaoRepository.save(talao);

        // Atualizar KM da viatura automaticamente
        if (talao.getViatura() != null && kmFinal != null) {
            var viatura = talao.getViatura();
            viatura.setKmAtual(kmFinal);
            viaturaRepository.save(viatura);
        }

        return salvo;
    }

    @Transactional
    public Talao reabrir(Long id, String justificativa, Usuario usuarioLogado) {
        Talao talao = talaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Talao nao encontrado"));

        if (talao.getStatus() != StatusTalao.FECHADO) {
            throw new com.demo.MVPGCM.exception.BusinessException("Apenas taloes fechados podem ser reabertos");
        }

        talao.setStatus(StatusTalao.ABERTO);
        // Limpar dados de fechamento para nova edição
        talao.setDataHoraFechamento(null);
        talao.setKmFinal(null);

        Talao salvo = talaoRepository.save(talao);

        // Registrar no histórico
        registrarHistorico(salvo, usuarioLogado,
            "REABERTURA", "Talao reaberto - Justificativa: " + justificativa);

        return salvo;
    }

    /**
     * Exclui um talão e todos os dados relacionados (guarnicao, envolvidos, anexos, historico)
     * Apenas ADMIN pode excluir talões
     */
    @Transactional
    public void excluir(Long id) {
        Talao talao = talaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Talao nao encontrado"));

        // Deletar historico primeiro (devido a FK)
        historicoRepository.deleteByTalaoId(id);

        // Deletar talao (cascata deve remover guarnicao, envolvidos, anexos, vinculos)
        talaoRepository.delete(talao);
    }

    /**
     * Gera numero sequencial do talao no formato DD/MM/YYYY-NNN
     * Usa LOCK PESSIMISTA para evitar race condition em alta concorrencia
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    protected String gerarNumero() {
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(LocalTime.MAX);

        // Usa query com LOCK para garantir atomicidade
        long taloesHoje = talaoRepository.countByDataHoraAberturaBetweenComLock(inicioDia, fimDia);
        long sequencial = taloesHoje + 1;

        String dataFormatada = hoje.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String numero = String.format("%s-%03d", dataFormatada, sequencial);

        log.debug("Numero de talao gerado: {} (sequencial {} do dia)", numero, sequencial);
        return numero;
    }

    public List<Talao> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return talaoRepository.findByDataHoraAberturaBetween(inicio, fim);
    }

    // === ESTATISTICAS ===

    public long contarTotalAbertos() {
        return talaoRepository.countByStatus(StatusTalao.ABERTO);
    }

    public long contarHoje() {
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        return talaoRepository.countByDataHoraAberturaAfter(inicioHoje);
    }

    public long contarFechadosHoje() {
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        return talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioHoje);
    }

    public long contarSemana() {
        LocalDateTime inicioSemana = LocalDate.now().minusDays(7).atStartOfDay();
        return talaoRepository.countByDataHoraAberturaAfter(inicioSemana);
    }

    public long contarFechadosSemana() {
        LocalDateTime inicioSemana = LocalDate.now().minusDays(7).atStartOfDay();
        return talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioSemana);
    }

    public long contarMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return talaoRepository.countByDataHoraAberturaAfter(inicioMes);
    }

    public long contarFechadosMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioMes);
    }

    public long contarTotal() {
        return talaoRepository.count();
    }

    public Map<String, Long> topNaturezasMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> resultados = talaoRepository.countByNaturezaAfter(inicioMes);
        Map<String, Long> mapa = new LinkedHashMap<>();
        int count = 0;
        for (Object[] r : resultados) {
            if (count++ >= 5) break;
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    public Map<String, Long> topViaturasMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> resultados = talaoRepository.countByViaturaAfter(inicioMes);
        Map<String, Long> mapa = new LinkedHashMap<>();
        int count = 0;
        for (Object[] r : resultados) {
            if (count++ >= 5) break;
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    public Map<String, Long> topGcmsMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> resultados = talaoRepository.countByGcmAfter(inicioMes);
        Map<String, Long> mapa = new LinkedHashMap<>();
        int count = 0;
        for (Object[] r : resultados) {
            if (count++ >= 5) break;
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    public List<Talao> ultimosFechados() {
        return talaoRepository.findTop10ByStatusOrderByDataHoraFechamentoDesc(StatusTalao.FECHADO);
    }

    public List<Talao> buscarComFiltros(Long operadorId, LocalDateTime inicio, LocalDateTime fim) {
        // Se nenhum filtro, retorna todos
        if (operadorId == null && inicio == null && fim == null) {
            return talaoRepository.findAllByOrderByDataHoraAberturaDesc();
        }

        // Definir valores padrão para datas
        LocalDateTime dataInicio = inicio != null ? inicio : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime dataFim = fim != null ? fim : LocalDateTime.now().plusDays(1);

        if (operadorId != null) {
            return talaoRepository.findByOperadorIdAndDataHoraAberturaBetweenOrderByDataHoraAberturaDesc(
                    operadorId, dataInicio, dataFim);
        } else {
            return talaoRepository.findByDataHoraAberturaBetweenOrderByDataHoraAberturaDesc(
                    dataInicio, dataFim);
        }
    }

    public List<Talao> buscarPorOperador(Long operadorId) {
        return talaoRepository.findByOperadorIdOrderByDataHoraAberturaDesc(operadorId);
    }

    public List<Talao> buscarFechadosPorOperador(Long operadorId) {
        return talaoRepository.findByOperadorIdAndStatusOrderByDataHoraAberturaDesc(operadorId, StatusTalao.FECHADO);
    }

    @Transactional
    public Talao atualizar(Long id, Long naturezaId, Long viaturaId, Long gcmId,
                           Integer kmInicial, String local, String observacoes,
                           String narrativa, String encaminhamento, Usuario usuarioLogado) {
        Talao talao = talaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Talao nao encontrado"));

        if (talao.getStatus() != StatusTalao.ABERTO) {
            throw new com.demo.MVPGCM.exception.BusinessException("Apenas taloes abertos podem ser editados");
        }

        // Capturar valores antigos para historico
        StringBuilder alteracoes = new StringBuilder();
        if (!talao.getNatureza().getId().equals(naturezaId)) {
            alteracoes.append("Natureza: ").append(talao.getNatureza().getDescricao()).append(" -> ");
        }
        if (!talao.getViatura().getId().equals(viaturaId)) {
            alteracoes.append("Viatura: ").append(talao.getViatura().getPrefixo()).append(" -> ");
        }
        if (!talao.getGcmSolicitante().getId().equals(gcmId)) {
            alteracoes.append("GCM: ").append(talao.getGcmSolicitante().getNome()).append(" -> ");
        }
        if (!talao.getKmInicial().equals(kmInicial)) {
            alteracoes.append("KM Inicial: ").append(talao.getKmInicial()).append(" -> ").append(kmInicial).append("; ");
        }
        if (!talao.getLocal().equals(local)) {
            alteracoes.append("Local alterado; ");
        }
        // Verificar se observacoes mudaram
        String obsAntigas = talao.getObservacoes() != null ? talao.getObservacoes() : "";
        String obsNovas = observacoes != null ? observacoes : "";
        if (!obsAntigas.equals(obsNovas)) {
            alteracoes.append("Observacoes atualizadas; ");
        }

        talao.setNatureza(naturezaRepository.findById(naturezaId)
            .orElseThrow(() -> new com.demo.MVPGCM.exception.ResourceNotFoundException("Natureza", naturezaId)));
        talao.setViatura(viaturaRepository.findById(viaturaId)
            .orElseThrow(() -> new com.demo.MVPGCM.exception.ResourceNotFoundException("Viatura", viaturaId)));
        talao.setGcmSolicitante(gcmRepository.findById(gcmId)
            .orElseThrow(() -> new com.demo.MVPGCM.exception.ResourceNotFoundException("GCM", gcmId)));
        talao.setKmInicial(kmInicial);
        talao.setLocal(local);
        talao.setObservacoes(observacoes);
        talao.setNarrativa(narrativa);
        talao.setEncaminhamento(encaminhamento);

        Talao salvo = talaoRepository.save(talao);

        // Registrar historico
        if (alteracoes.length() > 0) {
            registrarHistorico(salvo, usuarioLogado != null ? usuarioLogado : salvo.getOperador(),
                "EDICAO", alteracoes.toString());
        }

        return salvo;
    }

    // Manter metodos antigos para compatibilidade
    public Talao atualizar(Long id, Long naturezaId, Long viaturaId, Long gcmId,
                           Integer kmInicial, String local, String observacoes, Usuario usuarioLogado) {
        return atualizar(id, naturezaId, viaturaId, gcmId, kmInicial, local, observacoes, null, null, usuarioLogado);
    }

    public Talao atualizar(Long id, Long naturezaId, Long viaturaId, Long gcmId,
                           Integer kmInicial, String local, Usuario usuarioLogado) {
        return atualizar(id, naturezaId, viaturaId, gcmId, kmInicial, local, null, null, null, usuarioLogado);
    }

    public Talao atualizar(Long id, Long naturezaId, Long viaturaId, Long gcmId,
                           Integer kmInicial, String local) {
        return atualizar(id, naturezaId, viaturaId, gcmId, kmInicial, local, null, null, null, null);
    }

    // === GRAFICOS DASHBOARD ===

    public Map<String, Long> atendimentosPorHora() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        // Inicializa todas as horas com 0
        for (int i = 0; i < 24; i++) {
            resultado.put(String.format("%02dh", i), 0L);
        }

        // Busca dados do mês atual
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> dados = talaoRepository.countByHoraAfter(inicioMes);

        for (Object[] d : dados) {
            int hora = ((Number) d[0]).intValue();
            Long count = ((Number) d[1]).longValue();
            resultado.put(String.format("%02dh", hora), count);
        }
        return resultado;
    }

    public long contarMesAnterior() {
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioMesAnterior = hoje.minusMonths(1).withDayOfMonth(1).atStartOfDay();
        LocalDateTime fimMesAnterior = hoje.withDayOfMonth(1).atStartOfDay().minusSeconds(1);
        return talaoRepository.countByDataHoraAberturaBetween(inicioMesAnterior, fimMesAnterior);
    }

    public int calcularVariacaoMes() {
        long mesAtual = contarMes();
        long mesAnterior = contarMesAnterior();
        if (mesAnterior == 0) return mesAtual > 0 ? 100 : 0;
        return (int) (((mesAtual - mesAnterior) * 100) / mesAnterior);
    }

    public List<Talao> ultimosTaloes() {
        return talaoRepository.findTop5ByOrderByDataHoraAberturaDesc();
    }

    public Map<String, Long> atendimentosUltimos7Dias() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        LocalDate hoje = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            LocalDate data = hoje.minusDays(i);
            LocalDateTime inicio = data.atStartOfDay();
            LocalDateTime fim = data.atTime(LocalTime.MAX);

            long total = talaoRepository.countByDataHoraAberturaBetween(inicio, fim);
            String label = data.format(DateTimeFormatter.ofPattern("dd/MM"));
            resultado.put(label, total);
        }
        return resultado;
    }

    public Map<String, Long> atendimentosPorDiaSemana() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        String[] dias = {"Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb"};

        // Inicializa com zero
        for (String dia : dias) {
            resultado.put(dia, 0L);
        }

        // Busca dados do mês atual
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        List<Object[]> dados = talaoRepository.countByDiaSemanaAfter(inicioMes);

        for (Object[] d : dados) {
            int diaSemana = ((Number) d[0]).intValue();
            Long count = ((Number) d[1]).longValue();
            // PostgreSQL EXTRACT(DOW): 0=Dom, 1=Seg, ..., 6=Sáb
            if (diaSemana >= 0 && diaSemana <= 6) {
                resultado.put(dias[diaSemana], count);
            }
        }
        return resultado;
    }

    // === RELATORIOS DIARIOS ===

    public List<Map<String, Object>> listarDiasComTaloes(int dias) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        LocalDate hoje = LocalDate.now();

        for (int i = 0; i < dias; i++) {
            LocalDate data = hoje.minusDays(i);
            LocalDateTime inicio = data.atStartOfDay();
            LocalDateTime fim = data.atTime(LocalTime.MAX);

            long total = talaoRepository.countByDataHoraAberturaBetween(inicio, fim);
            if (total > 0) {
                Map<String, Object> dia = new LinkedHashMap<>();
                dia.put("data", data);
                dia.put("dataFormatada", data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                dia.put("diaSemana", getDiaSemana(data));
                dia.put("total", total);
                dia.put("abertos", talaoRepository.countByStatusAndDataHoraAberturaBetween(StatusTalao.ABERTO, inicio, fim));
                dia.put("fechados", talaoRepository.countByStatusAndDataHoraAberturaBetween(StatusTalao.FECHADO, inicio, fim));
                resultado.add(dia);
            }
        }
        return resultado;
    }

    private String getDiaSemana(LocalDate data) {
        String[] dias = {"", "Domingo", "Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado"};
        return dias[data.getDayOfWeek().getValue() % 7 + 1];
    }

    public List<Talao> buscarPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(LocalTime.MAX);
        return talaoRepository.findByDataHoraAberturaBetweenOrderByDataHoraAberturaDesc(inicio, fim);
    }

    public long contarPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(LocalTime.MAX);
        return talaoRepository.countByDataHoraAberturaBetween(inicio, fim);
    }

    public long contarAbertosPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(LocalTime.MAX);
        return talaoRepository.countByStatusAndDataHoraAberturaBetween(StatusTalao.ABERTO, inicio, fim);
    }

    public long contarFechadosPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(LocalTime.MAX);
        return talaoRepository.countByStatusAndDataHoraAberturaBetween(StatusTalao.FECHADO, inicio, fim);
    }

    public Map<String, Long> contarPorNaturezaData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(LocalTime.MAX);
        List<Object[]> resultados = talaoRepository.countByNaturezaBetween(inicio, fim);
        Map<String, Long> mapa = new LinkedHashMap<>();
        for (Object[] r : resultados) {
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    public Map<String, Long> contarPorViaturaData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(LocalTime.MAX);
        List<Object[]> resultados = talaoRepository.countByViaturaBetween(inicio, fim);
        Map<String, Long> mapa = new LinkedHashMap<>();
        for (Object[] r : resultados) {
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    public Map<String, Long> contarPorGcmData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(LocalTime.MAX);
        List<Object[]> resultados = talaoRepository.countByGcmBetween(inicio, fim);
        Map<String, Long> mapa = new LinkedHashMap<>();
        for (Object[] r : resultados) {
            mapa.put((String) r[0], (Long) r[1]);
        }
        return mapa;
    }

    // === ESTATÍSTICAS DETALHADAS POR DIA ===

    /**
     * Calcula KM rodados em um dia específico
     */
    public long calcularKmRodadosPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.atTime(LocalTime.MAX);
        Long km = talaoRepository.calcularKmRodadosPeriodo(inicio, fim);
        return km != null ? km : 0L;
    }

    /**
     * Calcula tempo médio de atendimento em um dia específico (em minutos)
     */
    public Map<String, Object> calcularTempoMedioPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        Map<String, Object> resultado = new LinkedHashMap<>();
        Double mediaMinutos = talaoRepository.calcularMediaTempoAtendimento(inicio);

        if (mediaMinutos != null && mediaMinutos > 0) {
            int horas = (int) (mediaMinutos / 60);
            int minutos = (int) (mediaMinutos % 60);
            resultado.put("minutos", mediaMinutos.intValue());
            resultado.put("formatado", horas > 0 ? horas + "h " + minutos + "min" : minutos + " min");
        } else {
            resultado.put("minutos", 0);
            resultado.put("formatado", "-");
        }
        return resultado;
    }

    /**
     * Retorna distribuição por turno em um dia específico
     */
    public Map<String, Long> contarPorTurnoData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        Map<String, Long> resultado = new LinkedHashMap<>();
        resultado.put("Manhã (6h-12h)", 0L);
        resultado.put("Tarde (12h-18h)", 0L);
        resultado.put("Noite (18h-6h)", 0L);

        List<Object[]> dados = talaoRepository.countByTurnoAfter(inicio);
        for (Object[] d : dados) {
            String turno = (String) d[0];
            Long count = ((Number) d[1]).longValue();
            switch (turno) {
                case "MANHA": resultado.put("Manhã (6h-12h)", count); break;
                case "TARDE": resultado.put("Tarde (12h-18h)", count); break;
                case "NOITE": resultado.put("Noite (18h-6h)", count); break;
            }
        }
        return resultado;
    }

    /**
     * Retorna distribuição por hora em um dia específico
     */
    public Map<String, Long> contarPorHoraData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        Map<String, Long> resultado = new LinkedHashMap<>();

        // Inicializa todas as horas com 0
        for (int i = 0; i < 24; i++) {
            resultado.put(String.format("%02d:00", i), 0L);
        }

        List<Object[]> dados = talaoRepository.countByHoraAfter(inicio);
        for (Object[] d : dados) {
            int hora = ((Number) d[0]).intValue();
            Long count = ((Number) d[1]).longValue();
            resultado.put(String.format("%02d:00", hora), count);
        }
        return resultado;
    }

    /**
     * Retorna a hora de pico de um dia específico
     */
    public Map<String, Object> calcularHoraPicoPorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        Map<String, Object> resultado = new LinkedHashMap<>();

        List<Object[]> horaPico = talaoRepository.horaPico(inicio);
        if (!horaPico.isEmpty()) {
            int hora = ((Number) horaPico.get(0)[0]).intValue();
            resultado.put("hora", String.format("%02d:00-%02d:00", hora, (hora + 1) % 24));
            resultado.put("quantidade", ((Number) horaPico.get(0)[1]).longValue());
        } else {
            resultado.put("hora", "-");
            resultado.put("quantidade", 0L);
        }
        return resultado;
    }

    /**
     * Retorna a natureza mais frequente de um dia específico
     */
    public String naturezaMaisFrequentePorData(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        List<String> naturezas = talaoRepository.naturezaMaisFrequente(inicio);
        return naturezas.isEmpty() ? "-" : naturezas.get(0);
    }

    /**
     * Verifica se existe dia anterior com talões
     */
    public LocalDate buscarDiaAnteriorComTaloes(LocalDate data) {
        for (int i = 1; i <= 30; i++) {
            LocalDate dataAnterior = data.minusDays(i);
            if (contarPorData(dataAnterior) > 0) {
                return dataAnterior;
            }
        }
        return null;
    }

    /**
     * Verifica se existe dia posterior com talões
     */
    public LocalDate buscarDiaPosteriorComTaloes(LocalDate data) {
        LocalDate hoje = LocalDate.now();
        for (int i = 1; i <= 30; i++) {
            LocalDate dataPosterior = data.plusDays(i);
            if (dataPosterior.isAfter(hoje)) {
                return null;
            }
            if (contarPorData(dataPosterior) > 0) {
                return dataPosterior;
            }
        }
        return null;
    }

    /**
     * Retorna estatísticas completas de um dia para o dashboard
     */
    public Map<String, Object> getEstatisticasDia(LocalDate data) {
        Map<String, Object> stats = new LinkedHashMap<>();

        // Contagens básicas
        stats.put("total", contarPorData(data));
        stats.put("abertos", contarAbertosPorData(data));
        stats.put("fechados", contarFechadosPorData(data));

        // KM rodados
        stats.put("kmRodados", calcularKmRodadosPorData(data));

        // Tempo médio
        stats.put("tempoMedio", calcularTempoMedioPorData(data));

        // Hora de pico
        stats.put("horaPico", calcularHoraPicoPorData(data));

        // Natureza mais frequente
        stats.put("naturezaMaisFrequente", naturezaMaisFrequentePorData(data));

        // Distribuições
        stats.put("porNatureza", contarPorNaturezaData(data));
        stats.put("porViatura", contarPorViaturaData(data));
        stats.put("porGcm", contarPorGcmData(data));
        stats.put("porTurno", contarPorTurnoData(data));
        stats.put("porHora", contarPorHoraData(data));

        // Navegação
        stats.put("diaAnterior", buscarDiaAnteriorComTaloes(data));
        stats.put("diaPosterior", buscarDiaPosteriorComTaloes(data));

        // Talões do dia
        stats.put("taloes", buscarPorData(data));

        return stats;
    }

    // === PAGINAÇÃO E FILTROS ===

    public Page<Talao> listarFechadosPaginado(Pageable pageable) {
        return talaoRepository.findByStatusOrderByDataHoraAberturaDesc(StatusTalao.FECHADO, pageable);
    }

    public Page<Talao> listarFechadosPorOperadorPaginado(Long operadorId, Pageable pageable) {
        return talaoRepository.findByOperadorIdAndStatusOrderByDataHoraAberturaDesc(operadorId, StatusTalao.FECHADO, pageable);
    }

    public Page<Talao> buscarComFiltrosPaginado(Long operadorId, Long naturezaId, Long viaturaId,
                                                  LocalDate dataInicio, LocalDate dataFim, Pageable pageable) {
        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : LocalDate.of(2000, 1, 1).atStartOfDay();
        LocalDateTime fim = dataFim != null ? dataFim.atTime(LocalTime.MAX) : LocalDateTime.now().plusDays(1);

        // Abordagem de duas queries para evitar N+1 com paginacao:
        // 1. Busca IDs paginados
        Page<Long> idsPage = talaoRepository.findIdsComFiltros(
            StatusTalao.FECHADO, operadorId, naturezaId, viaturaId, inicio, fim, pageable);

        if (idsPage.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        // 2. Busca entidades completas com FETCH JOIN usando os IDs
        List<Talao> taloes = talaoRepository.findByIdsWithRelations(idsPage.getContent());

        return new PageImpl<>(taloes, pageable, idsPage.getTotalElements());
    }

    public List<Talao> buscarPorNumero(String numero) {
        return talaoRepository.findByNumeroContainingIgnoreCase(numero);
    }

    // === BUSCA AVANÇADA ===

    public List<Talao> buscarAvancada(String texto, String tipoFiltro, Long gcmId) {
        if (texto == null || texto.trim().isEmpty()) {
            if ("guarnicao".equals(tipoFiltro) && gcmId != null) {
                return talaoRepository.buscarPorGcmGuarnicao(gcmId);
            }
            return new ArrayList<>();
        }

        String textoTrim = texto.trim();

        switch (tipoFiltro != null ? tipoFiltro : "geral") {
            case "narrativa":
                return talaoRepository.buscarPorNarrativa(textoTrim);
            case "envolvido":
                return talaoRepository.buscarPorEnvolvido(textoTrim);
            case "guarnicao":
                if (gcmId != null) {
                    return talaoRepository.buscarPorGcmGuarnicao(gcmId);
                }
                return new ArrayList<>();
            default:
                return talaoRepository.buscarGeral(textoTrim);
        }
    }

    // === KPIs ===

    public Map<String, Object> calcularKPIs() {
        Map<String, Object> kpis = new LinkedHashMap<>();
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        // Total do mês
        kpis.put("totalMes", contarMes());

        // Média de tempo de atendimento (em minutos)
        Double mediaMinutos = talaoRepository.calcularMediaTempoAtendimento(inicioMes);
        if (mediaMinutos != null) {
            int horas = (int) (mediaMinutos / 60);
            int minutos = (int) (mediaMinutos % 60);
            kpis.put("mediaTempoAtendimento", horas > 0 ? horas + "h " + minutos + "min" : minutos + "min");
            kpis.put("mediaTempoMinutos", mediaMinutos.intValue());
        } else {
            kpis.put("mediaTempoAtendimento", "-");
            kpis.put("mediaTempoMinutos", 0);
        }

        // Natureza mais frequente
        List<String> naturezas = talaoRepository.naturezaMaisFrequente(inicioMes);
        kpis.put("naturezaMaisFrequente", naturezas.isEmpty() ? "-" : naturezas.get(0));

        // Total KM rodados
        Long totalKm = talaoRepository.calcularTotalKmRodados(inicioMes);
        kpis.put("totalKmRodados", totalKm != null ? totalKm : 0L);

        // Total abertos agora
        kpis.put("totalAbertos", contarTotalAbertos());

        return kpis;
    }

    // === VALIDAÇÃO KM ===

    private static final int KM_MAXIMO_POR_TALAO = 500; // km máximo razoável por atendimento

    public String validarKm(Integer kmInicial, Integer kmFinal) {
        if (kmInicial == null || kmFinal == null) {
            return null;
        }
        if (kmFinal < kmInicial) {
            return "KM Final não pode ser menor que KM Inicial";
        }
        int diferenca = kmFinal - kmInicial;
        if (diferenca > KM_MAXIMO_POR_TALAO) {
            return "Diferença de KM muito alta (" + diferenca + " km). Verifique os valores.";
        }
        return null;
    }

    public Talao fecharComValidacao(Long id, Integer kmFinal, String observacoes) {
        return fecharComValidacao(id, kmFinal, null, null, observacoes, null);
    }

    public Talao fecharComValidacao(Long id, Integer kmFinal, ClassificacaoTalao classificacao, TipoResultado tipoResultado, String observacoes) {
        return fecharComValidacao(id, kmFinal, classificacao, tipoResultado, observacoes, null);
    }

    @Transactional
    public Talao fecharComValidacao(Long id, Integer kmFinal, ClassificacaoTalao classificacao, TipoResultado tipoResultado, String observacoes, Usuario usuarioLogado) {
        Talao talao = talaoRepository.findById(id)
            .orElseThrow(() -> new com.demo.MVPGCM.exception.ResourceNotFoundException("Talao", id));

        String erroKm = validarKm(talao.getKmInicial(), kmFinal);
        if (erroKm != null) {
            throw new com.demo.MVPGCM.exception.ValidationException("kmFinal", erroKm);
        }

        talao.setStatus(StatusTalao.FECHADO);
        talao.setDataHoraFechamento(LocalDateTime.now());
        talao.setKmFinal(kmFinal);
        talao.setClassificacao(classificacao);
        talao.setTipoResultado(tipoResultado);
        talao.setObservacoes(observacoes);

        Talao salvo = talaoRepository.save(talao);

        // Atualizar KM da viatura automaticamente
        if (talao.getViatura() != null && kmFinal != null) {
            var viatura = talao.getViatura();
            viatura.setKmAtual(kmFinal);
            viaturaRepository.save(viatura);
        }

        // Registrar historico
        int kmRodados = kmFinal - talao.getKmInicial();
        StringBuilder historicoMsg = new StringBuilder("Talao fechado - KM Final: " + kmFinal + ", KM Rodados: " + kmRodados);
        if (classificacao != null) {
            historicoMsg.append(", Classificacao: ").append(classificacao.getDescricao());
        }
        if (tipoResultado != null) {
            historicoMsg.append(", Resultado: ").append(tipoResultado.getDescricao());
        }
        if (observacoes != null && !observacoes.isEmpty()) {
            historicoMsg.append(", Obs: ").append(observacoes);
        }
        registrarHistorico(salvo, usuarioLogado != null ? usuarioLogado : salvo.getOperador(),
            "FECHAMENTO", historicoMsg.toString());

        return salvo;
    }

    // === HISTORICO ===

    @Transactional
    public void registrarHistorico(Talao talao, Usuario usuario, String acao, String alteracoes) {
        TalaoHistorico historico = new TalaoHistorico(talao, usuario, acao, alteracoes);
        historicoRepository.save(historico);
    }

    public List<TalaoHistorico> listarHistorico(Long talaoId) {
        return historicoRepository.findByTalaoIdOrderByDataHoraDesc(talaoId);
    }

    // === EXPORTAÇÃO ===

    public List<Talao> buscarParaExportacao(Long operadorId, Long naturezaId, Long viaturaId,
                                             LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : LocalDate.of(2000, 1, 1).atStartOfDay();
        LocalDateTime fim = dataFim != null ? dataFim.atTime(LocalTime.MAX) : LocalDateTime.now().plusDays(1);

        // Usar um pageable grande para exportação
        return talaoRepository.findComFiltros(StatusTalao.FECHADO, operadorId, naturezaId, viaturaId, inicio, fim,
                org.springframework.data.domain.PageRequest.of(0, 10000)).getContent();
    }

    public List<Talao> buscarPorGcmParaExportacao(Long gcmId, StatusTalao status, Long naturezaId,
                                                   LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : LocalDate.of(2000, 1, 1).atStartOfDay();
        LocalDateTime fim = dataFim != null ? dataFim.atTime(LocalTime.MAX) : LocalDateTime.now().plusDays(1);
        return talaoRepository.findByGcmSolicitanteComFiltros(gcmId, status, naturezaId, inicio, fim);
    }

    public Map<String, Object> getEstatisticasPorGcm(Long gcmId, LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : LocalDate.of(2000, 1, 1).atStartOfDay();
        LocalDateTime fim = dataFim != null ? dataFim.atTime(LocalTime.MAX) : LocalDateTime.now().plusDays(1);

        Map<String, Object> stats = new LinkedHashMap<>();
        Object[] result = talaoRepository.getEstatisticasPorGcm(gcmId, inicio, fim);
        if (result != null && result.length >= 4) {
            stats.put("total", ((Number) result[0]).longValue());
            stats.put("fechados", ((Number) result[1]).longValue());
            stats.put("abertos", ((Number) result[2]).longValue());
            stats.put("kmRodados", ((Number) result[3]).longValue());
        } else {
            stats.put("total", 0L);
            stats.put("fechados", 0L);
            stats.put("abertos", 0L);
            stats.put("kmRodados", 0L);
        }

        // Naturezas mais atendidas
        List<Object[]> naturezas = talaoRepository.countNaturezasPorGcm(gcmId, inicio, fim);
        Map<String, Long> porNatureza = new LinkedHashMap<>();
        for (Object[] row : naturezas) {
            porNatureza.put((String) row[0], ((Number) row[1]).longValue());
        }
        stats.put("porNatureza", porNatureza);

        return stats;
    }

    // ========== DASHBOARD DE GESTÃO ==========

    /**
     * Retorna estatísticas completas para o dashboard de gestão (padrão 30 dias)
     */
    public Map<String, Object> getEstatisticasGestao() {
        return getEstatisticasGestao(30);
    }

    /**
     * Retorna estatísticas completas para o dashboard de gestão
     * @param periodoDias Número de dias para análise
     */
    public Map<String, Object> getEstatisticasGestao(int periodoDias) {
        Map<String, Object> stats = new LinkedHashMap<>();
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime inicioHoje = LocalDate.now().atStartOfDay();
        LocalDateTime inicioSemana = LocalDate.now().minusDays(7).atStartOfDay();
        LocalDateTime inicioPeriodo = LocalDate.now().minusDays(periodoDias).atStartOfDay();
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime inicioMesAnterior = LocalDate.now().minusMonths(1).withDayOfMonth(1).atStartOfDay();
        LocalDateTime fimMesAnterior = LocalDate.now().withDayOfMonth(1).atStartOfDay().minusSeconds(1);
        LocalDateTime inicioSemanaPassada = LocalDate.now().minusDays(14).atStartOfDay();
        LocalDateTime fimSemanaPassada = LocalDate.now().minusDays(7).atStartOfDay();
        LocalDateTime inicioPeriodoAnterior = LocalDate.now().minusDays(periodoDias * 2).atStartOfDay();
        LocalDateTime fimPeriodoAnterior = inicioPeriodo.minusSeconds(1);

        // === PERÍODO SELECIONADO ===
        stats.put("periodoDias", periodoDias);

        // === SITUAÇÃO ATUAL ===
        stats.put("emAberto", talaoRepository.countByStatus(StatusTalao.ABERTO));
        stats.put("abertosAntigos", talaoRepository.findAbertosAntigos(agora.minusHours(4)));

        // === VOLUME ===
        stats.put("totalHoje", talaoRepository.countByDataHoraAberturaAfter(inicioHoje));
        stats.put("fechadosHoje", talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioHoje));
        stats.put("totalSemana", talaoRepository.countByDataHoraAberturaAfter(inicioSemana));
        stats.put("fechadosSemana", talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioSemana));
        stats.put("totalPeriodo", talaoRepository.countByDataHoraAberturaAfter(inicioPeriodo));
        stats.put("fechadosPeriodo", talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioPeriodo));
        stats.put("totalMes", talaoRepository.countByDataHoraAberturaAfter(inicioMes));
        stats.put("fechadosMes", talaoRepository.countByStatusAndDataHoraAberturaAfter(StatusTalao.FECHADO, inicioMes));
        stats.put("totalGeral", talaoRepository.count());

        // === COMPARATIVOS ===
        long totalSemanaPassada = talaoRepository.countByDataHoraAberturaBetween(inicioSemanaPassada, fimSemanaPassada);
        long totalMesAnterior = talaoRepository.countByDataHoraAberturaBetween(inicioMesAnterior, fimMesAnterior);
        long totalPeriodoAnterior = talaoRepository.countByDataHoraAberturaBetween(inicioPeriodoAnterior, fimPeriodoAnterior);
        long totalSemanaAtual = (Long) stats.get("totalSemana");
        long totalMesAtual = (Long) stats.get("totalMes");
        long totalPeriodoAtual = (Long) stats.get("totalPeriodo");

        stats.put("variacaoSemana", calcularVariacao(totalSemanaAtual, totalSemanaPassada));
        stats.put("variacaoMes", calcularVariacao(totalMesAtual, totalMesAnterior));
        stats.put("variacaoPeriodo", calcularVariacao(totalPeriodoAtual, totalPeriodoAnterior));
        stats.put("totalSemanaPassada", totalSemanaPassada);
        stats.put("totalMesAnterior", totalMesAnterior);
        stats.put("totalPeriodoAnterior", totalPeriodoAnterior);

        // === EFICIÊNCIA ===
        Double mediaTempo = talaoRepository.calcularMediaTempoAtendimento(inicioPeriodo);
        stats.put("tempoMedioMinutos", mediaTempo != null ? mediaTempo.intValue() : null);
        stats.put("tempoMedioFormatado", formatarTempo(mediaTempo));

        Long fechadosNoDia = talaoRepository.countFechadosNoDia(inicioPeriodo);
        long totalFechados = (Long) stats.get("fechadosPeriodo");
        stats.put("taxaResolucaoDia", totalFechados > 0 ? Math.round((fechadosNoDia * 100.0) / totalFechados) : 0);

        Double mediaDiaria = talaoRepository.mediaDiaria(inicioPeriodo);
        stats.put("mediaDiaria", mediaDiaria != null ? Math.round(mediaDiaria * 10) / 10.0 : 0);

        // === KM RODADOS ===
        Long kmPeriodo = talaoRepository.calcularKmRodadosPeriodo(inicioPeriodo, agora);
        stats.put("kmRodadosPeriodo", kmPeriodo != null ? kmPeriodo : 0L);
        stats.put("kmRodadosMes", kmPeriodo != null ? kmPeriodo : 0L); // compatibilidade

        // === PICOS ===
        List<Object[]> horaPico = talaoRepository.horaPico(inicioPeriodo);
        if (!horaPico.isEmpty()) {
            int hora = ((Number) horaPico.get(0)[0]).intValue();
            stats.put("horaPico", String.format("%02d:00-%02d:00", hora, (hora + 1) % 24));
            stats.put("horaPicoQtd", ((Number) horaPico.get(0)[1]).longValue());
        }

        List<Object[]> diaPico = talaoRepository.diaPico(inicioPeriodo);
        if (!diaPico.isEmpty()) {
            String[] dias = {"Domingo", "Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado"};
            int dia = ((Number) diaPico.get(0)[0]).intValue();
            stats.put("diaPico", dias[dia]);
            stats.put("diaPicoQtd", ((Number) diaPico.get(0)[1]).longValue());
        }

        // === DISTRIBUIÇÕES ===
        stats.put("porTurno", getPorTurno(inicioPeriodo));
        stats.put("porHora", atendimentosPorHora());
        stats.put("porDiaSemana", atendimentosPorDiaSemana());
        stats.put("evolucaoDiaria", getEvolucaoDiaria(periodoDias));

        // === RANKINGS ===
        stats.put("topNaturezas", getTopNaturezasDetalhado(inicioPeriodo, agora, 10));
        stats.put("topViaturas", getTopViaturasDetalhado(inicioPeriodo, agora, 10));
        stats.put("topGcms", getTopGcmsDetalhado(inicioPeriodo, agora, 10));
        stats.put("topLocais", getTopLocais(inicioPeriodo, 10));

        // === ÚLTIMOS TALÕES ===
        stats.put("ultimosTaloes", talaoRepository.findTop10ByOrderByDataHoraAberturaDesc());

        return stats;
    }

    private int calcularVariacao(long atual, long anterior) {
        if (anterior == 0) return atual > 0 ? 100 : 0;
        return (int) Math.round(((atual - anterior) * 100.0) / anterior);
    }

    private String formatarTempo(Double minutos) {
        if (minutos == null) return "-";
        int horas = (int) (minutos / 60);
        int mins = (int) (minutos % 60);
        if (horas > 0) {
            return horas + "h " + mins + "min";
        }
        return mins + " min";
    }

    public Map<String, Long> getPorTurno(LocalDateTime inicio) {
        Map<String, Long> resultado = new LinkedHashMap<>();
        resultado.put("Manhã (6h-12h)", 0L);
        resultado.put("Tarde (12h-18h)", 0L);
        resultado.put("Noite (18h-6h)", 0L);

        List<Object[]> dados = talaoRepository.countByTurnoAfter(inicio);
        for (Object[] d : dados) {
            String turno = (String) d[0];
            Long count = ((Number) d[1]).longValue();
            switch (turno) {
                case "MANHA": resultado.put("Manhã (6h-12h)", count); break;
                case "TARDE": resultado.put("Tarde (12h-18h)", count); break;
                case "NOITE": resultado.put("Noite (18h-6h)", count); break;
            }
        }
        return resultado;
    }

    public List<Map<String, Object>> getEvolucaoDiaria(int dias) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        LocalDateTime inicio = LocalDate.now().minusDays(dias).atStartOfDay();
        List<Object[]> dados = talaoRepository.evolucaoDiaria(inicio);

        for (Object[] d : dados) {
            Map<String, Object> dia = new LinkedHashMap<>();
            LocalDate data = ((java.sql.Date) d[0]).toLocalDate();
            dia.put("data", data.format(DateTimeFormatter.ofPattern("dd/MM")));
            dia.put("total", ((Number) d[1]).longValue());
            dia.put("fechados", ((Number) d[2]).longValue());
            resultado.add(dia);
        }
        return resultado;
    }

    public List<Map<String, Object>> getTopNaturezasDetalhado(LocalDateTime inicio, LocalDateTime fim, int limite) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        List<Object[]> dados = talaoRepository.topNaturezasPeriodo(inicio, fim);
        long total = dados.stream().mapToLong(d -> ((Number) d[1]).longValue()).sum();

        int count = 0;
        for (Object[] d : dados) {
            if (count++ >= limite) break;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("nome", d[0]);
            long qtd = ((Number) d[1]).longValue();
            item.put("quantidade", qtd);
            item.put("percentual", total > 0 ? Math.round((qtd * 100.0) / total) : 0);
            resultado.add(item);
        }
        return resultado;
    }

    public List<Map<String, Object>> getTopViaturasDetalhado(LocalDateTime inicio, LocalDateTime fim, int limite) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        List<Object[]> dados = talaoRepository.topViaturasComKm(inicio, fim);

        int count = 0;
        for (Object[] d : dados) {
            if (count++ >= limite) break;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("prefixo", d[0]);
            item.put("atendimentos", ((Number) d[1]).longValue());
            item.put("kmRodados", ((Number) d[2]).longValue());
            resultado.add(item);
        }
        return resultado;
    }

    public List<Map<String, Object>> getTopGcmsDetalhado(LocalDateTime inicio, LocalDateTime fim, int limite) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        List<Object[]> dados = talaoRepository.topGcmsPeriodo(inicio, fim);

        int count = 0;
        for (Object[] d : dados) {
            if (count++ >= limite) break;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("nome", d[0]);
            item.put("atendimentos", ((Number) d[1]).longValue());
            resultado.add(item);
        }
        return resultado;
    }

    public List<Map<String, Object>> getTopLocais(LocalDateTime inicio, int limite) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        List<Object[]> dados = talaoRepository.countByLocalAfter(inicio);

        int count = 0;
        for (Object[] d : dados) {
            if (count++ >= limite) break;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("local", d[0]);
            item.put("quantidade", ((Number) d[1]).longValue());
            resultado.add(item);
        }
        return resultado;
    }

    // ========== MAPA DE CALOR ==========

    /**
     * Retorna dados para o mapa de calor de talões
     * @param periodoDias Número de dias para análise
     * @param naturezaId Filtro opcional por natureza (null = todas)
     * @return Lista de pontos com coordenadas e dados do talão
     */
    public List<Map<String, Object>> getDadosMapaCalor(int periodoDias, Long naturezaId) {
        LocalDateTime inicio = LocalDate.now().minusDays(periodoDias).atStartOfDay();
        List<Object[]> coordenadas = talaoRepository.findCoordenadasParaMapa(inicio, naturezaId);

        List<Map<String, Object>> pontos = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (Object[] coord : coordenadas) {
            Map<String, Object> ponto = new LinkedHashMap<>();
            ponto.put("lat", coord[0]);
            ponto.put("lng", coord[1]);
            ponto.put("id", coord[2]);
            ponto.put("numero", coord[3]);
            ponto.put("natureza", coord[4]);
            ponto.put("local", coord[5]);
            ponto.put("data", ((LocalDateTime) coord[6]).format(fmt));
            ponto.put("intensity", 1.0);
            pontos.add(ponto);
        }
        return pontos;
    }

    /**
     * Retorna estatísticas do mapa de calor
     * @param periodoDias Número de dias para análise
     */
    public Map<String, Object> getEstatisticasMapaCalor(int periodoDias) {
        LocalDateTime inicio = LocalDate.now().minusDays(periodoDias).atStartOfDay();
        Map<String, Object> stats = new LinkedHashMap<>();

        long totalPeriodo = talaoRepository.countByDataHoraAberturaAfter(inicio);
        long comCoordenadas = talaoRepository.countComCoordenadas(inicio);

        stats.put("totalPeriodo", totalPeriodo);
        stats.put("comCoordenadas", comCoordenadas);
        stats.put("semCoordenadas", totalPeriodo - comCoordenadas);
        stats.put("percentualGeolocalizado", totalPeriodo > 0
            ? Math.round((comCoordenadas * 100.0) / totalPeriodo) : 0);

        return stats;
    }

    /**
     * Busca talões em uma área geográfica (para clique no mapa)
     * @param lat Latitude central
     * @param lng Longitude central
     * @param raioKm Raio em quilômetros
     * @param periodoDias Número de dias para análise
     */
    public List<Talao> buscarTaloesNaArea(Double lat, Double lng, Double raioKm, int periodoDias) {
        LocalDateTime inicio = LocalDate.now().minusDays(periodoDias).atStartOfDay();

        // Conversão aproximada: 1 grau ≈ 111km
        double deltaLat = raioKm / 111.0;
        double deltaLng = raioKm / (111.0 * Math.cos(Math.toRadians(lat)));

        return talaoRepository.findTaloesNaArea(
            lat - deltaLat, lat + deltaLat,
            lng - deltaLng, lng + deltaLng,
            inicio
        );
    }

    // ==================== METODOS MOBILE ====================

    /**
     * Lista taloes em aberto de um operador especifico
     */
    public List<Talao> listarAbertosDoOperador(Long operadorId) {
        return talaoRepository.findByOperadorIdAndStatusOrderByDataHoraAberturaDesc(operadorId, StatusTalao.ABERTO);
    }

    /**
     * Conta taloes do operador no mes atual
     */
    public long contarPorOperadorNoMes(Long operadorId) {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime fimMes = LocalDate.now().plusMonths(1).withDayOfMonth(1).atStartOfDay();
        return talaoRepository.countByOperadorIdAndDataHoraAberturaBetween(operadorId, inicioMes, fimMes);
    }

    /**
     * Busca taloes do operador em um periodo com paginacao
     */
    public Page<Talao> buscarPorOperadorEPeriodo(Long operadorId, LocalDate dataInicio, LocalDate dataFim, Pageable pageable) {
        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.plusDays(1).atStartOfDay();
        return talaoRepository.findByOperadorIdAndDataHoraAberturaBetweenOrderByDataHoraAberturaDesc(
            operadorId, inicio, fim, pageable);
    }
}
