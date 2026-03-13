package com.demo.MVPGCM.modules.gestao.controller;
import com.demo.MVPGCM.modules.frota.model.Manutencao;

import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.service.AlertaService;
import com.demo.MVPGCM.model.Alerta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller do submenu Frota do módulo Gestão Operacional.
 * Exibe estatísticas e alertas de viaturas, abastecimentos e manutenções.
 */
@Controller
@RequestMapping("/gestao/frota")
@RequiredArgsConstructor
public class GestaoFrotaController {

    private final ViaturaService viaturaService;

    private final AbastecimentoService abastecimentoService;

    private final ManutencaoService manutencaoService;

    private final AlertaService alertaService;

    @GetMapping
    public String index(
            @RequestParam(name = "periodo", defaultValue = "6") int periodo,
            Model model) {

        // Validar período (1-12 meses)
        if (periodo < 1) periodo = 1;
        if (periodo > 12) periodo = 12;

        model.addAttribute("currentPage", "gestao-frota");
        model.addAttribute("periodoSelecionado", periodo);

        // Todas as estatísticas de gestão de frota com período dinâmico
        model.addAttribute("stats", viaturaService.getEstatisticasGestaoFrota(periodo));

        // Lista de alertas detalhados (para compatibilidade)
        List<Alerta> todosAlertas = alertaService.buscarTodosAlertas();
        List<Alerta> alertasFrota = todosAlertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.DOCUMENTACAO ||
                        a.getCategoria() == Alerta.CategoriaAlerta.MANUTENCAO ||
                        a.getCategoria() == Alerta.CategoriaAlerta.EQUIPAMENTO)
            .collect(Collectors.toList());
        model.addAttribute("alertasFrota", alertasFrota);

        return "gestao/frota/index";
    }
}
