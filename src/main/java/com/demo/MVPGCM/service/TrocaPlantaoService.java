package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.TrocaPlantaoRepository;
import com.demo.MVPGCM.repository.TrocaPlantaoItemRepository;
import com.demo.MVPGCM.repository.EscalaItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.demo.MVPGCM.util.DiaUtilUtil;

@Service
public class TrocaPlantaoService {

    // Regras de negocio - prazos em dias uteis
    private static final int DIAS_UTEIS_ANTECEDENCIA_MINIMA = 3;
    private static final int DIAS_UTEIS_PRAZO_SUPERVISOR = 2;

    @Autowired
    private TrocaPlantaoRepository trocaRepository;

    @Autowired
    private TrocaPlantaoItemRepository trocaItemRepository;

    @Autowired
    private EscalaItemRepository escalaItemRepository;

    @Autowired
    private EscalaService escalaService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    @Lazy
    private BancoHorasService bancoHorasService;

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

        // Validar antecedencia minima de 3 dias uteis
        int diasUteisAntecedencia = DiaUtilUtil.diasUteisEntre(LocalDate.now(), data);
        if (diasUteisAntecedencia < DIAS_UTEIS_ANTECEDENCIA_MINIMA) {
            throw new RuntimeException(
                "Solicitacao deve ser feita com pelo menos " + DIAS_UTEIS_ANTECEDENCIA_MINIMA +
                " dias uteis de antecedencia. Antecedencia atual: " + diasUteisAntecedencia + " dia(s) util(is)"
            );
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

    // === Solicitar com Multiplas Datas ===

    /**
     * Solicita troca de plantao para multiplas datas de uma vez.
     */
    @Transactional
    public TrocaPlantao solicitarMultiplasDatas(Long escalaId, Long solicitanteId, Long substitutoId,
                                                 List<LocalDate> datas, String motivo, Usuario criadoPor) {

        if (datas == null || datas.isEmpty()) {
            throw new RuntimeException("Selecione pelo menos uma data");
        }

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

        // Validar cada data
        List<String> erros = new ArrayList<>();
        List<LocalDate> datasValidas = new ArrayList<>();

        for (LocalDate data : datas) {
            // Verificar antecedencia minima de 3 dias uteis
            int diasUteisAntecedencia = DiaUtilUtil.diasUteisEntre(LocalDate.now(), data);
            if (diasUteisAntecedencia < DIAS_UTEIS_ANTECEDENCIA_MINIMA) {
                erros.add(data.getDayOfMonth() + "/" + data.getMonthValue() +
                    " - antecedencia insuficiente (" + diasUteisAntecedencia + " dias uteis)");
                continue;
            }

            // Verificar se a data esta dentro do periodo da escala
            if (data.isBefore(escala.getPrimeiroDia()) || data.isAfter(escala.getUltimoDia())) {
                erros.add(data.getDayOfMonth() + "/" + data.getMonthValue() + " - fora do periodo da escala");
                continue;
            }

            // Verificar se o solicitante tem servico nesta data
            Optional<EscalaItem> itemSolicitante = escalaItemRepository
                .findByEscalaAndGcmAndData(escala, solicitante, data);
            if (itemSolicitante.isEmpty() || itemSolicitante.get().getTipo() != TipoEscalaItem.SERVICO) {
                erros.add(data.getDayOfMonth() + "/" + data.getMonthValue() + " - solicitante nao tem servico");
                continue;
            }

            // Verificar se ja existe troca ativa para este GCM nesta data
            if (trocaRepository.existsTrocaAtivaParaGcmNaData(solicitante, data)) {
                erros.add(data.getDayOfMonth() + "/" + data.getMonthValue() + " - ja existe troca pendente");
                continue;
            }

            datasValidas.add(data);
        }

        if (datasValidas.isEmpty()) {
            throw new RuntimeException("Nenhuma data valida para troca. Erros: " + String.join("; ", erros));
        }

        // Ordenar as datas
        datasValidas.sort(LocalDate::compareTo);

        // Criar a troca principal
        TrocaPlantao troca = new TrocaPlantao();
        troca.setEscala(escala);
        troca.setSolicitante(solicitante);
        troca.setSubstituto(substituto);
        troca.setData(datasValidas.get(0)); // Primeira data como referencia
        troca.setMotivo(motivo);
        troca.setStatus(StatusTroca.PENDENTE);
        troca.setCriadoPor(criadoPor);

        // Salvar primeiro para ter o ID
        troca = trocaRepository.save(troca);

        // Adicionar os itens (cada data)
        for (LocalDate data : datasValidas) {
            TrocaPlantaoItem item = new TrocaPlantaoItem(troca, data);
            troca.getItens().add(item);
        }

        // Salvar novamente com os itens
        troca = trocaRepository.save(troca);

        // Se houve erros parciais, adicionar observacao
        if (!erros.isEmpty()) {
            troca.setMotivo(motivo + " [Datas ignoradas: " + String.join("; ", erros) + "]");
            troca = trocaRepository.save(troca);
        }

        return troca;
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

        // Calcular e registrar prazo para aprovacao do supervisor (2 dias uteis)
        LocalDate prazoSupervisor = DiaUtilUtil.adicionarDiasUteis(LocalDate.now(), DIAS_UTEIS_PRAZO_SUPERVISOR);
        troca.setDataLimiteSupervisor(prazoSupervisor);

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

        troca = trocaRepository.save(troca);

        // Registrar no banco de horas (compensa débitos existentes e/ou cria novos)
        bancoHorasService.registrarDebitoTroca(troca);

        return troca;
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
        // Verifica se tem multiplas datas
        if (troca.getItens() != null && !troca.getItens().isEmpty()) {
            efetuarTrocaMultiplasDatas(troca);
        } else {
            efetuarTrocaDataUnica(troca, troca.getData());
        }
    }

    /**
     * Efetua troca para multiplas datas.
     */
    private void efetuarTrocaMultiplasDatas(TrocaPlantao troca) {
        for (TrocaPlantaoItem item : troca.getItens()) {
            try {
                efetuarTrocaDataUnica(troca, item.getData());
                item.setStatus(StatusTrocaItem.EFETIVADO);
            } catch (Exception e) {
                item.setStatus(StatusTrocaItem.FALHOU);
                item.setObservacao("Erro: " + e.getMessage());
            }
            trocaItemRepository.save(item);
        }
    }

    /**
     * Efetua troca para uma data especifica.
     */
    private void efetuarTrocaDataUnica(TrocaPlantao troca, LocalDate data) {
        Escala escala = troca.getEscala();
        Gcm solicitante = troca.getSolicitante();
        Gcm substituto = troca.getSubstituto();

        // Buscar item do solicitante (deve ser SERVICO)
        EscalaItem itemSolicitante = escalaItemRepository
            .findByEscalaAndGcmAndData(escala, solicitante, data)
            .orElseThrow(() -> new RuntimeException("Item do solicitante nao encontrado para " + data));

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

    // === LISTAGEM COM PAGINACAO ===

    private static final int ITENS_POR_PAGINA = 20;
    private static final int DIAS_RECENTES = 60;

    /**
     * Lista trocas com paginacao - visualizacao padrao.
     * Mostra trocas dos ultimos 60 dias OU pendentes/aguardando (independente da data).
     */
    public Page<TrocaPlantao> listarRecentesPaginado(int pagina) {
        LocalDateTime limite = LocalDateTime.now().minusDays(DIAS_RECENTES);
        Pageable pageable = PageRequest.of(pagina, ITENS_POR_PAGINA);
        return trocaRepository.findRecentesOuPendentes(limite, pageable);
    }

    /**
     * Lista trocas por status com paginacao.
     */
    public Page<TrocaPlantao> listarPorStatusPaginado(StatusTroca status, int pagina) {
        Pageable pageable = PageRequest.of(pagina, ITENS_POR_PAGINA);
        return trocaRepository.findByStatusOrderByDataSolicitacaoDesc(status, pageable);
    }

    /**
     * Lista aguardando aprovacao com paginacao.
     */
    public Page<TrocaPlantao> listarAguardandoAprovacaoPaginado(int pagina) {
        Pageable pageable = PageRequest.of(pagina, ITENS_POR_PAGINA);
        return trocaRepository.findAguardandoAprovacaoPaginado(pageable);
    }

    /**
     * Lista trocas com filtros completos.
     */
    public Page<TrocaPlantao> listarComFiltros(StatusTroca status, Integer mes, Integer ano, String busca, int pagina) {
        Pageable pageable = PageRequest.of(pagina, ITENS_POR_PAGINA);
        return trocaRepository.findComFiltros(status, mes, ano, busca, pageable);
    }

    /**
     * Lista trocas de um periodo especifico.
     */
    public Page<TrocaPlantao> listarPorPeriodo(int mes, int ano, int pagina) {
        Pageable pageable = PageRequest.of(pagina, ITENS_POR_PAGINA);
        return trocaRepository.findByPeriodo(mes, ano, pageable);
    }

    /**
     * Busca trocas por nome de GCM.
     */
    public Page<TrocaPlantao> buscar(String busca, int pagina) {
        Pageable pageable = PageRequest.of(pagina, ITENS_POR_PAGINA);
        return trocaRepository.findByBusca(busca, pageable);
    }

    /**
     * Retorna anos disponiveis para filtro.
     */
    public List<Integer> getAnosDisponiveis() {
        List<Integer> anos = trocaRepository.findAnosDisponiveis();
        // Garantir que o ano atual esteja na lista
        int anoAtual = LocalDate.now().getYear();
        if (!anos.contains(anoAtual)) {
            anos.add(0, anoAtual);
        }
        return anos;
    }

    /**
     * Retorna mapa de meses para filtro.
     */
    public Map<Integer, String> getMeses() {
        Map<Integer, String> meses = new LinkedHashMap<>();
        meses.put(1, "Janeiro");
        meses.put(2, "Fevereiro");
        meses.put(3, "Marco");
        meses.put(4, "Abril");
        meses.put(5, "Maio");
        meses.put(6, "Junho");
        meses.put(7, "Julho");
        meses.put(8, "Agosto");
        meses.put(9, "Setembro");
        meses.put(10, "Outubro");
        meses.put(11, "Novembro");
        meses.put(12, "Dezembro");
        return meses;
    }

    // === Sugestoes baseadas em Banco de Horas ===

    /**
     * Retorna sugestoes de substitutos para um solicitante,
     * priorizando quem tem debito com ele.
     */
    public List<BancoHorasService.SugestaoTroca> getSugestoesSubstitutos(Gcm solicitante) {
        return bancoHorasService.sugerirSubstitutos(solicitante);
    }

    /**
     * Retorna o saldo do banco de horas de um GCM.
     */
    public Map<String, Object> getSaldoBancoHoras(Gcm gcm) {
        return bancoHorasService.getSaldoResumido(gcm);
    }
}
