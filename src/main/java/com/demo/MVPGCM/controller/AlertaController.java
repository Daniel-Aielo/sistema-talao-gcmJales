package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.frota.model.Manutencao;

import com.demo.MVPGCM.model.Alerta;
import com.demo.MVPGCM.service.AlertaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/alertas")
@RequiredArgsConstructor
public class AlertaController {

    private final AlertaService alertaService;

    /**
     * Página principal de alertas
     * @param categoria Filtro opcional por categoria (GCM, MANUTENCAO, etc.)
     */
    @GetMapping
    public String listar(
            @RequestParam(required = false) String categoria,
            Model model) {
        List<Alerta> alertas = alertaService.buscarTodosAlertas();
        Map<String, Object> contadores = alertaService.getContadores();

        model.addAttribute("currentPage", "alertas");
        model.addAttribute("alertas", alertas);
        model.addAttribute("contadores", contadores);
        model.addAttribute("categoriaFiltro", categoria);

        // Agrupar por categoria para exibição
        model.addAttribute("alertasDocumentacao", alertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.DOCUMENTACAO)
            .collect(Collectors.toList()));
        model.addAttribute("alertasManutencao", alertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.MANUTENCAO)
            .collect(Collectors.toList()));
        model.addAttribute("alertasEquipamentos", alertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.EQUIPAMENTO)
            .collect(Collectors.toList()));
        model.addAttribute("alertasChecklists", alertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.CHECKLIST)
            .collect(Collectors.toList()));
        model.addAttribute("alertasEscalas", alertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.ESCALA)
            .collect(Collectors.toList()));
        model.addAttribute("alertasOcorrencias", alertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.OCORRENCIA)
            .collect(Collectors.toList()));
        model.addAttribute("alertasGcms", alertas.stream()
            .filter(a -> a.getCategoria() == Alerta.CategoriaAlerta.GCM)
            .collect(Collectors.toList()));

        return "alertas/lista";
    }

    /**
     * Alertas criticos apenas
     */
    @GetMapping("/criticos")
    public String listarCriticos(Model model) {
        List<Alerta> alertas = alertaService.buscarTodosAlertas().stream()
            .filter(a -> a.getTipo() == Alerta.TipoAlerta.CRITICO)
            .collect(Collectors.toList());

        model.addAttribute("currentPage", "alertas");
        model.addAttribute("alertas", alertas);
        model.addAttribute("contadores", alertaService.getContadores());
        model.addAttribute("filtroCriticos", true);

        return "alertas/lista";
    }

    /**
     * Fragment HTMX para contador na sidebar (atualiza dinamicamente)
     */
    @GetMapping("/contador")
    @ResponseBody
    public String getContador() {
        Map<String, Object> contadores = alertaService.getContadores();
        int total = ((Number) contadores.get("total")).intValue();
        int criticos = ((Number) contadores.get("criticos")).intValue();

        if (total == 0) {
            return "";
        }

        String badgeClass = criticos > 0 ? "badge-danger" : "badge-warning";
        return "<span class=\"alert-badge " + badgeClass + "\">" + total + "</span>";
    }

    /**
     * Fragment HTMX para lista resumida de alertas (sidebar popup)
     */
    @GetMapping("/resumo")
    public String getResumo(Model model) {
        List<Alerta> alertas = alertaService.buscarTodosAlertas();

        // Limitar aos 5 mais criticos
        List<Alerta> alertasResumo = alertas.stream()
            .limit(5)
            .collect(Collectors.toList());

        model.addAttribute("alertas", alertasResumo);
        model.addAttribute("totalAlertas", alertas.size());

        return "alertas/resumo :: alertasList";
    }
}
