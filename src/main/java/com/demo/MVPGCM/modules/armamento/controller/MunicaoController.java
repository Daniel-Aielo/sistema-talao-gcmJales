package com.demo.MVPGCM.modules.armamento.controller;
import com.demo.MVPGCM.modules.armamento.model.Municao;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.armamento.model.*;
import com.demo.MVPGCM.modules.armamento.service.MunicaoService;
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

@Controller
@RequestMapping("/armamento/municoes")
@RequiredArgsConstructor
public class MunicaoController {

    private final MunicaoService municaoService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "municoes");
        model.addAttribute("municoes", municaoService.listarTodas());
        model.addAttribute("saldoPorCalibre", municaoService.getSaldoPorCalibres());
        model.addAttribute("estatisticas", municaoService.getEstatisticas());
        model.addAttribute("alertas", municaoService.getAlertas());
        return "armamento/municoes/lista";
    }

    // === LOTES ===

    @GetMapping("/lotes")
    public String lotes(Model model) {
        model.addAttribute("currentPage", "municoes");
        model.addAttribute("lotes", municaoService.listarLotes());
        model.addAttribute("lotesVencendo", municaoService.listarLotesVencendo(90));
        model.addAttribute("lotesVencidos", municaoService.listarLotesVencidos());
        model.addAttribute("estatisticas", municaoService.getEstatisticas());
        return "armamento/municoes/lotes";
    }

    @GetMapping("/lotes/novo")
    public String novoLote(Model model) {
        model.addAttribute("currentPage", "municoes");
        LoteMunicao lote = new LoteMunicao();
        lote.setDataEntrada(LocalDate.now());
        model.addAttribute("lote", lote);
        model.addAttribute("municoes", municaoService.listarTodas());
        model.addAttribute("calibresDisponiveis", municaoService.getCalibresDisponiveis());
        return "armamento/municoes/lote-form";
    }

    @PostMapping("/lotes/salvar")
    public String salvarLote(@RequestParam Long municaoId,
                              @RequestParam String numeroLote,
                              @RequestParam(required = false) String fabricante,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataValidade,
                              @RequestParam Integer quantidadeInicial,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataEntrada,
                              @RequestParam(required = false) String notaFiscal,
                              @RequestParam(required = false) String observacoes,
                              RedirectAttributes redirectAttributes) {
        try {
            Municao municao = municaoService.buscarPorId(municaoId)
                .orElseThrow(() -> new RuntimeException("Municao nao encontrada"));

            LoteMunicao lote = new LoteMunicao();
            lote.setMunicao(municao);
            lote.setNumeroLote(numeroLote);
            lote.setFabricante(fabricante);
            lote.setDataValidade(dataValidade);
            lote.setQuantidadeInicial(quantidadeInicial);
            lote.setSaldoAtual(quantidadeInicial);
            lote.setDataEntrada(dataEntrada != null ? dataEntrada : LocalDate.now());
            lote.setNotaFiscal(notaFiscal);
            lote.setObservacoes(observacoes);

            municaoService.cadastrarLote(lote);
            redirectAttributes.addFlashAttribute("mensagem", "Lote cadastrado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao cadastrar lote: " + e.getMessage());
        }
        return "redirect:/armamento/municoes/lotes";
    }

    // === MOVIMENTACOES ===

    @GetMapping("/movimentacao")
    public String movimentacao(Model model) {
        model.addAttribute("currentPage", "municoes");
        model.addAttribute("movimentacoes", municaoService.listarMovimentacoes());
        model.addAttribute("lotes", municaoService.listarLotes());
        model.addAttribute("tiposMovimentacao", municaoService.getTiposMovimentacao());
        model.addAttribute("estatisticas", municaoService.getEstatisticas());
        return "armamento/municoes/movimentacao";
    }

    @PostMapping("/movimentacao/entrada")
    public String registrarEntrada(@RequestParam Long loteId,
                                    @RequestParam Integer quantidade,
                                    @RequestParam TipoMovimentacaoMunicao tipo,
                                    @RequestParam(required = false) String documento,
                                    @RequestParam(required = false) String observacoes,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes redirectAttributes) {
        try {
            Usuario responsavel = usuarioService.buscarPorLogin(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario nao encontrado"));

            municaoService.registrarEntrada(loteId, quantidade, tipo, documento, observacoes, responsavel);
            redirectAttributes.addFlashAttribute("mensagem", "Entrada de " + quantidade + " unidades registrada!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao registrar entrada: " + e.getMessage());
        }
        return "redirect:/armamento/municoes/movimentacao";
    }

    @PostMapping("/movimentacao/saida")
    public String registrarSaida(@RequestParam Long loteId,
                                  @RequestParam Integer quantidade,
                                  @RequestParam TipoMovimentacaoMunicao tipo,
                                  @RequestParam(required = false) String destinatario,
                                  @RequestParam(required = false) String observacoes,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  RedirectAttributes redirectAttributes) {
        try {
            Usuario responsavel = usuarioService.buscarPorLogin(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario nao encontrado"));

            municaoService.registrarSaida(loteId, quantidade, tipo, destinatario, observacoes, responsavel);
            redirectAttributes.addFlashAttribute("mensagem", "Saida de " + quantidade + " unidades registrada!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao registrar saida: " + e.getMessage());
        }
        return "redirect:/armamento/municoes/movimentacao";
    }

    // === ALERTAS ===

    @GetMapping("/alertas")
    public String alertas(Model model) {
        model.addAttribute("currentPage", "municoes");
        model.addAttribute("alertas", municaoService.getAlertas());
        model.addAttribute("estoqueBaixo", municaoService.listarComEstoqueBaixo());
        model.addAttribute("lotesVencidos", municaoService.listarLotesVencidos());
        model.addAttribute("lotesVencendo", municaoService.listarLotesVencendo(90));
        return "armamento/municoes/alertas";
    }

    // === CADASTRO DE MUNICAO (tipo de calibre) ===

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("currentPage", "municoes");
        model.addAttribute("municoes", municaoService.listarTodas());
        model.addAttribute("calibresDisponiveis", municaoService.getCalibresDisponiveis());
        return "armamento/municoes/cadastro";
    }

    @PostMapping("/cadastro/salvar")
    public String salvarMunicao(@RequestParam CalibreArma calibre,
                                 @RequestParam(required = false) String calibreEspecifico,
                                 @RequestParam(required = false) String descricao,
                                 @RequestParam(required = false) Integer quantidadeMinima,
                                 RedirectAttributes redirectAttributes) {
        try {
            Municao municao = new Municao();
            municao.setCalibre(calibre);
            municao.setCalibreEspecifico(calibreEspecifico);
            municao.setDescricao(descricao);
            municao.setQuantidadeMinima(quantidadeMinima != null ? quantidadeMinima : 100);
            municao.setAtivo(true);

            municaoService.salvar(municao);
            redirectAttributes.addFlashAttribute("mensagem", "Municao cadastrada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao cadastrar municao: " + e.getMessage());
        }
        return "redirect:/armamento/municoes/cadastro";
    }
}
