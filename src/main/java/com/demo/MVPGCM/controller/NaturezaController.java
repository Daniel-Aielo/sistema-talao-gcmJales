package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.service.NaturezaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cadastros/naturezas")
public class NaturezaController {

    @Autowired
    private NaturezaService naturezaService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("naturezas", naturezaService.listarTodas());
        return "cadastros/naturezas/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("natureza", new Natureza());
        return "cadastros/naturezas/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("natureza", naturezaService.buscarPorId(id).orElse(null));
        return "cadastros/naturezas/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Natureza natureza, RedirectAttributes redirectAttributes) {
        naturezaService.salvar(natureza);
        redirectAttributes.addFlashAttribute("mensagem", "Natureza salva com sucesso!");
        return "redirect:/cadastros/naturezas";
    }

    @GetMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        naturezaService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Natureza desativada!");
        return "redirect:/cadastros/naturezas";
    }
}
