package com.demo.MVPGCM.modules.frota.controller;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import com.demo.MVPGCM.modules.frota.model.ViaturaEquipamento;
import com.demo.MVPGCM.modules.frota.model.TipoEquipamento;
import com.demo.MVPGCM.modules.frota.service.ViaturaEquipamentoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/equipamentos")
@RequiredArgsConstructor
public class ViaturaEquipamentoController {

    private final ViaturaEquipamentoService equipamentoService;

    private final ViaturaService viaturaService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "equipamentos");
        try {
            var equipamentos = equipamentoService.listarTodos();
            var alertas = equipamentoService.getAlertas();
            var vencidos = equipamentoService.listarVencidos();
            var proximosVencer = equipamentoService.listarProximosVencer();
            var naoOperacionais = equipamentoService.listarNaoOperacionais();

            model.addAttribute("equipamentos", equipamentos != null ? equipamentos : java.util.Collections.emptyList());
            model.addAttribute("alertas", alertas != null ? alertas : java.util.Collections.emptyMap());
            model.addAttribute("vencidos", vencidos != null ? vencidos : java.util.Collections.emptyList());
            model.addAttribute("proximosVencer", proximosVencer != null ? proximosVencer : java.util.Collections.emptyList());
            model.addAttribute("naoOperacionais", naoOperacionais != null ? naoOperacionais : java.util.Collections.emptyList());
        } catch (Exception e) {
            model.addAttribute("erro", "Erro ao carregar equipamentos: " + e.getMessage());
            model.addAttribute("equipamentos", java.util.Collections.emptyList());
            model.addAttribute("alertas", java.util.Collections.emptyMap());
            model.addAttribute("vencidos", java.util.Collections.emptyList());
            model.addAttribute("proximosVencer", java.util.Collections.emptyList());
            model.addAttribute("naoOperacionais", java.util.Collections.emptyList());
        }
        return "equipamentos/lista";
    }

    @GetMapping("/viatura/{viaturaId}")
    public String listarPorViatura(@PathVariable Long viaturaId, Model model) {
        model.addAttribute("currentPage", "equipamentos");
        var equipamentos = equipamentoService.listarPorViatura(viaturaId);
        model.addAttribute("equipamentos", equipamentos != null ? equipamentos : java.util.Collections.emptyList());
        model.addAttribute("viatura", viaturaService.buscarPorId(viaturaId).orElse(null));
        model.addAttribute("tipos", TipoEquipamento.values());
        return "equipamentos/viatura";
    }

    @GetMapping("/novo")
    public String novo(@RequestParam(required = false) Long viaturaId, Model model) {
        model.addAttribute("currentPage", "equipamentos");
        ViaturaEquipamento equipamento = new ViaturaEquipamento();

        if (viaturaId != null) {
            viaturaService.buscarPorId(viaturaId).ifPresent(equipamento::setViatura);
        }

        model.addAttribute("equipamento", equipamento);
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", TipoEquipamento.values());
        return "equipamentos/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "equipamentos");
        model.addAttribute("equipamento", equipamentoService.buscarPorId(id).orElse(null));
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", TipoEquipamento.values());
        return "equipamentos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute ViaturaEquipamento equipamento,
                         @RequestParam Long viaturaId,
                         @RequestParam TipoEquipamento tipo,
                         @RequestParam String descricao,
                         @RequestParam(required = false) String patrimonio,
                         @RequestParam(required = false) String numeroSerie,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInstalacao,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataValidade,
                         @RequestParam(required = false) Boolean operacional,
                         @RequestParam(required = false) String observacao,
                         RedirectAttributes redirectAttributes) {

        viaturaService.buscarPorId(viaturaId).ifPresent(equipamento::setViatura);

        equipamento.setTipo(tipo);
        equipamento.setDescricao(descricao);
        equipamento.setPatrimonio(patrimonio);
        equipamento.setNumeroSerie(numeroSerie);
        equipamento.setDataInstalacao(dataInstalacao);
        equipamento.setDataValidade(dataValidade);
        equipamento.setOperacional(operacional != null ? operacional : true);
        equipamento.setObservacao(observacao);

        equipamentoService.salvar(equipamento);
        redirectAttributes.addFlashAttribute("mensagem", "Equipamento salvo com sucesso!");
        return "redirect:/equipamentos/viatura/" + viaturaId;
    }

    @GetMapping("/operacional/{id}")
    public String alternarOperacional(@PathVariable Long id,
                                       @RequestParam Long viaturaId,
                                       RedirectAttributes redirectAttributes) {
        equipamentoService.buscarPorId(id).ifPresent(e -> {
            equipamentoService.marcarOperacional(id, !e.getOperacional());
        });
        redirectAttributes.addFlashAttribute("mensagem", "Status do equipamento atualizado!");
        return "redirect:/equipamentos/viatura/" + viaturaId;
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id,
                          @RequestParam Long viaturaId,
                          RedirectAttributes redirectAttributes) {
        equipamentoService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Equipamento excluído!");
        return "redirect:/equipamentos/viatura/" + viaturaId;
    }
}
