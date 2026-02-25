package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.service.GcmService;
import com.demo.MVPGCM.service.TurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

/**
 * Controller para módulos futuros do Efetivo.
 * Escalas, Treinamentos e Armamento serão implementados posteriormente.
 */
@Controller
@RequestMapping("/efetivo")
public class EfetivoController {

    @Autowired
    private GcmService gcmService;

    @Autowired
    private TurnoService turnoService;

    // === DASHBOARD EFETIVO HOJE ===

    @GetMapping("/hoje")
    public String efetivoHoje(Model model) {
        model.addAttribute("currentPage", "efetivoHoje");

        // Data atual formatada
        LocalDate hoje = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));
        model.addAttribute("dataHoje", hoje);
        model.addAttribute("dataFormatada", hoje.format(formatter));

        // Dados de atividade em tempo real do GcmService
        Map<String, Object> atividade = gcmService.getAtividadeTempoReal();
        model.addAttribute("atividade", atividade);

        // Lista de turnos para referencia
        model.addAttribute("turnos", turnoService.listarAtivos());

        return "efetivo/hoje";
    }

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
