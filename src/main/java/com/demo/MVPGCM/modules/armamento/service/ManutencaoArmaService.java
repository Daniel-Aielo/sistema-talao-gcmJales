package com.demo.MVPGCM.modules.armamento.service;
import com.demo.MVPGCM.modules.armamento.model.ManutencaoArma;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import com.demo.MVPGCM.modules.armamento.repository.ManutencaoArmaRepository;
import com.demo.MVPGCM.modules.armamento.repository.ArmaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.LinkedHashMap;
import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class ManutencaoArmaService {

    private final ManutencaoArmaRepository manutencaoRepository;
    private final ArmaRepository armaRepository;

    public List<ManutencaoArma> listarTodas() {
        return manutencaoRepository.findTop20ByOrderByDataEntradaDesc();
    }

    public List<ManutencaoArma> listarPorArma(Long armaId) {
        return manutencaoRepository.findByArmaIdOrderByDataEntradaDesc(armaId);
    }

    public List<ManutencaoArma> listarPendentes() {
        return manutencaoRepository.findByConcluidaFalseOrderByDataEntradaAsc();
    }

    public List<ManutencaoArma> listarAtrasadas() {
        return manutencaoRepository.findAtrasadas(LocalDate.now());
    }

    public List<ManutencaoArma> listarConcluidas() {
        return manutencaoRepository.findByConcluidaTrueOrderByDataSaidaDesc();
    }

    public Optional<ManutencaoArma> buscarPorId(Long id) {
        return manutencaoRepository.findById(id);
    }

    @Transactional
    public ManutencaoArma salvar(ManutencaoArma manutencao, boolean atualizarStatusArma) {
        log.info("Salvando manutencao da arma: {}", manutencao.getArma().getIdentificacao());

        // Se for nova manutencao e deve atualizar status
        if (manutencao.getId() == null && atualizarStatusArma && !manutencao.getConcluida()) {
            Arma arma = manutencao.getArma();
            arma.setStatus(StatusArma.MANUTENCAO);
            armaRepository.save(arma);
        }

        return manutencaoRepository.save(manutencao);
    }

    @Transactional
    public ManutencaoArma concluir(Long id, String servicoRealizado, BigDecimal custoFinal) {
        ManutencaoArma manutencao = manutencaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Manutencao nao encontrada"));

        manutencao.setConcluida(true);
        manutencao.setDataSaida(LocalDate.now());
        if (servicoRealizado != null && !servicoRealizado.isBlank()) {
            manutencao.setServicoRealizado(servicoRealizado);
        }
        if (custoFinal != null) {
            manutencao.setCusto(custoFinal);
        }

        // Retorna arma para operacional
        Arma arma = manutencao.getArma();
        arma.setStatus(StatusArma.OPERACIONAL);
        armaRepository.save(arma);

        log.info("Manutencao concluida: {} - Arma {} - Custo: {}", id, arma.getIdentificacao(), custoFinal);
        return manutencaoRepository.save(manutencao);
    }

    @Transactional
    public void reabrir(Long id) {
        ManutencaoArma manutencao = manutencaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Manutencao nao encontrada"));

        manutencao.setConcluida(false);
        manutencao.setDataSaida(null);

        // Coloca arma em manutencao
        Arma arma = manutencao.getArma();
        arma.setStatus(StatusArma.MANUTENCAO);
        armaRepository.save(arma);

        manutencaoRepository.save(manutencao);
        log.info("Manutencao reaberta: {}", id);
    }

    @Transactional
    public void excluir(Long id) {
        ManutencaoArma manutencao = manutencaoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Manutencao nao encontrada"));

        // Se arma esta em manutencao e esta e a unica manutencao pendente, volta para operacional
        Arma arma = manutencao.getArma();
        if (!manutencao.getConcluida() && arma.getStatus() == StatusArma.MANUTENCAO) {
            long pendentes = manutencaoRepository.findByArmaIdOrderByDataEntradaDesc(arma.getId())
                .stream()
                .filter(m -> !m.getConcluida() && !m.getId().equals(id))
                .count();

            if (pendentes == 0) {
                arma.setStatus(StatusArma.OPERACIONAL);
                armaRepository.save(arma);
            }
        }

        manutencaoRepository.delete(manutencao);
        log.info("Manutencao excluida: {}", id);
    }

    // === ESTATISTICAS ===

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();

        long pendentes = manutencaoRepository.countByConcluidaFalse();
        long concluidas = manutencaoRepository.countByConcluidaTrue();
        int atrasadas = listarAtrasadas().size();

        stats.put("pendentes", pendentes);
        stats.put("emAndamento", pendentes);
        stats.put("concluidas", concluidas);
        stats.put("atrasadas", atrasadas);

        // Este mes
        LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
        long esteMes = manutencaoRepository.findAll().stream()
            .filter(m -> m.getDataEntrada() != null && !m.getDataEntrada().isBefore(inicioMes))
            .count();
        stats.put("esteMes", esteMes);

        // Por tipo
        List<Object[]> porTipo = manutencaoRepository.countByTipo();
        Map<String, Long> tipoMap = new LinkedHashMap<>();
        for (Object[] r : porTipo) {
            tipoMap.put((String) r[0], ((Number) r[1]).longValue());
        }
        stats.put("porTipo", tipoMap);

        return stats;
    }
}
