package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Talao;
import com.demo.MVPGCM.model.Manutencao;
import com.demo.MVPGCM.model.Abastecimento;
import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.model.SituacaoGcm;
import com.demo.MVPGCM.model.PostoGcm;
import com.demo.MVPGCM.model.StatusTalao;
import com.demo.MVPGCM.service.RelatorioService;
import com.demo.MVPGCM.service.TalaoService;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.service.ManutencaoService;
import com.demo.MVPGCM.service.ViaturaService;
import com.demo.MVPGCM.service.NaturezaService;
import com.demo.MVPGCM.service.GcmService;
import com.demo.MVPGCM.service.AbastecimentoService;
import com.demo.MVPGCM.service.ViaturaChecklistService;
import com.demo.MVPGCM.model.ViaturaChecklist;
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
}
