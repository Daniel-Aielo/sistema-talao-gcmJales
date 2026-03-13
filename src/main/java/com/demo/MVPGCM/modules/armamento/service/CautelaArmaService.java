package com.demo.MVPGCM.modules.armamento.service;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.Municao;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.armamento.dto.CautelaCriacaoDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaDetalheDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaDevolucaoDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaResumoDTO;
import com.demo.MVPGCM.exception.BusinessException;
import com.demo.MVPGCM.exception.ResourceNotFoundException;
import com.demo.MVPGCM.modules.armamento.model.*;
import com.demo.MVPGCM.modules.armamento.repository.ArmaRepository;
import com.demo.MVPGCM.modules.armamento.repository.CautelaArmaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.armamento.repository.LoteMunicaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class CautelaArmaService {

    private final CautelaArmaRepository cautelaRepository;
    private final ArmaRepository armaRepository;
    private final GcmRepository gcmRepository;
    private final LoteMunicaoRepository loteRepository;
    private final MunicaoService municaoService;

    // ==========================================
    // LISTAGENS - Retornam DTOs
    // ==========================================

    public List<CautelaResumoDTO> listarTodas() {
        return cautelaRepository.findTop50ByOrderByDataSaidaDesc().stream()
                .map(CautelaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CautelaResumoDTO> listarAtivas() {
        return cautelaRepository.findAtivas().stream()
                .map(CautelaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CautelaResumoDTO> listarPorGcm(Long gcmId) {
        return cautelaRepository.findByGcmIdOrderByDataSaidaDesc(gcmId).stream()
                .map(CautelaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CautelaResumoDTO> listarPorArma(Long armaId) {
        return cautelaRepository.findByArmaIdOrderByDataSaidaDesc(armaId).stream()
                .map(CautelaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CautelaResumoDTO> listarAtrasadas() {
        return cautelaRepository.findAtrasadas(LocalDateTime.now()).stream()
                .map(CautelaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CautelaResumoDTO> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return cautelaRepository.findByPeriodo(inicio, fim).stream()
                .map(CautelaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CautelaResumoDTO> listarComFiltros(StatusCautela status, Long gcmId, Long armaId) {
        return cautelaRepository.findComFiltros(status, gcmId, armaId).stream()
                .map(CautelaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CautelaResumoDTO> listarPorStatus(StatusCautela status) {
        return cautelaRepository.findByStatusOrderByDataSaidaDesc(status).stream()
                .map(CautelaResumoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // ==========================================
    // BUSCAS - Com tratamento de erro
    // ==========================================

    public Optional<CautelaArma> buscarPorId(Long id) {
        return cautelaRepository.findById(id);
    }

    /**
     * Busca cautela por ID ou lanca excecao se nao encontrada.
     */
    public CautelaArma buscarPorIdOuErro(Long id) {
        return cautelaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cautela", id));
    }

    /**
     * Busca cautela com todos os detalhes para visualizacao.
     */
    public CautelaDetalheDTO buscarDetalhePorId(Long id) {
        CautelaArma cautela = buscarPorIdOuErro(id);
        return CautelaDetalheDTO.fromEntity(cautela);
    }

    /**
     * Busca cautela ativa de uma arma especifica.
     */
    public Optional<CautelaArma> buscarCautelaAtivaArma(Long armaId) {
        return cautelaRepository.findAtivaByArmaId(armaId);
    }

    /**
     * Busca cautela ativa de uma arma e retorna DTO.
     */
    public Optional<CautelaResumoDTO> buscarCautelaAtivaArmaDTO(Long armaId) {
        return cautelaRepository.findAtivaByArmaId(armaId)
                .map(CautelaResumoDTO::fromEntity);
    }

    // ==========================================
    // REGISTRO DE CAUTELA
    // ==========================================

    /**
     * Registra nova cautela a partir de DTO.
     */
    @Transactional
    public CautelaArma registrarCautela(CautelaCriacaoDTO dto, Usuario entreguePor) {
        // Busca a arma
        Arma arma = armaRepository.findById(dto.getArmaId())
                .orElseThrow(() -> new ResourceNotFoundException("Arma", dto.getArmaId()));

        // Busca o GCM
        Gcm gcm = gcmRepository.findById(dto.getGcmId())
                .orElseThrow(() -> new ResourceNotFoundException("GCM", dto.getGcmId()));

        // Valida se a arma esta disponivel
        if (!arma.isDisponivelCautela()) {
            throw new BusinessException("Arma nao esta disponivel para cautela. Status atual: " + arma.getStatus().getDescricao());
        }

        // Verifica se ja existe cautela ativa para esta arma
        Optional<CautelaArma> cautelaExistente = cautelaRepository.findAtivaByArmaId(arma.getId());
        if (cautelaExistente.isPresent()) {
            throw new BusinessException("Ja existe uma cautela ativa para esta arma");
        }

        // Cria a cautela
        CautelaArma cautela = dto.toEntity();
        cautela.setArma(arma);
        cautela.setGcm(gcm);
        cautela.setEntreguePor(entreguePor);

        // Processa municao se informada
        if (dto.temMunicao() && dto.getLoteMunicaoId() != null) {
            LoteMunicao lote = loteRepository.findById(dto.getLoteMunicaoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lote de municao", dto.getLoteMunicaoId()));

            if (lote.getSaldoAtual() < dto.getMunicaoQuantidade()) {
                throw new BusinessException("Saldo insuficiente no lote. Disponivel: " + lote.getSaldoAtual());
            }

            cautela.setLoteMunicao(lote);
        }

        // Salva a cautela
        CautelaArma cautelaSalva = cautelaRepository.save(cautela);

        // Atualiza status da arma
        arma.setStatus(StatusArma.CAUTELADA);
        armaRepository.save(arma);

        // Registra movimentacao de municao se houver
        if (dto.temMunicao() && dto.getLoteMunicaoId() != null) {
            municaoService.registrarSaidaCautela(dto.getLoteMunicaoId(), dto.getMunicaoQuantidade(), cautelaSalva, entreguePor);
        }

        log.info("Cautela registrada: Arma {} para GCM {}", arma.getIdentificacao(), gcm.getNomeCompleto());
        return cautelaSalva;
    }

    /**
     * Registra nova cautela (metodo legado para compatibilidade).
     */
    @Transactional
    public CautelaArma registrarCautela(CautelaArma cautela, Integer qtdMunicao, Long loteMunicaoId, Usuario entreguePor) {
        // Valida se a arma esta disponivel
        Arma arma = cautela.getArma();
        if (!arma.isDisponivelCautela()) {
            throw new BusinessException("Arma nao esta disponivel para cautela. Status atual: " + arma.getStatus().getDescricao());
        }

        // Verifica se ja existe cautela ativa para esta arma
        Optional<CautelaArma> cautelaExistente = cautelaRepository.findAtivaByArmaId(arma.getId());
        if (cautelaExistente.isPresent()) {
            throw new BusinessException("Ja existe uma cautela ativa para esta arma");
        }

        // Configura a cautela
        cautela.setStatus(StatusCautela.ATIVA);
        cautela.setDataSaida(LocalDateTime.now());
        cautela.setEntreguePor(entreguePor);
        cautela.setConfirmadoGcm(false);

        // Processa municao se informada
        if (qtdMunicao != null && qtdMunicao > 0 && loteMunicaoId != null) {
            LoteMunicao lote = loteRepository.findById(loteMunicaoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Lote de municao", loteMunicaoId));

            if (lote.getSaldoAtual() < qtdMunicao) {
                throw new BusinessException("Saldo insuficiente no lote. Disponivel: " + lote.getSaldoAtual());
            }

            cautela.setMunicaoQuantidade(qtdMunicao);
            cautela.setLoteMunicao(lote);
        }

        // Salva a cautela
        CautelaArma cautelaSalva = cautelaRepository.save(cautela);

        // Atualiza status da arma
        arma.setStatus(StatusArma.CAUTELADA);
        armaRepository.save(arma);

        // Registra movimentacao de municao se houver
        if (cautela.getMunicaoQuantidade() != null && cautela.getMunicaoQuantidade() > 0) {
            municaoService.registrarSaidaCautela(loteMunicaoId, qtdMunicao, cautelaSalva, entreguePor);
        }

        log.info("Cautela registrada: Arma {} para GCM {}", arma.getIdentificacao(), cautela.getGcm().getNomeCompleto());
        return cautelaSalva;
    }

    // ==========================================
    // DEVOLUCAO
    // ==========================================

    /**
     * Registra devolucao a partir de DTO.
     */
    @Transactional
    public CautelaArma registrarDevolucao(CautelaDevolucaoDTO dto, Usuario recebidoPor) {
        CautelaArma cautela = buscarPorIdOuErro(dto.getCautelaId());

        if (!cautela.isAtiva()) {
            throw new BusinessException("Esta cautela ja foi encerrada. Status atual: " + cautela.getStatus().getDescricao());
        }

        // Valida quantidade de municao devolvida
        if (cautela.getMunicaoQuantidade() != null && cautela.getMunicaoQuantidade() > 0) {
            if (dto.getMunicaoDevolvida() != null && dto.getMunicaoDevolvida() > cautela.getMunicaoQuantidade()) {
                throw new BusinessException("Quantidade devolvida maior que a quantidade entregue");
            }
        }

        // Registra devolucao
        cautela.setStatus(StatusCautela.DEVOLVIDA);
        cautela.setDataDevolucao(dto.getDataDevolucao() != null ? dto.getDataDevolucao() : LocalDateTime.now());
        cautela.setRecebidoPor(recebidoPor);
        cautela.setObservacoesDevolucao(dto.getObservacoesDevolucao());
        cautela.setConfirmadoDevolucao(true);
        cautela.setDataConfirmacaoDevolucao(LocalDateTime.now());

        // Processa devolucao de municao
        if (dto.getMunicaoDevolvida() != null && dto.getMunicaoDevolvida() > 0 && cautela.getLoteMunicao() != null) {
            cautela.setMunicaoDevolvida(dto.getMunicaoDevolvida());
            municaoService.registrarDevolucaoCautela(
                    cautela.getLoteMunicao().getId(),
                    dto.getMunicaoDevolvida(),
                    cautela,
                    recebidoPor
            );
        } else if (cautela.getMunicaoQuantidade() != null && cautela.getMunicaoQuantidade() > 0) {
            // Se tinha municao mas nao devolveu nada
            cautela.setMunicaoDevolvida(0);
        }

        // Atualiza status da arma
        Arma arma = cautela.getArma();
        arma.setStatus(StatusArma.OPERACIONAL);
        armaRepository.save(arma);

        log.info("Devolucao registrada: Arma {} de GCM {}", arma.getIdentificacao(), cautela.getGcm().getNomeCompleto());
        return cautelaRepository.save(cautela);
    }

    /**
     * Registra devolucao (metodo legado para compatibilidade).
     */
    @Transactional
    public CautelaArma registrarDevolucao(Long cautelaId, Integer municaoDevolvida, String observacoes, Usuario recebidoPor) {
        CautelaArma cautela = buscarPorIdOuErro(cautelaId);

        if (!cautela.isAtiva()) {
            throw new BusinessException("Esta cautela ja foi encerrada. Status atual: " + cautela.getStatus().getDescricao());
        }

        // Registra devolucao
        cautela.setStatus(StatusCautela.DEVOLVIDA);
        cautela.setDataDevolucao(LocalDateTime.now());
        cautela.setRecebidoPor(recebidoPor);
        cautela.setObservacoesDevolucao(observacoes);
        cautela.setConfirmadoDevolucao(true);
        cautela.setDataConfirmacaoDevolucao(LocalDateTime.now());

        // Processa devolucao de municao
        if (municaoDevolvida != null && municaoDevolvida > 0 && cautela.getLoteMunicao() != null) {
            cautela.setMunicaoDevolvida(municaoDevolvida);
            municaoService.registrarDevolucaoCautela(
                    cautela.getLoteMunicao().getId(),
                    municaoDevolvida,
                    cautela,
                    recebidoPor
            );
        }

        // Atualiza status da arma
        Arma arma = cautela.getArma();
        arma.setStatus(StatusArma.OPERACIONAL);
        armaRepository.save(arma);

        log.info("Devolucao registrada: Arma {} de GCM {}", arma.getIdentificacao(), cautela.getGcm().getNomeCompleto());
        return cautelaRepository.save(cautela);
    }

    // ==========================================
    // CONFIRMACAO E CANCELAMENTO
    // ==========================================

    /**
     * Confirma recebimento da cautela pelo GCM.
     */
    @Transactional
    public void confirmarCautelaGcm(Long cautelaId, String codigoConfirmacao) {
        CautelaArma cautela = buscarPorIdOuErro(cautelaId);

        if (!cautela.isAtiva()) {
            throw new BusinessException("Esta cautela nao esta mais ativa");
        }

        if (!cautela.getCodigoConfirmacao().equals(codigoConfirmacao)) {
            throw new BusinessException("Codigo de confirmacao invalido");
        }

        cautela.setConfirmadoGcm(true);
        cautela.setDataConfirmacaoGcm(LocalDateTime.now());
        cautelaRepository.save(cautela);

        log.info("Cautela confirmada pelo GCM: {}", cautela.getGcm().getNomeCompleto());
    }

    /**
     * Cancela uma cautela ativa.
     */
    @Transactional
    public void cancelarCautela(Long cautelaId, String motivo) {
        CautelaArma cautela = buscarPorIdOuErro(cautelaId);

        if (!cautela.isAtiva()) {
            throw new BusinessException("Esta cautela ja foi encerrada. Status atual: " + cautela.getStatus().getDescricao());
        }

        cautela.setStatus(StatusCautela.CANCELADA);
        cautela.setObservacoesDevolucao("CANCELADA: " + motivo);

        // Retorna arma para operacional
        Arma arma = cautela.getArma();
        arma.setStatus(StatusArma.OPERACIONAL);
        armaRepository.save(arma);

        // Se tinha municao, devolve ao estoque
        if (cautela.getMunicaoQuantidade() != null && cautela.getMunicaoQuantidade() > 0 && cautela.getLoteMunicao() != null) {
            LoteMunicao lote = cautela.getLoteMunicao();
            lote.setSaldoAtual(lote.getSaldoAtual() + cautela.getMunicaoQuantidade());
            loteRepository.save(lote);
            log.info("Municao devolvida ao estoque: {} unidades", cautela.getMunicaoQuantidade());
        }

        cautelaRepository.save(cautela);
        log.info("Cautela cancelada: {} - Motivo: {}", cautela.getId(), motivo);
    }

    // ==========================================
    // ESTATISTICAS
    // ==========================================

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        long ativas = cautelaRepository.countByStatus(StatusCautela.ATIVA);
        long devolvidas = cautelaRepository.countByStatus(StatusCautela.DEVOLVIDA);
        long cautelasMes = cautelaRepository.countCautelasAfter(inicioMes);
        long atrasadas = cautelaRepository.findAtrasadas(LocalDateTime.now()).size();

        stats.put("ativas", ativas);
        stats.put("devolvidas", devolvidas);
        stats.put("cautelasMes", cautelasMes);
        stats.put("atrasadas", atrasadas);

        return stats;
    }

    /**
     * Retorna contagem de cautelas ativas.
     */
    public long contarAtivas() {
        return cautelaRepository.countByStatus(StatusCautela.ATIVA);
    }

    /**
     * Retorna contagem de cautelas atrasadas.
     */
    public long contarAtrasadas() {
        return cautelaRepository.findAtrasadas(LocalDateTime.now()).size();
    }

    // ==========================================
    // ENUMS DISPONIVEIS
    // ==========================================

    public StatusCautela[] getStatusDisponiveis() {
        return StatusCautela.values();
    }

    // ==========================================
    // METODOS DE COMPATIBILIDADE (retornam entidades)
    // ==========================================

    /**
     * Lista cautelas ativas retornando entidades (para uso interno).
     */
    public List<CautelaArma> listarCautelasAtivas() {
        return cautelaRepository.findAtivas();
    }

    /**
     * Lista cautelas atrasadas retornando entidades.
     */
    public List<CautelaArma> listarCautelasAtrasadas() {
        return cautelaRepository.findAtrasadas(LocalDateTime.now());
    }

    /**
     * Prepara DTO de devolucao a partir de uma cautela.
     */
    public CautelaDevolucaoDTO prepararDevolucao(Long cautelaId) {
        CautelaArma cautela = buscarPorIdOuErro(cautelaId);

        if (!cautela.isAtiva()) {
            throw new BusinessException("Esta cautela nao esta mais ativa");
        }

        return CautelaDevolucaoDTO.fromCautela(
                cautela.getId(),
                cautela.getArma() != null ? cautela.getArma().getIdentificacao() : null,
                cautela.getGcm() != null ? cautela.getGcm().getNomeCompleto() : null,
                cautela.getMunicaoQuantidade(),
                cautela.getDataSaida(),
                cautela.getMotivo()
        );
    }

    /**
     * Prepara DTO de criacao vazio para nova cautela.
     */
    public CautelaCriacaoDTO prepararNovaCautela() {
        return CautelaCriacaoDTO.novoDTO();
    }
}
