package com.demo.MVPGCM.modules.efetivo.controller;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.EscalaConsolidada;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.dto.EscalaConsolidadaDTO;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;
import com.demo.MVPGCM.modules.efetivo.service.EscalaConsolidadaService;
import com.demo.MVPGCM.modules.efetivo.service.EscalaHistoricoService;
import com.demo.MVPGCM.modules.efetivo.service.TurnoService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.service.ConfiguracaoEscalaService;
import com.demo.MVPGCM.service.UsuarioService;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class EscalaController {

    private final EscalaService escalaService;
    private final EscalaConsolidadaService consolidadaService;
    private final EscalaHistoricoService historicoService;
    private final TurnoService turnoService;
    private final GcmService gcmService;
    private final UsuarioService usuarioService;
    private final ConfiguracaoEscalaService configuracaoService;

    // === LISTAGEM DE CONSOLIDADAS (PRINCIPAL) ===

    @GetMapping
    public String listar(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) String status,
            Model model) {

        model.addAttribute("currentPage", "escalas");

        // Ano padrao = atual
        if (ano == null) ano = LocalDate.now().getYear();

        // Filtro de status
        StatusEscala statusFiltro = null;
        if (status != null && !status.isEmpty() && !status.equals("TODOS")) {
            try {
                statusFiltro = StatusEscala.valueOf(status);
            } catch (IllegalArgumentException e) {
                // Ignora status invalido
            }
        }

        // Buscar consolidadas
        List<EscalaConsolidada> consolidadas = consolidadaService.listarComFiltros(ano, statusFiltro);
        model.addAttribute("consolidadas", consolidadas);

        // Anos disponiveis para filtro
        List<Integer> anosDisponiveis = consolidadaService.listarAnosDisponiveis();
        if (anosDisponiveis.isEmpty() || !anosDisponiveis.contains(ano)) {
            anosDisponiveis = new java.util.ArrayList<>(anosDisponiveis);
            if (!anosDisponiveis.contains(ano)) {
                anosDisponiveis.add(ano);
            }
            anosDisponiveis.sort((a, b) -> b - a);
        }
        model.addAttribute("anos", anosDisponiveis);
        model.addAttribute("anoSelecionado", ano);
        model.addAttribute("statusSelecionado", status != null ? status : "TODOS");

        // Estatisticas
        model.addAttribute("totalConsolidadas", consolidadas.size());
        model.addAttribute("totalRascunhos", consolidadaService.contarPorStatus(StatusEscala.RASCUNHO));
        model.addAttribute("totalPublicadas", consolidadaService.contarPorStatus(StatusEscala.PUBLICADA));

        // Turnos ativos para info
        model.addAttribute("turnosAtivos", turnoService.listarAtivos());

        return "efetivo/escalas/lista";
    }

    // === VER CONSOLIDADA (CALENDARIO) ===

    @GetMapping("/consolidada/{id}")
    public String verConsolidada(@PathVariable Long id, Model model, RedirectAttributes attr) {
        EscalaConsolidada consolidada = consolidadaService.buscarPorIdComEscalas(id).orElse(null);
        if (consolidada == null) {
            attr.addFlashAttribute("erro", "Escala consolidada nao encontrada");
            return "redirect:/efetivo/escalas";
        }

        model.addAttribute("currentPage", "escalas");

        // Buscar dados para o calendario
        EscalaConsolidadaDTO consolidadaDTO = escalaService.getEscalaConsolidada(
            consolidada.getMes(), consolidada.getAno());
        model.addAttribute("consolidada", consolidadaDTO);
        model.addAttribute("consolidadaEntity", consolidada);

        // Configuracao de ciclo
        model.addAttribute("configuracao", configuracaoService.getConfiguracao());
        model.addAttribute("configuracaoCompleta", configuracaoService.isConfigurada());

        // Turnos para filtros e drawers
        model.addAttribute("turnos", turnoService.listarAtivos());
        model.addAttribute("gcmsDisponiveis", gcmService.listarDisponiveis());

        // Info para botao "Criar proximo mes"
        model.addAttribute("proximoMesDescricao", consolidadaService.getDescricaoProximoMes(id));
        int proximoMes = consolidada.getMes() + 1;
        int proximoAno = consolidada.getAno();
        if (proximoMes > 12) { proximoMes = 1; proximoAno++; }
        model.addAttribute("proximoMesJaExiste", consolidadaService.existePorMesAno(proximoMes, proximoAno));

        return "efetivo/escalas/ver-consolidada";
    }

    // === CRIAR CONSOLIDADA ===

    @GetMapping("/nova-consolidada")
    public String novaConsolidada(Model model) {
        model.addAttribute("currentPage", "escalas");

        List<Turno> turnos = turnoService.listarAtivos();
        model.addAttribute("turnos", turnos);
        model.addAttribute("meses", escalaService.getMeses());
        model.addAttribute("anos", escalaService.getAnosDisponiveis());
        model.addAttribute("anoAtual", LocalDate.now().getYear());
        model.addAttribute("mesAtual", LocalDate.now().getMonthValue());

        // Separar turnos diurnos e noturnos para configuracao de pares
        List<Turno> turnosDiurnos = turnos.stream().filter(t -> !t.isNoturno()).toList();
        List<Turno> turnosNoturnos = turnos.stream().filter(Turno::isNoturno).toList();
        model.addAttribute("turnosDiurnos", turnosDiurnos);
        model.addAttribute("turnosNoturnos", turnosNoturnos);

        // Configuracao atual de pares
        model.addAttribute("configuracao", configuracaoService.getConfiguracao());
        model.addAttribute("isConfigurada", configuracaoService.isConfigurada());

        return "efetivo/escalas/form-consolidada";
    }

    @PostMapping("/criar-consolidada")
    public String criarConsolidada(@RequestParam Integer mes,
                                    @RequestParam Integer ano,
                                    @RequestParam(required = false) Long turnoDiurnoPar1,
                                    @RequestParam(required = false) Long turnoNoturnoPar1,
                                    @RequestParam(required = false) Long turnoDiurnoPar2,
                                    @RequestParam(required = false) Long turnoNoturnoPar2,
                                    @RequestParam(required = false, defaultValue = "false") Boolean inverterPares,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes attr) {
        try {
            // Salvar configuracao de pares se fornecida
            if (turnoDiurnoPar1 != null || turnoNoturnoPar1 != null ||
                turnoDiurnoPar2 != null || turnoNoturnoPar2 != null) {
                configuracaoService.configurarPares(
                    turnoDiurnoPar1, turnoNoturnoPar1,
                    turnoDiurnoPar2, turnoNoturnoPar2
                );
            }

            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            EscalaConsolidada consolidada = consolidadaService.criar(mes, ano, inverterPares, usuario);
            attr.addFlashAttribute("mensagem",
                "Escala consolidada criada com sucesso! " + consolidada.getTotalTurnos() + " escalas individuais geradas.");
            return "redirect:/efetivo/escalas/consolidada/" + consolidada.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas/nova-consolidada";
        }
    }

    @PostMapping("/consolidada/{id}/publicar")
    public String publicarConsolidada(@PathVariable Long id,
                                       @AuthenticationPrincipal UserDetails userDetails,
                                       RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            consolidadaService.publicar(id, usuario);
            attr.addFlashAttribute("mensagem", "Escala consolidada publicada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas/consolidada/" + id;
    }

    @PostMapping("/consolidada/{id}/excluir")
    public String excluirConsolidada(@PathVariable Long id, RedirectAttributes attr) {
        try {
            consolidadaService.excluir(id);
            attr.addFlashAttribute("mensagem", "Escala consolidada excluida com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/escalas";
    }

    @PostMapping("/consolidada/{id}/copiar-proximo-mes")
    public String copiarProximoMes(@PathVariable Long id,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            EscalaConsolidada novaEscala = consolidadaService.criarProximoMes(id, usuario);
            attr.addFlashAttribute("mensagem",
                "Escala de " + novaEscala.getMesAnoFormatado() + " criada com sucesso! " +
                (novaEscala.getInverterPares() ? "(pares invertidos para manter continuidade)" : ""));
            return "redirect:/efetivo/escalas/consolidada/" + novaEscala.getId();
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas/consolidada/" + id;
        }
    }

    // === LISTAGEM ANTIGA (INDIVIDUAL POR TURNO) - Redirecionado para consolidada ===

    @GetMapping("/individual")
    public String listarIndividual() {
        return "redirect:/efetivo/escalas";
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
            return "redirect:/efetivo/escalas/" + escala.getId() + "/editar";
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/efetivo/escalas/nova";
        }
    }

    // === VISUALIZAR ===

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
        model.addAttribute("tiposItem", escalaService.getTiposItemDisponiveis());
        model.addAttribute("servicosPorGcm", escalaService.getServicosPorGcm(id));

        return "efetivo/escalas/ver";
    }

    // === EDITAR ===

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Escala escala = escalaService.buscarPorId(id).orElse(null);
        if (escala == null) {
            attr.addFlashAttribute("erro", "Escala nao encontrada");
            return "redirect:/efetivo/escalas";
        }

        // Verifica se pode editar
        if (!escala.isPodeEditar()) {
            attr.addFlashAttribute("erro", "Esta escala ja foi publicada e nao pode ser editada");
            return "redirect:/efetivo/escalas/" + id;
        }

        model.addAttribute("currentPage", "escalas");
        model.addAttribute("escala", escala);
        model.addAttribute("calendario", escalaService.getCalendarioMensal(id));
        model.addAttribute("diasMes", escalaService.getDiasMes(id));
        model.addAttribute("matriz", escalaService.getMatrizEscala(id));
        model.addAttribute("estatisticas", escalaService.getEstatisticasEscala(id));
        model.addAttribute("diasComDeficit", escalaService.getDiasComDeficit(id));
        model.addAttribute("coberturaPorDia", escalaService.getCoberturaPorDia(id));
        model.addAttribute("gcmsDisponiveis", gcmService.listarDisponiveis());
        model.addAttribute("tiposItem", escalaService.getTiposItemDisponiveis());
        model.addAttribute("temGcmsTurno", escalaService.turnoTemGcmsConfigurados(id));
        model.addAttribute("estatisticasTurno", escalaService.getEstatisticasTurno(id));

        return "efetivo/escalas/editar";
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

            return "redirect:/efetivo/escalas/" + novaEscala.getId() + "/editar";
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

    @PostMapping("/{id}/gerar-turno")
    public String gerarComGcmsDoTurno(@PathVariable Long id,
                                       @AuthenticationPrincipal UserDetails userDetails,
                                       RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            int itensGerados = escalaService.gerarEscalaComGcmsDoTurno(id, usuario);
            attr.addFlashAttribute("mensagem", "Escala gerada com sucesso! " + itensGerados + " itens criados.");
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

    // === LIMPEZA DE ESCALAS ORFAS (TEMPORARIO) ===

    @PostMapping("/limpar-orfas")
    public String limparEscalasOrfas(RedirectAttributes attr) {
        try {
            int excluidas = escalaService.excluirEscalasOrfas();
            attr.addFlashAttribute("mensagem", excluidas + " escala(s) antiga(s) excluída(s) com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao limpar escalas: " + e.getMessage());
        }
        return "redirect:/efetivo/escalas";
    }
}
