package com.demo.MVPGCM.modules.armamento.service;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.model.Municao;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.armamento.model.*;
import com.demo.MVPGCM.modules.armamento.repository.MunicaoRepository;
import com.demo.MVPGCM.modules.armamento.repository.LoteMunicaoRepository;
import com.demo.MVPGCM.modules.armamento.repository.MovimentacaoMunicaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class MunicaoService {

    private final MunicaoRepository municaoRepository;
    private final LoteMunicaoRepository loteRepository;
    private final MovimentacaoMunicaoRepository movimentacaoRepository;

    // === MUNICAO ===

    public List<Municao> listarTodas() {
        return municaoRepository.findByAtivoTrueOrderByCalibreAsc();
    }

    public Optional<Municao> buscarPorId(Long id) {
        return municaoRepository.findById(id);
    }

    public Optional<Municao> buscarPorCalibre(CalibreArma calibre) {
        return municaoRepository.findByCalibreAndAtivoTrue(calibre);
    }

    @Transactional
    public Municao salvar(Municao municao) {
        log.info("Salvando municao: {}", municao.getCalibreDescricao());
        return municaoRepository.save(municao);
    }

    // === LOTES ===

    public List<LoteMunicao> listarLotes() {
        return loteRepository.findByAtivoTrueOrderByDataValidadeAsc();
    }

    public List<LoteMunicao> listarLotesPorMunicao(Long municaoId) {
        return loteRepository.findByMunicaoIdAndAtivoTrueOrderByDataValidadeAsc(municaoId);
    }

    public List<LoteMunicao> listarLotesDisponiveis(CalibreArma calibre) {
        return loteRepository.findDisponiveisPorCalibre(calibre, LocalDate.now());
    }

    public List<LoteMunicao> listarLotesVencendo(int dias) {
        LocalDate limite = LocalDate.now().plusDays(dias);
        return loteRepository.findVencendoAte(limite);
    }

    public List<LoteMunicao> listarLotesVencidos() {
        return loteRepository.findVencidos(LocalDate.now());
    }

    public Optional<LoteMunicao> buscarLotePorId(Long id) {
        return loteRepository.findById(id);
    }

    @Transactional
    public LoteMunicao cadastrarLote(LoteMunicao lote) {
        log.info("Cadastrando lote: {} - {}", lote.getNumeroLote(), lote.getMunicao().getCalibreDescricao());
        if (lote.getSaldoAtual() == null || lote.getSaldoAtual() == 0) {
            lote.setSaldoAtual(lote.getQuantidadeInicial());
        }
        if (lote.getDataEntrada() == null) {
            lote.setDataEntrada(LocalDate.now());
        }
        return loteRepository.save(lote);
    }

    // === MOVIMENTACOES ===

    public List<MovimentacaoMunicao> listarMovimentacoes() {
        return movimentacaoRepository.findTop50ByOrderByDataMovimentacaoDesc();
    }

    public List<MovimentacaoMunicao> listarMovimentacoesPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return movimentacaoRepository.findByPeriodo(inicio, fim);
    }

    public List<MovimentacaoMunicao> listarMovimentacoesPorLote(Long loteId) {
        return movimentacaoRepository.findByLoteIdOrderByDataMovimentacaoDesc(loteId);
    }

    @Transactional
    public MovimentacaoMunicao registrarEntrada(Long loteId, Integer quantidade,
            TipoMovimentacaoMunicao tipo, String documento, String observacoes, Usuario responsavel) {

        LoteMunicao lote = loteRepository.findById(loteId)
            .orElseThrow(() -> new RuntimeException("Lote nao encontrado"));

        if (!tipo.isEntrada() && tipo != TipoMovimentacaoMunicao.AJUSTE_INVENTARIO) {
            throw new RuntimeException("Tipo de movimentacao invalido para entrada");
        }

        MovimentacaoMunicao mov = new MovimentacaoMunicao();
        mov.setLote(lote);
        mov.setTipo(tipo);
        mov.setQuantidade(quantidade);
        mov.setSaldoAnterior(lote.getSaldoAtual());
        mov.setSaldoPosterior(lote.getSaldoAtual() + quantidade);
        mov.setDataMovimentacao(LocalDateTime.now());
        mov.setNumeroDocumento(documento);
        mov.setObservacoes(observacoes);
        mov.setResponsavel(responsavel);

        // Atualiza saldo do lote
        lote.setSaldoAtual(mov.getSaldoPosterior());
        loteRepository.save(lote);

        log.info("Entrada de {} unidades no lote {} - Tipo: {}", quantidade, lote.getNumeroLote(), tipo);
        return movimentacaoRepository.save(mov);
    }

    @Transactional
    public MovimentacaoMunicao registrarSaida(Long loteId, Integer quantidade,
            TipoMovimentacaoMunicao tipo, String destinatario, String observacoes, Usuario responsavel) {

        LoteMunicao lote = loteRepository.findById(loteId)
            .orElseThrow(() -> new RuntimeException("Lote nao encontrado"));

        if (!tipo.isSaida()) {
            throw new RuntimeException("Tipo de movimentacao invalido para saida");
        }

        if (lote.getSaldoAtual() < quantidade) {
            throw new RuntimeException("Saldo insuficiente no lote. Disponivel: " + lote.getSaldoAtual());
        }

        MovimentacaoMunicao mov = new MovimentacaoMunicao();
        mov.setLote(lote);
        mov.setTipo(tipo);
        mov.setQuantidade(quantidade);
        mov.setSaldoAnterior(lote.getSaldoAtual());
        mov.setSaldoPosterior(lote.getSaldoAtual() - quantidade);
        mov.setDataMovimentacao(LocalDateTime.now());
        mov.setDestinatario(destinatario);
        mov.setObservacoes(observacoes);
        mov.setResponsavel(responsavel);

        // Atualiza saldo do lote
        lote.setSaldoAtual(mov.getSaldoPosterior());
        loteRepository.save(lote);

        log.info("Saida de {} unidades do lote {} - Tipo: {}", quantidade, lote.getNumeroLote(), tipo);
        return movimentacaoRepository.save(mov);
    }

    @Transactional
    public MovimentacaoMunicao registrarSaidaCautela(Long loteId, Integer quantidade,
            CautelaArma cautela, Usuario responsavel) {

        LoteMunicao lote = loteRepository.findById(loteId)
            .orElseThrow(() -> new RuntimeException("Lote nao encontrado"));

        if (lote.getSaldoAtual() < quantidade) {
            throw new RuntimeException("Saldo insuficiente no lote. Disponivel: " + lote.getSaldoAtual());
        }

        MovimentacaoMunicao mov = new MovimentacaoMunicao();
        mov.setLote(lote);
        mov.setTipo(TipoMovimentacaoMunicao.SAIDA_CAUTELA);
        mov.setQuantidade(quantidade);
        mov.setSaldoAnterior(lote.getSaldoAtual());
        mov.setSaldoPosterior(lote.getSaldoAtual() - quantidade);
        mov.setDataMovimentacao(LocalDateTime.now());
        mov.setCautela(cautela);
        mov.setDestinatario(cautela.getGcm().getNomeCompleto());
        mov.setResponsavel(responsavel);

        // Atualiza saldo do lote
        lote.setSaldoAtual(mov.getSaldoPosterior());
        loteRepository.save(lote);

        log.info("Saida de {} unidades por cautela para {}", quantidade, cautela.getGcm().getNomeCompleto());
        return movimentacaoRepository.save(mov);
    }

    @Transactional
    public MovimentacaoMunicao registrarDevolucaoCautela(Long loteId, Integer quantidade,
            CautelaArma cautela, Usuario responsavel) {

        LoteMunicao lote = loteRepository.findById(loteId)
            .orElseThrow(() -> new RuntimeException("Lote nao encontrado"));

        MovimentacaoMunicao mov = new MovimentacaoMunicao();
        mov.setLote(lote);
        mov.setTipo(TipoMovimentacaoMunicao.ENTRADA_DEVOLUCAO);
        mov.setQuantidade(quantidade);
        mov.setSaldoAnterior(lote.getSaldoAtual());
        mov.setSaldoPosterior(lote.getSaldoAtual() + quantidade);
        mov.setDataMovimentacao(LocalDateTime.now());
        mov.setCautela(cautela);
        mov.setObservacoes("Devolucao de cautela");
        mov.setResponsavel(responsavel);

        // Atualiza saldo do lote
        lote.setSaldoAtual(mov.getSaldoPosterior());
        loteRepository.save(lote);

        log.info("Devolucao de {} unidades da cautela de {}", quantidade, cautela.getGcm().getNomeCompleto());
        return movimentacaoRepository.save(mov);
    }

    // === SALDO ===

    public int getSaldoPorCalibre(CalibreArma calibre) {
        Integer saldo = loteRepository.sumSaldoByCalibre(calibre);
        return saldo != null ? saldo : 0;
    }

    public Map<CalibreArma, Integer> getSaldoPorCalibres() {
        Map<CalibreArma, Integer> saldos = new LinkedHashMap<>();
        List<Object[]> resultados = loteRepository.sumSaldoPorCalibre();
        for (Object[] r : resultados) {
            CalibreArma calibre = (CalibreArma) r[0];
            Integer saldo = r[1] != null ? ((Number) r[1]).intValue() : 0;
            saldos.put(calibre, saldo);
        }
        return saldos;
    }

    // === ALERTAS ===

    public List<Municao> listarComEstoqueBaixo() {
        return municaoRepository.findAllParaVerificarEstoque().stream()
            .filter(Municao::isEstoqueBaixo)
            .collect(Collectors.toList());
    }

    public Map<String, Object> getAlertas() {
        Map<String, Object> alertas = new LinkedHashMap<>();

        List<Municao> estoqueBaixo = listarComEstoqueBaixo();
        List<LoteMunicao> lotesVencidos = listarLotesVencidos();
        List<LoteMunicao> lotesVencendo = listarLotesVencendo(90);

        alertas.put("estoqueBaixo", estoqueBaixo.size());
        alertas.put("lotesVencidos", lotesVencidos.size());
        alertas.put("lotesVencendo", lotesVencendo.size() - lotesVencidos.size());
        alertas.put("total", estoqueBaixo.size() + lotesVencendo.size());
        alertas.put("municoesEstoqueBaixo", estoqueBaixo);
        alertas.put("listaLotesVencidos", lotesVencidos);
        alertas.put("listaLotesVencendo", lotesVencendo);

        return alertas;
    }

    // === ESTATISTICAS ===

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        // Totais
        stats.put("totalCadastros", municaoRepository.countByAtivoTrue());
        stats.put("totalLotes", loteRepository.countByAtivoTrue());
        stats.put("lotesComSaldo", loteRepository.countComSaldo());

        // Saldo por calibre
        Map<CalibreArma, Integer> saldos = getSaldoPorCalibres();
        int saldoTotal = saldos.values().stream().mapToInt(Integer::intValue).sum();
        stats.put("saldoTotal", saldoTotal);
        stats.put("saldoPorCalibre", saldos);

        // Movimentacoes do mes
        Integer entradasMes = movimentacaoRepository.sumEntradasAfter(inicioMes);
        Integer saidasMes = movimentacaoRepository.sumSaidasAfter(inicioMes);
        stats.put("entradasMes", entradasMes != null ? entradasMes : 0);
        stats.put("saidasMes", saidasMes != null ? saidasMes : 0);

        // Alertas
        Map<String, Object> alertas = getAlertas();
        stats.put("alertas", alertas);

        return stats;
    }

    public CalibreArma[] getCalibresDisponiveis() {
        return CalibreArma.values();
    }

    public TipoMovimentacaoMunicao[] getTiposMovimentacao() {
        return TipoMovimentacaoMunicao.values();
    }
}
