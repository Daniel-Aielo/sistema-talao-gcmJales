package com.demo.MVPGCM.modules.gestao.controller;

import com.demo.MVPGCM.modules.armamento.service.ArmaService;
import com.demo.MVPGCM.modules.armamento.service.MunicaoService;
import com.demo.MVPGCM.modules.armamento.service.CautelaArmaService;
import com.demo.MVPGCM.modules.armamento.service.ManutencaoArmaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@RequestMapping("/gestao/armamento")
@RequiredArgsConstructor
public class GestaoArmamentoController {

    private final ArmaService armaService;
    private final MunicaoService municaoService;
    private final CautelaArmaService cautelaService;
    private final ManutencaoArmaService manutencaoService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("currentPage", "gestao-armamento");
        model.addAttribute("stats", armaService.getEstatisticasGestaoArmamento());
        model.addAttribute("estatisticasMunicao", municaoService.getEstatisticas());
        model.addAttribute("cautelasAtivas", cautelaService.listarAtivas());
        model.addAttribute("cautelasAtrasadas", cautelaService.listarAtrasadas());
        model.addAttribute("manutencoesPendentes", manutencaoService.listarPendentes());
        model.addAttribute("alertasArmas", armaService.getAlertas());
        model.addAttribute("alertasMunicao", municaoService.getAlertas());
        return "gestao/armamento/index";
    }
}
