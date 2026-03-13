package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.service.UsuarioService;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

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
        model.addAttribute("gcmsDisponiveis", usuarioService.listarGcmsDisponiveisParaVinculo());
        return "usuarios/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "usuarios");
        Usuario usuario = usuarioService.buscarPorId(id).orElse(null);
        model.addAttribute("usuario", usuario);
        model.addAttribute("perfis", Perfil.values());
        model.addAttribute("gcmsDisponiveis", usuarioService.listarGcmsDisponiveisParaVinculo(id));
        return "usuarios/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Usuario usuario,
                         @RequestParam(required = false) String novaSenha,
                         @RequestParam(required = false) Long gcmId,
                         RedirectAttributes redirectAttributes) {

        // Validar se GCM ja esta vinculado a outro usuario
        if (gcmId != null) {
            if (usuario.getId() == null && usuarioService.gcmJaVinculado(gcmId)) {
                redirectAttributes.addFlashAttribute("erro", "Este GCM ja esta vinculado a outro usuario");
                return "redirect:/usuarios/novo";
            }
            if (usuario.getId() != null && usuarioService.gcmVinculadoOutroUsuario(gcmId, usuario.getId())) {
                redirectAttributes.addFlashAttribute("erro", "Este GCM ja esta vinculado a outro usuario");
                return "redirect:/usuarios/editar/" + usuario.getId();
            }
        }

        try {
            if (usuario.getId() == null) {
                Usuario salvo = usuarioService.salvar(usuario);
                if (gcmId != null) {
                    usuarioService.vincularGcm(salvo.getId(), gcmId);
                }
            } else {
                usuarioService.atualizar(usuario, novaSenha);
                // Atualizar vinculo com GCM
                if (gcmId != null) {
                    usuarioService.vincularGcm(usuario.getId(), gcmId);
                } else {
                    usuarioService.desvincularGcm(usuario.getId());
                }
            }
            redirectAttributes.addFlashAttribute("mensagem", "Usuario salvo com sucesso!");
            return "redirect:/usuarios";
        } catch (ConstraintViolationException e) {
            String erros = e.getConstraintViolations().stream()
                .map(v -> v.getMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Dados invalidos");
            redirectAttributes.addFlashAttribute("erro", erros);
            return usuario.getId() == null ? "redirect:/usuarios/novo" : "redirect:/usuarios/editar/" + usuario.getId();
        } catch (DataIntegrityViolationException e) {
            String msg = e.getMessage() != null && e.getMessage().toLowerCase().contains("login")
                ? "Ja existe um usuario com este login"
                : "Erro ao salvar: dados duplicados ou invalidos";
            redirectAttributes.addFlashAttribute("erro", msg);
            return usuario.getId() == null ? "redirect:/usuarios/novo" : "redirect:/usuarios/editar/" + usuario.getId();
        }
    }

    @PostMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Usuario desativado!");
        return "redirect:/usuarios";
    }

    @PostMapping("/vincular-gcm/{id}")
    public String vincularGcm(@PathVariable Long id,
                              @RequestParam Long gcmId,
                              RedirectAttributes redirectAttributes) {
        if (usuarioService.gcmJaVinculado(gcmId)) {
            redirectAttributes.addFlashAttribute("erro", "Este GCM ja esta vinculado a outro usuario");
        } else {
            usuarioService.vincularGcm(id, gcmId);
            redirectAttributes.addFlashAttribute("mensagem", "GCM vinculado com sucesso!");
        }
        return "redirect:/usuarios/editar/" + id;
    }

    @PostMapping("/desvincular-gcm/{id}")
    public String desvincularGcm(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.desvincularGcm(id);
        redirectAttributes.addFlashAttribute("mensagem", "GCM desvinculado com sucesso!");
        return "redirect:/usuarios/editar/" + id;
    }
}
