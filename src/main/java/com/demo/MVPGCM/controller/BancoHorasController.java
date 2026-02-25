package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.service.BancoHorasService;
import com.demo.MVPGCM.service.GcmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/efetivo/banco-horas")
public class BancoHorasController {

    @Autowired
    private BancoHorasService bancoHorasService;

    @Autowired
    private GcmService gcmService;

    @GetMapping
    public String listar(@RequestParam(required = false) Long gcmId, Model model) {
        model.addAttribute("currentPage", "banco-horas");

        // Estatisticas gerais
        Map<String, Object> estatisticas = bancoHorasService.getEstatisticasGerais();
        model.addAttribute("estatisticas", estatisticas);

        // Lista de GCMs para filtro
        model.addAttribute("gcms", gcmService.listarAtivos());

        if (gcmId != null) {
            // Filtrar por GCM especifico
            Gcm gcm = gcmService.buscarPorId(gcmId).orElse(null);
            if (gcm != null) {
                model.addAttribute("gcmSelecionado", gcm);
                model.addAttribute("saldo", bancoHorasService.getSaldoResumido(gcm));
                model.addAttribute("debitosPendentes", bancoHorasService.getDebitosPendentes(gcm));
                model.addAttribute("creditosPendentes", bancoHorasService.getCreditosPendentes(gcm));
                model.addAttribute("historico", bancoHorasService.getHistorico(gcm));
            }
        }

        // Rankings
        model.addAttribute("rankingCredores", estatisticas.get("rankingCredores"));
        model.addAttribute("rankingDevedores", estatisticas.get("rankingDevedores"));

        return "efetivo/banco-horas/lista";
    }

    @GetMapping("/gcm/{id}")
    public String verGcm(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Gcm gcm = gcmService.buscarPorId(id).orElse(null);
        if (gcm == null) {
            attr.addFlashAttribute("erro", "GCM nao encontrado");
            return "redirect:/efetivo/banco-horas";
        }

        model.addAttribute("currentPage", "banco-horas");
        model.addAttribute("gcm", gcm);
        model.addAttribute("saldo", bancoHorasService.getSaldoResumido(gcm));
        model.addAttribute("debitosPendentes", bancoHorasService.getDebitosPendentes(gcm));
        model.addAttribute("creditosPendentes", bancoHorasService.getCreditosPendentes(gcm));
        model.addAttribute("historico", bancoHorasService.getHistorico(gcm));

        return "efetivo/banco-horas/ver";
    }

    @PostMapping("/{id}/compensar")
    public String compensar(@PathVariable Long id,
                            @RequestParam(required = false) String observacao,
                            @RequestParam(required = false) Long gcmId,
                            RedirectAttributes attr) {
        try {
            bancoHorasService.compensarManualmente(id, observacao);
            attr.addFlashAttribute("mensagem", "Debito compensado com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return gcmId != null ? "redirect:/efetivo/banco-horas?gcmId=" + gcmId : "redirect:/efetivo/banco-horas";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id,
                           @RequestParam(required = false) String motivo,
                           @RequestParam(required = false) Long gcmId,
                           RedirectAttributes attr) {
        try {
            bancoHorasService.cancelar(id, motivo);
            attr.addFlashAttribute("mensagem", "Registro cancelado.");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return gcmId != null ? "redirect:/efetivo/banco-horas?gcmId=" + gcmId : "redirect:/efetivo/banco-horas";
    }
}
