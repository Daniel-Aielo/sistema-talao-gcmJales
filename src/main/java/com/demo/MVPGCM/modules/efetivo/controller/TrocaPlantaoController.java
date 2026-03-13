package com.demo.MVPGCM.modules.efetivo.controller;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.StatusTroca;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.service.TrocaPlantaoService;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;

import com.demo.MVPGCM.modules.efetivo.repository.EscalaItemRepository;


import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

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

    @Autowired
    private EscalaItemRepository escalaItemRepository;

    @Autowired
    private com.demo.MVPGCM.modules.efetivo.repository.TrocaPlantaoRepository trocaPlantaoRepository;


    // === LISTAGEM ===

    @GetMapping
    public String listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int pagina,
            Model model) {

        model.addAttribute("currentPage", "trocas");
        model.addAttribute("estatisticas", trocaService.getEstatisticas());

        // Filtros disponiveis
        model.addAttribute("anos", trocaService.getAnosDisponiveis());
        model.addAttribute("meses", trocaService.getMeses());
        model.addAttribute("mesSelecionado", mes);
        model.addAttribute("anoSelecionado", ano);
        model.addAttribute("busca", busca);

        Page<TrocaPlantao> paginaResultado;

        // Se tem busca ou filtro de periodo, usar filtro completo
        if (busca != null && !busca.trim().isEmpty()) {
            paginaResultado = trocaService.buscar(busca.trim(), pagina);
            model.addAttribute("filtroAtivo", "busca");
        } else if (mes != null && ano != null) {
            paginaResultado = trocaService.listarPorPeriodo(mes, ano, pagina);
            model.addAttribute("filtroAtivo", "periodo");
        } else if ("pendentes".equals(filtro)) {
            paginaResultado = trocaService.listarPorStatusPaginado(StatusTroca.PENDENTE, pagina);
            model.addAttribute("filtroAtivo", "pendentes");
        } else if ("aprovacao".equals(filtro)) {
            paginaResultado = trocaService.listarAguardandoAprovacaoPaginado(pagina);
            model.addAttribute("filtroAtivo", "aprovacao");
        } else if ("aprovadas".equals(filtro)) {
            paginaResultado = trocaService.listarPorStatusPaginado(StatusTroca.APROVADA, pagina);
            model.addAttribute("filtroAtivo", "aprovadas");
        } else if ("historico".equals(filtro)) {
            // Historico completo - todas as trocas (sem filtro de data)
            paginaResultado = trocaService.listarComFiltros(null, null, null, null, pagina);
            model.addAttribute("filtroAtivo", "historico");
        } else {
            // Padrao: recentes + pendentes
            paginaResultado = trocaService.listarRecentesPaginado(pagina);
            model.addAttribute("filtroAtivo", "todas");
        }

        model.addAttribute("trocas", paginaResultado.getContent());
        model.addAttribute("paginaAtual", pagina);
        model.addAttribute("totalPaginas", paginaResultado.getTotalPages());
        model.addAttribute("totalItens", paginaResultado.getTotalElements());
        model.addAttribute("temProxima", paginaResultado.hasNext());
        model.addAttribute("temAnterior", paginaResultado.hasPrevious());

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

    // === AJAX: Retorna dias de servico do GCM ===

    @GetMapping("/dias-servico")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getDiasServico(
            @RequestParam Long escalaId,
            @RequestParam Long gcmId) {

        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        Gcm gcm = gcmService.buscarPorId(gcmId).orElse(null);

        if (escala == null || gcm == null) {
            return ResponseEntity.ok(new ArrayList<>());
        }

        // Buscar itens de SERVICO do GCM nesta escala
        List<EscalaItem> itensServico = escalaItemRepository
            .findByEscalaAndGcmAndTipo(escala, gcm, TipoEscalaItem.SERVICO);

        List<Map<String, Object>> resultado = new ArrayList<>();

        for (EscalaItem item : itensServico) {
            Map<String, Object> dia = new HashMap<>();
            dia.put("data", item.getData().toString());
            dia.put("diaSemana", item.getDiaSemana());

            // Verificar se ja existe troca pendente para esta data
            boolean jaTemTroca = trocaPlantaoRepository.existsTrocaAtivaParaGcmNaData(gcm, item.getData());
            dia.put("jaTemTroca", jaTemTroca);

            resultado.add(dia);
        }

        // Ordenar por data
        resultado.sort((a, b) -> ((String) a.get("data")).compareTo((String) b.get("data")));

        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/solicitar")
    public String solicitar(@RequestParam Long escalaId,
                            @RequestParam Long solicitanteId,
                            @RequestParam Long substitutoId,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) List<LocalDate> datas,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataReposicao,
                            @RequestParam(required = false) String motivo,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);

            TrocaPlantao troca;
            if (datas.size() == 1) {
                // Apenas uma data - usa metodo tradicional com dataReposicao obrigatoria
                troca = trocaService.solicitar(escalaId, solicitanteId, substitutoId, datas.get(0), dataReposicao, motivo, usuario);
            } else {
                // Multiplas datas - usa novo metodo (ainda sem suporte a reposicao)
                troca = trocaService.solicitarMultiplasDatas(escalaId, solicitanteId, substitutoId, datas, motivo, usuario);
            }

            String msg = datas.size() == 1
                ? "Solicitacao de troca criada com sucesso! Reposicao agendada."
                : "Solicitacao de troca criada para " + troca.getTotalDias() + " dia(s)!";
            attr.addFlashAttribute("mensagem", msg);
            return "redirect:/efetivo/trocas";
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/trocas/nova?escalaId=" + escalaId;
        }
    }

    // === AJAX: Retorna dias de FOLGA disponiveis para reposicao no mesmo mes ===

    @GetMapping("/dias-folga-reposicao")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getDiasFolgaReposicao(
            @RequestParam Long escalaId,
            @RequestParam Long gcmId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataTroca) {

        try {
            List<LocalDate> diasFolga = trocaService.getDiasFolgaParaReposicao(escalaId, gcmId, dataTroca);

            List<Map<String, Object>> resultado = new ArrayList<>();
            for (LocalDate data : diasFolga) {
                Map<String, Object> dia = new HashMap<>();
                dia.put("data", data.toString());
                dia.put("dataFormatada", String.format("%02d/%02d", data.getDayOfMonth(), data.getMonthValue()));
                dia.put("diaSemana", data.getDayOfWeek().toString());
                resultado.add(dia);
            }

            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.ok(new ArrayList<>());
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

    // === ACOES DO INSPETOR (Mudanca 1 - Fluxo 3 niveis) ===

    @PostMapping("/{id}/aprovar-inspetor")
    public String aprovarInspetor(@PathVariable Long id,
                                   @RequestParam(required = false) String observacao,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            trocaService.aprovarInspetor(id, usuario, observacao);
            attr.addFlashAttribute("mensagem", "Troca aprovada pelo Inspetor! Aguardando aprovacao do Comando.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/trocas";
    }

    @PostMapping("/{id}/rejeitar-inspetor")
    public String rejeitarInspetor(@PathVariable Long id,
                                    @RequestParam(required = false) String observacao,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            trocaService.rejeitarInspetor(id, usuario, observacao);
            attr.addFlashAttribute("mensagem", "Troca rejeitada pelo Inspetor.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/trocas";
    }

    // === ACOES DO COMANDO (Subcomandante/Comandante) ===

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
