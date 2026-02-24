package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Gcm;
import com.demo.MVPGCM.model.TipoEquipe;
import com.demo.MVPGCM.model.Turno;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.GcmService;
import com.demo.MVPGCM.service.TurnoGcmService;
import com.demo.MVPGCM.service.TurnoService;
import com.demo.MVPGCM.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/efetivo/turnos")
public class TurnoController {

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private TurnoGcmService turnoGcmService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "turnos");
        model.addAttribute("turnos", turnoService.listarTodos());
        model.addAttribute("estatisticas", turnoService.getEstatisticas());
        return "efetivo/turnos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "turnos");
        model.addAttribute("turno", new Turno());
        model.addAttribute("regimes", turnoService.getRegimesDisponiveis());
        model.addAttribute("setores", turnoService.listarSetores());
        return "efetivo/turnos/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Turno turno = turnoService.buscarPorId(id).orElse(null);
        if (turno == null) {
            attr.addFlashAttribute("erro", "Turno nao encontrado");
            return "redirect:/efetivo/turnos";
        }

        model.addAttribute("currentPage", "turnos");
        model.addAttribute("turno", turno);
        model.addAttribute("regimes", turnoService.getRegimesDisponiveis());
        model.addAttribute("setores", turnoService.listarSetores());
        return "efetivo/turnos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Turno turno, RedirectAttributes attr) {
        try {
            // Validar nome unico
            if (turno.getId() == null) {
                if (turnoService.existeNome(turno.getNome())) {
                    attr.addFlashAttribute("erro", "Ja existe um turno com este nome");
                    return "redirect:/efetivo/turnos/novo";
                }
            } else {
                if (turnoService.existeNomeOutroTurno(turno.getNome(), turno.getId())) {
                    attr.addFlashAttribute("erro", "Ja existe outro turno com este nome");
                    return "redirect:/efetivo/turnos/editar/" + turno.getId();
                }
            }

            turnoService.salvar(turno);
            attr.addFlashAttribute("mensagem", "Turno salvo com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao salvar turno: " + e.getMessage());
        }
        return "redirect:/efetivo/turnos";
    }

    @PostMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes attr) {
        try {
            turnoService.desativar(id);
            attr.addFlashAttribute("mensagem", "Turno desativado com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao desativar turno: " + e.getMessage());
        }
        return "redirect:/efetivo/turnos";
    }

    @PostMapping("/ativar/{id}")
    public String ativar(@PathVariable Long id, RedirectAttributes attr) {
        try {
            turnoService.ativar(id);
            attr.addFlashAttribute("mensagem", "Turno ativado com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao ativar turno: " + e.getMessage());
        }
        return "redirect:/efetivo/turnos";
    }

    // ============================================
    // GERENCIAMENTO DE EQUIPES
    // ============================================

    @GetMapping("/{id}/equipes")
    public String verEquipes(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Turno turno = turnoService.buscarPorId(id).orElse(null);
        if (turno == null) {
            attr.addFlashAttribute("erro", "Turno nao encontrado");
            return "redirect:/efetivo/turnos";
        }

        Map<TipoEquipe, List<Gcm>> equipes = turnoGcmService.listarEquipes(id);
        List<Gcm> gcmsDisponiveis = turnoGcmService.listarGcmsDisponiveis(id);
        Map<String, Object> estatisticas = turnoGcmService.getEstatisticasEquipesDetalhadas(id);

        model.addAttribute("currentPage", "turnos");
        model.addAttribute("turno", turno);
        model.addAttribute("equipeA", equipes.get(TipoEquipe.EQUIPE_A));
        model.addAttribute("equipeB", equipes.get(TipoEquipe.EQUIPE_B));
        model.addAttribute("gcmsDisponiveis", gcmsDisponiveis);
        model.addAttribute("estatisticas", estatisticas);
        model.addAttribute("tiposEquipe", TipoEquipe.values());

        return "efetivo/turnos/equipes";
    }

    @PostMapping("/{id}/equipes/adicionar")
    public String adicionarGcmEquipe(
            @PathVariable Long id,
            @RequestParam Long gcmId,
            @RequestParam TipoEquipe equipe,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            turnoGcmService.adicionarGcmEquipe(id, gcmId, equipe, usuario);
            attr.addFlashAttribute("mensagem", "GCM adicionado a " + equipe.getNome() + " com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/turnos/" + id + "/equipes";
    }

    @PostMapping("/{id}/equipes/{gcmId}/mover")
    public String moverGcmEquipe(
            @PathVariable Long id,
            @PathVariable Long gcmId,
            @RequestParam TipoEquipe novaEquipe,
            RedirectAttributes attr) {
        try {
            turnoGcmService.mudarEquipe(id, gcmId, novaEquipe);
            attr.addFlashAttribute("mensagem", "GCM movido para " + novaEquipe.getNome() + " com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/turnos/" + id + "/equipes";
    }

    @PostMapping("/{id}/equipes/{gcmId}/remover")
    public String removerGcmEquipe(
            @PathVariable Long id,
            @PathVariable Long gcmId,
            RedirectAttributes attr) {
        try {
            turnoGcmService.removerGcmEquipe(id, gcmId);
            attr.addFlashAttribute("mensagem", "GCM removido da equipe com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/turnos/" + id + "/equipes";
    }

    @PostMapping("/{id}/equipes/adicionar-lote")
    public String adicionarGcmsEmLote(
            @PathVariable Long id,
            @RequestParam(name = "gcmIds", required = false) List<Long> gcmIds,
            @RequestParam TipoEquipe equipe,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes attr) {
        try {
            if (gcmIds == null || gcmIds.isEmpty()) {
                attr.addFlashAttribute("erro", "Selecione pelo menos um GCM para adicionar");
                return "redirect:/efetivo/turnos/" + id + "/equipes";
            }

            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            int adicionados = turnoGcmService.adicionarGcmsEmLote(id, gcmIds, equipe, usuario);

            if (adicionados > 0) {
                attr.addFlashAttribute("mensagem", adicionados + " GCM(s) adicionado(s) a " + equipe.getNome() + " com sucesso!");
            } else {
                attr.addFlashAttribute("erro", "Nenhum GCM foi adicionado. Eles ja podem estar alocados.");
            }
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/turnos/" + id + "/equipes";
    }
}
