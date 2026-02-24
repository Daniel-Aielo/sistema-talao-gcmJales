package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.TrocaPlantaoRepository;
import com.demo.MVPGCM.repository.EscalaItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TrocaPlantaoService {

    @Autowired
    private TrocaPlantaoRepository trocaRepository;

    @Autowired
    private EscalaItemRepository escalaItemRepository;

    @Autowired
    private EscalaService escalaService;

    @Autowired
    private GcmService gcmService;

    // === CRUD ===

    public List<TrocaPlantao> listarTodas() {
        return trocaRepository.findAll();
    }

    public List<TrocaPlantao> listarPorEscala(Escala escala) {
        return trocaRepository.findByEscalaOrderByDataSolicitacaoDesc(escala);
    }

    public List<TrocaPlantao> listarPorStatus(StatusTroca status) {
        return trocaRepository.findByStatusOrderByDataSolicitacaoDesc(status);
    }

    public List<TrocaPlantao> listarAguardandoAprovacao() {
        return trocaRepository.findAguardandoAprovacao();
    }

    public List<TrocaPlantao> listarPendentesParaGcm(Gcm gcm) {
        return trocaRepository.findPendentesParaGcm(gcm);
    }

    public List<TrocaPlantao> listarSolicitacoesPorGcm(Gcm gcm) {
        return trocaRepository.findByGcmSolicitante(gcm);
    }

    public Optional<TrocaPlantao> buscarPorId(Long id) {
        return trocaRepository.findById(id);
    }

    // === Criar Solicitacao ===

    @Transactional
    public TrocaPlantao solicitar(Long escalaId, Long solicitanteId, Long substitutoId,
                                   LocalDate data, String motivo, Usuario criadoPor) {

        Escala escala = escalaService.buscarPorId(escalaId)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (escala.getStatus() != StatusEscala.PUBLICADA) {
            throw new RuntimeException("Trocas so podem ser solicitadas em escalas publicadas");
        }

        Gcm solicitante = gcmService.buscarPorId(solicitanteId)
            .orElseThrow(() -> new RuntimeException("GCM solicitante nao encontrado"));

        Gcm substituto = gcmService.buscarPorId(substitutoId)
            .orElseThrow(() -> new RuntimeException("GCM substituto nao encontrado"));

        if (solicitante.equals(substituto)) {
            throw new RuntimeException("Solicitante e substituto devem ser diferentes");
        }

        // Verificar se a data esta dentro do periodo da escala
        if (data.isBefore(escala.getPrimeiroDia()) || data.isAfter(escala.getUltimoDia())) {
            throw new RuntimeException("Data fora do periodo da escala");
        }

        // Verificar se o solicitante tem servico nesta data
        Optional<EscalaItem> itemSolicitante = escalaItemRepository
            .findByEscalaAndGcmAndData(escala, solicitante, data);
        if (itemSolicitante.isEmpty() || itemSolicitante.get().getTipo() != TipoEscalaItem.SERVICO) {
            throw new RuntimeException("Solicitante nao tem servico nesta data");
        }

        // Verificar se ja existe troca ativa para este GCM nesta data
        if (trocaRepository.existsTrocaAtivaParaGcmNaData(solicitante, data)) {
            throw new RuntimeException("Ja existe uma solicitacao de troca para esta data");
        }

        TrocaPlantao troca = new TrocaPlantao();
        troca.setEscala(escala);
        troca.setSolicitante(solicitante);
        troca.setSubstituto(substituto);
        troca.setData(data);
        troca.setMotivo(motivo);
        troca.setStatus(StatusTroca.PENDENTE);
        troca.setCriadoPor(criadoPor);

        return trocaRepository.save(troca);
    }

    // === Resposta do Substituto ===

    @Transactional
    public TrocaPlantao aceitar(Long trocaId, String observacao) {
        TrocaPlantao troca = buscarPorId(trocaId)
            .orElseThrow(() -> new RuntimeException("Troca nao encontrada"));

        if (troca.getStatus() != StatusTroca.PENDENTE) {
            throw new RuntimeException("Esta troca nao pode mais ser aceita");
        }

        troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
        troca.setDataRespostaSubstituto(LocalDateTime.now());
        troca.setObservacaoSubstituto(observacao);

        return trocaRepository.save(troca);
    }

    @Transactional
    public TrocaPlantao recusarSubstituto(Long trocaId, String observacao) {
        TrocaPlantao troca = buscarPorId(trocaId)
            .orElseThrow(() -> new RuntimeException("Troca nao encontrada"));

        if (troca.getStatus() != StatusTroca.PENDENTE) {
            throw new RuntimeException("Esta troca nao pode mais ser recusada");
        }

        troca.setStatus(StatusTroca.REJEITADA_SUBSTITUTO);
        troca.setDataRespostaSubstituto(LocalDateTime.now());
        troca.setObservacaoSubstituto(observacao);

        return trocaRepository.save(troca);
    }

    // === Aprovacao do Supervisor ===

    @Transactional
    public TrocaPlantao aprovar(Long trocaId, Usuario aprovador, String observacao) {
        TrocaPlantao troca = buscarPorId(trocaId)
            .orElseThrow(() -> new RuntimeException("Troca nao encontrada"));

        if (troca.getStatus() != StatusTroca.ACEITA_SUBSTITUTO) {
            throw new RuntimeException("Esta troca nao pode ser aprovada");
        }

        // Efetuar a troca na escala
        efetuarTroca(troca);

        troca.setStatus(StatusTroca.APROVADA);
        troca.setAprovadoPor(aprovador);
        troca.setDataAprovacao(LocalDateTime.now());
        troca.setObservacaoAprovador(observacao);

        return trocaRepository.save(troca);
    }

    @Transactional
    public TrocaPlantao rejeitar(Long trocaId, Usuario aprovador, String observacao) {
        TrocaPlantao troca = buscarPorId(trocaId)
            .orElseThrow(() -> new RuntimeException("Troca nao encontrada"));

        if (troca.getStatus() != StatusTroca.ACEITA_SUBSTITUTO) {
            throw new RuntimeException("Esta troca nao pode ser rejeitada");
        }

        troca.setStatus(StatusTroca.REJEITADA_SUPERVISOR);
        troca.setAprovadoPor(aprovador);
        troca.setDataAprovacao(LocalDateTime.now());
        troca.setObservacaoAprovador(observacao);

        return trocaRepository.save(troca);
    }

    // === Cancelamento ===

    @Transactional
    public TrocaPlantao cancelar(Long trocaId) {
        TrocaPlantao troca = buscarPorId(trocaId)
            .orElseThrow(() -> new RuntimeException("Troca nao encontrada"));

        if (!troca.isPodeCancelar()) {
            throw new RuntimeException("Esta troca nao pode ser cancelada");
        }

        troca.setStatus(StatusTroca.CANCELADA);

        return trocaRepository.save(troca);
    }

    // === Efetuar a troca na escala ===

    private void efetuarTroca(TrocaPlantao troca) {
        Escala escala = troca.getEscala();
        Gcm solicitante = troca.getSolicitante();
        Gcm substituto = troca.getSubstituto();
        LocalDate data = troca.getData();

        // Buscar item do solicitante (deve ser SERVICO)
        EscalaItem itemSolicitante = escalaItemRepository
            .findByEscalaAndGcmAndData(escala, solicitante, data)
            .orElseThrow(() -> new RuntimeException("Item do solicitante nao encontrado"));

        // Buscar ou criar item do substituto
        Optional<EscalaItem> itemSubstitutoOpt = escalaItemRepository
            .findByEscalaAndGcmAndData(escala, substituto, data);

        if (itemSubstitutoOpt.isPresent()) {
            // Substituto ja tem item - trocar os tipos
            EscalaItem itemSubstituto = itemSubstitutoOpt.get();
            TipoEscalaItem tipoSolicitante = itemSolicitante.getTipo();
            TipoEscalaItem tipoSubstituto = itemSubstituto.getTipo();

            itemSolicitante.setTipo(tipoSubstituto);
            itemSolicitante.setObservacao("Troca #" + troca.getId() + " - Trocou com " + substituto.getNome());

            itemSubstituto.setTipo(tipoSolicitante);
            itemSubstituto.setObservacao("Troca #" + troca.getId() + " - Substituiu " + solicitante.getNome());

            escalaItemRepository.save(itemSolicitante);
            escalaItemRepository.save(itemSubstituto);
        } else {
            // Substituto nao tem item - criar SERVICO para ele e FOLGA para solicitante
            itemSolicitante.setTipo(TipoEscalaItem.FOLGA);
            itemSolicitante.setObservacao("Troca #" + troca.getId() + " - Folga por troca com " + substituto.getNome());
            escalaItemRepository.save(itemSolicitante);

            EscalaItem novoItem = new EscalaItem();
            novoItem.setEscala(escala);
            novoItem.setGcm(substituto);
            novoItem.setData(data);
            novoItem.setTipo(TipoEscalaItem.SERVICO);
            novoItem.setObservacao("Troca #" + troca.getId() + " - Substituiu " + solicitante.getNome());
            escalaItemRepository.save(novoItem);
        }
    }

    // === Estatisticas ===

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("pendentes", trocaRepository.countByStatus(StatusTroca.PENDENTE));
        stats.put("aguardandoAprovacao", trocaRepository.countAguardandoAprovacao());
        stats.put("aprovadas", trocaRepository.countByStatus(StatusTroca.APROVADA));
        stats.put("rejeitadas",
            trocaRepository.countByStatus(StatusTroca.REJEITADA_SUBSTITUTO) +
            trocaRepository.countByStatus(StatusTroca.REJEITADA_SUPERVISOR));
        return stats;
    }

    public List<TrocaPlantao> listarRecentes() {
        LocalDateTime limite = LocalDateTime.now().minusDays(30);
        return trocaRepository.findRecentes(limite);
    }
}
