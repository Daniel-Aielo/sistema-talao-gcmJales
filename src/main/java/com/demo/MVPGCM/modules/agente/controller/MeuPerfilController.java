package com.demo.MVPGCM.modules.agente.controller;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.efetivo.model.TipoEscalaItem;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaItemRepository;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;
import com.demo.MVPGCM.modules.efetivo.service.TrocaPlantaoService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller para area "Meu Perfil" do AGENTE
 * Mostra dados pessoais: escala, trocas, banco de horas
 */
@Controller
@RequestMapping("/meu-perfil")
@RequiredArgsConstructor
public class MeuPerfilController {

    private final UsuarioService usuarioService;
    private final GcmService gcmService;
    private final EscalaService escalaService;
    private final TrocaPlantaoService trocaPlantaoService;
    private final EscalaRepository escalaRepository;
    private final EscalaItemRepository escalaItemRepository;

    /**
     * Obtem o GCM do usuario logado
     */
    private Gcm getGcmLogado(UserDetails userDetails) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario nao encontrado"));

        if (usuario.getGcm() == null) {
            throw new RuntimeException("Usuario nao possui GCM vinculado");
        }

        return usuario.getGcm();
    }

    // === MINHA ESCALA ===

    @GetMapping("/escala")
    public String minhaEscala(
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        model.addAttribute("currentPage", "minha-escala");

        try {
            Gcm gcm = getGcmLogado(userDetails);

            // Ano e mes padrao = atual
            if (ano == null) ano = LocalDate.now().getYear();
            if (mes == null) mes = LocalDate.now().getMonthValue();

            // Buscar escalas do GCM
            List<EscalaItem> meusItens = escalaService.buscarItensPorGcm(gcm.getId(), ano, mes);

            model.addAttribute("gcm", gcm);
            model.addAttribute("meusItens", meusItens);
            model.addAttribute("anoSelecionado", ano);
            model.addAttribute("mesSelecionado", mes);
            model.addAttribute("anos", escalaService.getAnosDisponiveis());
            model.addAttribute("meses", escalaService.getMeses());

            // Estatisticas pessoais
            Map<String, Object> stats = escalaService.getEstatisticasPorGcm(gcm.getId(), ano, mes);
            model.addAttribute("stats", stats);

        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
        }

        return "meu-perfil/escala";
    }

    // === MINHAS TROCAS ===

    @GetMapping("/trocas")
    public String minhasTrocas(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        model.addAttribute("currentPage", "minhas-trocas");

        try {
            Gcm gcm = getGcmLogado(userDetails);

            // Trocas onde sou solicitante ou solicitado
            List<TrocaPlantao> minhasTrocas = trocaPlantaoService.buscarPorGcm(gcm.getId());

            model.addAttribute("gcm", gcm);
            model.addAttribute("minhasTrocas", minhasTrocas);

            // Trocas pendentes de aprovacao minha
            List<TrocaPlantao> pendentesAprovacao = trocaPlantaoService.buscarPendentesAprovacaoPorGcm(gcm.getId());
            model.addAttribute("pendentesAprovacao", pendentesAprovacao);

        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
        }

        return "meu-perfil/trocas";
    }

    @PostMapping("/trocas/solicitar")
    public String solicitarTroca(
            @RequestParam Long escalaItemId,
            @RequestParam Long gcmTrocaId,
            @RequestParam String motivo,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Gcm gcm = getGcmLogado(userDetails);
            trocaPlantaoService.solicitarTroca(gcm.getId(), escalaItemId, gcmTrocaId, motivo);
            redirectAttributes.addFlashAttribute("mensagem", "Solicitacao de troca enviada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao solicitar troca: " + e.getMessage());
        }

        return "redirect:/meu-perfil/trocas";
    }

    @PostMapping("/trocas/{id}/aprovar")
    public String aprovarTroca(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Gcm gcm = getGcmLogado(userDetails);
            trocaPlantaoService.aprovarTroca(id, gcm.getId());
            redirectAttributes.addFlashAttribute("mensagem", "Troca aprovada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao aprovar troca: " + e.getMessage());
        }

        return "redirect:/meu-perfil/trocas";
    }

    @PostMapping("/trocas/{id}/recusar")
    public String recusarTroca(
            @PathVariable Long id,
            @RequestParam String motivoRecusa,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Gcm gcm = getGcmLogado(userDetails);
            trocaPlantaoService.recusarTroca(id, gcm.getId(), motivoRecusa);
            redirectAttributes.addFlashAttribute("mensagem", "Troca recusada.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao recusar troca: " + e.getMessage());
        }

        return "redirect:/meu-perfil/trocas";
    }

    @GetMapping("/trocas/nova")
    public String novaTroca(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        model.addAttribute("currentPage", "minhas-trocas");

        try {
            Gcm gcm = getGcmLogado(userDetails);
            model.addAttribute("gcm", gcm);

            // Buscar escalas publicadas recentes
            List<Escala> escalas = escalaRepository.findEscalasPublicadasRecentes();
            model.addAttribute("escalas", escalas);

            // Buscar todos os GCMs ativos para escolha de substituto
            List<Gcm> gcms = gcmService.listarAtivos();
            // Remover o proprio GCM da lista
            gcms.removeIf(g -> g.getId().equals(gcm.getId()));
            model.addAttribute("gcms", gcms);

        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            return "redirect:/meu-perfil/trocas";
        }

        return "meu-perfil/trocas/nova";
    }

    @GetMapping("/trocas/dias-servico")
    @ResponseBody
    public ResponseEntity<?> diasServicoGcm(
            @RequestParam Long escalaId,
            @RequestParam Long gcmId) {

        try {
            Escala escala = escalaRepository.findById(escalaId)
                .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

            Gcm gcm = gcmService.buscarPorId(gcmId)
                .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

            // Buscar apenas dias de SERVICO do GCM nesta escala
            List<EscalaItem> servicos = escalaItemRepository.findByEscalaAndGcmAndTipo(
                escala, gcm, TipoEscalaItem.SERVICO);

            // Filtrar datas futuras e formatar
            List<Map<String, Object>> diasDisponiveis = new ArrayList<>();
            for (EscalaItem item : servicos) {
                // Ignorar datas passadas
                if (item.getData().isBefore(LocalDate.now())) {
                    continue;
                }

                Map<String, Object> dia = new LinkedHashMap<>();
                dia.put("data", item.getData().toString());
                dia.put("diaSemana", item.getData().getDayOfWeek().getDisplayName(
                    java.time.format.TextStyle.SHORT, new java.util.Locale("pt", "BR")));
                dia.put("diaFormatado", item.getData().format(
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM")));
                diasDisponiveis.add(dia);
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("success", true);
            response.put("dias", diasDisponiveis);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/trocas/solicitar-nova")
    public String solicitarNovaTroca(
            @RequestParam Long escalaId,
            @RequestParam Long substitutoId,
            @RequestParam List<String> datas,
            @RequestParam(required = false) String motivo,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes attr) {

        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario nao encontrado"));
            Gcm gcm = getGcmLogado(userDetails);

            if (datas == null || datas.isEmpty()) {
                attr.addFlashAttribute("erro", "Selecione pelo menos uma data para trocar");
                return "redirect:/meu-perfil/trocas/nova";
            }

            // Converter strings para LocalDate
            List<LocalDate> datasConvertidas = new ArrayList<>();
            for (String dataStr : datas) {
                datasConvertidas.add(LocalDate.parse(dataStr));
            }

            // Solicitar troca com multiplas datas
            TrocaPlantao troca = trocaPlantaoService.solicitarMultiplasDatas(
                escalaId, gcm.getId(), substitutoId, datasConvertidas, motivo, usuario);

            attr.addFlashAttribute("mensagem", "Solicitacao de troca enviada com sucesso!");
            return "redirect:/meu-perfil/trocas";
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/meu-perfil/trocas/nova";
        }
    }
}
