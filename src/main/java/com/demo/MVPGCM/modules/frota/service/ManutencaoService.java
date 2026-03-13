package com.demo.MVPGCM.modules.frota.service;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;

import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.time.LocalDate;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ManutencaoService {

    @Autowired
    private ManutencaoRepository manutencaoRepository;

    @Autowired
    private ViaturaRepository viaturaRepository;

    public List<Manutencao> listarTodas() {
        return manutencaoRepository.findAllByOrderByDataDesc();
    }

    public List<Manutencao> listarPorViatura(Long viaturaId) {
        return manutencaoRepository.findByViaturaIdOrderByDataDesc(viaturaId);
    }

    public List<Manutencao> listarPendentes() {
        return manutencaoRepository.findByConcluidaFalseOrderByDataAsc();
    }

    public List<Manutencao> listarConcluidas() {
        return manutencaoRepository.findByConcluidaTrueOrderByDataDesc();
    }

    public Optional<Manutencao> buscarPorId(Long id) {
        return manutencaoRepository.findById(id);
    }

    public Manutencao salvar(Manutencao manutencao) {
        // Calcular data de garantia se houver garantiaMeses
        if (manutencao.getGarantiaMeses() != null && manutencao.getGarantiaMeses() > 0 && manutencao.getData() != null) {
            manutencao.setGarantiaAte(manutencao.getData().plusMonths(manutencao.getGarantiaMeses()));
        }
        return manutencaoRepository.save(manutencao);
    }

    public void excluir(Long id) {
        manutencaoRepository.deleteById(id);
    }

    public void marcarConcluida(Long id) {
        manutencaoRepository.findById(id).ifPresent(m -> {
            m.setConcluida(true);
            manutencaoRepository.save(m);
        });
    }

    public void reabrirManutencao(Long id) {
        manutencaoRepository.findById(id).ifPresent(m -> {
            m.setConcluida(false);
            manutencaoRepository.save(m);
        });
    }

    public long contarPorViatura(Long viaturaId) {
        return manutencaoRepository.countByViaturaId(viaturaId);
    }

    public long contarPendentes() {
        return manutencaoRepository.countByConcluidaFalse();
    }

    public long contarConcluidas() {
        return manutencaoRepository.countByConcluidaTrue();
    }

    // Filtros combinados
    public List<Manutencao> listarComFiltros(Long viaturaId, String tipo, String categoria,
                                              Boolean concluida, LocalDate dataInicio, LocalDate dataFim) {
        return manutencaoRepository.findComFiltros(viaturaId, tipo, categoria, concluida, dataInicio, dataFim);
    }

    // Agendamentos
    public List<Manutencao> listarAgendadas() {
        return manutencaoRepository.findAgendadas();
    }

    public List<Manutencao> listarAtrasadas() {
        return manutencaoRepository.findAtrasadas(LocalDate.now());
    }

    public List<Manutencao> listarProximasVencer(int dias) {
        LocalDate limite = LocalDate.now().plusDays(dias);
        return manutencaoRepository.findProximasVencer(LocalDate.now(), limite);
    }

    // KPIs
    public Map<String, Object> getKPIs() {
        Map<String, Object> kpis = new LinkedHashMap<>();

        LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
        LocalDate inicioAno = LocalDate.now().withDayOfYear(1);

        // Contadores
        kpis.put("totalPendentes", manutencaoRepository.countByConcluidaFalse());
        kpis.put("totalConcluidas", manutencaoRepository.countByConcluidaTrue());
        kpis.put("totalAtrasadas", manutencaoRepository.findAtrasadas(LocalDate.now()).size());
        kpis.put("totalProximas", manutencaoRepository.findProximasVencer(LocalDate.now(), LocalDate.now().plusDays(7)).size());
        kpis.put("totalAgendadas", manutencaoRepository.findAgendadas().size());

        // Custos
        BigDecimal custoMes = manutencaoRepository.sumCustoAfter(inicioMes);
        BigDecimal custoAno = manutencaoRepository.sumCustoAfter(inicioAno);
        BigDecimal mediaCusto = manutencaoRepository.avgCustoAfter(inicioAno);

        kpis.put("custoMes", custoMes != null ? custoMes : BigDecimal.ZERO);
        kpis.put("custoAno", custoAno != null ? custoAno : BigDecimal.ZERO);
        kpis.put("mediaCusto", mediaCusto != null ? mediaCusto.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);

        // Custo mês anterior para comparação
        LocalDate inicioMesAnterior = inicioMes.minusMonths(1);
        LocalDate fimMesAnterior = inicioMes.minusDays(1);
        BigDecimal custoMesAnterior = manutencaoRepository.sumCustoBetween(inicioMesAnterior, fimMesAnterior);
        kpis.put("custoMesAnterior", custoMesAnterior != null ? custoMesAnterior : BigDecimal.ZERO);

        // Variação percentual
        if (custoMesAnterior != null && custoMesAnterior.compareTo(BigDecimal.ZERO) > 0 && custoMes != null) {
            BigDecimal variacao = custoMes.subtract(custoMesAnterior)
                    .divide(custoMesAnterior, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            kpis.put("variacaoCusto", variacao.setScale(1, RoundingMode.HALF_UP));
        } else {
            kpis.put("variacaoCusto", BigDecimal.ZERO);
        }

        return kpis;
    }

    // Estatísticas por tipo
    public Map<String, Long> getContagemPorTipo() {
        LocalDate inicioAno = LocalDate.now().withDayOfYear(1);
        List<Object[]> resultados = manutencaoRepository.countByTipoAfter(inicioAno);
        Map<String, Long> mapa = new LinkedHashMap<>();
        for (Object[] r : resultados) {
            String tipo = (String) r[0];
            Long count = (Long) r[1];
            mapa.put(tipo, count);
        }
        return mapa;
    }

    // Custo por tipo
    public Map<String, BigDecimal> getCustoPorTipo() {
        LocalDate inicioAno = LocalDate.now().withDayOfYear(1);
        List<Object[]> resultados = manutencaoRepository.sumCustoByTipoAfter(inicioAno);
        Map<String, BigDecimal> mapa = new LinkedHashMap<>();
        for (Object[] r : resultados) {
            String tipo = (String) r[0];
            BigDecimal custo = r[1] != null ? (BigDecimal) r[1] : BigDecimal.ZERO;
            mapa.put(tipo, custo);
        }
        return mapa;
    }

    // Estatísticas de custo por viatura no mês
    public Map<Long, Double> getCustoPorViaturaMes() {
        LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
        List<Object[]> resultados = manutencaoRepository.sumCustoByViaturaAfter(inicioMes);
        Map<Long, Double> mapa = new HashMap<>();
        for (Object[] r : resultados) {
            Long viaturaId = (Long) r[0];
            Double custo = r[1] != null ? ((Number) r[1]).doubleValue() : 0.0;
            mapa.put(viaturaId, custo);
        }
        return mapa;
    }

    // Viaturas sem manutenção recente (últimos X dias)
    public List<Viatura> getViaturasSemManutencaoRecente(int dias) {
        LocalDate dataLimite = LocalDate.now().minusDays(dias);
        return manutencaoRepository.findViaturasSemManutencaoRecente(dataLimite);
    }

    // Última manutenção de um tipo para uma viatura
    public Optional<Manutencao> getUltimaManutencaoPorTipo(Long viaturaId, String tipo) {
        List<Manutencao> lista = manutencaoRepository.findUltimasPorTipo(viaturaId, tipo);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    // Para relatórios
    public List<Manutencao> listarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        return manutencaoRepository.findByPeriodo(dataInicio, dataFim);
    }

    // Calcular custo total de uma lista
    public BigDecimal calcularCustoTotal(List<Manutencao> manutencoes) {
        return manutencoes.stream()
                .filter(m -> m.getCusto() != null)
                .map(Manutencao::getCusto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Lista de tipos padrão de manutenção
    public List<String> getTiposPadrao() {
        return List.of(
            "Troca de Óleo",
            "Revisão Geral",
            "Troca de Pneus",
            "Freios",
            "Suspensão",
            "Sistema Elétrico",
            "Motor",
            "Transmissão",
            "Ar Condicionado",
            "Funilaria",
            "Pintura",
            "Vidros",
            "Alinhamento/Balanceamento",
            "Bateria",
            "Escapamento",
            "Outros"
        );
    }

    // Lista de categorias
    public List<String> getCategorias() {
        return List.of("PREVENTIVA", "CORRETIVA");
    }

    // Lista de prioridades
    public List<String> getPrioridades() {
        return List.of("BAIXA", "MEDIA", "ALTA", "URGENTE");
    }

    // === BUSCA POR DATA ===

    /**
     * Busca manutenções de um dia específico
     */
    public List<Manutencao> buscarPorData(LocalDate data) {
        return manutencaoRepository.findByPeriodo(data, data);
    }

    /**
     * Conta manutenções de um dia
     */
    public long contarPorData(LocalDate data) {
        return buscarPorData(data).size();
    }

    /**
     * Total gasto em manutenções em um dia
     */
    public BigDecimal getTotalGastoPorData(LocalDate data) {
        return buscarPorData(data).stream()
            .filter(m -> m.getCusto() != null)
            .map(Manutencao::getCusto)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Estatísticas de manutenções de um dia
     */
    public Map<String, Object> getEstatisticasDia(LocalDate data) {
        List<Manutencao> manutencoes = buscarPorData(data);
        Map<String, Object> stats = new HashMap<>();

        stats.put("total", manutencoes.size());
        stats.put("manutencoes", manutencoes);

        long pendentes = manutencoes.stream().filter(m -> !m.getConcluida()).count();
        long concluidas = manutencoes.stream().filter(Manutencao::getConcluida).count();
        stats.put("pendentes", pendentes);
        stats.put("concluidas", concluidas);

        BigDecimal totalGasto = manutencoes.stream()
            .filter(m -> m.getCusto() != null)
            .map(Manutencao::getCusto)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalGasto", totalGasto);

        return stats;
    }
}
