package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.talao.model.Talao;

import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.service.RelatorioService;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Controller
@RequestMapping("/gestao/relatorios/diarios")
public class RelatorioDiarioController {

    @Autowired
    private TalaoService talaoService;

    @Autowired
    private RelatorioService relatorioService;

    @Autowired
    private AbastecimentoService abastecimentoService;

    @Autowired
    private ManutencaoService manutencaoService;

    @GetMapping
    public String listarDias(Model model) {
        model.addAttribute("currentPage", "gestao-relatorios");
        model.addAttribute("diasComTaloes", talaoService.listarDiasComTaloes(30));
        return "gestao/relatorios/diarios/index";
    }

    @GetMapping("/{data}")
    public String dashboardDia(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate data, Model model) {
        // Obtém todas as estatísticas do dia
        Map<String, Object> stats = talaoService.getEstatisticasDia(data);

        model.addAttribute("currentPage", "gestao-relatorios");
        model.addAttribute("data", data);
        model.addAttribute("dataFormatada", data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        model.addAttribute("diaSemana", getDiaSemana(data));

        // KPIs principais
        model.addAttribute("totalTaloes", stats.get("total"));
        model.addAttribute("totalAbertos", stats.get("abertos"));
        model.addAttribute("totalFechados", stats.get("fechados"));
        model.addAttribute("kmRodados", stats.get("kmRodados"));

        // Tempo médio e hora de pico
        @SuppressWarnings("unchecked")
        Map<String, Object> tempoMedio = (Map<String, Object>) stats.get("tempoMedio");
        model.addAttribute("tempoMedioFormatado", tempoMedio.get("formatado"));
        model.addAttribute("tempoMedioMinutos", tempoMedio.get("minutos"));

        @SuppressWarnings("unchecked")
        Map<String, Object> horaPico = (Map<String, Object>) stats.get("horaPico");
        model.addAttribute("horaPico", horaPico.get("hora"));
        model.addAttribute("horaPicoQtd", horaPico.get("quantidade"));

        model.addAttribute("naturezaMaisFrequente", stats.get("naturezaMaisFrequente"));

        // Distribuições para gráficos
        model.addAttribute("naturezasContagem", stats.get("porNatureza"));
        model.addAttribute("viaturasContagem", stats.get("porViatura"));
        model.addAttribute("gcmsContagem", stats.get("porGcm"));
        model.addAttribute("turnoContagem", stats.get("porTurno"));
        model.addAttribute("horaContagem", stats.get("porHora"));

        // Navegação entre dias
        model.addAttribute("diaAnterior", stats.get("diaAnterior"));
        model.addAttribute("diaPosterior", stats.get("diaPosterior"));

        // Talões do dia
        model.addAttribute("taloes", stats.get("taloes"));

        return "gestao/relatorios/diarios/dashboard";
    }

    private String getDiaSemana(LocalDate data) {
        String[] dias = {"", "Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"};
        int dayOfWeek = data.getDayOfWeek().getValue();
        return dias[dayOfWeek];
    }

    /**
     * Página de seleção de filtros antes de exportar PDF
     */
    @GetMapping("/{data}/exportar")
    public String paginaExportar(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate data, Model model) {
        model.addAttribute("currentPage", "gestao-relatorios");
        model.addAttribute("data", data);
        model.addAttribute("dataFormatada", data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        model.addAttribute("diaSemana", getDiaSemana(data));

        // Contagens para preview
        model.addAttribute("totalTaloes", talaoService.contarPorData(data));
        model.addAttribute("totalAbastecimentos", abastecimentoService.contarPorData(data));
        model.addAttribute("totalManutencoes", manutencaoService.contarPorData(data));

        return "gestao/relatorios/diarios/exportar";
    }

    /**
     * Exporta PDF com filtros selecionados
     * Período: 00:00 às 23:59 do dia
     */
    @GetMapping("/{data}/pdf")
    public ResponseEntity<byte[]> exportarPdf(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate data,
            @RequestParam(defaultValue = "true") boolean taloes,
            @RequestParam(defaultValue = "true") boolean abastecimentos,
            @RequestParam(defaultValue = "true") boolean manutencoes) {

        byte[] pdf = relatorioService.gerarPdfDiarioCompleto(data, taloes, abastecimentos, manutencoes);
        String filename = "relatorio-diario-" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
