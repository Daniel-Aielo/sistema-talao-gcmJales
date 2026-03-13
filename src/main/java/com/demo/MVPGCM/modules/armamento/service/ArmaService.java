package com.demo.MVPGCM.modules.armamento.service;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;
import com.demo.MVPGCM.modules.armamento.service.ArmaService;
import com.demo.MVPGCM.modules.frota.model.Manutencao;

import com.demo.MVPGCM.modules.armamento.dto.ArmaCriacaoDTO;
import com.demo.MVPGCM.modules.armamento.dto.ArmaDetalheDTO;
import com.demo.MVPGCM.modules.armamento.dto.ArmaResumoDTO;
import com.demo.MVPGCM.exception.BusinessException;
import com.demo.MVPGCM.exception.ResourceNotFoundException;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.repository.ArmaRepository;
import com.demo.MVPGCM.modules.armamento.repository.CautelaArmaRepository;
import com.demo.MVPGCM.modules.armamento.repository.ManutencaoArmaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class ArmaService {

    private final ArmaRepository armaRepository;
    private final CautelaArmaRepository cautelaRepository;
    private final ManutencaoArmaRepository manutencaoRepository;

    private static final int PAGE_SIZE = 20;

    // ==========================================
    // LISTAGENS - Retornam DTOs
    // ==========================================

    public List<ArmaResumoDTO> listarTodas() {
        return armaRepository.findAll().stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ArmaResumoDTO> listarAtivas() {
        return armaRepository.findByAtivoTrueOrderByModeloAsc().stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ArmaResumoDTO> listarDisponiveis() {
        return armaRepository.findDisponiveisParaCautela().stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ArmaResumoDTO> listarPorStatus(StatusArma status) {
        return armaRepository.findByStatusAndAtivoTrue(status).stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ArmaResumoDTO> listarPorCalibre(CalibreArma calibre) {
        return armaRepository.findByCalibreAndAtivoTrue(calibre).stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ArmaResumoDTO> listarComFiltros(StatusArma status, CalibreArma calibre, Boolean ativo, String busca) {
        return armaRepository.findComFiltros(status, calibre, ativo, busca).stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // Paginacao
    public Page<ArmaResumoDTO> listarAtivasPaginado(int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("modelo").ascending());
        return armaRepository.findByAtivoTrueOrderByModeloAsc(pageable)
                .map(ArmaResumoDTO::fromEntity);
    }

    public Page<ArmaResumoDTO> listarComFiltrosPaginado(StatusArma status, CalibreArma calibre, Boolean ativo, String busca, int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("modelo").ascending());
        return armaRepository.findComFiltrosPaginado(status, calibre, ativo, busca, pageable)
                .map(ArmaResumoDTO::fromEntity);
    }

    // ==========================================
    // BUSCAS - Com tratamento de erro
    // ==========================================

    public Optional<Arma> buscarPorId(Long id) {
        return armaRepository.findById(id);
    }

    /**
     * Busca arma por ID ou lanca excecao se nao encontrada.
     */
    public Arma buscarPorIdOuErro(Long id) {
        return armaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Arma", id));
    }

    /**
     * Busca arma com relacionamentos (manutencoes e cautelas) para visualizacao.
     */
    public ArmaDetalheDTO buscarDetalhePorId(Long id) {
        Arma arma = armaRepository.findByIdComRelacionamentos(id)
                .orElseThrow(() -> new ResourceNotFoundException("Arma", id));

        ArmaDetalheDTO dto = ArmaDetalheDTO.fromEntity(arma);

        // Estatisticas adicionais
        dto.setCautelasAtivas((int) cautelaRepository.countAtivasByArmaId(id));
        dto.setManutencoesEmAndamento((int) manutencaoRepository.countPendentesByArmaId(id));

        return dto;
    }

    public Optional<Arma> buscarPorNumeroSerie(String numeroSerie) {
        return armaRepository.findByNumeroSerie(numeroSerie);
    }

    public Optional<Arma> buscarPorNumeroPatrimonio(String numeroPatrimonio) {
        return armaRepository.findByNumeroPatrimonio(numeroPatrimonio);
    }

    // ==========================================
    // OPERACOES DE ESCRITA
    // ==========================================

    @Transactional
    public Arma salvar(Arma arma) {
        validarArma(arma);
        log.info("Salvando arma: {} - {}", arma.getModelo(), arma.getNumeroSerie());
        return armaRepository.save(arma);
    }

    @Transactional
    public Arma salvar(ArmaCriacaoDTO dto) {
        validarDTO(dto);

        Arma arma;
        if (dto.isEdicao()) {
            arma = buscarPorIdOuErro(dto.getId());
            dto.updateEntity(arma);
            log.info("Atualizando arma: {} - {}", arma.getModelo(), arma.getNumeroSerie());
        } else {
            arma = dto.toEntity();
            log.info("Criando nova arma: {} - {}", arma.getModelo(), arma.getNumeroSerie());
        }

        return armaRepository.save(arma);
    }

    @Transactional
    public void desativar(Long id) {
        Arma arma = buscarPorIdOuErro(id);

        if (arma.isCautelada()) {
            throw new BusinessException("Nao e possivel desativar uma arma cautelada. Registre a devolucao primeiro.");
        }

        log.info("Desativando arma: {}", arma.getIdentificacao());
        arma.setAtivo(false);
        armaRepository.save(arma);
    }

    @Transactional
    public void ativar(Long id) {
        Arma arma = buscarPorIdOuErro(id);
        log.info("Ativando arma: {}", arma.getIdentificacao());
        arma.setAtivo(true);
        armaRepository.save(arma);
    }

    @Transactional
    public void alterarStatus(Long id, StatusArma status) {
        Arma arma = buscarPorIdOuErro(id);

        if (arma.getStatus() == StatusArma.CAUTELADA && status != StatusArma.CAUTELADA) {
            throw new BusinessException("Nao e possivel alterar o status de uma arma cautelada manualmente. Use o fluxo de devolucao.");
        }

        log.info("Alterando status da arma {} de {} para {}", arma.getIdentificacao(), arma.getStatus(), status);
        arma.setStatus(status);
        armaRepository.save(arma);
    }

    // ==========================================
    // VALIDACOES
    // ==========================================

    private void validarArma(Arma arma) {
        // Validar numero de serie unico
        if (armaRepository.existsByNumeroSerieAndIdNot(arma.getNumeroSerie(), arma.getId())) {
            throw new BusinessException("Ja existe uma arma com o numero de serie: " + arma.getNumeroSerie());
        }

        // Validar numero de patrimonio unico (se informado)
        if (arma.getNumeroPatrimonio() != null && !arma.getNumeroPatrimonio().isBlank()) {
            if (armaRepository.existsByNumeroPatrimonioAndIdNot(arma.getNumeroPatrimonio(), arma.getId())) {
                throw new BusinessException("Ja existe uma arma com o numero de patrimonio: " + arma.getNumeroPatrimonio());
            }
        }
    }

    private void validarDTO(ArmaCriacaoDTO dto) {
        // Validar numero de serie unico
        if (armaRepository.existsByNumeroSerieAndIdNot(dto.getNumeroSerie(), dto.getId())) {
            throw new BusinessException("Ja existe uma arma com o numero de serie: " + dto.getNumeroSerie());
        }

        // Validar numero de patrimonio unico (se informado)
        if (dto.getNumeroPatrimonio() != null && !dto.getNumeroPatrimonio().isBlank()) {
            if (armaRepository.existsByNumeroPatrimonioAndIdNot(dto.getNumeroPatrimonio(), dto.getId())) {
                throw new BusinessException("Ja existe uma arma com o numero de patrimonio: " + dto.getNumeroPatrimonio());
            }
        }
    }

    // ==========================================
    // ALERTAS
    // ==========================================

    public List<ArmaResumoDTO> listarComRegistroVencendo() {
        LocalDate limite = LocalDate.now().plusDays(60);
        return armaRepository.findComRegistroVencendo(limite).stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ArmaResumoDTO> listarComRegistroVencido() {
        return armaRepository.findComRegistroVencido(LocalDate.now()).stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getAlertas() {
        Map<String, Object> alertas = new LinkedHashMap<>();

        List<Arma> registroVencendo = armaRepository.findComRegistroVencendo(LocalDate.now().plusDays(60));

        long vencidos = registroVencendo.stream()
                .filter(Arma::isRegistroVencido)
                .count();
        long proximosVencer = registroVencendo.size() - vencidos;

        alertas.put("registroVencido", vencidos);
        alertas.put("registroProximoVencer", proximosVencer);
        alertas.put("total", registroVencendo.size());
        alertas.put("armas", registroVencendo.stream()
                .map(ArmaResumoDTO::fromEntity)
                .collect(Collectors.toList()));

        return alertas;
    }

    // ==========================================
    // ESTATISTICAS
    // ==========================================

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalAtivas", armaRepository.countByAtivoTrue());
        stats.put("operacionais", armaRepository.countByStatusAndAtivoTrue(StatusArma.OPERACIONAL));
        stats.put("emManutencao", armaRepository.countByStatusAndAtivoTrue(StatusArma.MANUTENCAO));
        stats.put("cauteladas", armaRepository.countByStatusAndAtivoTrue(StatusArma.CAUTELADA));
        stats.put("baixadas", armaRepository.countByStatusAndAtivoTrue(StatusArma.BAIXADA));
        stats.put("extraviadas", armaRepository.countByStatusAndAtivoTrue(StatusArma.EXTRAVIADA));

        return stats;
    }

    public Map<String, Long> getEstatisticasPorCalibre() {
        Map<String, Long> porCalibre = new LinkedHashMap<>();
        for (Object[] row : armaRepository.countByCalibreAtivo()) {
            CalibreArma calibre = (CalibreArma) row[0];
            Long count = (Long) row[1];
            porCalibre.put(calibre.getDescricao(), count);
        }
        return porCalibre;
    }

    public Map<String, Long> getEstatisticasPorStatus() {
        Map<String, Long> porStatus = new LinkedHashMap<>();
        for (Object[] row : armaRepository.countByStatusAtivo()) {
            StatusArma status = (StatusArma) row[0];
            Long count = (Long) row[1];
            porStatus.put(status.getDescricao(), count);
        }
        return porStatus;
    }

    public Map<String, Object> getEstatisticasGestaoArmamento() {
        Map<String, Object> stats = new LinkedHashMap<>();
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        // Situacao das armas
        long totalAtivas = armaRepository.countByAtivoTrue();
        long operacionais = armaRepository.countByStatusAndAtivoTrue(StatusArma.OPERACIONAL);
        long emManutencao = armaRepository.countByStatusAndAtivoTrue(StatusArma.MANUTENCAO);
        long cauteladas = armaRepository.countByStatusAndAtivoTrue(StatusArma.CAUTELADA);

        stats.put("totalArmas", totalAtivas);
        stats.put("operacionais", operacionais);
        stats.put("emManutencao", emManutencao);
        stats.put("cauteladas", cauteladas);
        stats.put("taxaDisponibilidade", totalAtivas > 0 ? Math.round((operacionais * 100.0) / totalAtivas) : 0);

        // Alertas
        Map<String, Object> alertas = getAlertas();
        stats.put("alertasRegistro", alertas.get("total"));
        stats.put("armasComAlerta", alertas.get("armas"));

        // Cautelas
        long cautelasAtivas = cautelaRepository.countByStatus(com.demo.MVPGCM.modules.armamento.model.StatusCautela.ATIVA);
        long cautelasMes = cautelaRepository.countCautelasAfter(inicioMes);
        long cautelasAtrasadas = cautelaRepository.findAtrasadas(LocalDateTime.now()).size();

        stats.put("cautelasAtivas", cautelasAtivas);
        stats.put("cautelasMes", cautelasMes);
        stats.put("cautelasAtrasadas", cautelasAtrasadas);

        // Manutencoes
        long manutencoesPendentes = manutencaoRepository.countByConcluidaFalse();
        long manutencoesConcluidas = manutencaoRepository.countByConcluidaTrue();

        stats.put("manutencoesPendentes", manutencoesPendentes);
        stats.put("manutencoesConcluidas", manutencoesConcluidas);

        // Armas por calibre
        stats.put("porCalibre", getEstatisticasPorCalibre());

        return stats;
    }

    // ==========================================
    // ENUMS DISPONIVEIS (para formularios)
    // ==========================================

    public StatusArma[] getStatusDisponiveis() {
        return StatusArma.values();
    }

    public CalibreArma[] getCalibresDisponiveis() {
        return CalibreArma.values();
    }

    // ==========================================
    // METODOS PARA COMPATIBILIDADE (entidades)
    // ==========================================

    /**
     * Lista armas ativas retornando entidades (para uso interno).
     */
    public List<Arma> listarArmasAtivas() {
        return armaRepository.findByAtivoTrueOrderByModeloAsc();
    }

    /**
     * Lista armas disponiveis para cautela retornando entidades.
     */
    public List<Arma> listarArmasDisponiveis() {
        return armaRepository.findDisponiveisParaCautela();
    }
}
