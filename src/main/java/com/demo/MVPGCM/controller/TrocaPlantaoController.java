package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.service.TrocaPlantaoService;
import com.demo.MVPGCM.service.EscalaService;
import com.demo.MVPGCM.service.GcmService;
import com.demo.MVPGCM.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/efetivo/trocas")
public class TrocaPlantaoController {

    @Autowired
    private TrocaPlantaoService trocaService;

    @Autowired
    private EscalaService escalaService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private UsuarioService usuarioService;

    // === LISTAGEM ===

    @GetMapping
    public String listar(@RequestParam(required = false) String filtro, Model model) {
        model.addAttribute("currentPage", "trocas");
        model.addAttribute("estatisticas", trocaService.getEstatisticas());

        if ("pendentes".equals(filtro)) {
            model.addAttribute("trocas", trocaService.listarPorStatus(StatusTroca.PENDENTE));
            model.addAttribute("filtroAtivo", "pendentes");
        } else if ("aprovacao".equals(filtro)) {
            model.addAttribute("trocas", trocaService.listarAguardandoAprovacao());
            model.addAttribute("filtroAtivo", "aprovacao");
        } else if ("aprovadas".equals(filtro)) {
            model.addAttribute("trocas", trocaService.listarPorStatus(StatusTroca.APROVADA));
            model.addAttribute("filtroAtivo", "aprovadas");
        } else {
            model.addAttribute("trocas", trocaService.listarRecentes());
            model.addAttribute("filtroAtivo", "todas");
        }

        return "efetivo/trocas/lista";
    }

    // === NOVA SOLICITACAO ===

    @GetMapping("/nova")
    public String nova(@RequestParam(required = false) Long escalaId, Model model) {
        model.addAttribute("currentPage", "trocas");

        if (escalaId != null) {
            Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
            model.addAttribute("escala", escala);
            if (escala != null) {
                model.addAttribute("diasMes", escalaService.getDiasMes(escalaId));
            }
        }

        model.addAttribute("escalas", escalaService.listarPorStatus(StatusEscala.PUBLICADA));
        model.addAttribute("gcms", gcmService.listarDisponiveis());

        return "efetivo/trocas/form";
    }

    @PostMapping("/solicitar")
    public String solicitar(@RequestParam Long escalaId,
                            @RequestParam Long solicitanteId,
                            @RequestParam Long substitutoId,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                            @RequestParam(required = false) String motivo,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            TrocaPlantao troca = trocaService.solicitar(escalaId, solicitanteId, substitutoId, data, motivo, usuario);
            attr.addFlashAttribute("mensagem", "Solicitacao de troca criada com sucesso!");
            return "redirect:/efetivo/trocas";
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/trocas/nova?escalaId=" + escalaId;
        }
    }

    // === ACOES DO SUBSTITUTO ===

    @PostMapping("/{id}/aceitar")
    public String aceitar(@PathVariable Long id,
                          @RequestParam(required = false) String observacao,
                          RedirectAttributes attr) {
        try {
            trocaService.aceitar(id, observacao);
            attr.addFlashAttribute("mensagem", "Troca aceita! Aguardando aprovacao do supervisor.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/trocas";
    }

    @PostMapping("/{id}/recusar")
    public String recusar(@PathVariable Long id,
                          @RequestParam(required = false) String observacao,
                          RedirectAttributes attr) {
        try {
            trocaService.recusarSubstituto(id, observacao);
            attr.addFlashAttribute("mensagem", "Troca recusada.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/trocas";
    }

    // === ACOES DO SUPERVISOR ===

    @PostMapping("/{id}/aprovar")
    public String aprovar(@PathVariable Long id,
                          @RequestParam(required = false) String observacao,
                          @AuthenticationPrincipal UserDetails userDetails,
                          RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            trocaService.aprovar(id, usuario, observacao);
            attr.addFlashAttribute("mensagem", "Troca aprovada e efetivada na escala!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/trocas";
    }

    @PostMapping("/{id}/rejeitar")
    public String rejeitar(@PathVariable Long id,
                           @RequestParam(required = false) String observacao,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            trocaService.rejeitar(id, usuario, observacao);
            attr.addFlashAttribute("mensagem", "Troca rejeitada.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/trocas";
    }

    // === CANCELAMENTO ===

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes attr) {
        try {
            trocaService.cancelar(id);
            attr.addFlashAttribute("mensagem", "Solicitacao cancelada.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/trocas";
    }

    // === VISUALIZACAO ===

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model, RedirectAttributes attr) {
        TrocaPlantao troca = trocaService.buscarPorId(id).orElse(null);
        if (troca == null) {
            attr.addFlashAttribute("erro", "Troca nao encontrada");
            return "redirect:/efetivo/trocas";
        }

        model.addAttribute("currentPage", "trocas");
        model.addAttribute("troca", troca);

        return "efetivo/trocas/ver";
    }
}
