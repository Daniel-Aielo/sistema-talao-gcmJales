package com.demo.MVPGCM.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/monitoramento")
public class MonitoramentoClimaController {

    // Coordenadas de Jales-SP
    private static final double JALES_LAT = -20.2686;
    private static final double JALES_LNG = -50.5461;

    @GetMapping("/clima")
    public String clima(Model model) {
        model.addAttribute("currentPage", "clima");
        model.addAttribute("latitude", JALES_LAT);
        model.addAttribute("longitude", JALES_LNG);
        model.addAttribute("cidade", "Jales");
        model.addAttribute("estado", "SP");

        return "monitoramento/clima";
    }
}
