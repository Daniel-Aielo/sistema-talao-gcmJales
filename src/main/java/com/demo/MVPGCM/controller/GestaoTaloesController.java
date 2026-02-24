package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.service.TalaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller do submenu Talões do módulo Gestão Operacional.
 * Exibe estatísticas e gráficos de ocorrências/talões.
 */
@Controller
@RequestMapping("/gestao/taloes")
public class GestaoTaloesController {

    @Autowired
    private TalaoService talaoService;

    @GetMapping
    public String index(
            @RequestParam(name = "periodo", defaultValue = "30") int periodo,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            @RequestHeader(value = "HX-Target", required = false) String hxTarget,
            Model model) {

        // Validar período (7 dias a 365 dias)
        if (periodo < 7) periodo = 7;
        if (periodo > 365) periodo = 365;

        model.addAttribute("currentPage", "gestao-taloes");
        model.addAttribute("periodoSelecionado", periodo);

        // Todas as estatísticas de gestão com período dinâmico
        model.addAttribute("stats", talaoService.getEstatisticasGestao(periodo));

        // Se for requisição HTMX, retornar apenas o fragment solicitado
        if ("true".equals(hxRequest)) {
            if ("charts-section".equals(hxTarget)) {
                return "gestao/taloes/fragments/charts :: charts-section";
            }
            if ("kpis-eficiencia".equals(hxTarget)) {
                return "gestao/taloes/fragments/kpis :: eficiencia";
            }
            // Se for atualização geral, retornar ambos os fragments
            return "gestao/taloes/fragments/dashboard-content :: content";
        }

        return "gestao/taloes/index";
    }

    /**
     * Endpoint para atualização automática dos KPIs de situação atual
     */
    @GetMapping("/kpis/situacao")
    public String getKpisSituacao(Model model) {
        model.addAttribute("stats", talaoService.getEstatisticasGestao(30));
        return "gestao/taloes/fragments/kpis :: situacao-atual";
    }

    /**
     * Endpoint para atualização dos gráficos com período específico
     */
    @GetMapping("/charts")
    public String getCharts(
            @RequestParam(name = "periodo", defaultValue = "30") int periodo,
            Model model) {

        if (periodo < 7) periodo = 7;
        if (periodo > 365) periodo = 365;

        model.addAttribute("periodoSelecionado", periodo);
        model.addAttribute("stats", talaoService.getEstatisticasGestao(periodo));

        return "gestao/taloes/fragments/charts :: charts-section";
    }

    /**
     * Endpoint para atualização dos KPIs de eficiência com período específico
     */
    @GetMapping("/kpis/eficiencia")
    public String getKpisEficiencia(
            @RequestParam(name = "periodo", defaultValue = "30") int periodo,
            Model model) {

        if (periodo < 7) periodo = 7;
        if (periodo > 365) periodo = 365;

        model.addAttribute("periodoSelecionado", periodo);
        model.addAttribute("stats", talaoService.getEstatisticasGestao(periodo));

        return "gestao/taloes/fragments/kpis :: eficiencia";
    }
}
