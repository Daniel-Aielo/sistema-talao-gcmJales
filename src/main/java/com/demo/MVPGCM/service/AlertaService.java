package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.frota.model.ViaturaChecklist;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.model.ViaturaEquipamento;
import com.demo.MVPGCM.modules.efetivo.model.TipoEscalaItem;
import com.demo.MVPGCM.modules.efetivo.model.EscalaOcorrencia;
import com.demo.MVPGCM.model.Alerta;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaEquipamentoRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaChecklistRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaOcorrenciaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlertaService {

    private static final Logger log = LoggerFactory.getLogger(AlertaService.class);

    /** Limite maximo de alertas para evitar OutOfMemoryError */
    private static final int LIMITE_MAXIMO_ALERTAS = 500;

    @Autowired
    private ViaturaRepository viaturaRepository;

    @Autowired
    private ViaturaEquipamentoRepository equipamentoRepository;

    @Autowired
    private ViaturaChecklistRepository checklistRepository;

    @Autowired
    private EscalaRepository escalaRepository;

    @Autowired
    private EscalaOcorrenciaRepository ocorrenciaRepository;

    @Autowired
    private GcmRepository gcmRepository;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Busca todos os alertas ativos do sistema (com limite padrao)
     */
    public List<Alerta> buscarTodosAlertas() {
        return buscarTodosAlertas(LIMITE_MAXIMO_ALERTAS);
    }

    /**
     * Busca alertas ativos do sistema com limite especificado
     * @param limite Numero maximo de alertas a retornar
     */
    public List<Alerta> buscarTodosAlertas(int limite) {
        log.debug("Buscando alertas com limite: {}", limite);
        List<Alerta> alertas = new ArrayList<>();

        try {
            // Alertas de viaturas (apenas com alertas pendentes)
            alertas.addAll(buscarAlertasViaturas());
        } catch (Exception e) {
            log.error("Erro ao buscar alertas de viaturas: {}", e.getMessage());
        }

        try {
            // Alertas de equipamentos (apenas vencidos/proximos)
            alertas.addAll(buscarAlertasEquipamentos());
        } catch (Exception e) {
            log.error("Erro ao buscar alertas de equipamentos: {}", e.getMessage());
        }

        try {
            // Alertas de checklists com problemas (ultimas 24h)
            alertas.addAll(buscarAlertasChecklists());
        } catch (Exception e) {
            log.error("Erro ao buscar alertas de checklists: {}", e.getMessage());
        }

        try {
            // Alertas de escalas
            alertas.addAll(buscarAlertasEscalas());
        } catch (Exception e) {
            log.error("Erro ao buscar alertas de escalas: {}", e.getMessage());
        }

        try {
            // Alertas de ocorrencias (ausencias sem cobertura)
            alertas.addAll(buscarAlertasOcorrencias());
        } catch (Exception e) {
            log.error("Erro ao buscar alertas de ocorrencias: {}", e.getMessage());
        }

        try {
            // Alertas de GCMs (documentacao, capacitacao)
            alertas.addAll(buscarAlertasGcms());
        } catch (Exception e) {
            log.error("Erro ao buscar alertas de GCMs: {}", e.getMessage());
        }

        // Ordenar por tipo (criticos primeiro) e depois por data
        alertas.sort((a, b) -> {
            int tipoCompare = a.getTipo().ordinal() - b.getTipo().ordinal();
            if (tipoCompare != 0) return tipoCompare;
            if (a.getDataReferencia() == null) return 1;
            if (b.getDataReferencia() == null) return -1;
            return a.getDataReferencia().compareTo(b.getDataReferencia());
        });

        // Aplicar limite para evitar OutOfMemoryError
        if (alertas.size() > limite) {
            log.warn("Numero de alertas ({}) excede o limite ({}). Truncando.", alertas.size(), limite);
            return alertas.subList(0, limite);
        }

        log.debug("Retornando {} alertas", alertas.size());
        return alertas;
    }

    /**
     * Busca alertas de viaturas (documentacao e manutencao)
     * Otimizado: usa query que filtra apenas viaturas com alertas pendentes
     */
    public List<Alerta> buscarAlertasViaturas() {
        List<Alerta> alertas = new ArrayList<>();
        LocalDate hoje = LocalDate.now();
        LocalDate limiteAlerta = hoje.plusDays(30);

        // Buscar apenas viaturas com alertas (documentacao ou manutencao)
        List<Viatura> viaturas = viaturaRepository.findComAlertas(limiteAlerta, limiteAlerta, hoje.plusDays(15));

        log.debug("Viaturas com alertas encontradas: {}", viaturas.size());

        for (Viatura v : viaturas) {
            // Licenciamento
            if (v.isLicenciamentoVencido()) {
                Alerta a = new Alerta(
                    v.getId(), "VIATURA",
                    v.getPrefixoPlaca(),
                    "Licenciamento VENCIDO em " + v.getVencimentoLicenciamento().format(DATE_FORMAT),
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.DOCUMENTACAO,
                    "/cadastros/viaturas/ver/" + v.getId()
                );
                a.setDataReferencia(v.getVencimentoLicenciamento());
                alertas.add(a);
            } else if (v.isLicenciamentoProximoVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), v.getVencimentoLicenciamento());
                Alerta a = new Alerta(
                    v.getId(), "VIATURA",
                    v.getPrefixoPlaca(),
                    "Licenciamento vence em " + dias + " dias (" + v.getVencimentoLicenciamento().format(DATE_FORMAT) + ")",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.DOCUMENTACAO,
                    "/cadastros/viaturas/ver/" + v.getId()
                );
                a.setDataReferencia(v.getVencimentoLicenciamento());
                alertas.add(a);
            }

            // Seguro
            if (v.isSeguroVencido()) {
                Alerta a = new Alerta(
                    v.getId(), "VIATURA",
                    v.getPrefixoPlaca(),
                    "Seguro VENCIDO em " + v.getVencimentoSeguro().format(DATE_FORMAT),
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.DOCUMENTACAO,
                    "/cadastros/viaturas/ver/" + v.getId()
                );
                a.setDataReferencia(v.getVencimentoSeguro());
                alertas.add(a);
            } else if (v.isSeguroProximoVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), v.getVencimentoSeguro());
                Alerta a = new Alerta(
                    v.getId(), "VIATURA",
                    v.getPrefixoPlaca(),
                    "Seguro vence em " + dias + " dias (" + v.getVencimentoSeguro().format(DATE_FORMAT) + ")",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.DOCUMENTACAO,
                    "/cadastros/viaturas/ver/" + v.getId()
                );
                a.setDataReferencia(v.getVencimentoSeguro());
                alertas.add(a);
            }

            // Troca de oleo
            if (v.isPrecisaTrocaOleo()) {
                int kmPassado = v.getKmAtual() - v.getKmProximaTrocaOleo();
                Alerta a = new Alerta(
                    v.getId(), "VIATURA",
                    v.getPrefixoPlaca(),
                    "Troca de oleo atrasada (" + kmPassado + " km alem do previsto)",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.MANUTENCAO,
                    "/cadastros/viaturas/ver/" + v.getId()
                );
                alertas.add(a);
            }

            // Revisao por KM
            if (v.isPrecisaRevisao()) {
                int kmPassado = v.getKmAtual() - v.getKmProximaRevisao();
                Alerta a = new Alerta(
                    v.getId(), "VIATURA",
                    v.getPrefixoPlaca(),
                    "Revisao atrasada (" + kmPassado + " km alem do previsto)",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.MANUTENCAO,
                    "/cadastros/viaturas/ver/" + v.getId()
                );
                alertas.add(a);
            }

            // Revisao por data
            if (v.isRevisaoProximaVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), v.getDataProximaRevisao());
                String msg = dias < 0
                    ? "Revisao ATRASADA (" + Math.abs(dias) + " dias)"
                    : "Revisao em " + dias + " dias (" + v.getDataProximaRevisao().format(DATE_FORMAT) + ")";
                Alerta a = new Alerta(
                    v.getId(), "VIATURA",
                    v.getPrefixoPlaca(),
                    msg,
                    dias < 0 ? Alerta.TipoAlerta.CRITICO : Alerta.TipoAlerta.ATENCAO,
                    Alerta.CategoriaAlerta.MANUTENCAO,
                    "/cadastros/viaturas/ver/" + v.getId()
                );
                a.setDataReferencia(v.getDataProximaRevisao());
                alertas.add(a);
            }
        }

        return alertas;
    }

    /**
     * Busca alertas de equipamentos vencidos ou a vencer
     * Otimizado: busca apenas equipamentos com problemas
     */
    public List<Alerta> buscarAlertasEquipamentos() {
        List<Alerta> alertas = new ArrayList<>();
        LocalDate limiteValidade = LocalDate.now().plusDays(30);

        // Buscar apenas equipamentos vencidos, proximos de vencer ou inoperantes
        List<ViaturaEquipamento> equipamentos = equipamentoRepository.findComAlertasPendentes(limiteValidade);

        log.debug("Equipamentos com alertas encontrados: {}", equipamentos.size());

        for (ViaturaEquipamento eq : equipamentos) {
            if (eq.isVencido()) {
                Alerta a = new Alerta(
                    eq.getId(), "EQUIPAMENTO",
                    eq.getViatura().getPrefixoPlaca() + " - " + eq.getTipo().getDescricao(),
                    eq.getDescricao() + " VENCIDO em " + eq.getDataValidade().format(DATE_FORMAT),
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.EQUIPAMENTO,
                    "/equipamentos/viatura/" + eq.getViatura().getId()
                );
                a.setDataReferencia(eq.getDataValidade());
                alertas.add(a);
            } else if (eq.isProximoVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), eq.getDataValidade());
                Alerta a = new Alerta(
                    eq.getId(), "EQUIPAMENTO",
                    eq.getViatura().getPrefixoPlaca() + " - " + eq.getTipo().getDescricao(),
                    eq.getDescricao() + " vence em " + dias + " dias",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.EQUIPAMENTO,
                    "/equipamentos/viatura/" + eq.getViatura().getId()
                );
                a.setDataReferencia(eq.getDataValidade());
                alertas.add(a);
            }

            if (!eq.getOperacional()) {
                Alerta a = new Alerta(
                    eq.getId(), "EQUIPAMENTO",
                    eq.getViatura().getPrefixoPlaca() + " - " + eq.getTipo().getDescricao(),
                    eq.getDescricao() + " INOPERANTE",
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.EQUIPAMENTO,
                    "/equipamentos/viatura/" + eq.getViatura().getId()
                );
                alertas.add(a);
            }
        }

        return alertas;
    }

    /**
     * Busca alertas de checklists com problemas nas ultimas 24h
     */
    public List<Alerta> buscarAlertasChecklists() {
        List<Alerta> alertas = new ArrayList<>();
        LocalDateTime ontem = LocalDateTime.now().minusHours(24);
        LocalDateTime agora = LocalDateTime.now();

        List<ViaturaChecklist> checklists = checklistRepository.findByDataHoraBetween(ontem, agora);

        for (ViaturaChecklist c : checklists) {
            if (c.temProblemasCriticos()) {
                int problemas = c.contarProblemas();
                String descAvaria = c.getPossuiAvaria() ? " com AVARIA" : "";
                Alerta a = new Alerta(
                    c.getId(), "CHECKLIST",
                    c.getViatura().getPrefixoPlaca() + " - " + c.getTipo().getDescricao(),
                    problemas + " problema(s)" + descAvaria + " no checklist",
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.CHECKLIST,
                    "/checklists/ver/" + c.getId()
                );
                a.setDataReferencia(c.getDataHora().toLocalDate());
                alertas.add(a);
            }
        }

        return alertas;
    }

    /**
     * Contadores para exibicao rapida
     */
    public Map<String, Object> getContadores() {
        List<Alerta> alertas = buscarTodosAlertas();

        Map<String, Object> contadores = new HashMap<>();
        contadores.put("total", alertas.size());
        contadores.put("criticos", (int) alertas.stream().filter(a -> a.getTipo() == Alerta.TipoAlerta.CRITICO).count());
        contadores.put("urgentes", (int) alertas.stream().filter(a -> a.getTipo() == Alerta.TipoAlerta.URGENTE).count());
        contadores.put("atencao", (int) alertas.stream().filter(a -> a.getTipo() == Alerta.TipoAlerta.ATENCAO).count());

        // Por categoria
        contadores.put("documentacao", (int) alertas.stream().filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.DOCUMENTACAO).count());
        contadores.put("manutencao", (int) alertas.stream().filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.MANUTENCAO).count());
        contadores.put("equipamentos", (int) alertas.stream().filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.EQUIPAMENTO).count());
        contadores.put("checklists", (int) alertas.stream().filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.CHECKLIST).count());
        contadores.put("escalas", (int) alertas.stream().filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.ESCALA).count());
        contadores.put("ocorrencias", (int) alertas.stream().filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.OCORRENCIA).count());
        contadores.put("gcms", (int) alertas.stream().filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.GCM).count());

        return contadores;
    }

    /**
     * Alertas por viatura especifica
     */
    public List<Alerta> buscarAlertasPorViatura(Long viaturaId) {
        return buscarTodosAlertas().stream()
            .filter(a -> viaturaId.equals(a.getEntidadeId()) ||
                        (a.getEntidadeTipo().equals("EQUIPAMENTO") &&
                         a.getLinkAcao().contains("/viatura/" + viaturaId)))
            .collect(Collectors.toList());
    }

    /**
     * Busca alertas de escalas
     */
    public List<Alerta> buscarAlertasEscalas() {
        List<Alerta> alertas = new ArrayList<>();
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        // Buscar escalas do mes atual
        List<Escala> escalasDoMes = escalaRepository.findByMesAndAno(mesAtual, anoAtual);

        // Verificar se tem escala do mes atual ainda em rascunho
        for (Escala escala : escalasDoMes) {
            if (escala.getStatus() == StatusEscala.RASCUNHO) {
                Alerta a = new Alerta(
                    escala.getId(), "ESCALA",
                    escala.getTurno().getNome() + " - " + escala.getMesAnoFormatado(),
                    "Escala ainda em RASCUNHO (nao publicada)",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.ESCALA,
                    "/efetivo/escalas/" + escala.getId() + "/editar"
                );
                alertas.add(a);
            }

            // Verificar cobertura minima
            if (escala.getStatus() == StatusEscala.PUBLICADA) {
                int minimoAgentes = escala.getTurno().getMinimoAgentes();
                if (minimoAgentes > 0) {
                    // Verificar dias restantes do mes com cobertura insuficiente
                    List<LocalDate> diasRestantes = new ArrayList<>();
                    LocalDate primeiroDia = hoje;
                    LocalDate ultimoDia = LocalDate.of(anoAtual, mesAtual, 1).plusMonths(1).minusDays(1);

                    for (LocalDate dia = primeiroDia; !dia.isAfter(ultimoDia); dia = dia.plusDays(1)) {
                        diasRestantes.add(dia);
                    }

                    // Contar GCMs escalados por dia
                    Map<LocalDate, Long> coberturaPorDia = escala.getItens().stream()
                        .filter(item -> item.getTipo() == TipoEscalaItem.SERVICO)
                        .filter(item -> !item.getData().isBefore(hoje))
                        .collect(Collectors.groupingBy(EscalaItem::getData, Collectors.counting()));

                    int diasComDeficit = 0;
                    for (LocalDate dia : diasRestantes) {
                        long cobertura = coberturaPorDia.getOrDefault(dia, 0L);
                        if (cobertura < minimoAgentes) {
                            diasComDeficit++;
                        }
                    }

                    if (diasComDeficit > 0) {
                        Alerta.TipoAlerta tipo = diasComDeficit > 5 ? Alerta.TipoAlerta.CRITICO : Alerta.TipoAlerta.URGENTE;
                        Alerta a = new Alerta(
                            escala.getId(), "ESCALA",
                            escala.getTurno().getNome() + " - " + escala.getMesAnoFormatado(),
                            diasComDeficit + " dia(s) com cobertura insuficiente (min: " + minimoAgentes + " agentes)",
                            tipo,
                            Alerta.CategoriaAlerta.ESCALA,
                            "/efetivo/escalas/" + escala.getId()
                        );
                        alertas.add(a);
                    }
                }
            }
        }

        // Verificar se proximo mes tem escala criada
        int proximoMes = mesAtual == 12 ? 1 : mesAtual + 1;
        int anoProximoMes = mesAtual == 12 ? anoAtual + 1 : anoAtual;

        // Se estamos na segunda metade do mes, alertar sobre proximo mes
        if (hoje.getDayOfMonth() >= 15) {
            List<Escala> escalasProximoMes = escalaRepository.findByMesAndAno(proximoMes, anoProximoMes);
            if (escalasProximoMes.isEmpty()) {
                Alerta a = new Alerta(
                    null, "ESCALA",
                    "Planejamento",
                    "Nenhuma escala criada para " + proximoMes + "/" + anoProximoMes,
                    Alerta.TipoAlerta.ATENCAO,
                    Alerta.CategoriaAlerta.ESCALA,
                    "/efetivo/escalas/nova"
                );
                alertas.add(a);
            }
        }

        return alertas;
    }

    /**
     * Busca alertas de ocorrencias (ausencias sem cobertura)
     */
    public List<Alerta> buscarAlertasOcorrencias() {
        List<Alerta> alertas = new ArrayList<>();
        LocalDate hoje = LocalDate.now();
        int mesAtual = hoje.getMonthValue();
        int anoAtual = hoje.getYear();

        // Buscar escalas publicadas do mes atual
        List<Escala> escalasDoMes = escalaRepository.findByMesAndAno(mesAtual, anoAtual);

        for (Escala escala : escalasDoMes) {
            if (escala.getStatus() != StatusEscala.PUBLICADA) continue;

            // Buscar ausencias sem cobertura
            List<EscalaOcorrencia> ausenciasPendentes = ocorrenciaRepository.findAusenciasSemCobertura(escala);

            // Filtrar apenas as que sao para hoje ou futuro
            List<EscalaOcorrencia> pendentesAtivas = ausenciasPendentes.stream()
                .filter(oc -> !oc.getData().isBefore(hoje))
                .collect(Collectors.toList());

            if (!pendentesAtivas.isEmpty()) {
                // Verificar se tem para hoje (critico) ou futuro (urgente)
                long pendentesHoje = pendentesAtivas.stream()
                    .filter(oc -> oc.getData().equals(hoje))
                    .count();

                if (pendentesHoje > 0) {
                    Alerta a = new Alerta(
                        escala.getId(), "OCORRENCIA",
                        escala.getTurno().getNome() + " - HOJE",
                        pendentesHoje + " ausencia(s) SEM COBERTURA para hoje!",
                        Alerta.TipoAlerta.CRITICO,
                        Alerta.CategoriaAlerta.OCORRENCIA,
                        "/efetivo/escalas/" + escala.getId() + "/ocorrencias"
                    );
                    a.setDataReferencia(hoje);
                    alertas.add(a);
                }

                long pendentesFuturas = pendentesAtivas.size() - pendentesHoje;
                if (pendentesFuturas > 0) {
                    Alerta a = new Alerta(
                        escala.getId(), "OCORRENCIA",
                        escala.getTurno().getNome() + " - " + escala.getMesAnoFormatado(),
                        pendentesFuturas + " ausencia(s) sem cobertura definida",
                        Alerta.TipoAlerta.URGENTE,
                        Alerta.CategoriaAlerta.OCORRENCIA,
                        "/efetivo/escalas/" + escala.getId() + "/ocorrencias"
                    );
                    alertas.add(a);
                }
            }
        }

        return alertas;
    }

    /**
     * Alertas por escala especifica
     */
    public List<Alerta> buscarAlertasPorEscala(Long escalaId) {
        return buscarTodosAlertas().stream()
            .filter(a -> escalaId.equals(a.getEntidadeId()) &&
                        (a.getEntidadeTipo().equals("ESCALA") || a.getEntidadeTipo().equals("OCORRENCIA")))
            .collect(Collectors.toList());
    }

    /**
     * Busca alertas de GCMs (documentacao e capacitacao)
     * Otimizado: busca apenas GCMs com alertas pendentes
     */
    public List<Alerta> buscarAlertasGcms() {
        List<Alerta> alertas = new ArrayList<>();
        LocalDate limiteAlerta = LocalDate.now().plusDays(30);

        // Buscar apenas GCMs com alertas (CNH, Porte, Avaliacao, Treinamento)
        List<Gcm> gcms = gcmRepository.findComAlertasPendentes(limiteAlerta);

        log.debug("GCMs com alertas encontrados: {}", gcms.size());

        for (Gcm gcm : gcms) {
            // CNH
            if (gcm.isCnhVencida()) {
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "CNH VENCIDA em " + gcm.getCnhValidade().format(DATE_FORMAT),
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                a.setDataReferencia(gcm.getCnhValidade());
                alertas.add(a);
            } else if (gcm.isCnhProximaVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), gcm.getCnhValidade());
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "CNH vence em " + dias + " dias (" + gcm.getCnhValidade().format(DATE_FORMAT) + ")",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                a.setDataReferencia(gcm.getCnhValidade());
                alertas.add(a);
            }

            // Porte de Arma
            if (gcm.isPorteVencido()) {
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "Porte de Arma VENCIDO em " + gcm.getValidadePorte().format(DATE_FORMAT),
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                a.setDataReferencia(gcm.getValidadePorte());
                alertas.add(a);
            } else if (gcm.isPorteProximoVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), gcm.getValidadePorte());
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "Porte de Arma vence em " + dias + " dias (" + gcm.getValidadePorte().format(DATE_FORMAT) + ")",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                a.setDataReferencia(gcm.getValidadePorte());
                alertas.add(a);
            }

            // Avaliacao Psicologica
            if (gcm.isAvaliacaoPsicologicaVencida()) {
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "Avaliacao Psicologica VENCIDA em " + gcm.getProximaAvaliacaoPsicologica().format(DATE_FORMAT),
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                a.setDataReferencia(gcm.getProximaAvaliacaoPsicologica());
                alertas.add(a);
            } else if (gcm.isAvaliacaoPsicologicaProximaVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), gcm.getProximaAvaliacaoPsicologica());
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "Avaliacao Psicologica vence em " + dias + " dias",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                a.setDataReferencia(gcm.getProximaAvaliacaoPsicologica());
                alertas.add(a);
            }

            // Treinamento de Tiro
            if (gcm.isTreinamentoTiroVencido()) {
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "Treinamento de Tiro VENCIDO em " + gcm.getProximoTreinamentoTiro().format(DATE_FORMAT),
                    Alerta.TipoAlerta.CRITICO,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                a.setDataReferencia(gcm.getProximoTreinamentoTiro());
                alertas.add(a);
            } else if (gcm.isTreinamentoTiroProximoVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), gcm.getProximoTreinamentoTiro());
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "Treinamento de Tiro vence em " + dias + " dias",
                    Alerta.TipoAlerta.URGENTE,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                a.setDataReferencia(gcm.getProximoTreinamentoTiro());
                alertas.add(a);
            }

            // GCM com porte mas nao apto para servico armado
            if (gcm.getPossuiPorteArma() && !gcm.getAptoServicoArmado()) {
                Alerta a = new Alerta(
                    gcm.getId(), "GCM",
                    gcm.getMatriculaNome(),
                    "Possui porte mas NAO APTO para servico armado",
                    Alerta.TipoAlerta.ATENCAO,
                    Alerta.CategoriaAlerta.GCM,
                    "/efetivo/agentes/ver/" + gcm.getId()
                );
                alertas.add(a);
            }
        }

        return alertas;
    }

    /**
     * Alertas por GCM especifico
     */
    public List<Alerta> buscarAlertasPorGcm(Long gcmId) {
        return buscarTodosAlertas().stream()
            .filter(a -> gcmId.equals(a.getEntidadeId()) && a.getEntidadeTipo().equals("GCM"))
            .collect(Collectors.toList());
    }
}
