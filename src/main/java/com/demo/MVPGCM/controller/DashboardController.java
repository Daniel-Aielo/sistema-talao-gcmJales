package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.service.TalaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private TalaoService talaoService;

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("currentPage", "dashboard");

        // Taloes em aberto
        model.addAttribute("taloesAbertos", talaoService.listarAbertos());
        model.addAttribute("totalAbertos", talaoService.contarTotalAbertos());

        // Estatisticas - Hoje
        model.addAttribute("totalHoje", talaoService.contarHoje());
        model.addAttribute("fechadosHoje", talaoService.contarFechadosHoje());

        // Estatisticas - Semana
        model.addAttribute("totalSemana", talaoService.contarSemana());
        model.addAttribute("fechadosSemana", talaoService.contarFechadosSemana());

        // Estatisticas - Mes
        model.addAttribute("totalMes", talaoService.contarMes());
        model.addAttribute("fechadosMes", talaoService.contarFechadosMes());

        // Total geral
        model.addAttribute("totalGeral", talaoService.contarTotal());

        // Rankings do mes
        model.addAttribute("topNaturezas", talaoService.topNaturezasMes());
        model.addAttribute("topViaturas", talaoService.topViaturasMes());
        model.addAttribute("topGcms", talaoService.topGcmsMes());

        // Ultimos fechados
        model.addAttribute("ultimosFechados", talaoService.ultimosFechados());

        return "dashboard";
    }
}
