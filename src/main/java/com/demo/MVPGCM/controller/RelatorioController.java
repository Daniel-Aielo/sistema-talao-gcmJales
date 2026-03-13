package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.mariapenha.model.*;
import com.demo.MVPGCM.modules.mariapenha.service.MariaPenhaService;
import com.demo.MVPGCM.modules.rondaescolar.model.*;
import com.demo.MVPGCM.modules.rondaescolar.service.RondaEscolarService;

import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.service.RelatorioService;
import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.service.NaturezaService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaChecklistService;
import com.demo.MVPGCM.modules.frota.model.ViaturaChecklist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/gestao/relatorios")
public class RelatorioController {

    @Autowired
    private RelatorioService relatorioService;

    @Autowired
    private TalaoService talaoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ManutencaoService manutencaoService;

    @Autowired
    private ViaturaService viaturaService;

    @Autowired
    private NaturezaService naturezaService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private AbastecimentoService abastecimentoService;

    @Autowired
    private ViaturaChecklistService checklistService;

    @Autowired
    private MariaPenhaService mariaPenhaService;

    @Autowired
    private RondaEscolarService rondaEscolarService;

    @GetMapping
    public String paginaRelatorios(Model model) {
        model.addAttribute("currentPage", "gestao-relatorios");
        model.addAttribute("operadores", usuarioService.listarAtivos());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("tiposManutencao", manutencaoService.getTiposPadrao());
        // Para relatórios de efetivo
        model.addAttribute("situacoes", SituacaoGcm.values());
        model.addAttribute("postos", PostoGcm.values());
        model.addAttribute("lotacoes", gcmService.listarLotacoes());
        // Para checklists
        model.addAttribute("checklists", checklistService.listarTodos());
        // Para Ronda Escolar
        model.addAttribute("tiposEscola", rondaEscolarService.getTiposEscola());
        model.addAttribute("escolasRE", rondaEscolarService.listarEscolasAtivas());
        model.addAttribute("tiposOcorrenciaEscolar", rondaEscolarService.getTiposOcorrencia());
        return "gestao/relatorios/index";
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> exportarExcel(
            @RequestParam(required = false) Long gcmId,
            @RequestParam(required = false) Long naturezaId,
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim) {

        try {
            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;

            List<Talao> taloes = talaoService.buscarParaExportacao(gcmId, naturezaId, viaturaId, inicio, fim);
            byte[] excelBytes = relatorioService.gerarExcel(taloes);

            String filename = "taloes_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportarPdf(
            @RequestParam(required = false) Long gcmId,
            @RequestParam(required = false) Long naturezaId,
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim) {

        try {
            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;

            List<Talao> taloes = talaoService.buscarParaExportacao(gcmId, naturezaId, viaturaId, inicio, fim);
            byte[] pdfBytes = relatorioService.gerarPdf(taloes);

            String filename = "taloes_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ========== RELATÓRIOS DE MANUTENÇÕES ==========

    @GetMapping("/manutencoes/excel")
    public ResponseEntity<byte[]> exportarManutencoesExcel(
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) Boolean concluida,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim) {

        try {
            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;
            String tipoFiltro = (tipo != null && !tipo.isEmpty()) ? tipo : null;
            String categoriaFiltro = (categoria != null && !categoria.isEmpty()) ? categoria : null;

            List<Manutencao> manutencoes = manutencaoService.listarComFiltros(viaturaId, tipoFiltro, categoriaFiltro, concluida, inicio, fim);
            byte[] excelBytes = relatorioService.gerarExcelManutencoes(manutencoes);

            String filename = "manutencoes_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/manutencoes/pdf")
    public ResponseEntity<byte[]> exportarManutencoesPdf(
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) Boolean concluida,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim) {

        try {
            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;
            String tipoFiltro = (tipo != null && !tipo.isEmpty()) ? tipo : null;
            String categoriaFiltro = (categoria != null && !categoria.isEmpty()) ? categoria : null;

            List<Manutencao> manutencoes = manutencaoService.listarComFiltros(viaturaId, tipoFiltro, categoriaFiltro, concluida, inicio, fim);
            byte[] pdfBytes = relatorioService.gerarPdfManutencoes(manutencoes);

            String filename = "manutencoes_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ========== RELATÓRIOS DE ABASTECIMENTOS ==========

    @GetMapping("/abastecimentos/excel")
    public ResponseEntity<byte[]> exportarAbastecimentosExcel(
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim) {

        try {
            List<Abastecimento> abastecimentos = buscarAbastecimentosFiltrados(viaturaId, dataInicio, dataFim);
            byte[] excelBytes = relatorioService.gerarExcelAbastecimentos(abastecimentos);

            String filename = "abastecimentos_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/abastecimentos/pdf")
    public ResponseEntity<byte[]> exportarAbastecimentosPdf(
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim) {

        try {
            List<Abastecimento> abastecimentos = buscarAbastecimentosFiltrados(viaturaId, dataInicio, dataFim);
            byte[] pdfBytes = relatorioService.gerarPdfAbastecimentos(abastecimentos);

            String filename = "abastecimentos_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ========== RELATÓRIOS DE EFETIVO ==========

    @GetMapping("/efetivo/excel")
    public ResponseEntity<byte[]> exportarEfetivoExcel(
            @RequestParam(required = false) String situacao,
            @RequestParam(required = false) String posto,
            @RequestParam(required = false) String lotacao,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) Boolean possuiPorte,
            @RequestParam(required = false) Boolean comAlertas) {

        try {
            SituacaoGcm situacaoGcm = (situacao != null && !situacao.isEmpty()) ? SituacaoGcm.valueOf(situacao) : null;
            PostoGcm postoGcm = (posto != null && !posto.isEmpty()) ? PostoGcm.valueOf(posto) : null;
            String lotacaoFiltro = (lotacao != null && !lotacao.isEmpty()) ? lotacao : null;

            List<Gcm> gcms = buscarEfetivoFiltrado(situacaoGcm, postoGcm, lotacaoFiltro, ativo, possuiPorte, comAlertas);
            byte[] excelBytes = relatorioService.gerarExcelEfetivo(gcms);

            String filename = "efetivo_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/efetivo/pdf")
    public ResponseEntity<byte[]> exportarEfetivoPdf(
            @RequestParam(required = false) String situacao,
            @RequestParam(required = false) String posto,
            @RequestParam(required = false) String lotacao,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) Boolean possuiPorte,
            @RequestParam(required = false) Boolean comAlertas) {

        try {
            SituacaoGcm situacaoGcm = (situacao != null && !situacao.isEmpty()) ? SituacaoGcm.valueOf(situacao) : null;
            PostoGcm postoGcm = (posto != null && !posto.isEmpty()) ? PostoGcm.valueOf(posto) : null;
            String lotacaoFiltro = (lotacao != null && !lotacao.isEmpty()) ? lotacao : null;

            List<Gcm> gcms = buscarEfetivoFiltrado(situacaoGcm, postoGcm, lotacaoFiltro, ativo, possuiPorte, comAlertas);
            byte[] pdfBytes = relatorioService.gerarPdfEfetivo(gcms);

            String filename = "efetivo_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    private List<Gcm> buscarEfetivoFiltrado(SituacaoGcm situacao, PostoGcm posto, String lotacao,
                                             Boolean ativo, Boolean possuiPorte, Boolean comAlertas) {
        List<Gcm> gcms = gcmService.buscarComFiltros(ativo, situacao, posto, lotacao, null);

        // Filtro adicional: porte de arma
        if (possuiPorte != null) {
            gcms = gcms.stream()
                    .filter(g -> possuiPorte.equals(g.getPossuiPorteArma()))
                    .toList();
        }

        // Filtro adicional: alertas
        if (comAlertas != null) {
            gcms = gcms.stream()
                    .filter(g -> comAlertas.equals(g.temAlerta()))
                    .toList();
        }

        return gcms;
    }

    // ========== RELATÓRIO INDIVIDUAL DO AGENTE (FICHA) ==========

    @GetMapping("/agente/excel")
    public ResponseEntity<byte[]> exportarFichaAgenteExcel(
            @RequestParam Long gcmId,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @RequestParam(required = false) String statusTalao,
            @RequestParam(required = false) Long naturezaId,
            @RequestParam(required = false, defaultValue = "true") Boolean incluirDadosPessoais,
            @RequestParam(required = false, defaultValue = "true") Boolean incluirTaloes,
            @RequestParam(required = false, defaultValue = "true") Boolean incluirEstatisticas) {

        try {
            Gcm gcm = gcmService.buscarPorId(gcmId).orElse(null);
            if (gcm == null) {
                return ResponseEntity.notFound().build();
            }

            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;
            StatusTalao status = (statusTalao != null && !statusTalao.isEmpty()) ? StatusTalao.valueOf(statusTalao) : null;

            List<Talao> taloes = talaoService.buscarPorGcmParaExportacao(gcmId, status, naturezaId, inicio, fim);
            java.util.Map<String, Object> estatisticas = talaoService.getEstatisticasPorGcm(gcmId, inicio, fim);

            byte[] excelBytes = relatorioService.gerarExcelFichaAgente(gcm, taloes, estatisticas,
                    incluirDadosPessoais, incluirTaloes, incluirEstatisticas);

            String nomeArquivo = gcm.getNome()
                    .replaceAll("[^a-zA-Z0-9]", "_")
                    .replaceAll("_+", "_")
                    .toLowerCase();
            String filename = "ficha_" + gcm.getMatricula() + "_" + nomeArquivo + "_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/agente/pdf")
    public ResponseEntity<byte[]> exportarFichaAgentePdf(
            @RequestParam Long gcmId,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @RequestParam(required = false) String statusTalao,
            @RequestParam(required = false) Long naturezaId,
            @RequestParam(required = false, defaultValue = "true") Boolean incluirDadosPessoais,
            @RequestParam(required = false, defaultValue = "true") Boolean incluirTaloes,
            @RequestParam(required = false, defaultValue = "true") Boolean incluirEstatisticas) {

        try {
            Gcm gcm = gcmService.buscarPorId(gcmId).orElse(null);
            if (gcm == null) {
                return ResponseEntity.notFound().build();
            }

            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;
            StatusTalao status = (statusTalao != null && !statusTalao.isEmpty()) ? StatusTalao.valueOf(statusTalao) : null;

            List<Talao> taloes = talaoService.buscarPorGcmParaExportacao(gcmId, status, naturezaId, inicio, fim);
            java.util.Map<String, Object> estatisticas = talaoService.getEstatisticasPorGcm(gcmId, inicio, fim);

            byte[] pdfBytes = relatorioService.gerarPdfFichaAgente(gcm, taloes, estatisticas,
                    incluirDadosPessoais, incluirTaloes, incluirEstatisticas);

            String nomeArquivo = gcm.getNome()
                    .replaceAll("[^a-zA-Z0-9]", "_")
                    .replaceAll("_+", "_")
                    .toLowerCase();
            String filename = "ficha_" + gcm.getMatricula() + "_" + nomeArquivo + "_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    private List<Abastecimento> buscarAbastecimentosFiltrados(Long viaturaId, String dataInicio, String dataFim) {
        LocalDateTime inicio = null;
        LocalDateTime fim = null;

        if (dataInicio != null && !dataInicio.isEmpty()) {
            inicio = LocalDate.parse(dataInicio).atStartOfDay();
        }
        if (dataFim != null && !dataFim.isEmpty()) {
            fim = LocalDate.parse(dataFim).atTime(23, 59, 59);
        }

        if (viaturaId != null) {
            List<Abastecimento> todos = abastecimentoService.listarPorViatura(viaturaId);
            if (inicio != null || fim != null) {
                final LocalDateTime fInicio = inicio;
                final LocalDateTime fFim = fim;
                return todos.stream()
                    .filter(a -> {
                        if (fInicio != null && a.getDataHora().isBefore(fInicio)) return false;
                        if (fFim != null && a.getDataHora().isAfter(fFim)) return false;
                        return true;
                    })
                    .toList();
            }
            return todos;
        } else {
            List<Abastecimento> todos = abastecimentoService.listarTodos();
            if (inicio != null || fim != null) {
                final LocalDateTime fInicio = inicio;
                final LocalDateTime fFim = fim;
                return todos.stream()
                    .filter(a -> {
                        if (fInicio != null && a.getDataHora().isBefore(fInicio)) return false;
                        if (fFim != null && a.getDataHora().isAfter(fFim)) return false;
                        return true;
                    })
                    .toList();
            }
            return todos;
        }
    }

    // ========== RELATÓRIO INDIVIDUAL DE CHECKLIST ==========

    @GetMapping("/checklist/pdf")
    public ResponseEntity<byte[]> exportarChecklistPdf(@RequestParam Long checklistId) {
        try {
            ViaturaChecklist checklist = checklistService.buscarPorId(checklistId).orElse(null);
            if (checklist == null) {
                return ResponseEntity.notFound().build();
            }

            byte[] pdfBytes = relatorioService.gerarPdfChecklistIndividual(checklist);

            String filename = "checklist_" + checklist.getViatura().getPrefixo() + "_" +
                    checklist.getDataHora().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/checklists/filtrar")
    public ResponseEntity<java.util.List<java.util.Map<String, Object>>> filtrarChecklists(
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim) {

        try {
            java.util.List<ViaturaChecklist> checklists;

            if (viaturaId != null) {
                checklists = checklistService.listarPorViatura(viaturaId);
            } else if (dataInicio != null && !dataInicio.isEmpty() && dataFim != null && !dataFim.isEmpty()) {
                LocalDate inicio = LocalDate.parse(dataInicio);
                LocalDate fim = LocalDate.parse(dataFim);
                checklists = checklistService.listarPorPeriodo(inicio, fim);
            } else {
                checklists = checklistService.listarTodos();
            }

            // Limitar a 100 para não sobrecarregar
            if (checklists.size() > 100) {
                checklists = checklists.subList(0, 100);
            }

            java.util.List<java.util.Map<String, Object>> result = checklists.stream()
                    .map(c -> {
                        java.util.Map<String, Object> map = new java.util.HashMap<>();
                        map.put("id", c.getId());
                        map.put("dataHora", c.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                        map.put("viatura", c.getViatura().getPrefixo() + " - " + c.getViatura().getPlaca());
                        map.put("tipo", c.getTipo().name());
                        map.put("responsavel", c.getResponsavel() != null ? c.getResponsavel().getNome() : "-");
                        map.put("status", c.getStatusGeral());
                        map.put("problemas", c.contarProblemas());
                        map.put("temAvaria", c.getPossuiAvaria());
                        return map;
                    })
                    .toList();

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ========== RELATÓRIOS MARIA DA PENHA ==========

    @GetMapping("/maria-penha/excel")
    public ResponseEntity<byte[]> exportarMariaPenhaExcel(
            @RequestParam String tipoRelatorio,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @RequestParam(required = false) String statusVitima,
            @RequestParam(required = false) String situacaoVisita,
            @RequestParam(required = false) String statusMedida,
            @RequestParam(required = false) String tipoOcorrencia,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano) {

        try {
            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;

            byte[] excelBytes;
            String filename;

            switch (tipoRelatorio) {
                case "vitimas":
                    List<VitimaMariaPenha> vitimas = buscarVitimasFiltradas(statusVitima);
                    excelBytes = relatorioService.gerarExcelVitimasMariaPenha(vitimas);
                    filename = "vitimas_maria_penha_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
                    break;

                case "visitas":
                    SituacaoVisita situacao = (situacaoVisita != null && !situacaoVisita.isEmpty()) ?
                            SituacaoVisita.valueOf(situacaoVisita) : null;
                    List<VisitaMariaPenha> visitas = buscarVisitasFiltradas(situacao, inicio, fim);
                    excelBytes = relatorioService.gerarExcelVisitasMariaPenha(visitas);
                    filename = "visitas_maria_penha_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
                    break;

                case "medidas":
                    StatusMedidaProtetiva statusMedidaEnum = (statusMedida != null && !statusMedida.isEmpty()) ?
                            StatusMedidaProtetiva.valueOf(statusMedida) : null;
                    List<MedidaProtetiva> medidas = buscarMedidasFiltradas(statusMedidaEnum, inicio, fim);
                    excelBytes = relatorioService.gerarExcelMedidasProtetivas(medidas);
                    filename = "medidas_protetivas_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
                    break;

                case "ocorrencias":
                    TipoOcorrenciaMariaPenha tipoOcEnum = (tipoOcorrencia != null && !tipoOcorrencia.isEmpty()) ?
                            TipoOcorrenciaMariaPenha.valueOf(tipoOcorrencia) : null;
                    List<OcorrenciaMariaPenha> ocorrencias = buscarOcorrenciasFiltradas(tipoOcEnum, inicio, fim);
                    excelBytes = relatorioService.gerarExcelOcorrenciasMariaPenha(ocorrencias);
                    filename = "ocorrencias_maria_penha_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
                    break;

                case "resumo":
                    int mesRef = (mes != null) ? mes : LocalDate.now().getMonthValue();
                    int anoRef = (ano != null) ? ano : LocalDate.now().getYear();
                    java.util.Map<String, Object> relatorio = mariaPenhaService.gerarRelatorioMensal(mesRef, anoRef);
                    excelBytes = relatorioService.gerarExcelResumoMariaPenha(relatorio, mesRef, anoRef);
                    filename = "resumo_maria_penha_" + anoRef + "_" + String.format("%02d", mesRef) + ".xlsx";
                    break;

                default:
                    return ResponseEntity.badRequest().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/maria-penha/pdf")
    public ResponseEntity<byte[]> exportarMariaPenhaPdf(
            @RequestParam String tipoRelatorio,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @RequestParam(required = false) String statusVitima,
            @RequestParam(required = false) String situacaoVisita,
            @RequestParam(required = false) String statusMedida,
            @RequestParam(required = false) String tipoOcorrencia,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano) {

        try {
            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;

            byte[] pdfBytes;
            String filename;

            switch (tipoRelatorio) {
                case "vitimas":
                    List<VitimaMariaPenha> vitimas = buscarVitimasFiltradas(statusVitima);
                    pdfBytes = relatorioService.gerarPdfVitimasMariaPenha(vitimas);
                    filename = "vitimas_maria_penha_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
                    break;

                case "visitas":
                    SituacaoVisita situacao = (situacaoVisita != null && !situacaoVisita.isEmpty()) ?
                            SituacaoVisita.valueOf(situacaoVisita) : null;
                    List<VisitaMariaPenha> visitas = buscarVisitasFiltradas(situacao, inicio, fim);
                    pdfBytes = relatorioService.gerarPdfVisitasMariaPenha(visitas);
                    filename = "visitas_maria_penha_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
                    break;

                case "medidas":
                    StatusMedidaProtetiva statusMedidaEnum = (statusMedida != null && !statusMedida.isEmpty()) ?
                            StatusMedidaProtetiva.valueOf(statusMedida) : null;
                    List<MedidaProtetiva> medidas = buscarMedidasFiltradas(statusMedidaEnum, inicio, fim);
                    pdfBytes = relatorioService.gerarPdfMedidasProtetivas(medidas);
                    filename = "medidas_protetivas_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
                    break;

                case "ocorrencias":
                    TipoOcorrenciaMariaPenha tipoOcEnum = (tipoOcorrencia != null && !tipoOcorrencia.isEmpty()) ?
                            TipoOcorrenciaMariaPenha.valueOf(tipoOcorrencia) : null;
                    List<OcorrenciaMariaPenha> ocorrencias = buscarOcorrenciasFiltradas(tipoOcEnum, inicio, fim);
                    pdfBytes = relatorioService.gerarPdfOcorrenciasMariaPenha(ocorrencias);
                    filename = "ocorrencias_maria_penha_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
                    break;

                case "resumo":
                    int mesRef = (mes != null) ? mes : LocalDate.now().getMonthValue();
                    int anoRef = (ano != null) ? ano : LocalDate.now().getYear();
                    java.util.Map<String, Object> relatorio = mariaPenhaService.gerarRelatorioMensal(mesRef, anoRef);
                    pdfBytes = relatorioService.gerarPdfResumoMariaPenha(relatorio, mesRef, anoRef);
                    filename = "resumo_maria_penha_" + anoRef + "_" + String.format("%02d", mesRef) + ".pdf";
                    break;

                default:
                    return ResponseEntity.badRequest().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // Métodos auxiliares para filtrar dados de Maria da Penha

    private List<VitimaMariaPenha> buscarVitimasFiltradas(String statusVitima) {
        List<VitimaMariaPenha> vitimas = mariaPenhaService.listarVitimasAtivas();

        if (statusVitima != null && !statusVitima.isEmpty()) {
            vitimas = vitimas.stream()
                    .filter(v -> statusVitima.equals(v.getStatusVisita()))
                    .toList();
        }

        return vitimas;
    }

    private List<VisitaMariaPenha> buscarVisitasFiltradas(SituacaoVisita situacao, LocalDate inicio, LocalDate fim) {
        LocalDateTime inicioTime = (inicio != null) ? inicio.atStartOfDay() : null;
        LocalDateTime fimTime = (fim != null) ? fim.plusDays(1).atStartOfDay() : null;

        if (inicioTime != null && fimTime != null) {
            List<VisitaMariaPenha> visitas = mariaPenhaService.listarVisitasPorPeriodo(inicioTime, fimTime);
            if (situacao != null) {
                visitas = visitas.stream()
                        .filter(v -> situacao.equals(v.getSituacao()))
                        .toList();
            }
            return visitas;
        }

        List<VisitaMariaPenha> visitas = mariaPenhaService.listarVisitas();
        if (situacao != null) {
            visitas = visitas.stream()
                    .filter(v -> situacao.equals(v.getSituacao()))
                    .toList();
        }
        return visitas;
    }

    private List<MedidaProtetiva> buscarMedidasFiltradas(StatusMedidaProtetiva status, LocalDate inicio, LocalDate fim) {
        List<MedidaProtetiva> medidas;

        if (status != null) {
            if (status == StatusMedidaProtetiva.VIGENTE) {
                medidas = mariaPenhaService.listarMedidasVigentes();
            } else {
                medidas = mariaPenhaService.listarMedidasProtetivas().stream()
                        .filter(m -> status.equals(m.getStatus()))
                        .toList();
            }
        } else {
            medidas = mariaPenhaService.listarMedidasProtetivas();
        }

        // Filtrar por período se especificado
        if (inicio != null || fim != null) {
            final LocalDate fInicio = inicio;
            final LocalDate fFim = fim;
            medidas = medidas.stream()
                    .filter(m -> {
                        if (fInicio != null && m.getDataExpedicao().isBefore(fInicio)) return false;
                        if (fFim != null && m.getDataExpedicao().isAfter(fFim)) return false;
                        return true;
                    })
                    .toList();
        }

        return medidas;
    }

    private List<OcorrenciaMariaPenha> buscarOcorrenciasFiltradas(TipoOcorrenciaMariaPenha tipo, LocalDate inicio, LocalDate fim) {
        List<OcorrenciaMariaPenha> ocorrencias = mariaPenhaService.listarOcorrencias();

        if (tipo != null) {
            ocorrencias = ocorrencias.stream()
                    .filter(o -> tipo.equals(o.getTipo()))
                    .toList();
        }

        if (inicio != null || fim != null) {
            final LocalDateTime fInicio = (inicio != null) ? inicio.atStartOfDay() : null;
            final LocalDateTime fFim = (fim != null) ? fim.plusDays(1).atStartOfDay() : null;

            ocorrencias = ocorrencias.stream()
                    .filter(o -> {
                        if (fInicio != null && o.getDataHora().isBefore(fInicio)) return false;
                        if (fFim != null && o.getDataHora().isAfter(fFim)) return false;
                        return true;
                    })
                    .toList();
        }

        return ocorrencias;
    }

    // ========== RELATORIOS RONDA ESCOLAR ==========

    @GetMapping("/ronda-escolar/excel")
    public ResponseEntity<byte[]> exportarRondaEscolarExcel(
            @RequestParam String tipoRelatorio,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @RequestParam(required = false) String tipoEscola,
            @RequestParam(required = false) Boolean ativa,
            @RequestParam(required = false) String statusRonda,
            @RequestParam(required = false) Long escolaId,
            @RequestParam(required = false) String tipoOcorrencia,
            @RequestParam(required = false) String gravidade,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano) {

        try {
            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;

            byte[] excelBytes;
            String filename;

            switch (tipoRelatorio) {
                case "escolas":
                    TipoEscola tipoEscolaEnum = (tipoEscola != null && !tipoEscola.isEmpty()) ?
                            TipoEscola.valueOf(tipoEscola) : null;
                    List<Escola> escolas = buscarEscolasFiltradasRE(tipoEscolaEnum, ativa);
                    excelBytes = relatorioService.gerarExcelEscolasRondaEscolar(escolas);
                    filename = "escolas_ronda_escolar_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
                    break;

                case "rondas":
                    StatusRonda statusRondaEnum = (statusRonda != null && !statusRonda.isEmpty()) ?
                            StatusRonda.valueOf(statusRonda) : null;
                    List<RondaEscolar> rondas = buscarRondasFiltradasRE(statusRondaEnum, escolaId, inicio, fim);
                    excelBytes = relatorioService.gerarExcelRondasEscolar(rondas);
                    filename = "rondas_escolar_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
                    break;

                case "ocorrencias":
                    TipoOcorrenciaEscolar tipoOcEnum = (tipoOcorrencia != null && !tipoOcorrencia.isEmpty()) ?
                            TipoOcorrenciaEscolar.valueOf(tipoOcorrencia) : null;
                    List<OcorrenciaEscolar> ocorrencias = buscarOcorrenciasFiltradasRE(tipoOcEnum, escolaId, gravidade, inicio, fim);
                    excelBytes = relatorioService.gerarExcelOcorrenciasEscolar(ocorrencias);
                    filename = "ocorrencias_ronda_escolar_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
                    break;

                case "resumo":
                    int mesRef = (mes != null) ? mes : LocalDate.now().getMonthValue();
                    int anoRef = (ano != null) ? ano : LocalDate.now().getYear();
                    java.util.Map<String, Object> relatorio = rondaEscolarService.gerarRelatorioMensal(mesRef, anoRef);
                    excelBytes = relatorioService.gerarExcelResumoRondaEscolar(relatorio, mesRef, anoRef);
                    filename = "resumo_ronda_escolar_" + anoRef + "_" + String.format("%02d", mesRef) + ".xlsx";
                    break;

                default:
                    return ResponseEntity.badRequest().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ronda-escolar/pdf")
    public ResponseEntity<byte[]> exportarRondaEscolarPdf(
            @RequestParam String tipoRelatorio,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @RequestParam(required = false) String tipoEscola,
            @RequestParam(required = false) Boolean ativa,
            @RequestParam(required = false) String statusRonda,
            @RequestParam(required = false) Long escolaId,
            @RequestParam(required = false) String tipoOcorrencia,
            @RequestParam(required = false) String gravidade,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano) {

        try {
            LocalDate inicio = (dataInicio != null && !dataInicio.isEmpty()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isEmpty()) ? LocalDate.parse(dataFim) : null;

            byte[] pdfBytes;
            String filename;

            switch (tipoRelatorio) {
                case "escolas":
                    TipoEscola tipoEscolaEnum = (tipoEscola != null && !tipoEscola.isEmpty()) ?
                            TipoEscola.valueOf(tipoEscola) : null;
                    List<Escola> escolas = buscarEscolasFiltradasRE(tipoEscolaEnum, ativa);
                    pdfBytes = relatorioService.gerarPdfEscolasRondaEscolar(escolas);
                    filename = "escolas_ronda_escolar_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
                    break;

                case "rondas":
                    StatusRonda statusRondaEnum = (statusRonda != null && !statusRonda.isEmpty()) ?
                            StatusRonda.valueOf(statusRonda) : null;
                    List<RondaEscolar> rondas = buscarRondasFiltradasRE(statusRondaEnum, escolaId, inicio, fim);
                    pdfBytes = relatorioService.gerarPdfRondasEscolar(rondas);
                    filename = "rondas_escolar_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
                    break;

                case "ocorrencias":
                    TipoOcorrenciaEscolar tipoOcEnum = (tipoOcorrencia != null && !tipoOcorrencia.isEmpty()) ?
                            TipoOcorrenciaEscolar.valueOf(tipoOcorrencia) : null;
                    List<OcorrenciaEscolar> ocorrencias = buscarOcorrenciasFiltradasRE(tipoOcEnum, escolaId, gravidade, inicio, fim);
                    pdfBytes = relatorioService.gerarPdfOcorrenciasEscolar(ocorrencias);
                    filename = "ocorrencias_ronda_escolar_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
                    break;

                case "resumo":
                    int mesRef = (mes != null) ? mes : LocalDate.now().getMonthValue();
                    int anoRef = (ano != null) ? ano : LocalDate.now().getYear();
                    java.util.Map<String, Object> relatorio = rondaEscolarService.gerarRelatorioMensal(mesRef, anoRef);
                    pdfBytes = relatorioService.gerarPdfResumoRondaEscolar(relatorio, mesRef, anoRef);
                    filename = "resumo_ronda_escolar_" + anoRef + "_" + String.format("%02d", mesRef) + ".pdf";
                    break;

                default:
                    return ResponseEntity.badRequest().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // Metodos auxiliares para filtrar dados de Ronda Escolar

    private List<Escola> buscarEscolasFiltradasRE(TipoEscola tipo, Boolean ativa) {
        List<Escola> escolas;
        if (ativa != null && ativa) {
            escolas = rondaEscolarService.listarEscolasAtivas();
        } else {
            escolas = rondaEscolarService.listarTodasEscolas();
        }

        if (tipo != null) {
            escolas = escolas.stream()
                    .filter(e -> tipo.equals(e.getTipo()))
                    .toList();
        }

        if (ativa != null && !ativa) {
            escolas = escolas.stream()
                    .filter(e -> !e.getAtiva())
                    .toList();
        }

        return escolas;
    }

    private List<RondaEscolar> buscarRondasFiltradasRE(StatusRonda status, Long escolaId, LocalDate inicio, LocalDate fim) {
        LocalDateTime inicioTime = (inicio != null) ? inicio.atStartOfDay() : null;
        LocalDateTime fimTime = (fim != null) ? fim.plusDays(1).atStartOfDay() : null;

        List<RondaEscolar> rondas = rondaEscolarService.listarTodasRondas();

        if (status != null) {
            rondas = rondas.stream()
                    .filter(r -> status.equals(r.getStatus()))
                    .toList();
        }

        if (escolaId != null) {
            rondas = rondas.stream()
                    .filter(r -> r.getEscola() != null && escolaId.equals(r.getEscola().getId()))
                    .toList();
        }

        if (inicioTime != null || fimTime != null) {
            final LocalDateTime fInicio = inicioTime;
            final LocalDateTime fFim = fimTime;

            rondas = rondas.stream()
                    .filter(r -> {
                        if (fInicio != null && r.getDataHora().isBefore(fInicio)) return false;
                        if (fFim != null && r.getDataHora().isAfter(fFim)) return false;
                        return true;
                    })
                    .toList();
        }

        return rondas;
    }

    private List<OcorrenciaEscolar> buscarOcorrenciasFiltradasRE(TipoOcorrenciaEscolar tipo, Long escolaId, String gravidade, LocalDate inicio, LocalDate fim) {
        List<OcorrenciaEscolar> ocorrencias = rondaEscolarService.listarTodasOcorrencias();

        if (tipo != null) {
            ocorrencias = ocorrencias.stream()
                    .filter(o -> tipo.equals(o.getTipo()))
                    .toList();
        }

        if (escolaId != null) {
            ocorrencias = ocorrencias.stream()
                    .filter(o -> o.getRonda() != null && o.getRonda().getEscola() != null &&
                            escolaId.equals(o.getRonda().getEscola().getId()))
                    .toList();
        }

        if (gravidade != null && !gravidade.isEmpty()) {
            ocorrencias = ocorrencias.stream()
                    .filter(o -> o.getGravidade() != null && gravidade.equals(o.getGravidade().name()))
                    .toList();
        }

        if (inicio != null || fim != null) {
            final LocalDateTime fInicio = (inicio != null) ? inicio.atStartOfDay() : null;
            final LocalDateTime fFim = (fim != null) ? fim.plusDays(1).atStartOfDay() : null;

            ocorrencias = ocorrencias.stream()
                    .filter(o -> {
                        if (fInicio != null && o.getDataHora().isBefore(fInicio)) return false;
                        if (fFim != null && o.getDataHora().isAfter(fFim)) return false;
                        return true;
                    })
                    .toList();
        }

        return ocorrencias;
    }
}
