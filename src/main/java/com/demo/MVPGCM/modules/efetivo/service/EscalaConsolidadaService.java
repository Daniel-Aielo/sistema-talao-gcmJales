package com.demo.MVPGCM.modules.efetivo.service;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaConsolidadaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EscalaConsolidadaService {

    private final EscalaConsolidadaRepository consolidadaRepository;
    private final EscalaRepository escalaRepository;
    private final TurnoRepository turnoRepository;

    /**
     * Lista todas as consolidadas ordenadas por ano/mes.
     */
    public List<EscalaConsolidada> listarTodas() {
        return consolidadaRepository.findAllByOrderByAnoDescMesDesc();
    }

    /**
     * Lista consolidadas de um ano especifico.
     */
    public List<EscalaConsolidada> listarPorAno(Integer ano) {
        return consolidadaRepository.findByAnoComEscalas(ano);
    }

    /**
     * Lista consolidadas com filtros.
     */
    public List<EscalaConsolidada> listarComFiltros(Integer ano, StatusEscala status) {
        return consolidadaRepository.findComFiltros(ano, status);
    }

    /**
     * Busca consolidada por ID.
     */
    public Optional<EscalaConsolidada> buscarPorId(Long id) {
        return consolidadaRepository.findById(id);
    }

    /**
     * Busca consolidada por ID com escalas carregadas.
     */
    public Optional<EscalaConsolidada> buscarPorIdComEscalas(Long id) {
        return consolidadaRepository.findByIdComEscalas(id);
    }

    /**
     * Busca consolidada por mes/ano.
     */
    public Optional<EscalaConsolidada> buscarPorMesAno(Integer mes, Integer ano) {
        return consolidadaRepository.findByMesAndAno(mes, ano);
    }

    /**
     * Verifica se ja existe consolidada para o mes/ano.
     */
    public boolean existePorMesAno(Integer mes, Integer ano) {
        return consolidadaRepository.existsByMesAndAno(mes, ano);
    }

    /**
     * Cria uma nova escala consolidada e gera automaticamente
     * uma escala individual para cada turno ativo.
     * Se ja existirem escalas para o mes/ano, vincula-as a nova consolidada.
     */
    @Transactional
    public EscalaConsolidada criar(Integer mes, Integer ano, Boolean inverterPares, Usuario criadoPor) {
        // Verifica se ja existe consolidada
        if (existePorMesAno(mes, ano)) {
            throw new IllegalArgumentException("Ja existe uma escala para " + mes + "/" + ano);
        }

        // Busca todos os turnos ativos
        List<Turno> turnosAtivos = turnoRepository.findByAtivoTrueOrderByHorarioInicioAsc();
        if (turnosAtivos.isEmpty()) {
            throw new IllegalStateException("Nao ha turnos ativos cadastrados. Cadastre turnos antes de criar escalas.");
        }

        // Cria a consolidada
        EscalaConsolidada consolidada = EscalaConsolidada.builder()
            .mes(mes)
            .ano(ano)
            .status(StatusEscala.RASCUNHO)
            .inverterPares(inverterPares != null ? inverterPares : false)
            .criadoPor(criadoPor)
            .dataCriacao(LocalDateTime.now())
            .build();

        // Salva a consolidada primeiro para obter o ID
        consolidada = consolidadaRepository.save(consolidada);

        // Busca escalas existentes para o mes/ano (orfas, sem consolidada)
        List<Escala> escalasExistentes = escalaRepository.findByMesAndAno(mes, ano);

        // Cria ou vincula escala para cada turno ativo
        for (Turno turno : turnosAtivos) {
            // Verifica se ja existe escala para este turno
            Escala escalaExistente = escalasExistentes.stream()
                .filter(e -> e.getTurno().getId().equals(turno.getId()))
                .findFirst()
                .orElse(null);

            if (escalaExistente != null) {
                // Vincula escala existente a consolidada
                escalaExistente.setConsolidada(consolidada);
                escalaRepository.save(escalaExistente);
                consolidada.getEscalas().add(escalaExistente);
            } else {
                // Cria nova escala
                Escala escala = new Escala();
                escala.setMes(mes);
                escala.setAno(ano);
                escala.setTurno(turno);
                escala.setStatus(StatusEscala.RASCUNHO);
                escala.setCriadoPor(criadoPor);
                escala.setConsolidada(consolidada);

                escalaRepository.save(escala);
                consolidada.getEscalas().add(escala);
            }
        }

        return consolidada;
    }

    /**
     * Metodo de conveniencia - cria sem inverter pares.
     */
    @Transactional
    public EscalaConsolidada criar(Integer mes, Integer ano, Usuario criadoPor) {
        return criar(mes, ano, false, criadoPor);
    }

    /**
     * Publica a escala consolidada e todas as escalas individuais.
     */
    @Transactional
    public EscalaConsolidada publicar(Long id, Usuario publicadoPor) {
        EscalaConsolidada consolidada = consolidadaRepository.findByIdComEscalas(id)
            .orElseThrow(() -> new IllegalArgumentException("Escala consolidada nao encontrada"));

        if (!consolidada.isPodePublicar()) {
            throw new IllegalStateException("Escala consolidada nao pode ser publicada");
        }

        LocalDateTime agora = LocalDateTime.now();

        // Publica a consolidada
        consolidada.setStatus(StatusEscala.PUBLICADA);
        consolidada.setPublicadoPor(publicadoPor);
        consolidada.setDataPublicacao(agora);

        // Publica todas as escalas individuais
        for (Escala escala : consolidada.getEscalas()) {
            escala.setStatus(StatusEscala.PUBLICADA);
            escala.setPublicadoPor(publicadoPor);
            escala.setDataPublicacao(agora);
        }

        return consolidadaRepository.save(consolidada);
    }

    /**
     * Exclui uma escala consolidada (apenas se em rascunho).
     */
    @Transactional
    public void excluir(Long id) {
        EscalaConsolidada consolidada = consolidadaRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Escala consolidada nao encontrada"));

        if (!consolidada.isPodeExcluir()) {
            throw new IllegalStateException("Escala consolidada nao pode ser excluida");
        }

        consolidadaRepository.delete(consolidada);
    }

    /**
     * Cria escala para o proximo mes baseado em uma escala existente.
     * Calcula automaticamente se precisa inverter os pares para manter continuidade.
     */
    @Transactional
    public EscalaConsolidada criarProximoMes(Long escalaAtualId, Usuario criadoPor) {
        EscalaConsolidada escalaAtual = consolidadaRepository.findById(escalaAtualId)
            .orElseThrow(() -> new IllegalArgumentException("Escala nao encontrada"));

        // Calcular proximo mes/ano
        int proximoMes = escalaAtual.getMes() + 1;
        int proximoAno = escalaAtual.getAno();
        if (proximoMes > 12) {
            proximoMes = 1;
            proximoAno++;
        }

        // Verificar se ja existe escala para o proximo mes
        if (existePorMesAno(proximoMes, proximoAno)) {
            throw new IllegalArgumentException("Ja existe uma escala para " + proximoMes + "/" + proximoAno);
        }

        // Calcular se precisa inverter os pares
        // Se o mes atual termina em dia impar (31, 29, etc), o proximo mes precisa inverter
        java.time.YearMonth ymAtual = java.time.YearMonth.of(escalaAtual.getAno(), escalaAtual.getMes());
        int ultimoDiaMesAtual = ymAtual.lengthOfMonth();
        boolean mesAtualTerminaImpar = ultimoDiaMesAtual % 2 == 1;

        // Se o mes atual ja estava invertido, a logica inverte novamente
        boolean inverterAtual = escalaAtual.getInverterPares() != null && escalaAtual.getInverterPares();
        boolean inverterProximo = mesAtualTerminaImpar ? !inverterAtual : inverterAtual;

        // Criar a escala do proximo mes
        return criar(proximoMes, proximoAno, inverterProximo, criadoPor);
    }

    /**
     * Retorna informacoes sobre o proximo mes (para exibir no botao).
     */
    public String getDescricaoProximoMes(Long escalaAtualId) {
        EscalaConsolidada escalaAtual = consolidadaRepository.findById(escalaAtualId).orElse(null);
        if (escalaAtual == null) return "";

        int proximoMes = escalaAtual.getMes() + 1;
        int proximoAno = escalaAtual.getAno();
        if (proximoMes > 12) {
            proximoMes = 1;
            proximoAno++;
        }

        String[] meses = {"", "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                          "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        return meses[proximoMes] + "/" + proximoAno;
    }

    /**
     * Retorna anos disponiveis para filtro.
     */
    public List<Integer> listarAnosDisponiveis() {
        List<EscalaConsolidada> todas = consolidadaRepository.findAllByOrderByAnoDescMesDesc();
        return todas.stream()
            .map(EscalaConsolidada::getAno)
            .distinct()
            .toList();
    }

    /**
     * Conta consolidadas por status.
     */
    public long contarPorStatus(StatusEscala status) {
        return consolidadaRepository.countByStatus(status);
    }
}
