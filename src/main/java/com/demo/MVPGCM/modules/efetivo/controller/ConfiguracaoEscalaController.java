package com.demo.MVPGCM.modules.efetivo.controller;

import com.demo.MVPGCM.modules.efetivo.model.ConfiguracaoEscala;
import com.demo.MVPGCM.modules.efetivo.service.ConfiguracaoEscalaService;
import com.demo.MVPGCM.modules.efetivo.service.TurnoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/efetivo/configuracao")
@RequiredArgsConstructor
public class ConfiguracaoEscalaController {

    private final ConfiguracaoEscalaService configuracaoService;
    private final TurnoService turnoService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("currentPage", "escalas");
        model.addAttribute("configuracao", configuracaoService.getConfiguracao());
        model.addAttribute("turnos", turnoService.listarAtivos());
        model.addAttribute("turnosDiurnos", turnoService.listarAtivos().stream()
            .filter(t -> !t.isNoturno())
            .toList());
        model.addAttribute("turnosNoturnos", turnoService.listarAtivos().stream()
            .filter(t -> t.isNoturno())
            .toList());

        return "efetivo/configuracao/index";
    }

    @PostMapping("/salvar")
    public String salvar(
            @RequestParam(required = false) Long turnoDiurnoPar1,
            @RequestParam(required = false) Long turnoNoturnoPar1,
            @RequestParam(required = false) Long turnoDiurnoPar2,
            @RequestParam(required = false) Long turnoNoturnoPar2,
            @RequestParam(required = false) Integer minimoAgentesDiurno,
            @RequestParam(required = false) Integer minimoAgentesNoturno,
            RedirectAttributes attr) {

        try {
            ConfiguracaoEscala config = configuracaoService.configurarPares(
                turnoDiurnoPar1,
                turnoNoturnoPar1,
                turnoDiurnoPar2,
                turnoNoturnoPar2
            );

            if (minimoAgentesDiurno != null && minimoAgentesDiurno > 0) {
                config.setMinimoAgentesDiurno(minimoAgentesDiurno);
            }
            if (minimoAgentesNoturno != null && minimoAgentesNoturno > 0) {
                config.setMinimoAgentesNoturno(minimoAgentesNoturno);
            }
            configuracaoService.salvar(config);

            attr.addFlashAttribute("mensagem", "Configuracao salva com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao salvar: " + e.getMessage());
        }

        return "redirect:/efetivo/configuracao";
    }

    @PostMapping("/inicializar")
    public String inicializar(RedirectAttributes attr) {
        try {
            configuracaoService.inicializarPadrao();
            attr.addFlashAttribute("mensagem", "Configuracao inicializada com valores padrao!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao inicializar: " + e.getMessage());
        }
        return "redirect:/efetivo/configuracao";
    }
}
