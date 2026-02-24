package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.EscalaRepository;
import com.demo.MVPGCM.repository.EscalaItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EscalaService {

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
            throw new RuntimeException("Ja existe uma escala para este turno neste periodo");
        }

        Escala escala = new Escala();
        escala.setMes(mes);
        escala.setAno(ano);
        escala.setTurno(turno);
        escala.setStatus(StatusEscala.RASCUNHO);
        escala.setCriadoPor(usuario);

        return escalaRepository.save(escala);
    }

    @Transactional
    public Escala publicar(Long id, Usuario usuario) {
        Escala escala = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (escala.getStatus() != StatusEscala.RASCUNHO) {
            throw new RuntimeException("Apenas escalas em rascunho podem ser publicadas");
        }

        List<String> erros = validarParaPublicacao(escala);
        if (!erros.isEmpty()) {
            throw new RuntimeException("Erros de validacao: " + String.join(", ", erros));
        }

        escala.setStatus(StatusEscala.PUBLICADA);
        escala.setPublicadoPor(usuario);
        escala.setDataPublicacao(java.time.LocalDateTime.now());

        return escalaRepository.save(escala);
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
            throw new RuntimeException("Apenas escalas em rascunho podem ser excluidas");
        }

        escalaRepository.delete(escala);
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
            throw new RuntimeException("Esta escala nao pode ser editada");
        }

        Gcm gcm = gcmService.buscarPorId(gcmId)
            .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

        // Verificar se ja existe item para este GCM nesta data
        Optional<EscalaItem> existente = itemRepository.findByEscalaAndGcmAndData(escala, gcm, data);
        if (existente.isPresent()) {
            throw new RuntimeException("Ja existe um registro para este GCM nesta data");
        }

        EscalaItem item = new EscalaItem();
        item.setEscala(escala);
        item.setGcm(gcm);
        item.setData(data);
        item.setTipo(tipo);
        item.setObservacao(observacao);
        item.setCriadoPor(usuario);

        return itemRepository.save(item);
    }

    @Transactional
    public void removerItem(Long itemId) {
        EscalaItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new RuntimeException("Item nao encontrado"));

        if (!item.getEscala().isPodeEditar()) {
            throw new RuntimeException("Esta escala nao pode ser editada");
        }

        itemRepository.delete(item);
    }

    @Transactional
    public EscalaItem atualizarItem(Long itemId, TipoEscalaItem tipo, String observacao) {
        EscalaItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new RuntimeException("Item nao encontrado"));

        if (!item.getEscala().isPodeEditar()) {
            throw new RuntimeException("Esta escala nao pode ser editada");
        }

        item.setTipo(tipo);
        item.setObservacao(observacao);

        return itemRepository.save(item);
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

        return erros;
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
            throw new RuntimeException("Esta escala nao pode ser editada");
        }

        if (gcmIds == null || gcmIds.isEmpty()) {
            throw new RuntimeException("Selecione pelo menos um GCM");
        }

        RegimeTurno regime = escala.getTurno().getRegime();
        List<LocalDate> diasMes = getDiasMes(escalaId);
        int itensGerados = 0;

        // Para cada GCM, gerar a escala do mes
        for (int gcmIndex = 0; gcmIndex < gcmIds.size(); gcmIndex++) {
            Long gcmId = gcmIds.get(gcmIndex);
            Gcm gcm = gcmService.buscarPorId(gcmId).orElse(null);
            if (gcm == null) continue;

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
        Escala escala = buscarPorId(escalaId)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        if (!escala.isPodeEditar()) {
            throw new RuntimeException("Esta escala nao pode ser editada");
        }

        itemRepository.deleteByEscala(escala);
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
            throw new RuntimeException("Esta escala nao pode ser editada");
        }

        Long turnoId = escala.getTurno().getId();

        // Buscar GCMs das equipes
        List<Gcm> equipeA = turnoGcmService.listarGcmsPorEquipe(turnoId, TipoEquipe.EQUIPE_A);
        List<Gcm> equipeB = turnoGcmService.listarGcmsPorEquipe(turnoId, TipoEquipe.EQUIPE_B);

        if (equipeA.isEmpty() && equipeB.isEmpty()) {
            throw new RuntimeException("Nenhum GCM configurado nas equipes deste turno. Configure as equipes primeiro em Turnos > Equipes.");
        }

        if (equipeA.isEmpty()) {
            throw new RuntimeException("Equipe A esta vazia. Configure pelo menos um GCM na Equipe A.");
        }

        if (equipeB.isEmpty()) {
            throw new RuntimeException("Equipe B esta vazia. Configure pelo menos um GCM na Equipe B.");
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
}
