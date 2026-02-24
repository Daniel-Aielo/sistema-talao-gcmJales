package com.demo.MVPGCM.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller para módulos futuros do Efetivo.
 * Escalas, Treinamentos e Armamento serão implementados posteriormente.
 */
@Controller
@RequestMapping("/efetivo")
public class EfetivoController {

    // Escalas movido para EscalaController

    @GetMapping("/treinamentos")
    public String treinamentos(Model model) {
        model.addAttribute("currentPage", "treinamentos");
        model.addAttribute("moduloNome", "Treinamentos");
        model.addAttribute("moduloDescricao", "Controle de treinamentos, certificacoes e capacitacoes dos agentes.");
        model.addAttribute("moduloIcone", "fa-graduation-cap");
        return "efetivo/em-breve";
    }

    @GetMapping("/armamento")
    public String armamento(Model model) {
        model.addAttribute("currentPage", "armamento");
        model.addAttribute("moduloNome", "Armamento");
        model.addAttribute("moduloDescricao", "Controle de armas, municoes, cautelas e manutencao de armamento.");
        model.addAttribute("moduloIcone", "fa-shield-alt");
        return "efetivo/em-breve";
    }
}
