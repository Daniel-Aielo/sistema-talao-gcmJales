package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.TalaoTemplate;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/templates")
public class TalaoTemplateController {

    @Autowired
    private TalaoTemplateService templateService;

    @Autowired
    private NaturezaService naturezaService;

    @Autowired
    private ViaturaService viaturaService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "templates");
        model.addAttribute("templates", templateService.listarTodos());
        return "templates/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "templates");
        model.addAttribute("template", new TalaoTemplate());
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("gcms", gcmService.listarAtivos());
        return "templates/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam String nome,
                         @RequestParam(required = false) String descricao,
                         @RequestParam(required = false) Long naturezaId,
                         @RequestParam(required = false) Long viaturaId,
                         @RequestParam(required = false) Long gcmId,
                         @RequestParam(required = false) String localPadrao,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        templateService.salvar(nome, descricao, naturezaId, viaturaId, gcmId, localPadrao, usuario);
        redirectAttributes.addFlashAttribute("mensagem", "Template criado com sucesso!");
        return "redirect:/templates";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<TalaoTemplate> templateOpt = templateService.buscarPorId(id);
        if (templateOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Template nao encontrado");
            return "redirect:/templates";
        }

        model.addAttribute("currentPage", "templates");
        model.addAttribute("template", templateOpt.get());
        model.addAttribute("naturezas", naturezaService.listarAtivas());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("gcms", gcmService.listarAtivos());
        return "templates/form";
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Long id,
                            @RequestParam String nome,
                            @RequestParam(required = false) String descricao,
                            @RequestParam(required = false) Long naturezaId,
                            @RequestParam(required = false) Long viaturaId,
                            @RequestParam(required = false) Long gcmId,
                            @RequestParam(required = false) String localPadrao,
                            RedirectAttributes redirectAttributes) {

        templateService.atualizar(id, nome, descricao, naturezaId, viaturaId, gcmId, localPadrao);
        redirectAttributes.addFlashAttribute("mensagem", "Template atualizado com sucesso!");
        return "redirect:/templates";
    }

    @PostMapping("/ativar/{id}")
    public String ativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        templateService.ativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Template ativado!");
        return "redirect:/templates";
    }

    @PostMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        templateService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Template desativado!");
        return "redirect:/templates";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        templateService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Template excluido!");
        return "redirect:/templates";
    }
}
