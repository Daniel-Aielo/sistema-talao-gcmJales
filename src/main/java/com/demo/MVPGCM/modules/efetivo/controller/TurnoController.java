package com.demo.MVPGCM.modules.efetivo.controller;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.service.TurnoGcmService;
import com.demo.MVPGCM.modules.efetivo.service.TurnoService;
import com.demo.MVPGCM.service.UsuarioService;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class TurnoController {

    private final TurnoService turnoService;
    private final TurnoGcmService turnoGcmService;
    private final GcmService gcmService;
    private final UsuarioService usuarioService;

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
            attr.addFlashAttribute("erro", "Equipe não encontrada");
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
                    attr.addFlashAttribute("erro", "Já existe uma equipe com este nome");
                    return "redirect:/efetivo/turnos/novo";
                }
            } else {
                if (turnoService.existeNomeOutroTurno(turno.getNome(), turno.getId())) {
                    attr.addFlashAttribute("erro", "Já existe outra equipe com este nome");
                    return "redirect:/efetivo/turnos/editar/" + turno.getId();
                }
            }

            turnoService.salvar(turno);
            attr.addFlashAttribute("mensagem", "Equipe salva com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao salvar equipe: " + e.getMessage());
        }
        return "redirect:/efetivo/turnos";
    }

    @PostMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes attr) {
        try {
            turnoService.desativar(id);
            attr.addFlashAttribute("mensagem", "Equipe desativada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao desativar equipe: " + e.getMessage());
        }
        return "redirect:/efetivo/turnos";
    }

    @PostMapping("/ativar/{id}")
    public String ativar(@PathVariable Long id, RedirectAttributes attr) {
        try {
            turnoService.ativar(id);
            attr.addFlashAttribute("mensagem", "Equipe ativada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao ativar equipe: " + e.getMessage());
        }
        return "redirect:/efetivo/turnos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes attr) {
        try {
            turnoService.excluir(id);
            attr.addFlashAttribute("mensagem", "Equipe excluída permanentemente!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao excluir equipe: " + e.getMessage());
        }
        return "redirect:/efetivo/turnos";
    }

    // ============================================
    // GERENCIAMENTO DE GCMS NO TURNO
    // ============================================

    @GetMapping("/{id}/gcms")
    public String verGcms(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Turno turno = turnoService.buscarPorId(id).orElse(null);
        if (turno == null) {
            attr.addFlashAttribute("erro", "Equipe não encontrada");
            return "redirect:/efetivo/turnos";
        }

        List<Gcm> gcmsDoTurno = turnoGcmService.listarGcmsDoTurno(id);
        List<Gcm> gcmsDisponiveis = turnoGcmService.listarGcmsDisponiveis(id);
        Map<String, Object> estatisticas = turnoGcmService.getEstatisticasTurno(id);

        model.addAttribute("currentPage", "turnos");
        model.addAttribute("turno", turno);
        model.addAttribute("gcmsDoTurno", gcmsDoTurno);
        model.addAttribute("gcmsDisponiveis", gcmsDisponiveis);
        model.addAttribute("estatisticas", estatisticas);

        return "efetivo/turnos/gcms";
    }

    @PostMapping("/{id}/gcms/adicionar")
    public String adicionarGcmAoTurno(
            @PathVariable Long id,
            @RequestParam Long gcmId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes attr) {
        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            turnoGcmService.adicionarGcmAoTurno(id, gcmId, usuario);
            attr.addFlashAttribute("mensagem", "GCM adicionado à equipe com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/turnos/" + id + "/gcms";
    }

    @PostMapping("/{id}/gcms/{gcmId}/remover")
    public String removerGcmDoTurno(
            @PathVariable Long id,
            @PathVariable Long gcmId,
            RedirectAttributes attr) {
        try {
            turnoGcmService.removerGcmDoTurno(id, gcmId);
            attr.addFlashAttribute("mensagem", "GCM removido da equipe com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/turnos/" + id + "/gcms";
    }

    @PostMapping("/{id}/gcms/adicionar-lote")
    public String adicionarGcmsEmLote(
            @PathVariable Long id,
            @RequestParam(name = "gcmIds", required = false) List<Long> gcmIds,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes attr) {
        try {
            if (gcmIds == null || gcmIds.isEmpty()) {
                attr.addFlashAttribute("erro", "Selecione pelo menos um GCM para adicionar");
                return "redirect:/efetivo/turnos/" + id + "/gcms";
            }

            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            int adicionados = turnoGcmService.adicionarGcmsEmLote(id, gcmIds, usuario);

            if (adicionados > 0) {
                attr.addFlashAttribute("mensagem", adicionados + " GCM(s) adicionado(s) à equipe com sucesso!");
            } else {
                attr.addFlashAttribute("erro", "Nenhum GCM foi adicionado. Eles já podem estar alocados.");
            }
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/efetivo/turnos/" + id + "/gcms";
    }
}
