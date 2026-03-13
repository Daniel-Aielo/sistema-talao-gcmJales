package com.demo.MVPGCM.modules.efetivo.controller;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.service.ConvocacaoService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Controller para gerenciamento de Escalas Extras.
 * (Anteriormente chamado de Convocacoes)
 */
@Controller
@RequestMapping("/efetivo/escalas-extras")
public class EscalaExtraController {

    @Autowired
    private ConvocacaoService escalaExtraService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private UsuarioService usuarioService;

    // === LISTAGEM ===

    @GetMapping
    public String listar(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int pagina,
            Model model) {

        model.addAttribute("currentPage", "escalas-extras");
        model.addAttribute("estatisticas", escalaExtraService.getEstatisticas());

        // Filtros
        StatusConvocacao statusEnum = status != null && !status.isEmpty() ?
            StatusConvocacao.valueOf(status) : null;
        TipoConvocacao tipoEnum = tipo != null && !tipo.isEmpty() ?
            TipoConvocacao.valueOf(tipo) : null;

        Page<Convocacao> paginaResultado = escalaExtraService.listarComFiltros(
            statusEnum, tipoEnum, busca, pagina);

        model.addAttribute("escalasExtras", paginaResultado.getContent());
        model.addAttribute("paginaAtual", pagina);
        model.addAttribute("totalPaginas", paginaResultado.getTotalPages());
        model.addAttribute("totalItens", paginaResultado.getTotalElements());
        model.addAttribute("temProxima", paginaResultado.hasNext());
        model.addAttribute("temAnterior", paginaResultado.hasPrevious());

        // Valores selecionados
        model.addAttribute("statusSelecionado", status);
        model.addAttribute("tipoSelecionado", tipo);
        model.addAttribute("busca", busca);

        // Opcoes de filtro
        model.addAttribute("statusOpcoes", StatusConvocacao.values());
        model.addAttribute("tipoOpcoes", TipoConvocacao.values());

        return "efetivo/escalas-extras/lista";
    }

    // === NOVA ESCALA EXTRA ===

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("currentPage", "escalas-extras");
        model.addAttribute("tipoOpcoes", TipoConvocacao.values());
        return "efetivo/escalas-extras/form";
    }

    @PostMapping("/criar")
    public String criar(@RequestParam String nome,
                        @RequestParam(required = false) String descricao,
                        @RequestParam String tipo,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                        @RequestParam(required = false) String local,
                        @RequestParam(required = false) Integer quantidadeMinima,
                        @RequestParam(required = false) Integer creditosPorParticipacao,
                        @AuthenticationPrincipal UserDetails userDetails,
                        RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            TipoConvocacao tipoEnum = TipoConvocacao.valueOf(tipo);

            Convocacao escalaExtra = escalaExtraService.criar(
                nome, descricao, tipoEnum, dataInicio, dataFim,
                local, quantidadeMinima, creditosPorParticipacao, usuario);

            attr.addFlashAttribute("mensagem", "Escala extra criada com sucesso!");
            return "redirect:/efetivo/escalas-extras/" + escalaExtra.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas-extras/nova";
        }
    }

    // === EDITAR ===

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Convocacao escalaExtra = escalaExtraService.buscarPorId(id).orElse(null);
        if (escalaExtra == null) {
            attr.addFlashAttribute("erro", "Escala extra não encontrada");
            return "redirect:/efetivo/escalas-extras";
        }

        if (escalaExtra.getStatus() != StatusConvocacao.PLANEJADA) {
            attr.addFlashAttribute("erro", "Apenas escalas extras em planejamento podem ser editadas");
            return "redirect:/efetivo/escalas-extras/" + id;
        }

        model.addAttribute("currentPage", "escalas-extras");
        model.addAttribute("escalaExtra", escalaExtra);
        model.addAttribute("tipoOpcoes", TipoConvocacao.values());
        return "efetivo/escalas-extras/form";
    }

    @PostMapping("/{id}/atualizar")
    public String atualizar(@PathVariable Long id,
                            @RequestParam String nome,
                            @RequestParam(required = false) String descricao,
                            @RequestParam String tipo,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                            @RequestParam(required = false) String local,
                            @RequestParam(required = false) Integer quantidadeMinima,
                            @RequestParam(required = false) Integer creditosPorParticipacao,
                            RedirectAttributes attr) {
        try {
            TipoConvocacao tipoEnum = TipoConvocacao.valueOf(tipo);
            escalaExtraService.atualizar(id, nome, descricao, tipoEnum, dataInicio, dataFim,
                local, quantidadeMinima, creditosPorParticipacao);

            attr.addFlashAttribute("mensagem", "Escala extra atualizada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas-extras/" + id;
    }

    // === VISUALIZAR ===

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Convocacao escalaExtra = escalaExtraService.buscarPorId(id).orElse(null);
        if (escalaExtra == null) {
            attr.addFlashAttribute("erro", "Escala extra não encontrada");
            return "redirect:/efetivo/escalas-extras";
        }

        model.addAttribute("currentPage", "escalas-extras");
        model.addAttribute("escalaExtra", escalaExtra);
        model.addAttribute("gcmsEscalados", escalaExtraService.listarGcmsConvocados(id));
        model.addAttribute("gcmsDisponiveis", gcmService.listarDisponiveis());

        return "efetivo/escalas-extras/ver";
    }

    // === GERENCIAR GCMS ===

    @PostMapping("/{id}/adicionar-gcm")
    public String adicionarGcm(@PathVariable Long id,
                               @RequestParam Long gcmId,
                               RedirectAttributes attr) {
        try {
            escalaExtraService.adicionarGcm(id, gcmId);
            attr.addFlashAttribute("mensagem", "GCM adicionado à escala extra!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas-extras/" + id;
    }

    @PostMapping("/{id}/remover-gcm/{gcmId}")
    public String removerGcm(@PathVariable Long id,
                             @PathVariable Long gcmId,
                             RedirectAttributes attr) {
        try {
            escalaExtraService.removerGcm(id, gcmId);
            attr.addFlashAttribute("mensagem", "GCM removido da escala extra.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas-extras/" + id;
    }

    // === ACOES DE STATUS ===

    @PostMapping("/{id}/publicar")
    public String publicar(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            escalaExtraService.publicar(id, usuario);
            attr.addFlashAttribute("mensagem", "Escala extra publicada! Os GCMs serão notificados.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas-extras/" + id;
    }

    @PostMapping("/{id}/iniciar")
    public String iniciar(@PathVariable Long id, RedirectAttributes attr) {
        try {
            escalaExtraService.iniciar(id);
            attr.addFlashAttribute("mensagem", "Escala extra iniciada!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas-extras/" + id;
    }

    @PostMapping("/{id}/concluir")
    public String concluir(@PathVariable Long id, RedirectAttributes attr) {
        try {
            escalaExtraService.concluir(id);
            attr.addFlashAttribute("mensagem", "Escala extra concluída! Horas registradas.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas-extras/" + id;
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes attr) {
        try {
            escalaExtraService.cancelar(id);
            attr.addFlashAttribute("mensagem", "Escala extra cancelada.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas-extras/" + id;
    }

    // === RESPOSTA DO GCM ===

    @PostMapping("/gcm/{escalaExtraGcmId}/aceitar")
    public String aceitarEscalaExtra(@PathVariable Long escalaExtraGcmId,
                                     @RequestParam(required = false) String observacao,
                                     RedirectAttributes attr) {
        try {
            ConvocacaoGcm eg = escalaExtraService.aceitar(escalaExtraGcmId, observacao);
            attr.addFlashAttribute("mensagem", "Você confirmou presença na escala extra!");
            return "redirect:/efetivo/escalas-extras/" + eg.getConvocacao().getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas-extras";
        }
    }

    @PostMapping("/gcm/{escalaExtraGcmId}/recusar")
    public String recusarEscalaExtra(@PathVariable Long escalaExtraGcmId,
                                     @RequestParam String justificativa,
                                     RedirectAttributes attr) {
        try {
            ConvocacaoGcm eg = escalaExtraService.recusar(escalaExtraGcmId, justificativa);
            attr.addFlashAttribute("mensagem", "Escala extra recusada.");
            return "redirect:/efetivo/escalas-extras/" + eg.getConvocacao().getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas-extras";
        }
    }

    // === REGISTRO DE PRESENCA ===

    @PostMapping("/gcm/{escalaExtraGcmId}/presenca")
    public String registrarPresenca(@PathVariable Long escalaExtraGcmId, RedirectAttributes attr) {
        try {
            ConvocacaoGcm eg = escalaExtraService.registrarPresenca(escalaExtraGcmId);
            attr.addFlashAttribute("mensagem", "Presença registrada!");
            return "redirect:/efetivo/escalas-extras/" + eg.getConvocacao().getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas-extras";
        }
    }

    @PostMapping("/gcm/{escalaExtraGcmId}/ausencia")
    public String registrarAusencia(@PathVariable Long escalaExtraGcmId,
                                    @RequestParam(required = false) String observacao,
                                    RedirectAttributes attr) {
        try {
            ConvocacaoGcm eg = escalaExtraService.registrarAusencia(escalaExtraGcmId, observacao);
            attr.addFlashAttribute("mensagem", "Ausência registrada.");
            return "redirect:/efetivo/escalas-extras/" + eg.getConvocacao().getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas-extras";
        }
    }
}
