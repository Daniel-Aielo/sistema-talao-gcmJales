package com.demo.MVPGCM.modules.gestao.controller;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;

import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;
import com.demo.MVPGCM.service.AlertaService;
import com.demo.MVPGCM.model.Alerta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller do submenu Efetivo do módulo Gestão Operacional.
 * Exibe estatísticas e alertas de agentes/GCMs.
 * Acesso restrito: ADMIN, COMANDANTE, SUBCOMANDANTE, CORREGEDOR.
 */
@Controller
@RequestMapping("/gestao/efetivo")
public class GestaoEfetivoController {

    @Autowired
    private GcmService gcmService;

    @Autowired
    private EscalaService escalaService;

    @Autowired
    private AlertaService alertaService;

    @GetMapping
    public String index(
            @RequestParam(name = "periodo", defaultValue = "30") int periodo,
            Model model) {

        // Validar período (7 a 90 dias para alertas)
        if (periodo < 7) periodo = 7;
        if (periodo > 90) periodo = 90;

        model.addAttribute("currentPage", "gestao-efetivo");
        model.addAttribute("periodoSelecionado", periodo);

        // Todas as estatísticas de gestão de efetivo com período dinâmico
        model.addAttribute("stats", gcmService.getEstatisticasGestaoEfetivo(periodo));

        // Alertas detalhados de GCMs (para compatibilidade)
        List<Alerta> todosAlertas = alertaService.buscarTodosAlertas();
        List<Alerta> alertasGcm = todosAlertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.GCM)
            .collect(Collectors.toList());
        model.addAttribute("alertasGcm", alertasGcm);

        // Estatísticas de escala (se disponível)
        try {
            Map<String, Object> statsEscala = escalaService.getEstatisticas();
            model.addAttribute("statsEscala", statsEscala);
        } catch (Exception e) {
            model.addAttribute("statsEscala", null);
        }

        return "gestao/efetivo/index";
    }
}
