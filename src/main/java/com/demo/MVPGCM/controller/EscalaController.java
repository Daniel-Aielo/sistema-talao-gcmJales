package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.service.EscalaService;
import com.demo.MVPGCM.service.EscalaHistoricoService;
import com.demo.MVPGCM.service.TurnoService;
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
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/efetivo/escalas")
public class EscalaController {

    @Autowired
    private EscalaService escalaService;

    @Autowired
    private EscalaHistoricoService historicoService;

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private UsuarioService usuarioService;

    // === LISTAGEM ===

    @GetMapping
    public String listar(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Long turnoId,
            Model model) {

        model.addAttribute("currentPage", "escalas");

        // Ano padrao = atual
        if (ano == null) ano = LocalDate.now().getYear();

        // KPIs
        model.addAttribute("estatisticas", escalaService.getEstatisticas());

        // Filtros
        model.addAttribute("turnos", turnoService.listarAtivos());
        model.addAttribute("anos", escalaService.getAnosDisponiveis());
        model.addAttribute("meses", escalaService.getMeses());
        model.addAttribute("anoSelecionado", ano);
        model.addAttribute("mesSelecionado", mes);
        model.addAttribute("turnoSelecionado", turnoId);

        // Lista de escalas agrupadas por mes
        List<Escala> escalas = escalaService.listarComFiltros(ano, mes, turnoId);
        Map<YearMonth, List<Escala>> escalasAgrupadas = escalaService.agruparPorMes(escalas);
        model.addAttribute("escalasAgrupadas", escalasAgrupadas);
        model.addAttribute("totalEscalas", escalas.size());

        return "efetivo/escalas/lista";
    }

    // === CRIAR ESCALA ===

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("currentPage", "escalas");
        model.addAttribute("turnos", turnoService.listarAtivos());
        model.addAttribute("meses", escalaService.getMeses());
        model.addAttribute("anos", escalaService.getAnosDisponiveis());
        model.addAttribute("anoAtual", LocalDate.now().getYear());
        model.addAttribute("mesAtual", LocalDate.now().getMonthValue());
        return "efetivo/escalas/form-criar";
    }

    @PostMapping("/criar")
    public String criar(@RequestParam Integer mes,
                        @RequestParam Integer ano,
                        @RequestParam Long turnoId,
                        @AuthenticationPrincipal UserDetails userDetails,
                        RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            Escala escala = escalaService.criar(mes, ano, turnoId, usuario);
            attr.addFlashAttribute("mensagem", "Escala criada com sucesso!");
            return "redirect:/efetivo/escalas/" + escala.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas/nova";
        }
    }

    // === VISUALIZAR/EDITAR ===

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Escala escala = escalaService.buscarPorId(id).orElse(null);
        if (escala == null) {
            attr.addFlashAttribute("erro", "Escala nao encontrada");
            return "redirect:/efetivo/escalas";
        }

        model.addAttribute("currentPage", "escalas");
        model.addAttribute("escala", escala);
        model.addAttribute("calendario", escalaService.getCalendarioMensal(id));
        model.addAttribute("diasMes", escalaService.getDiasMes(id));
        model.addAttribute("matriz", escalaService.getMatrizEscala(id));
        model.addAttribute("estatisticas", escalaService.getEstatisticasEscala(id));
        model.addAttribute("diasComDeficit", escalaService.getDiasComDeficit(id));
        model.addAttribute("coberturaPorDia", escalaService.getCoberturaPorDia(id));

        if (escala.isPodeEditar()) {
            model.addAttribute("gcmsDisponiveis", gcmService.listarDisponiveis());
            model.addAttribute("tiposItem", escalaService.getTiposItemDisponiveis());
            // Dados das equipes
            model.addAttribute("temEquipes", escalaService.turnoTemEquipesConfiguradas(id));
            model.addAttribute("estatisticasEquipes", escalaService.getEstatisticasEquipesTurno(id));
            return "efetivo/escalas/editar";
        }

        // Para visualizacao, adicionar dados extras
        model.addAttribute("tiposItem", escalaService.getTiposItemDisponiveis());
        model.addAttribute("servicosPorGcm", escalaService.getServicosPorGcm(id));
        return "efetivo/escalas/ver";
    }

    // === GERENCIAR ITENS ===

    @PostMapping("/{id}/item")
    public String adicionarItem(@PathVariable Long id,
                                @RequestParam Long gcmId,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                                @RequestParam TipoEscalaItem tipo,
                                @RequestParam(required = false) String observacao,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            escalaService.adicionarItem(id, gcmId, data, tipo, observacao, usuario);
            attr.addFlashAttribute("mensagem", "Item adicionado com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + id;
    }

    @PostMapping("/item/{itemId}/excluir")
    public String excluirItem(@PathVariable Long itemId,
                              @RequestParam Long escalaId,
                              RedirectAttributes attr) {
        try {
            escalaService.removerItem(itemId);
            attr.addFlashAttribute("mensagem", "Item removido com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + escalaId;
    }

    @PostMapping("/item/{itemId}/atualizar")
    public String atualizarItem(@PathVariable Long itemId,
                                @RequestParam TipoEscalaItem tipo,
                                @RequestParam(required = false) String observacao,
                                @RequestParam Long escalaId,
                                RedirectAttributes attr) {
        try {
            escalaService.atualizarItem(itemId, tipo, observacao);
            attr.addFlashAttribute("mensagem", "Item atualizado com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + escalaId;
    }

    // === ACOES ===

    @PostMapping("/{id}/publicar")
    public String publicar(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            escalaService.publicar(id, usuario);
            attr.addFlashAttribute("mensagem", "Escala publicada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + id;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes attr) {
        try {
            escalaService.excluir(id);
            attr.addFlashAttribute("mensagem", "Escala excluida com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas";
    }

    // === DUPLICAR ESCALA ===

    @PostMapping("/{id}/duplicar")
    public String duplicar(@PathVariable Long id,
                           @RequestParam Integer mesDestino,
                           @RequestParam Integer anoDestino,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            Escala novaEscala = escalaService.duplicarEscala(id, mesDestino, anoDestino, usuario);

            String mesNome = escalaService.getMeses().get(mesDestino);
            attr.addFlashAttribute("mensagem",
                String.format("Escala duplicada com sucesso! Nova escala criada para %s/%d.", mesNome, anoDestino));

            return "redirect:/efetivo/escalas/" + novaEscala.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas";
        }
    }

    // === AJAX/Fragmentos ===

    @GetMapping("/{id}/itens-dia")
    public String fragmentoItensDia(@PathVariable Long id,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                                    Model model) {
        Escala escala = escalaService.buscarPorId(id).orElse(null);
        model.addAttribute("escala", escala);
        model.addAttribute("data", data);
        model.addAttribute("itens", escalaService.listarItensPorData(id, data));
        model.addAttribute("gcmsDisponiveis", gcmService.listarDisponiveis());
        model.addAttribute("tiposItem", escalaService.getTiposItemDisponiveis());
        return "efetivo/escalas/fragmentos/itens-dia :: itensDia";
    }

    // === GERACAO AUTOMATICA ===

    @PostMapping("/{id}/gerar")
    public String gerarAutomatica(@PathVariable Long id,
                                   @RequestParam(name = "gcmIds", required = false) java.util.List<Long> gcmIds,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes attr) {
        try {
            if (gcmIds == null || gcmIds.isEmpty()) {
                attr.addFlashAttribute("erro", "Selecione pelo menos um GCM para gerar a escala");
                return "redirect:/efetivo/escalas/" + id;
            }

            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            int itensGerados = escalaService.gerarEscalaAutomatica(id, gcmIds, usuario);
            attr.addFlashAttribute("mensagem", "Escala gerada com sucesso! " + itensGerados + " itens criados.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + id;
    }

    @PostMapping("/{id}/limpar")
    public String limparEscala(@PathVariable Long id, RedirectAttributes attr) {
        try {
            escalaService.limparEscala(id);
            attr.addFlashAttribute("mensagem", "Escala limpa com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + id;
    }

    @PostMapping("/{id}/gerar-equipes")
    public String gerarComEquipes(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            int itensGerados = escalaService.gerarEscalaComEquipes(id, usuario);
            attr.addFlashAttribute("mensagem", "Escala gerada com sucesso usando as equipes! " + itensGerados + " itens criados.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/" + id;
    }

    // === IMPRESSAO ===

    @GetMapping("/{id}/imprimir")
    public String imprimir(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Escala escala = escalaService.buscarPorId(id).orElse(null);
        if (escala == null) {
            attr.addFlashAttribute("erro", "Escala nao encontrada");
            return "redirect:/efetivo/escalas";
        }

        model.addAttribute("escala", escala);
        model.addAttribute("diasMes", escalaService.getDiasMes(id));
        model.addAttribute("matriz", escalaService.getMatrizEscala(id));
        model.addAttribute("estatisticas", escalaService.getEstatisticasEscala(id));
        model.addAttribute("servicosPorGcm", escalaService.getServicosPorGcm(id));

        return "efetivo/escalas/imprimir";
    }

    // === HISTORICO ===

    @GetMapping("/{id}/historico")
    public String historico(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Escala escala = escalaService.buscarPorId(id).orElse(null);
        if (escala == null) {
            attr.addFlashAttribute("erro", "Escala nao encontrada");
            return "redirect:/efetivo/escalas";
        }

        model.addAttribute("currentPage", "escalas");
        model.addAttribute("escala", escala);
        model.addAttribute("historico", historicoService.listarPorEscala(escala));
        model.addAttribute("totalAlteracoes", historicoService.contarAlteracoes(escala));

        return "efetivo/escalas/historico";
    }
}
