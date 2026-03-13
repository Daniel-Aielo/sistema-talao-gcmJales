package com.demo.MVPGCM.modules.armamento.controller;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.armamento.dto.CautelaDetalheDTO;
import com.demo.MVPGCM.exception.ResourceNotFoundException;
import com.demo.MVPGCM.modules.armamento.model.*;
import com.demo.MVPGCM.modules.armamento.service.CautelaArmaService;
import com.demo.MVPGCM.modules.armamento.service.ArmaService;
import com.demo.MVPGCM.modules.armamento.service.MunicaoService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/armamento/cautelas")
@RequiredArgsConstructor
public class CautelaArmaController {

    private final CautelaArmaService cautelaService;
    private final ArmaService armaService;
    private final MunicaoService municaoService;
    private final GcmService gcmService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String listar(@RequestParam(required = false) StatusCautela status, Model model) {
        model.addAttribute("currentPage", "cautelas");

        if (status != null) {
            model.addAttribute("cautelas", cautelaService.listarComFiltros(status, null, null));
        } else {
            model.addAttribute("cautelas", cautelaService.listarTodas());
        }

        model.addAttribute("statusSelecionado", status);
        model.addAttribute("statusDisponiveis", cautelaService.getStatusDisponiveis());
        model.addAttribute("estatisticas", cautelaService.getEstatisticas());
        return "armamento/cautelas/lista";
    }

    @GetMapping("/ativas")
    public String ativas(Model model) {
        model.addAttribute("currentPage", "cautelas");
        model.addAttribute("cautelas", cautelaService.listarAtivas());
        model.addAttribute("cautelasAtrasadas", cautelaService.listarAtrasadas());
        model.addAttribute("estatisticas", cautelaService.getEstatisticas());
        return "armamento/cautelas/ativas";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("currentPage", "cautelas");
        model.addAttribute("armasDisponiveis", armaService.listarDisponiveis());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("lotesMunicao", municaoService.listarLotes());
        return "armamento/cautelas/form";
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam Long armaId,
                            @RequestParam Long gcmId,
                            @RequestParam(required = false) String motivo,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataPrevistaDevolucao,
                            @RequestParam(required = false) Integer qtdMunicao,
                            @RequestParam(required = false) Long loteMunicaoId,
                            @RequestParam(required = false) String observacoes,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        try {
            Arma arma = armaService.buscarPorIdOuErro(armaId);
            Gcm gcm = gcmService.buscarPorId(gcmId)
                .orElseThrow(() -> new ResourceNotFoundException("GCM", gcmId));
            Usuario entreguePor = usuarioService.buscarPorLogin(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", userDetails.getUsername()));

            CautelaArma cautela = new CautelaArma();
            cautela.setArma(arma);
            cautela.setGcm(gcm);
            cautela.setMotivo(motivo);
            cautela.setDataPrevistaDevolucao(dataPrevistaDevolucao);
            cautela.setObservacoesSaida(observacoes);

            cautelaService.registrarCautela(cautela, qtdMunicao, loteMunicaoId, entreguePor);
            redirectAttributes.addFlashAttribute("mensagem", "Cautela registrada com sucesso! Codigo: " + cautela.getCodigoConfirmacao());
        } catch (Exception e) {
            log.error("Erro ao registrar cautela: armaId={}, gcmId={}, erro={}", armaId, gcmId, e.getMessage());
            redirectAttributes.addFlashAttribute("erro", "Erro ao registrar cautela: " + e.getMessage());
        }
        return "redirect:/armamento/cautelas/ativas";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "cautelas");
        CautelaDetalheDTO cautela = cautelaService.buscarDetalhePorId(id);
        model.addAttribute("cautela", cautela);
        return "armamento/cautelas/ver";
    }

    @GetMapping("/devolucao/{id}")
    public String formDevolucao(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "cautelas");
        CautelaArma cautela = cautelaService.buscarPorIdOuErro(id);
        if (!cautela.isAtiva()) {
            return "redirect:/armamento/cautelas";
        }
        model.addAttribute("cautela", cautela);
        return "armamento/cautelas/devolucao";
    }

    @PostMapping("/devolucao/{id}")
    public String registrarDevolucao(@PathVariable Long id,
                                      @RequestParam(required = false) Integer municaoDevolvida,
                                      @RequestParam(required = false) String observacoes,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes redirectAttributes) {
        try {
            Usuario recebidoPor = usuarioService.buscarPorLogin(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", userDetails.getUsername()));

            cautelaService.registrarDevolucao(id, municaoDevolvida, observacoes, recebidoPor);
            redirectAttributes.addFlashAttribute("mensagem", "Devolucao registrada com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao registrar devolucao da cautela {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("erro", "Erro ao registrar devolucao: " + e.getMessage());
        }
        return "redirect:/armamento/cautelas";
    }

    @PostMapping("/confirmar/{id}")
    @ResponseBody
    public ResponseEntity<?> confirmarCautela(@PathVariable Long id,
                                               @RequestParam String codigoConfirmacao) {
        try {
            cautelaService.confirmarCautelaGcm(id, codigoConfirmacao);
            return ResponseEntity.ok(Map.of("sucesso", true, "mensagem", "Cautela confirmada!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("sucesso", false, "mensagem", e.getMessage()));
        }
    }

    @PostMapping("/cancelar/{id}")
    public String cancelarCautela(@PathVariable Long id,
                                   @RequestParam String motivo,
                                   RedirectAttributes redirectAttributes) {
        try {
            cautelaService.cancelarCautela(id, motivo);
            redirectAttributes.addFlashAttribute("mensagem", "Cautela cancelada!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao cancelar cautela: " + e.getMessage());
        }
        return "redirect:/armamento/cautelas";
    }

    @GetMapping("/historico")
    public String historico(@RequestParam(required = false) Long gcmId,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                            Model model) {
        model.addAttribute("currentPage", "cautelas");

        if (dataInicio != null && dataFim != null) {
            LocalDateTime inicio = dataInicio.atStartOfDay();
            LocalDateTime fim = dataFim.atTime(23, 59, 59);
            model.addAttribute("cautelas", cautelaService.listarPorPeriodo(inicio, fim));
        } else if (gcmId != null) {
            model.addAttribute("cautelas", cautelaService.listarPorGcm(gcmId));
        } else {
            model.addAttribute("cautelas", cautelaService.listarTodas());
        }

        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("gcmSelecionado", gcmId);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        return "armamento/cautelas/historico";
    }

    @GetMapping("/gcm/{gcmId}")
    public String historicoGcm(@PathVariable Long gcmId, Model model) {
        model.addAttribute("currentPage", "cautelas");
        Gcm gcm = gcmService.buscarPorId(gcmId)
            .orElseThrow(() -> new ResourceNotFoundException("GCM", gcmId));
        model.addAttribute("gcm", gcm);
        model.addAttribute("cautelas", cautelaService.listarPorGcm(gcmId));
        model.addAttribute("estatisticas", cautelaService.getEstatisticas());
        return "armamento/cautelas/gcm-historico";
    }

    // === ENDPOINTS HTMX ===

    @GetMapping("/nova/modal")
    public String novaModal(Model model) {
        model.addAttribute("armasDisponiveis", armaService.listarDisponiveis());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("lotesMunicao", municaoService.listarLotes());
        return "armamento/cautelas/fragments/modal-nova";
    }

    @GetMapping("/ativas/partial")
    public String ativasPartial(Model model) {
        model.addAttribute("cautelasAtivas", cautelaService.listarAtivas());
        return "armamento/cautelas/fragments/ativas-partial";
    }
}
