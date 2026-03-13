package com.demo.MVPGCM.modules.frota.service;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.talao.model.Talao;

import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;
import com.demo.MVPGCM.modules.frota.repository.AbastecimentoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class ViaturaService {

    private final ViaturaRepository viaturaRepository;
    private final TalaoRepository talaoRepository;
    private final ManutencaoRepository manutencaoRepository;
    private final AbastecimentoRepository abastecimentoRepository;

    public List<Viatura> listarTodas() {
        return viaturaRepository.findAll();
    }

    public List<Viatura> listarAtivas() {
        return viaturaRepository.findByAtivoTrueOrderByPrefixoAsc();
    }

    public List<Viatura> listarOperacionais() {
        return viaturaRepository.findByAtivoTrueAndStatus(StatusViatura.OPERACIONAL);
    }

    public List<Viatura> listarPorStatus(StatusViatura status) {
        return viaturaRepository.findByStatusAndAtivoTrue(status);
    }

    public Optional<Viatura> buscarPorId(Long id) {
        return viaturaRepository.findById(id);
    }

    @Transactional
    public Viatura salvar(Viatura viatura) {
        log.info("Salvando viatura: {}", viatura.getPrefixo());
        return viaturaRepository.save(viatura);
    }

    @Transactional
    public void desativar(Long id) {
        viaturaRepository.findById(id).ifPresent(viatura -> {
            log.info("Desativando viatura: {}", viatura.getPrefixo());
            viatura.setAtivo(false);
            viaturaRepository.save(viatura);
        });
    }

    @Transactional
    public void ativar(Long id) {
        viaturaRepository.findById(id).ifPresent(viatura -> {
            log.info("Ativando viatura: {}", viatura.getPrefixo());
            viatura.setAtivo(true);
            viaturaRepository.save(viatura);
        });
    }

    @Transactional
    public void alterarStatus(Long id, StatusViatura status) {
        viaturaRepository.findById(id).ifPresent(viatura -> {
            viatura.setStatus(status);
            viaturaRepository.save(viatura);
        });
    }

    // Atualizar KM da viatura
    public void atualizarKm(Long id, Integer km) {
        viaturaRepository.findById(id).ifPresent(viatura -> {
            if (viatura.getKmAtual() == null || km > viatura.getKmAtual()) {
                viatura.setKmAtual(km);
                viaturaRepository.save(viatura);
            }
        });
    }

    // Registrar troca de óleo (atualiza próxima troca)
    public void registrarTrocaOleo(Long id, Integer kmAtual, Integer intervaloKm) {
        viaturaRepository.findById(id).ifPresent(viatura -> {
            viatura.setKmAtual(kmAtual);
            viatura.setKmProximaTrocaOleo(kmAtual + intervaloKm);
            viaturaRepository.save(viatura);
        });
    }

    // Registrar revisão
    public void registrarRevisao(Long id, Integer kmAtual, Integer intervaloKm, LocalDate proximaData) {
        viaturaRepository.findById(id).ifPresent(viatura -> {
            viatura.setKmAtual(kmAtual);
            if (intervaloKm != null) {
                viatura.setKmProximaRevisao(kmAtual + intervaloKm);
            }
            if (proximaData != null) {
                viatura.setDataProximaRevisao(proximaData);
            }
            viaturaRepository.save(viatura);
        });
    }

    // === ALERTAS ===

    public List<Viatura> listarComLicenciamentoVencendo() {
        LocalDate limite = LocalDate.now().plusDays(30);
        return viaturaRepository.findComLicenciamentoVencendo(limite);
    }

    public List<Viatura> listarComSeguroVencendo() {
        LocalDate limite = LocalDate.now().plusDays(30);
        return viaturaRepository.findComSeguroVencendo(limite);
    }

    public List<Viatura> listarPrecisandoTrocaOleo() {
        return viaturaRepository.findPrecisandoTrocaOleo();
    }

    public List<Viatura> listarPrecisandoRevisao() {
        return viaturaRepository.findPrecisandoRevisao();
    }

    public List<Viatura> listarComRevisaoProxima() {
        LocalDate limite = LocalDate.now().plusDays(15);
        return viaturaRepository.findComRevisaoProxima(limite);
    }

    public List<Viatura> listarComAlertas() {
        LocalDate hoje = LocalDate.now();
        return viaturaRepository.findComAlertas(
            hoje.plusDays(30),  // licenciamento
            hoje.plusDays(30),  // seguro
            hoje.plusDays(15)   // revisão
        );
    }

    public Map<String, Object> getAlertas() {
        Map<String, Object> alertas = new LinkedHashMap<>();
        alertas.put("licenciamento", listarComLicenciamentoVencendo().size());
        alertas.put("seguro", listarComSeguroVencendo().size());
        alertas.put("trocaOleo", listarPrecisandoTrocaOleo().size());
        alertas.put("revisao", listarPrecisandoRevisao().size() + listarComRevisaoProxima().size());
        alertas.put("total", listarComAlertas().size());
        return alertas;
    }

    // === ESTATÍSTICAS ===

    // KM rodados por viatura no mês atual
    public Map<Long, Long> getKmRodadosMes() {
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<Object[]> resultados = talaoRepository.sumKmByViaturaAfter(inicioMes);
        Map<Long, Long> mapa = new HashMap<>();
        for (Object[] r : resultados) {
            Long viaturaId = (Long) r[0];
            Long km = r[1] != null ? ((Number) r[1]).longValue() : 0L;
            mapa.put(viaturaId, km);
        }
        return mapa;
    }

    // Quantidade de manutenções por viatura
    public Map<Long, Long> getManutencoesPorViatura() {
        Map<Long, Long> mapa = new HashMap<>();
        for (Viatura v : listarTodas()) {
            mapa.put(v.getId(), manutencaoRepository.countByViaturaId(v.getId()));
        }
        return mapa;
    }

    // Abastecimentos por viatura no mês
    public Map<Long, BigDecimal> getAbastecimentosPorViaturaMes() {
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<Object[]> resultados = abastecimentoRepository.sumValorByViaturaAfter(inicioMes);
        Map<Long, BigDecimal> mapa = new HashMap<>();
        for (Object[] r : resultados) {
            Long viaturaId = (Long) r[0];
            BigDecimal valor = r[1] != null ? (BigDecimal) r[1] : BigDecimal.ZERO;
            mapa.put(viaturaId, valor);
        }
        return mapa;
    }

    // Estatísticas gerais
    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalAtivas", viaturaRepository.countByAtivoTrue());
        stats.put("totalInativas", viaturaRepository.countByAtivoFalse());
        stats.put("operacionais", viaturaRepository.countByStatus(StatusViatura.OPERACIONAL));
        stats.put("emManutencao", viaturaRepository.countByStatus(StatusViatura.EM_MANUTENCAO));
        stats.put("aguardandoPeca", viaturaRepository.countByStatus(StatusViatura.AGUARDANDO_PECA));
        stats.put("reserva", viaturaRepository.countByStatus(StatusViatura.RESERVA));
        stats.put("baixadas", viaturaRepository.countByStatus(StatusViatura.BAIXADA));

        return stats;
    }

    // Status disponíveis
    public StatusViatura[] getStatusDisponiveis() {
        return StatusViatura.values();
    }

    // Busca filtrada
    public List<Viatura> listarComFiltros(StatusViatura status, Boolean ativo, String busca) {
        String statusStr = status != null ? status.name() : null;
        return viaturaRepository.findComFiltros(statusStr, ativo, busca);
    }

    // ========== DASHBOARD DE GESTÃO DE FROTA ==========

    /**
     * Retorna estatísticas completas para o dashboard de gestão de frota (padrão 6 meses)
     */
    public Map<String, Object> getEstatisticasGestaoFrota() {
        return getEstatisticasGestaoFrota(6);
    }

    /**
     * Retorna estatísticas completas para o dashboard de gestão de frota
     * @param periodoMeses Número de meses para análise de evolução
     */
    public Map<String, Object> getEstatisticasGestaoFrota(int periodoMeses) {
        Map<String, Object> stats = new LinkedHashMap<>();
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime inicioMesAnterior = inicioMes.minusMonths(1);
        LocalDateTime fimMesAnterior = inicioMes.minusSeconds(1);
        LocalDate hoje = LocalDate.now();

        // === SITUAÇÃO DA FROTA ===
        long totalAtivas = viaturaRepository.countByAtivoTrue();
        long operacionais = viaturaRepository.countByStatus(StatusViatura.OPERACIONAL);
        long emManutencao = viaturaRepository.countByStatus(StatusViatura.EM_MANUTENCAO);
        long aguardandoPeca = viaturaRepository.countByStatus(StatusViatura.AGUARDANDO_PECA);
        long reserva = viaturaRepository.countByStatus(StatusViatura.RESERVA);
        long baixadas = viaturaRepository.countByStatus(StatusViatura.BAIXADA);

        stats.put("totalAtivas", totalAtivas);
        stats.put("operacionais", operacionais);
        stats.put("emManutencao", emManutencao);
        stats.put("aguardandoPeca", aguardandoPeca);
        stats.put("reserva", reserva);
        stats.put("baixadas", baixadas);
        stats.put("taxaDisponibilidade", totalAtivas > 0 ? Math.round((operacionais * 100.0) / totalAtivas) : 0);

        // === ALERTAS ===
        List<Viatura> licenciamentoVencendo = listarComLicenciamentoVencendo();
        List<Viatura> seguroVencendo = listarComSeguroVencendo();
        List<Viatura> precisandoTrocaOleo = listarPrecisandoTrocaOleo();
        List<Viatura> precisandoRevisao = listarPrecisandoRevisao();
        List<Viatura> revisaoProxima = listarComRevisaoProxima();

        stats.put("alertasLicenciamento", licenciamentoVencendo.size());
        stats.put("alertasSeguro", seguroVencendo.size());
        stats.put("alertasTrocaOleo", precisandoTrocaOleo.size());
        stats.put("alertasRevisao", precisandoRevisao.size() + revisaoProxima.size());
        stats.put("totalAlertas", licenciamentoVencendo.size() + seguroVencendo.size() +
                  precisandoTrocaOleo.size() + precisandoRevisao.size() + revisaoProxima.size());

        // Listas detalhadas de alertas
        stats.put("viaturasLicenciamentoVencendo", licenciamentoVencendo);
        stats.put("viaturasSeguroVencendo", seguroVencendo);
        stats.put("viaturasPrecisandoOleo", precisandoTrocaOleo);
        stats.put("viaturasPrecisandoRevisao", precisandoRevisao);

        // === ABASTECIMENTO ===
        BigDecimal totalGastoMes = abastecimentoRepository.sumValorTotalAfter(inicioMes);
        BigDecimal totalLitrosMes = abastecimentoRepository.sumLitrosAfter(inicioMes);
        BigDecimal totalGastoMesAnterior = abastecimentoRepository.sumValorTotalAfter(inicioMesAnterior);

        stats.put("totalGastoMes", totalGastoMes != null ? totalGastoMes : BigDecimal.ZERO);
        stats.put("totalLitrosMes", totalLitrosMes != null ? totalLitrosMes : BigDecimal.ZERO);

        // Variação de custo de abastecimento
        if (totalGastoMesAnterior != null && totalGastoMesAnterior.compareTo(BigDecimal.ZERO) > 0 && totalGastoMes != null) {
            BigDecimal variacao = totalGastoMes.subtract(totalGastoMesAnterior)
                    .multiply(new BigDecimal("100"))
                    .divide(totalGastoMesAnterior, 0, java.math.RoundingMode.HALF_UP);
            stats.put("variacaoAbastecimento", variacao.intValue());
        } else {
            stats.put("variacaoAbastecimento", 0);
        }

        // Preço médio do litro
        if (totalLitrosMes != null && totalGastoMes != null && totalLitrosMes.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal precoMedio = totalGastoMes.divide(totalLitrosMes, 2, java.math.RoundingMode.HALF_UP);
            stats.put("precoMedioLitro", precoMedio);
        } else {
            stats.put("precoMedioLitro", BigDecimal.ZERO);
        }

        // Top viaturas por consumo (litros)
        List<Object[]> consumoPorViatura = abastecimentoRepository.sumLitrosByViaturaAfter(inicioMes);
        List<Map<String, Object>> topConsumo = new java.util.ArrayList<>();
        for (int i = 0; i < Math.min(10, consumoPorViatura.size()); i++) {
            Object[] r = consumoPorViatura.get(i);
            Long viaturaId = (Long) r[0];
            BigDecimal litros = r[1] != null ? (BigDecimal) r[1] : BigDecimal.ZERO;
            viaturaRepository.findById(viaturaId).ifPresent(v -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("prefixo", v.getPrefixo());
                item.put("placa", v.getPlaca());
                item.put("litros", litros);
                topConsumo.add(item);
            });
        }
        stats.put("topConsumo", topConsumo);

        // Top viaturas por gasto (R$)
        List<Object[]> gastoPorViatura = abastecimentoRepository.sumValorByViaturaAfter(inicioMes);
        List<Map<String, Object>> topGasto = new java.util.ArrayList<>();
        for (int i = 0; i < Math.min(10, gastoPorViatura.size()); i++) {
            Object[] r = gastoPorViatura.get(i);
            Long viaturaId = (Long) r[0];
            BigDecimal valor = r[1] != null ? (BigDecimal) r[1] : BigDecimal.ZERO;
            viaturaRepository.findById(viaturaId).ifPresent(v -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("prefixo", v.getPrefixo());
                item.put("placa", v.getPlaca());
                item.put("valor", valor);
                topGasto.add(item);
            });
        }
        stats.put("topGasto", topGasto);

        // === MANUTENÇÃO ===
        LocalDate inicioMesDate = LocalDate.now().withDayOfMonth(1);
        LocalDate inicioAno = LocalDate.now().withDayOfYear(1);

        BigDecimal custoManutencaoMes = manutencaoRepository.sumCustoAfter(inicioMesDate);
        BigDecimal custoManutencaoAno = manutencaoRepository.sumCustoAfter(inicioAno);
        long pendentes = manutencaoRepository.countByConcluidaFalse();
        long concluidas = manutencaoRepository.countByConcluidaTrue();

        stats.put("custoManutencaoMes", custoManutencaoMes != null ? custoManutencaoMes : BigDecimal.ZERO);
        stats.put("custoManutencaoAno", custoManutencaoAno != null ? custoManutencaoAno : BigDecimal.ZERO);
        stats.put("manutencoesPendentes", pendentes);
        stats.put("manutencoesConcluidas", concluidas);

        // Manutenções atrasadas
        List<Manutencao> atrasadas = manutencaoRepository.findAtrasadas(hoje);
        stats.put("manutencoesAtrasadas", atrasadas.size());
        stats.put("listaAtrasadas", atrasadas);

        // Próximas manutenções (7 dias)
        List<Manutencao> proximas = manutencaoRepository.findProximasVencer(hoje, hoje.plusDays(7));
        stats.put("proximasManutencoes", proximas);

        // Custo por tipo de manutenção
        List<Object[]> custoPorTipo = manutencaoRepository.sumCustoByTipoAfter(inicioAno);
        List<Map<String, Object>> tiposManutencao = new java.util.ArrayList<>();
        for (Object[] r : custoPorTipo) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("tipo", r[0]);
            item.put("custo", r[1] != null ? (BigDecimal) r[1] : BigDecimal.ZERO);
            tiposManutencao.add(item);
        }
        stats.put("custoPorTipoManutencao", tiposManutencao);

        // Contagem por tipo
        List<Object[]> contagemPorTipo = manutencaoRepository.countByTipoAfter(inicioAno);
        List<Map<String, Object>> tiposContagem = new java.util.ArrayList<>();
        for (Object[] r : contagemPorTipo) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("tipo", r[0]);
            item.put("quantidade", r[1]);
            tiposContagem.add(item);
        }
        stats.put("contagemPorTipo", tiposContagem);

        // === KM RODADOS ===
        Map<Long, Long> kmPorViatura = getKmRodadosMes();
        long totalKmMes = kmPorViatura.values().stream().mapToLong(Long::longValue).sum();
        stats.put("totalKmMes", totalKmMes);

        // Top viaturas por KM
        List<Map<String, Object>> topKm = new java.util.ArrayList<>();
        kmPorViatura.entrySet().stream()
            .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
            .limit(10)
            .forEach(entry -> {
                viaturaRepository.findById(entry.getKey()).ifPresent(v -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("prefixo", v.getPrefixo());
                    item.put("placa", v.getPlaca());
                    item.put("km", entry.getValue());
                    topKm.add(item);
                });
            });
        stats.put("topKmRodados", topKm);

        // === VIATURAS COM ALERTAS ===
        stats.put("viaturasComAlertas", listarComAlertas());

        // === INDICADORES CALCULADOS ===
        // Custo total por viatura (abastecimento + manutenção)
        BigDecimal custoTotalMes = (totalGastoMes != null ? totalGastoMes : BigDecimal.ZERO)
                .add(custoManutencaoMes != null ? custoManutencaoMes : BigDecimal.ZERO);
        stats.put("custoTotalMes", custoTotalMes);

        // Custo médio por viatura ativa
        if (totalAtivas > 0) {
            BigDecimal custoMedioViatura = custoTotalMes.divide(new BigDecimal(totalAtivas), 2, java.math.RoundingMode.HALF_UP);
            stats.put("custoMedioViatura", custoMedioViatura);
        } else {
            stats.put("custoMedioViatura", BigDecimal.ZERO);
        }

        // KM médio por viatura
        if (totalAtivas > 0) {
            stats.put("kmMedioViatura", totalKmMes / totalAtivas);
        } else {
            stats.put("kmMedioViatura", 0L);
        }

        // === EVOLUÇÃO DE CUSTOS ===
        Map<String, Object> evolucao = getEvolucaoCustos(periodoMeses);
        stats.put("evolucaoCustos", evolucao);
        stats.put("periodoMeses", periodoMeses);

        // === HISTÓRICO DE MANUTENÇÕES (últimas 10) ===
        List<Manutencao> ultimasManutencoes = manutencaoRepository.findUltimasManutencoes(PageRequest.of(0, 10));
        stats.put("ultimasManutencoes", ultimasManutencoes);

        return stats;
    }

    /**
     * Retorna evolução de custos mês a mês (abastecimento + manutenção)
     * @param meses Número de meses para buscar
     */
    public Map<String, Object> getEvolucaoCustos(int meses) {
        Map<String, Object> evolucao = new LinkedHashMap<>();

        LocalDateTime inicioAbastecimento = LocalDateTime.now().minusMonths(meses).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDate inicioManutencao = LocalDate.now().minusMonths(meses).withDayOfMonth(1);

        // Busca custos mensais
        List<Object[]> custosAbastecimento = abastecimentoRepository.custoMensalAfter(inicioAbastecimento);
        List<Object[]> custosManutencao = manutencaoRepository.custoMensalAfter(inicioManutencao);
        List<Object[]> litrosMensais = abastecimentoRepository.litrosMensalAfter(inicioAbastecimento);
        List<Object[]> contagemManutencao = manutencaoRepository.contagemMensalAfter(inicioManutencao);

        // Mapear por mês
        Map<String, BigDecimal> abastecimentoPorMes = new LinkedHashMap<>();
        Map<String, BigDecimal> manutencaoPorMes = new LinkedHashMap<>();
        Map<String, BigDecimal> litrosPorMes = new LinkedHashMap<>();
        Map<String, Long> qtdManutencaoPorMes = new LinkedHashMap<>();

        for (Object[] r : custosAbastecimento) {
            String mes = (String) r[0];
            BigDecimal valor = r[1] != null ? new BigDecimal(r[1].toString()) : BigDecimal.ZERO;
            abastecimentoPorMes.put(mes, valor);
        }

        for (Object[] r : custosManutencao) {
            String mes = (String) r[0];
            BigDecimal valor = r[1] != null ? new BigDecimal(r[1].toString()) : BigDecimal.ZERO;
            manutencaoPorMes.put(mes, valor);
        }

        for (Object[] r : litrosMensais) {
            String mes = (String) r[0];
            BigDecimal valor = r[1] != null ? new BigDecimal(r[1].toString()) : BigDecimal.ZERO;
            litrosPorMes.put(mes, valor);
        }

        for (Object[] r : contagemManutencao) {
            String mes = (String) r[0];
            Long qtd = r[1] != null ? ((Number) r[1]).longValue() : 0L;
            qtdManutencaoPorMes.put(mes, qtd);
        }

        // Gerar lista ordenada dos últimos N meses
        List<String> mesesLabels = new ArrayList<>();
        List<String> mesesFormatados = new ArrayList<>();
        List<BigDecimal> valoresAbastecimento = new ArrayList<>();
        List<BigDecimal> valoresManutencao = new ArrayList<>();
        List<BigDecimal> valoresTotal = new ArrayList<>();
        List<BigDecimal> valoresLitros = new ArrayList<>();
        List<Long> valoresQtdManutencao = new ArrayList<>();

        DateTimeFormatter formatterLabel = DateTimeFormatter.ofPattern("MMM/yy", new java.util.Locale("pt", "BR"));

        for (int i = meses - 1; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            String mesKey = ym.toString(); // formato YYYY-MM
            String mesLabel = ym.format(formatterLabel);

            mesesLabels.add(mesKey);
            mesesFormatados.add(mesLabel);

            BigDecimal abast = abastecimentoPorMes.getOrDefault(mesKey, BigDecimal.ZERO);
            BigDecimal manut = manutencaoPorMes.getOrDefault(mesKey, BigDecimal.ZERO);
            BigDecimal litros = litrosPorMes.getOrDefault(mesKey, BigDecimal.ZERO);
            Long qtdManut = qtdManutencaoPorMes.getOrDefault(mesKey, 0L);

            valoresAbastecimento.add(abast);
            valoresManutencao.add(manut);
            valoresTotal.add(abast.add(manut));
            valoresLitros.add(litros);
            valoresQtdManutencao.add(qtdManut);
        }

        evolucao.put("meses", mesesLabels);
        evolucao.put("mesesFormatados", mesesFormatados);
        evolucao.put("abastecimento", valoresAbastecimento);
        evolucao.put("manutencao", valoresManutencao);
        evolucao.put("total", valoresTotal);
        evolucao.put("litros", valoresLitros);
        evolucao.put("qtdManutencao", valoresQtdManutencao);

        // Calcular médias
        BigDecimal mediaAbastecimento = valoresAbastecimento.stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(new BigDecimal(meses), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal mediaManutencao = valoresManutencao.stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(new BigDecimal(meses), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal mediaTotal = mediaAbastecimento.add(mediaManutencao);

        evolucao.put("mediaAbastecimento", mediaAbastecimento);
        evolucao.put("mediaManutencao", mediaManutencao);
        evolucao.put("mediaTotal", mediaTotal);

        // Tendência (comparar último mês com média)
        BigDecimal ultimoTotal = valoresTotal.isEmpty() ? BigDecimal.ZERO : valoresTotal.get(valoresTotal.size() - 1);
        if (mediaTotal.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal tendencia = ultimoTotal.subtract(mediaTotal)
                .multiply(new BigDecimal("100"))
                .divide(mediaTotal, 0, java.math.RoundingMode.HALF_UP);
            evolucao.put("tendencia", tendencia.intValue());
        } else {
            evolucao.put("tendencia", 0);
        }

        return evolucao;
    }

    /**
     * Retorna as últimas manutenções realizadas
     * @param limite Número máximo de registros
     */
    public List<Manutencao> getUltimasManutencoes(int limite) {
        return manutencaoRepository.findUltimasManutencoes(PageRequest.of(0, limite));
    }
}
