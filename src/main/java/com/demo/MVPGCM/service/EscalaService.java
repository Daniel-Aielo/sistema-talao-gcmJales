package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.EscalaRepository;
import com.demo.MVPGCM.repository.EscalaItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EscalaService {

    private static final Logger log = LoggerFactory.getLogger(EscalaService.class);

    /**
     * Intervalo minimo de descanso entre jornadas conforme CLT Art. 66.
     * "Entre 2 (duas) jornadas de trabalho havera um periodo minimo de 11 (onze) horas consecutivas para descanso."
     */
    private static final int HORAS_DESCANSO_MINIMO = 11;

    @Autowired
    private EscalaRepository escalaRepository;

    @Autowired
    private EscalaItemRepository itemRepository;

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private TurnoGcmService turnoGcmService;

    @Autowired
    private EscalaHistoricoService historicoService;

    @Autowired
    private NotificacaoService notificacaoService;

    // === CRUD Escala ===

    public List<Escala> listarTodas() {
        return escalaRepository.findAllByOrderByAnoDescMesDescTurnoNomeAsc();
    }

    public List<Escala> listarPorAno(Integer ano) {
        return escalaRepository.findByAnoOrderByMesDescTurnoNomeAsc(ano);
    }

    public List<Escala> listarPorMesAno(Integer mes, Integer ano) {
        return escalaRepository.findByMesAndAnoOrderByTurnoNomeAsc(mes, ano);
    }

    public List<Escala> listarComFiltros(Integer ano, Integer mes, Long turnoId) {
        return escalaRepository.findComFiltros(ano, mes, turnoId);
    }

    /**
     * Agrupa as escalas por mes/ano para visualizacao organizada na listagem.
     * Retorna um LinkedHashMap ordenado do mais recente para o mais antigo.
     *
     * @param escalas Lista de escalas a ser agrupada
     * @return Map com chave YearMonth e valor lista de escalas daquele mes
     */
    public Map<YearMonth, List<Escala>> agruparPorMes(List<Escala> escalas) {
        // Agrupa por YearMonth
        Map<YearMonth, List<Escala>> agrupado = escalas.stream()
            .collect(Collectors.groupingBy(
                escala -> YearMonth.of(escala.getAno(), escala.getMes()),
                LinkedHashMap::new,
                Collectors.toList()
            ));

        // Ordena as chaves do mais recente para o mais antigo
        return agrupado.entrySet().stream()
            .sorted(Map.Entry.<YearMonth, List<Escala>>comparingByKey().reversed())
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (e1, e2) -> e1,
                LinkedHashMap::new
            ));
    }

    /**
     * Retorna o nome formatado do mes em portugues.
     * Ex: "Fevereiro 2026"
     */
    public String getNomeMesAno(YearMonth mesAno) {
        String[] nomesMeses = {"", "Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        return nomesMeses[mesAno.getMonthValue()] + " " + mesAno.getYear();
    }

    public List<Escala> listarPorStatus(StatusEscala status) {
        return escalaRepository.findByStatusOrderByAnoDescMesDesc(status);
    }

    public Optional<Escala> buscarPorId(Long id) {
        return escalaRepository.findById(id);
    }

    public boolean existeEscala(Integer mes, Integer ano, Turno turno) {
        return escalaRepository.existsByMesAndAnoAndTurno(mes, ano, turno);
    }

    @Transactional
    public Escala criar(Integer mes, Integer ano, Long turnoId, Usuario usuario) {
        Turno turno = turnoService.buscarPorId(turnoId)
            .orElseThrow(() -> new RuntimeException("Turno nao encontrado"));

        if (existeEscala(mes, ano, turno)) {
            throw new com.demo.MVPGCM.exception.BusinessException("Ja existe uma escala para este turno neste periodo");
        }

        Escala escala = new Escala();
        escala.setMes(mes);
        escala.setAno(ano);
        escala.setTurno(turno);
        escala.setStatus(StatusEscala.RASCUNHO);
        escala.setCriadoPor(usuario);

        escala = escalaRepository.save(escala);

        // Registrar no historico
        historicoService.registrarCriacao(escala, usuario);

        return escala;
    }

    @Transactional
    public Escala publicar(Long id, Usuario usuario) {
        Escala escala = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (escala.getStatus() != StatusEscala.RASCUNHO) {
            throw new com.demo.MVPGCM.exception.BusinessException("Apenas escalas em rascunho podem ser publicadas");
        }

        List<String> erros = validarParaPublicacao(escala);
        if (!erros.isEmpty()) {
            throw new com.demo.MVPGCM.exception.ValidationException("Erros de validacao: " + String.join(", ", erros));
        }

        escala.setStatus(StatusEscala.PUBLICADA);
        escala.setPublicadoPor(usuario);
        escala.setDataPublicacao(java.time.LocalDateTime.now());

        escala = escalaRepository.save(escala);

        // Registrar no historico
        historicoService.registrarPublicacao(escala, usuario);

        // Notificar GCMs escalados
        try {
            List<Gcm> gcmsNaEscala = itemRepository.findGcmsNaEscala(escala);
            notificacaoService.notificarEscalaPublicada(escala, gcmsNaEscala);
        } catch (Exception e) {
            log.warn("Erro ao enviar notificacoes de escala publicada: {}", e.getMessage());
        }

        return escala;
    }

    @Transactional
    public void encerrar(Long id) {
        Escala escala = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        escala.setStatus(StatusEscala.ENCERRADA);
        escalaRepository.save(escala);
    }

    @Transactional
    public void excluir(Long id) {
        Escala escala = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (escala.getStatus() != StatusEscala.RASCUNHO) {
            throw new com.demo.MVPGCM.exception.BusinessException("Apenas escalas em rascunho podem ser excluidas");
        }

        escalaRepository.delete(escala);
    }

    /**
     * Duplica uma escala existente para outro periodo (mes/ano).
     * Copia todos os itens da escala original, ajustando as datas para o novo periodo.
     * Dias que nao existem no mes de destino sao ignorados (ex: dia 31 em fevereiro).
     *
     * @param escalaOrigemId ID da escala a ser duplicada
     * @param mesDestino Mes de destino (1-12)
     * @param anoDestino Ano de destino
     * @param usuario Usuario que esta criando a duplicacao
     * @return A nova escala criada
     */
    @Transactional
    public Escala duplicarEscala(Long escalaOrigemId, Integer mesDestino, Integer anoDestino, Usuario usuario) {
        // Buscar escala original
        Escala escalaOrigem = buscarPorId(escalaOrigemId)
            .orElseThrow(() -> new RuntimeException("Escala de origem nao encontrada"));

        Turno turno = escalaOrigem.getTurno();

        // Verificar se ja existe escala para o destino
        if (existeEscala(mesDestino, anoDestino, turno)) {
            throw new com.demo.MVPGCM.exception.BusinessException(
                String.format("Ja existe uma escala para o turno '%s' em %02d/%d",
                    turno.getNome(), mesDestino, anoDestino));
        }

        // Criar nova escala
        Escala novaEscala = new Escala();
        novaEscala.setMes(mesDestino);
        novaEscala.setAno(anoDestino);
        novaEscala.setTurno(turno);
        novaEscala.setStatus(StatusEscala.RASCUNHO);
        novaEscala.setCriadoPor(usuario);
        novaEscala = escalaRepository.save(novaEscala);

        // Calcular quantos dias tem o mes de destino
        YearMonth mesAnoDestino = YearMonth.of(anoDestino, mesDestino);
        int diasNoMesDestino = mesAnoDestino.lengthOfMonth();

        // Copiar itens
        List<EscalaItem> itensOrigem = itemRepository.findByEscalaOrderByDataAscGcmNomeAsc(escalaOrigem);
        int itensCopiados = 0;
        int itensIgnorados = 0;

        for (EscalaItem itemOrigem : itensOrigem) {
            int diaDoMes = itemOrigem.getData().getDayOfMonth();

            // Ignorar dias que nao existem no mes de destino (ex: dia 31 em fevereiro)
            if (diaDoMes > diasNoMesDestino) {
                itensIgnorados++;
                continue;
            }

            // Calcular nova data
            LocalDate novaData = LocalDate.of(anoDestino, mesDestino, diaDoMes);

            // Verificar se GCM ainda esta disponivel (para SERVICO e FOLGA)
            Gcm gcm = itemOrigem.getGcm();
            TipoEscalaItem tipo = itemOrigem.getTipo();

            // Para SERVICO, verificar conflito com outros turnos
            if (tipo == TipoEscalaItem.SERVICO) {
                String conflito = verificarConflitoTurno(gcm, novaData, novaEscala.getId());
                if (conflito != null) {
                    // Pular - GCM tem conflito nesta data
                    itensIgnorados++;
                    continue;
                }
            }

            // Criar novo item
            EscalaItem novoItem = new EscalaItem();
            novoItem.setEscala(novaEscala);
            novoItem.setGcm(gcm);
            novoItem.setData(novaData);
            novoItem.setTipo(tipo);
            novoItem.setObservacao(itemOrigem.getObservacao());
            novoItem.setCriadoPor(usuario);

            itemRepository.save(novoItem);
            itensCopiados++;
        }

        return novaEscala;
    }

    /**
     * Busca escalas disponiveis para duplicacao (todas exceto a do periodo de destino).
     */
    public List<Escala> listarEscalasParaDuplicar(Long turnoId) {
        if (turnoId == null) {
            return escalaRepository.findAllByOrderByAnoDescMesDescTurnoNomeAsc();
        }
        return escalaRepository.findByTurnoIdOrderByAnoDescMesDesc(turnoId);
    }

    // === Itens da Escala ===

    public List<EscalaItem> listarItens(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return List.of();
        return itemRepository.findByEscalaOrderByDataAscGcmNomeAsc(escala);
    }

    public List<EscalaItem> listarItensPorData(Long escalaId, LocalDate data) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return List.of();
        return itemRepository.findByEscalaAndDataOrderByGcmNomeAsc(escala, data);
    }

    @Transactional
    public EscalaItem adicionarItem(Long escalaId, Long gcmId, LocalDate data,
                                     TipoEscalaItem tipo, String observacao, Usuario usuario) {
        Escala escala = buscarPorId(escalaId)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (!escala.isPodeEditar()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Esta escala nao pode ser editada");
        }

        Gcm gcm = gcmService.buscarPorId(gcmId)
            .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

        // Validar situacao do GCM para tipos que exigem disponibilidade
        validarSituacaoGcmParaEscala(gcm, tipo);

        // Validar conflito com outros turnos (GCM nao pode estar em SERVICO em dois turnos no mesmo dia)
        validarConflitoEntreTurnos(gcm, data, escala, tipo);

        // Validar descanso minimo de 11 horas entre jornadas (CLT Art. 66)
        if (tipo == TipoEscalaItem.SERVICO) {
            validarDescansoMinimo(gcm, data, escala.getTurno(), escala.getId());
        }

        // Verificar se ja existe item para este GCM nesta data
        Optional<EscalaItem> existente = itemRepository.findByEscalaAndGcmAndData(escala, gcm, data);
        if (existente.isPresent()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Ja existe um registro para este GCM nesta data");
        }

        EscalaItem item = new EscalaItem();
        item.setEscala(escala);
        item.setGcm(gcm);
        item.setData(data);
        item.setTipo(tipo);
        item.setObservacao(observacao);
        item.setCriadoPor(usuario);

        item = itemRepository.save(item);

        // Registrar no historico
        historicoService.registrarItemAdicionado(escala, gcm, data, tipo, usuario);

        return item;
    }

    @Transactional
    public void removerItem(Long itemId) {
        removerItem(itemId, null);
    }

    @Transactional
    public void removerItem(Long itemId, Usuario usuario) {
        EscalaItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new RuntimeException("Item nao encontrado"));

        if (!item.getEscala().isPodeEditar()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Esta escala nao pode ser editada");
        }

        // Registrar no historico antes de remover
        historicoService.registrarItemRemovido(item.getEscala(), item.getGcm(), item.getData(), item.getTipo(), usuario);

        itemRepository.delete(item);
    }

    @Transactional
    public EscalaItem atualizarItem(Long itemId, TipoEscalaItem tipo, String observacao) {
        return atualizarItem(itemId, tipo, observacao, null);
    }

    @Transactional
    public EscalaItem atualizarItem(Long itemId, TipoEscalaItem tipo, String observacao, Usuario usuario) {
        EscalaItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new RuntimeException("Item nao encontrado"));

        if (!item.getEscala().isPodeEditar()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Esta escala nao pode ser editada");
        }

        TipoEscalaItem tipoAnterior = item.getTipo();
        item.setTipo(tipo);
        item.setObservacao(observacao);

        item = itemRepository.save(item);

        // Registrar no historico se o tipo mudou
        if (tipoAnterior != tipo) {
            historicoService.registrarItemAlterado(item.getEscala(), item.getGcm(), item.getData(), tipoAnterior, tipo, usuario);
        }

        return item;
    }

    // === Visualizacao Calendario ===

    public Map<LocalDate, List<EscalaItem>> getCalendarioMensal(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();

        List<EscalaItem> itens = itemRepository.findByEscalaOrderByDataAscGcmNomeAsc(escala);

        return itens.stream()
            .collect(Collectors.groupingBy(EscalaItem::getData));
    }

    public Map<Gcm, Map<LocalDate, EscalaItem>> getMatrizEscala(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();

        List<EscalaItem> itens = itemRepository.findByEscalaOrderByDataAscGcmNomeAsc(escala);

        Map<Gcm, Map<LocalDate, EscalaItem>> matriz = new LinkedHashMap<>();
        for (EscalaItem item : itens) {
            matriz.computeIfAbsent(item.getGcm(), k -> new LinkedHashMap<>())
                .put(item.getData(), item);
        }
        return matriz;
    }

    public List<LocalDate> getDiasMes(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return List.of();

        List<LocalDate> dias = new ArrayList<>();
        LocalDate inicio = escala.getPrimeiroDia();
        LocalDate fim = escala.getUltimoDia();

        while (!inicio.isAfter(fim)) {
            dias.add(inicio);
            inicio = inicio.plusDays(1);
        }
        return dias;
    }

    // === Alertas e Validacoes ===

    public List<LocalDate> getDiasComDeficit(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return List.of();

        int minimo = escala.getTurno().getMinimoAgentes();
        List<LocalDate> diasDeficit = new ArrayList<>();

        for (LocalDate dia : getDiasMes(escalaId)) {
            long servicos = itemRepository.countServicosNaData(escala, dia);
            if (servicos < minimo) {
                diasDeficit.add(dia);
            }
        }
        return diasDeficit;
    }

    public Map<LocalDate, Long> getCoberturaPorDia(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();

        List<Object[]> contagens = itemRepository.countServicosPorDia(escala);
        Map<LocalDate, Long> cobertura = new LinkedHashMap<>();

        for (Object[] row : contagens) {
            LocalDate data = (LocalDate) row[0];
            Long count = (Long) row[1];
            cobertura.put(data, count);
        }
        return cobertura;
    }

    public List<String> validarParaPublicacao(Escala escala) {
        List<String> erros = new ArrayList<>();

        if (escala.getItens().isEmpty()) {
            erros.add("A escala nao possui nenhum item");
            return erros;
        }

        List<LocalDate> diasDeficit = getDiasComDeficit(escala.getId());
        if (!diasDeficit.isEmpty()) {
            int minimo = escala.getTurno().getMinimoAgentes();
            erros.add(String.format("%d dia(s) com menos de %d agente(s) em servico",
                diasDeficit.size(), minimo));
        }

        // Validar descanso minimo de 11 horas entre jornadas (CLT Art. 66)
        List<String> violacoesDescanso = validarDescansoMinimoEscala(escala);
        erros.addAll(violacoesDescanso);

        return erros;
    }

    /**
     * Valida se todos os servicos da escala respeitam o descanso minimo de 11 horas.
     * Verifica cada GCM escalado para servico contra outros turnos.
     *
     * @param escala A escala a ser validada
     * @return Lista de violacoes encontradas
     */
    private List<String> validarDescansoMinimoEscala(Escala escala) {
        List<String> violacoes = new ArrayList<>();
        Turno turnoEscala = escala.getTurno();

        // Buscar todos os servicos da escala
        List<EscalaItem> servicos = itemRepository.findByEscalaAndTipo(escala, TipoEscalaItem.SERVICO);

        for (EscalaItem servico : servicos) {
            Gcm gcm = servico.getGcm();
            LocalDate data = servico.getData();

            String violacao = verificarViolacaoDescanso(gcm, data, turnoEscala, escala.getId());
            if (violacao != null) {
                violacoes.add(String.format("GCM %s em %s: %s",
                    gcm.getNome(),
                    data.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")),
                    violacao));
            }
        }

        return violacoes;
    }

    /**
     * Valida se o GCM pode ser escalado para o tipo de item informado.
     *
     * Para SERVICO e FOLGA: GCM precisa estar ATIVO
     * Para ausencias (FERIAS, LICENCA_MEDICA, etc): permite registrar mesmo se GCM nao esta ativo
     * (necessario para documentar a ausencia na escala)
     */
    private void validarSituacaoGcmParaEscala(Gcm gcm, TipoEscalaItem tipo) {
        // Tipos que exigem GCM disponivel (ativo)
        boolean exigeDisponibilidade = (tipo == TipoEscalaItem.SERVICO || tipo == TipoEscalaItem.FOLGA);

        if (exigeDisponibilidade && !gcm.isDisponivel()) {
            String situacaoDesc = gcm.getSituacao() != null ? gcm.getSituacao().getDescricao() : "Inativo";
            throw new com.demo.MVPGCM.exception.BusinessException(
                String.format("GCM %s nao pode ser escalado para %s. Situacao atual: %s",
                    gcm.getNome(), tipo.getDescricao(), situacaoDesc));
        }
    }

    /**
     * Valida se o GCM ja esta escalado para SERVICO em outro turno na mesma data.
     * Impede o conflito de um GCM estar em dois turnos diferentes no mesmo dia.
     *
     * @param gcm O GCM a ser validado
     * @param data A data do item
     * @param escalaAtual A escala atual (para excluir da busca de conflitos)
     * @param tipo O tipo de item sendo adicionado
     * @throws BusinessException se houver conflito
     */
    private void validarConflitoEntreTurnos(Gcm gcm, LocalDate data, Escala escalaAtual, TipoEscalaItem tipo) {
        // So valida conflito para SERVICO - faz sentido ter FOLGA em escalas diferentes
        if (tipo != TipoEscalaItem.SERVICO) {
            return;
        }

        List<EscalaItem> conflitos = itemRepository.findConflitosEmOutrasEscalas(gcm, data, escalaAtual.getId());

        if (!conflitos.isEmpty()) {
            EscalaItem conflito = conflitos.get(0);
            String turnoConflito = conflito.getEscala().getTurno().getNome();
            throw new com.demo.MVPGCM.exception.BusinessException(
                String.format("GCM %s ja esta escalado para SERVICO no turno '%s' em %s. " +
                    "Nao e possivel escalar o mesmo GCM em dois turnos no mesmo dia.",
                    gcm.getNome(), turnoConflito, data.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        }
    }

    /**
     * Verifica se existe conflito de turno para o GCM na data especificada.
     * Retorna informacoes do conflito ou null se nao houver.
     * Usado para verificacao sem lancar excecao (ex: geracao automatica).
     */
    public String verificarConflitoTurno(Gcm gcm, LocalDate data, Long escalaAtualId) {
        List<EscalaItem> conflitos = itemRepository.findConflitosEmOutrasEscalas(gcm, data, escalaAtualId);

        if (!conflitos.isEmpty()) {
            EscalaItem conflito = conflitos.get(0);
            return String.format("Turno '%s'", conflito.getEscala().getTurno().getNome());
        }
        return null;
    }

    // === VALIDACAO DE DESCANSO MINIMO 11 HORAS (CLT Art. 66) ===

    /**
     * Valida se o GCM tera o descanso minimo de 11 horas entre jornadas.
     * Verifica servicos nos dias anterior e posterior a data informada.
     *
     * @param gcm O GCM a ser validado
     * @param data A data do servico que esta sendo adicionado
     * @param turnoNovo O turno do servico que esta sendo adicionado
     * @param escalaAtualId ID da escala atual (para excluir da busca)
     * @throws BusinessException se violar o descanso minimo
     */
    private void validarDescansoMinimo(Gcm gcm, LocalDate data, Turno turnoNovo, Long escalaAtualId) {
        LocalDate dataAnterior = data.minusDays(1);
        LocalDate dataPosterior = data.plusDays(1);

        List<EscalaItem> servicosAdjacentes = itemRepository.findServicosEmDiasAdjacentesExcluindoEscala(
            gcm, dataAnterior, dataPosterior, escalaAtualId);

        for (EscalaItem servicoExistente : servicosAdjacentes) {
            Turno turnoExistente = servicoExistente.getEscala().getTurno();
            LocalDate dataExistente = servicoExistente.getData();

            long horasDescanso = calcularHorasDescanso(turnoExistente, turnoNovo, dataExistente, data);

            if (horasDescanso < HORAS_DESCANSO_MINIMO) {
                String dataFormatada = data.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                String dataExistenteFormatada = dataExistente.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                throw new com.demo.MVPGCM.exception.BusinessException(
                    String.format("GCM %s teria apenas %dh de descanso entre os turnos. " +
                        "CLT Art. 66 exige minimo de %dh. " +
                        "Conflito: %s (%s) e %s (%s).",
                        gcm.getNome(),
                        horasDescanso,
                        HORAS_DESCANSO_MINIMO,
                        turnoExistente.getNome(), dataExistenteFormatada,
                        turnoNovo.getNome(), dataFormatada));
            }
        }
    }

    /**
     * Verifica se o descanso minimo seria violado (versao sem excecao).
     * Retorna mensagem de erro ou null se estiver OK.
     * Usado para verificacao durante geracao automatica.
     *
     * @param gcm O GCM a ser validado
     * @param data A data do servico
     * @param turnoNovo O turno do servico
     * @param escalaAtualId ID da escala atual
     * @return Mensagem de erro ou null se nao houver violacao
     */
    public String verificarViolacaoDescanso(Gcm gcm, LocalDate data, Turno turnoNovo, Long escalaAtualId) {
        LocalDate dataAnterior = data.minusDays(1);
        LocalDate dataPosterior = data.plusDays(1);

        List<EscalaItem> servicosAdjacentes = itemRepository.findServicosEmDiasAdjacentesExcluindoEscala(
            gcm, dataAnterior, dataPosterior, escalaAtualId);

        for (EscalaItem servicoExistente : servicosAdjacentes) {
            Turno turnoExistente = servicoExistente.getEscala().getTurno();
            LocalDate dataExistente = servicoExistente.getData();

            long horasDescanso = calcularHorasDescanso(turnoExistente, turnoNovo, dataExistente, data);

            if (horasDescanso < HORAS_DESCANSO_MINIMO) {
                return String.format("Apenas %dh de descanso (minimo %dh) - conflito com turno %s em %s",
                    horasDescanso, HORAS_DESCANSO_MINIMO,
                    turnoExistente.getNome(),
                    dataExistente.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")));
            }
        }
        return null;
    }

    /**
     * Calcula as horas de descanso entre dois turnos em dias diferentes.
     *
     * Exemplos:
     * - Turno 06:00-18:00 no dia 1 e Turno 06:00-18:00 no dia 2 = 12h de descanso (18:00 ate 06:00)
     * - Turno 18:00-06:00 no dia 1 (termina dia 2 as 06:00) e Turno 08:00-20:00 no dia 2 = 2h de descanso
     * - Turno 06:00-18:00 no dia 1 e Turno 18:00-06:00 no dia 1 = 0h de descanso
     *
     * @param turnoAnterior O turno que termina primeiro
     * @param turnoProximo O turno que comeca depois
     * @param dataAnterior Data do turno anterior
     * @param dataProxima Data do turno proximo
     * @return Horas de descanso entre os turnos
     */
    private long calcularHorasDescanso(Turno turnoAnterior, Turno turnoProximo, LocalDate dataAnterior, LocalDate dataProxima) {
        // Determinar qual turno vem primeiro cronologicamente
        Turno primeiro, segundo;
        LocalDate dataPrimeiro, dataSegundo;

        if (dataAnterior.isBefore(dataProxima)) {
            primeiro = turnoAnterior;
            dataPrimeiro = dataAnterior;
            segundo = turnoProximo;
            dataSegundo = dataProxima;
        } else {
            primeiro = turnoProximo;
            dataPrimeiro = dataProxima;
            segundo = turnoAnterior;
            dataSegundo = dataAnterior;
        }

        // Calcular quando o primeiro turno termina
        LocalDateTime fimPrimeiro;
        if (primeiro.isNoturno()) {
            // Turno noturno termina no dia seguinte
            fimPrimeiro = LocalDateTime.of(dataPrimeiro.plusDays(1), primeiro.getHorarioFim());
        } else {
            fimPrimeiro = LocalDateTime.of(dataPrimeiro, primeiro.getHorarioFim());
        }

        // Calcular quando o segundo turno comeca
        LocalDateTime inicioSegundo = LocalDateTime.of(dataSegundo, segundo.getHorarioInicio());

        // Calcular diferenca
        Duration descanso = Duration.between(fimPrimeiro, inicioSegundo);

        // Se o descanso for negativo, significa sobreposicao (0 horas de descanso)
        return Math.max(0, descanso.toHours());
    }

    /**
     * Retorna mensagem de alerta se o GCM tiver pendencias (CNH vencida, porte vencido, etc).
     * Nao impede a escala, apenas alerta.
     */
    public String getAlertaGcmParaEscala(Gcm gcm) {
        List<String> alertas = new ArrayList<>();

        if (gcm.isCnhVencida()) {
            alertas.add("CNH vencida");
        } else if (gcm.isCnhProximaVencer()) {
            alertas.add("CNH proxima de vencer");
        }

        if (gcm.isPorteVencido()) {
            alertas.add("Porte de arma vencido");
        } else if (gcm.isPorteProximoVencer()) {
            alertas.add("Porte de arma proximo de vencer");
        }

        if (gcm.isAvaliacaoPsicologicaVencida()) {
            alertas.add("Avaliacao psicologica vencida");
        }

        if (gcm.isTreinamentoTiroVencido()) {
            alertas.add("Treinamento de tiro vencido");
        }

        return alertas.isEmpty() ? null : String.join(", ", alertas);
    }

    // === Estatisticas ===

    public Map<String, Object> getEstatisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalEscalas", escalaRepository.count());
        stats.put("escalasRascunho", escalaRepository.countByStatus(StatusEscala.RASCUNHO));
        stats.put("escalasPublicadas", escalaRepository.countByStatus(StatusEscala.PUBLICADA));
        stats.put("totalTurnos", turnoService.contarAtivos());
        stats.put("gcmsDisponiveis", gcmService.contarDisponiveis());
        return stats;
    }

    public Map<String, Object> getEstatisticasEscala(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalServicos", escala.getTotalServicos());
        stats.put("totalFolgas", escala.getTotalFolgas());
        stats.put("totalAusencias", escala.getTotalAusencias());
        stats.put("totalItens", escala.getItens().size());
        stats.put("gcmsEscalados", itemRepository.countGcmsNaEscala(escala));
        stats.put("diasComDeficit", getDiasComDeficit(escalaId).size());
        stats.put("diasCobertos", getCoberturaPorDia(escalaId).size());
        stats.put("minimoAgentes", escala.getTurno().getMinimoAgentes());
        return stats;
    }

    // === GCMs Disponiveis ===

    public List<Gcm> getGcmsDisponiveis() {
        return gcmService.listarDisponiveis();
    }

    public List<Gcm> getGcmsNaEscala(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return List.of();
        return itemRepository.findGcmsNaEscala(escala);
    }

    public Map<Gcm, Long> getServicosPorGcm(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();

        List<EscalaItem> itens = itemRepository.findByEscalaAndTipo(escala, TipoEscalaItem.SERVICO);
        Map<Gcm, Long> contagem = new LinkedHashMap<>();

        for (EscalaItem item : itens) {
            contagem.merge(item.getGcm(), 1L, Long::sum);
        }

        return contagem;
    }

    // === Listas auxiliares ===

    public StatusEscala[] getStatusDisponiveis() {
        return StatusEscala.values();
    }

    public TipoEscalaItem[] getTiposItemDisponiveis() {
        return TipoEscalaItem.values();
    }

    public List<Integer> getAnosDisponiveis() {
        int anoAtual = LocalDate.now().getYear();
        return List.of(anoAtual - 1, anoAtual, anoAtual + 1);
    }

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

    // === Geracao Automatica de Escala ===

    @Transactional
    public int gerarEscalaAutomatica(Long escalaId, List<Long> gcmIds, Usuario usuario) {
        Escala escala = buscarPorId(escalaId)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (!escala.isPodeEditar()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Esta escala nao pode ser editada");
        }

        if (gcmIds == null || gcmIds.isEmpty()) {
            throw new com.demo.MVPGCM.exception.ValidationException("Selecione pelo menos um GCM");
        }

        RegimeTurno regime = escala.getTurno().getRegime();
        List<LocalDate> diasMes = getDiasMes(escalaId);
        int itensGerados = 0;

        // Para cada GCM, gerar a escala do mes
        for (int gcmIndex = 0; gcmIndex < gcmIds.size(); gcmIndex++) {
            Long gcmId = gcmIds.get(gcmIndex);
            Gcm gcm = gcmService.buscarPorId(gcmId).orElse(null);
            if (gcm == null) continue;

            // Verificar se GCM esta disponivel para escalar
            if (!gcm.isDisponivel()) {
                // GCM em ferias, licenca, afastado, etc - pular ou marcar automaticamente
                continue;
            }

            // Calcular offset inicial baseado no indice do GCM para distribuir turnos
            // Isso faz com que os GCMs nao trabalhem todos no mesmo dia
            int offsetInicial = calcularOffsetGcm(gcmIndex, gcmIds.size(), regime);

            for (int diaIndex = 0; diaIndex < diasMes.size(); diaIndex++) {
                LocalDate dia = diasMes.get(diaIndex);

                // Verificar se ja existe item para este GCM nesta data
                Optional<EscalaItem> existente = itemRepository.findByEscalaAndGcmAndData(escala, gcm, dia);
                if (existente.isPresent()) continue;

                // Calcular se este dia e de servico ou folga
                int posicaoNoCiclo = (diaIndex + offsetInicial) % regime.getCicloTotal();
                TipoEscalaItem tipo = regime.isDiaServico(posicaoNoCiclo)
                    ? TipoEscalaItem.SERVICO
                    : TipoEscalaItem.FOLGA;

                // Verificar conflito com outros turnos (pula se houver conflito para SERVICO)
                if (tipo == TipoEscalaItem.SERVICO) {
                    String conflito = verificarConflitoTurno(gcm, dia, escala.getId());
                    if (conflito != null) {
                        log.debug("Geracao automatica: GCM {} ignorado em {} - conflito com {}",
                            gcm.getMatricula(), dia, conflito);
                        continue;
                    }

                    // Verificar descanso minimo de 11 horas (CLT Art. 66)
                    String violacaoDescanso = verificarViolacaoDescanso(gcm, dia, escala.getTurno(), escala.getId());
                    if (violacaoDescanso != null) {
                        log.debug("Geracao automatica: GCM {} ignorado em {} - {}",
                            gcm.getMatricula(), dia, violacaoDescanso);
                        continue;
                    }
                }

                // Criar o item
                EscalaItem item = new EscalaItem();
                item.setEscala(escala);
                item.setGcm(gcm);
                item.setData(dia);
                item.setTipo(tipo);
                item.setCriadoPor(usuario);

                itemRepository.save(item);
                itensGerados++;
            }
        }

        // Registrar no historico
        if (itensGerados > 0) {
            historicoService.registrarGeracaoAutomatica(escala, itensGerados, usuario);
        }

        return itensGerados;
    }

    // Calcula o offset inicial para distribuir os GCMs nos turnos
    private int calcularOffsetGcm(int gcmIndex, int totalGcms, RegimeTurno regime) {
        int ciclo = regime.getCicloTotal();

        // Para 12x36: ciclo = 2, queremos metade trabalhando cada dia
        // Para 24x72: ciclo = 4, queremos 1/4 trabalhando cada dia
        // Distribuir os GCMs uniformemente pelo ciclo
        return (gcmIndex * ciclo) / totalGcms;
    }

    @Transactional
    public void limparEscala(Long escalaId) {
        limparEscala(escalaId, null);
    }

    @Transactional
    public void limparEscala(Long escalaId, Usuario usuario) {
        Escala escala = buscarPorId(escalaId)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (!escala.isPodeEditar()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Esta escala nao pode ser editada");
        }

        int qtdItens = itemRepository.countByEscala(escala);
        itemRepository.deleteByEscala(escala);

        // Registrar no historico
        if (qtdItens > 0) {
            historicoService.registrarLimpeza(escala, qtdItens, usuario);
        }
    }

    // === Geracao Automatica com EQUIPES A/B ===

    /**
     * Gera escala automatica usando as equipes A e B configuradas no turno.
     * - Equipe A trabalha nos dias impares (1, 3, 5, 7...)
     * - Equipe B trabalha nos dias pares (2, 4, 6, 8...)
     */
    @Transactional
    public int gerarEscalaComEquipes(Long escalaId, Usuario usuario) {
        Escala escala = buscarPorId(escalaId)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (!escala.isPodeEditar()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Esta escala nao pode ser editada");
        }

        Long turnoId = escala.getTurno().getId();

        // Buscar GCMs das equipes
        List<Gcm> equipeA = turnoGcmService.listarGcmsPorEquipe(turnoId, TipoEquipe.EQUIPE_A);
        List<Gcm> equipeB = turnoGcmService.listarGcmsPorEquipe(turnoId, TipoEquipe.EQUIPE_B);

        if (equipeA.isEmpty() && equipeB.isEmpty()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Nenhum GCM configurado nas equipes deste turno. Configure as equipes primeiro em Turnos > Equipes.");
        }

        if (equipeA.isEmpty()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Equipe A esta vazia. Configure pelo menos um GCM na Equipe A.");
        }

        if (equipeB.isEmpty()) {
            throw new com.demo.MVPGCM.exception.BusinessException("Equipe B esta vazia. Configure pelo menos um GCM na Equipe B.");
        }

        List<LocalDate> diasMes = getDiasMes(escalaId);
        int itensGerados = 0;

        for (LocalDate dia : diasMes) {
            int diaDoMes = dia.getDayOfMonth();

            // Determinar qual equipe trabalha neste dia
            TipoEquipe equipeDoDia = TipoEquipe.getEquipeDoDia(diaDoMes);
            List<Gcm> gcmsTrabalham = equipeDoDia == TipoEquipe.EQUIPE_A ? equipeA : equipeB;
            List<Gcm> gcmsFolgam = equipeDoDia == TipoEquipe.EQUIPE_A ? equipeB : equipeA;

            // Gerar SERVICO para quem trabalha
            for (Gcm gcm : gcmsTrabalham) {
                if (!itemRepository.findByEscalaAndGcmAndData(escala, gcm, dia).isPresent()) {
                    // Verificar conflito com outros turnos antes de adicionar SERVICO
                    String conflito = verificarConflitoTurno(gcm, dia, escala.getId());
                    if (conflito != null) {
                        log.debug("Geracao com equipes: GCM {} ignorado em {} - conflito com {}",
                            gcm.getMatricula(), dia, conflito);
                        continue;
                    }

                    // Verificar descanso minimo de 11 horas (CLT Art. 66)
                    String violacaoDescanso = verificarViolacaoDescanso(gcm, dia, escala.getTurno(), escala.getId());
                    if (violacaoDescanso != null) {
                        log.debug("Geracao com equipes: GCM {} ignorado em {} - {}",
                            gcm.getMatricula(), dia, violacaoDescanso);
                        continue;
                    }

                    EscalaItem item = new EscalaItem();
                    item.setEscala(escala);
                    item.setGcm(gcm);
                    item.setData(dia);
                    item.setTipo(TipoEscalaItem.SERVICO);
                    item.setCriadoPor(usuario);
                    itemRepository.save(item);
                    itensGerados++;
                }
            }

            // Gerar FOLGA para quem nao trabalha
            for (Gcm gcm : gcmsFolgam) {
                if (!itemRepository.findByEscalaAndGcmAndData(escala, gcm, dia).isPresent()) {
                    EscalaItem item = new EscalaItem();
                    item.setEscala(escala);
                    item.setGcm(gcm);
                    item.setData(dia);
                    item.setTipo(TipoEscalaItem.FOLGA);
                    item.setCriadoPor(usuario);
                    itemRepository.save(item);
                    itensGerados++;
                }
            }
        }

        // Registrar no historico
        if (itensGerados > 0) {
            historicoService.registrarGeracaoAutomatica(escala, itensGerados, usuario);
        }

        return itensGerados;
    }

    /**
     * Verifica se o turno da escala tem equipes configuradas.
     */
    public boolean turnoTemEquipesConfiguradas(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return false;
        return turnoGcmService.turnoTemEquipes(escala.getTurno().getId());
    }

    /**
     * Retorna estatisticas das equipes do turno da escala.
     */
    public Map<String, Object> getEstatisticasEquipesTurno(Long escalaId) {
        Escala escala = buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();
        return turnoGcmService.getEstatisticasEquipes(escala.getTurno().getId());
    }

    // ==================== METODOS MOBILE ====================

    /**
     * Retorna os proximos servicos de um GCM (para dashboard mobile).
     */
    public List<EscalaItem> getProximosServicosDoGcm(Long gcmId, int limite) {
        LocalDate hoje = LocalDate.now();
        return itemRepository.findProximosServicosPorGcm(gcmId, hoje, TipoEscalaItem.SERVICO)
            .stream()
            .limit(limite)
            .collect(Collectors.toList());
    }

    /**
     * Retorna os servicos de um GCM em um mes especifico (para escala mobile).
     */
    public List<EscalaItem> getServicosDoGcmNoMes(Long gcmId, int mes, int ano) {
        return itemRepository.findByGcmIdAndMesAno(gcmId, mes, ano);
    }
}
