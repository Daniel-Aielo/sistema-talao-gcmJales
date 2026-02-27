package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String meuPerfil(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        if (usuario == null) {
            return "redirect:/login";
        }

        model.addAttribute("currentPage", "perfil");
        model.addAttribute("usuario", usuario);
        return "perfil/index";
    }

    @PostMapping("/alterar-senha")
    public String alterarSenha(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam String senhaAtual,
                               @RequestParam String novaSenha,
                               @RequestParam String confirmarSenha,
                               RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        if (usuario == null) {
            return "redirect:/login";
        }

        // Validar se senhas coincidem
        if (!novaSenha.equals(confirmarSenha)) {
            redirectAttributes.addFlashAttribute("erro", "As senhas nao coincidem");
            return "redirect:/perfil";
        }

        // Validar tamanho minimo
        if (novaSenha.length() < 8) {
            redirectAttributes.addFlashAttribute("erro", "A senha deve ter pelo menos 8 caracteres");
            return "redirect:/perfil";
        }

        // Tentar alterar a senha
        try {
            usuarioService.alterarSenha(usuario.getId(), senhaAtual, novaSenha);
            redirectAttributes.addFlashAttribute("mensagem", "Senha alterada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/perfil";
    }
}
