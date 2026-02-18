package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "usuarios");
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "usuarios/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "usuarios");
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("perfis", Perfil.values());
        return "usuarios/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "usuarios");
        model.addAttribute("usuario", usuarioService.buscarPorId(id).orElse(null));
        model.addAttribute("perfis", Perfil.values());
        return "usuarios/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Usuario usuario,
                         @RequestParam(required = false) String novaSenha,
                         RedirectAttributes redirectAttributes) {
        if (usuario.getId() == null) {
            usuarioService.salvar(usuario);
        } else {
            usuarioService.atualizar(usuario, novaSenha);
        }
        redirectAttributes.addFlashAttribute("mensagem", "Usuario salvo com sucesso!");
        return "redirect:/usuarios";
    }

    @GetMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Usuario desativado!");
        return "redirect:/usuarios";
    }
}
