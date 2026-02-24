package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.model.GrupoNatureza;
import com.demo.MVPGCM.service.NaturezaService;
import com.demo.MVPGCM.service.GrupoNaturezaService;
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

    @Autowired
    private GrupoNaturezaService grupoNaturezaService;

    @GetMapping
    public String listar(@RequestParam(required = false) Long grupoId, Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("grupos", grupoNaturezaService.listarAtivos());
        model.addAttribute("grupoSelecionado", grupoId);
        model.addAttribute("estatisticas", naturezaService.getEstatisticas());

        if (grupoId != null) {
            model.addAttribute("naturezas", naturezaService.listarPorGrupo(grupoId));
            grupoNaturezaService.buscarPorId(grupoId).ifPresent(g ->
                model.addAttribute("grupoAtual", g));
        } else {
            model.addAttribute("naturezasAgrupadas", naturezaService.listarAgrupadasPorGrupo());
        }

        return "cadastros/naturezas/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("natureza", new Natureza());
        model.addAttribute("grupos", grupoNaturezaService.listarAtivos());
        return "cadastros/naturezas/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("natureza", naturezaService.buscarPorId(id).orElse(null));
        model.addAttribute("grupos", grupoNaturezaService.listarAtivos());
        return "cadastros/naturezas/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Natureza natureza,
                         @RequestParam(required = false) Long grupoId,
                         RedirectAttributes redirectAttributes) {
        if (grupoId != null) {
            grupoNaturezaService.buscarPorId(grupoId).ifPresent(natureza::setGrupo);
        }
        naturezaService.salvar(natureza);
        redirectAttributes.addFlashAttribute("mensagem", "Natureza salva com sucesso!");
        return "redirect:/cadastros/naturezas";
    }

    @PostMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        naturezaService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Natureza desativada!");
        return "redirect:/cadastros/naturezas";
    }

    @PostMapping("/ativar/{id}")
    public String ativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        naturezaService.ativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Natureza reativada!");
        return "redirect:/cadastros/naturezas";
    }

    // ========== GRUPOS ==========

    @GetMapping("/grupos")
    public String listarGrupos(Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("grupos", grupoNaturezaService.listarTodos());
        return "cadastros/naturezas/grupos";
    }

    @GetMapping("/grupos/novo")
    public String novoGrupo(Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("grupo", new GrupoNatureza());
        return "cadastros/naturezas/grupo-form";
    }

    @GetMapping("/grupos/editar/{id}")
    public String editarGrupo(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "naturezas");
        model.addAttribute("grupo", grupoNaturezaService.buscarPorId(id).orElse(null));
        return "cadastros/naturezas/grupo-form";
    }

    @PostMapping("/grupos/salvar")
    public String salvarGrupo(@ModelAttribute GrupoNatureza grupo, RedirectAttributes redirectAttributes) {
        grupoNaturezaService.salvar(grupo);
        redirectAttributes.addFlashAttribute("mensagem", "Grupo salvo com sucesso!");
        return "redirect:/cadastros/naturezas/grupos";
    }

    @PostMapping("/grupos/desativar/{id}")
    public String desativarGrupo(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        grupoNaturezaService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Grupo desativado!");
        return "redirect:/cadastros/naturezas/grupos";
    }
}
