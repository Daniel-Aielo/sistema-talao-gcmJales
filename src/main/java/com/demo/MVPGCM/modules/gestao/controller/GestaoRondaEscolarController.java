package com.demo.MVPGCM.modules.gestao.controller;

import com.demo.MVPGCM.modules.rondaescolar.service.RondaEscolarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller do submenu Ronda Escolar do modulo Gestao Operacional.
 * Exibe estatisticas e KPIs de rondas escolares.
 */
@Controller
@RequestMapping("/gestao/ronda-escolar")
@RequiredArgsConstructor
public class GestaoRondaEscolarController {

    private final RondaEscolarService rondaEscolarService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("currentPage", "gestao-ronda-escolar");
        model.addAttribute("kpis", rondaEscolarService.getKPIs());
        model.addAttribute("rondasHoje", rondaEscolarService.listarRondasHoje());
        model.addAttribute("escolasSemRonda", rondaEscolarService.listarEscolasSemRondaRecente(7));
        model.addAttribute("ocorrenciasPendentes", rondaEscolarService.listarOcorrenciasPendentesAcompanhamento());
        model.addAttribute("contagemTipoEscola", rondaEscolarService.getContagemPorTipoEscola());
        model.addAttribute("contagemOcorrencias", rondaEscolarService.getContagemOcorrenciasPorTipo());

        return "gestao/ronda-escolar/index";
    }
}
