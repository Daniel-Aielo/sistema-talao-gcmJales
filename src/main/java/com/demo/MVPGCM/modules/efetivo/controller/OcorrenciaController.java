package com.demo.MVPGCM.modules.efetivo.controller;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.service.OcorrenciaService;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/efetivo/escalas/{escalaId}/ocorrencias")
@RequiredArgsConstructor
public class OcorrenciaController {

    private final OcorrenciaService ocorrenciaService;

    private final EscalaService escalaService;

    private final GcmService gcmService;

    private final UsuarioService usuarioService;

    // === LISTAGEM ===

    @GetMapping
    public String listar(@PathVariable Long escalaId, Model model, RedirectAttributes attr) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        if (escala == null) {
            attr.addFlashAttribute("erro", "Escala nao encontrada");
            return "redirect:/efetivo/escalas";
        }

        model.addAttribute("currentPage", "escalas");
        model.addAttribute("escala", escala);
        model.addAttribute("ocorrencias", ocorrenciaService.listarPorEscala(escalaId));
        model.addAttribute("estatisticas", ocorrenciaService.getEstatisticasEscala(escalaId));
        model.addAttribute("ausenciasSemCobertura", ocorrenciaService.getAusenciasSemCobertura(escalaId));
        model.addAttribute("saldoPorGcm", ocorrenciaService.getSaldoPorGcm(escalaId));
        model.addAttribute("tipos", ocorrenciaService.getTiposDisponiveis());
        model.addAttribute("gcms", gcmService.listarDisponiveis());

        return "efetivo/escalas/ocorrencias/lista";
    }

    // === REGISTRAR OCORRENCIA ===

    @GetMapping("/nova")
    public String nova(@PathVariable Long escalaId,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                       Model model, RedirectAttributes attr) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        if (escala == null) {
            attr.addFlashAttribute("erro", "Escala nao encontrada");
            return "redirect:/efetivo/escalas";
        }

        model.addAttribute("currentPage", "escalas");
        model.addAttribute("escala", escala);
        model.addAttribute("dataSelecionada", data != null ? data : LocalDate.now());
        model.addAttribute("tipos", ocorrenciaService.getTiposDisponiveis());
        model.addAttribute("gcms", gcmService.listarDisponiveis());
        model.addAttribute("diasMes", escalaService.getDiasMes(escalaId));

        return "efetivo/escalas/ocorrencias/form";
    }

    @PostMapping("/registrar")
    public String registrar(@PathVariable Long escalaId,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                            @RequestParam TipoOcorrencia tipo,
                            @RequestParam Long gcmOriginalId,
                            @RequestParam(required = false) Long gcmSubstitutoId,
                            @RequestParam(required = false) String motivo,
                            @RequestParam(required = false) MultipartFile anexo,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            ocorrenciaService.registrar(escalaId, data, tipo, gcmOriginalId, gcmSubstitutoId, motivo, anexo, usuario);
            attr.addFlashAttribute("mensagem", "Ocorrencia registrada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas/" + escalaId + "/ocorrencias/nova?data=" + data;
        }
        return "redirect:/efetivo/escalas/" + escalaId + "/ocorrencias";
    }

    // === ATRIBUIR SUBSTITUTO ===

    @PostMapping("/{id}/substituto")
    public String atribuirSubstituto(@PathVariable Long escalaId,
                                      @PathVariable Long id,
                                      @RequestParam Long gcmSubstitutoId,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            ocorrenciaService.atribuirSubstituto(id, gcmSubstitutoId, usuario);
            attr.addFlashAttribute("mensagem", "Substituto atribuido com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + escalaId + "/ocorrencias";
    }

    // === EXCLUIR ===

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long escalaId,
                          @PathVariable Long id,
                          RedirectAttributes attr) {
        try {
            ocorrenciaService.excluir(id);
            attr.addFlashAttribute("mensagem", "Ocorrencia excluida com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + escalaId + "/ocorrencias";
    }

    // === VISUALIZAR DETALHES ===

    @GetMapping("/{id}")
    public String ver(@PathVariable Long escalaId,
                      @PathVariable Long id,
                      Model model, RedirectAttributes attr) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        EscalaOcorrencia ocorrencia = ocorrenciaService.buscarPorId(id).orElse(null);

        if (escala == null || ocorrencia == null) {
            attr.addFlashAttribute("erro", "Ocorrencia nao encontrada");
            return "redirect:/efetivo/escalas/" + escalaId + "/ocorrencias";
        }

        model.addAttribute("currentPage", "escalas");
        model.addAttribute("escala", escala);
        model.addAttribute("ocorrencia", ocorrencia);
        model.addAttribute("gcms", gcmService.listarDisponiveis());

        return "efetivo/escalas/ocorrencias/ver";
    }
}
