package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.service.GcmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cadastros/gcms")
public class GcmController {

    @Autowired
    private GcmService gcmService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "gcms");
        model.addAttribute("gcms", gcmService.listarTodos());
        return "cadastros/gcms/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "gcms");
        model.addAttribute("gcm", new Gcm());
        return "cadastros/gcms/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "gcms");
        model.addAttribute("gcm", gcmService.buscarPorId(id).orElse(null));
        return "cadastros/gcms/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Gcm gcm, RedirectAttributes redirectAttributes) {
        gcmService.salvar(gcm);
        redirectAttributes.addFlashAttribute("mensagem", "GCM salvo com sucesso!");
        return "redirect:/cadastros/gcms";
    }

    @GetMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        gcmService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "GCM desativado!");
        return "redirect:/cadastros/gcms";
    }
}
