package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Viatura;
import com.demo.MVPGCM.service.ViaturaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cadastros/viaturas")
public class ViaturaController {

    @Autowired
    private ViaturaService viaturaService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "viaturas");
        model.addAttribute("viaturas", viaturaService.listarTodas());
        return "cadastros/viaturas/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "viaturas");
        model.addAttribute("viatura", new Viatura());
        return "cadastros/viaturas/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "viaturas");
        model.addAttribute("viatura", viaturaService.buscarPorId(id).orElse(null));
        return "cadastros/viaturas/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Viatura viatura, RedirectAttributes redirectAttributes) {
        viaturaService.salvar(viatura);
        redirectAttributes.addFlashAttribute("mensagem", "Viatura salva com sucesso!");
        return "redirect:/cadastros/viaturas";
    }

    @GetMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        viaturaService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Viatura desativada!");
        return "redirect:/cadastros/viaturas";
    }
}
