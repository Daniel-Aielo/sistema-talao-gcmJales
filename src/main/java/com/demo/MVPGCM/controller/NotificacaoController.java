package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Notificacao;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.NotificacaoService;
import com.demo.MVPGCM.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller para gerenciamento de notificacoes do usuario.
 */
@Controller
@RequestMapping("/notificacoes")
public class NotificacaoController {

    @Autowired
    private NotificacaoService notificacaoService;

    @Autowired
    private UsuarioService usuarioService;

    /**
     * Pagina de todas as notificacoes do usuario.
     */
    @GetMapping
    public String listar(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        if (usuario == null) {
            return "redirect:/login";
        }

        model.addAttribute("currentPage", "notificacoes");
        model.addAttribute("notificacoes", notificacaoService.listarPorUsuario(usuario));
        model.addAttribute("totalNaoLidas", notificacaoService.contarNaoLidas(usuario));

        return "notificacoes/lista";
    }

    /**
     * API: Retorna contagem de notificacoes nao lidas (para badge).
     */
    @GetMapping("/count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> contarNaoLidas(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        if (usuario == null) {
            return ResponseEntity.badRequest().build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("count", notificacaoService.contarNaoLidas(usuario));
        return ResponseEntity.ok(response);
    }

    /**
     * API: Retorna ultimas notificacoes (para dropdown).
     */
    @GetMapping("/ultimas")
    @ResponseBody
    public ResponseEntity<List<Notificacao>> listarUltimas(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        if (usuario == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(notificacaoService.listarUltimas(usuario, 10));
    }

    /**
     * Fragment: Dropdown de notificacoes para o header.
     */
    @GetMapping("/dropdown")
    public String dropdown(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        if (usuario != null) {
            model.addAttribute("notificacoes", notificacaoService.listarUltimas(usuario, 5));
            model.addAttribute("totalNaoLidas", notificacaoService.contarNaoLidas(usuario));
        }
        return "notificacoes/fragments/dropdown :: dropdown";
    }

    /**
     * Marca uma notificacao como lida.
     */
    @PostMapping("/{id}/ler")
    @ResponseBody
    public ResponseEntity<Void> marcarComoLida(@PathVariable Long id) {
        notificacaoService.marcarComoLida(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Marca todas as notificacoes como lidas.
     */
    @PostMapping("/ler-todas")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> marcarTodasComoLidas(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        if (usuario == null) {
            return ResponseEntity.badRequest().build();
        }

        int marcadas = notificacaoService.marcarTodasComoLidas(usuario);
        Map<String, Object> response = new HashMap<>();
        response.put("marcadas", marcadas);
        return ResponseEntity.ok(response);
    }
}
