package com.demo.MVPGCM.modules.armamento.controller;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.ManutencaoArma;
import com.demo.MVPGCM.modules.frota.model.Manutencao;

import com.demo.MVPGCM.modules.armamento.dto.ArmaDetalheDTO;
import com.demo.MVPGCM.modules.armamento.model.*;
import com.demo.MVPGCM.modules.armamento.service.ArmaService;
import com.demo.MVPGCM.modules.armamento.service.MunicaoService;
import com.demo.MVPGCM.modules.armamento.service.CautelaArmaService;
import com.demo.MVPGCM.modules.armamento.service.ManutencaoArmaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import java.time.LocalDate;
import java.math.BigDecimal;

@Slf4j
@Controller
@RequestMapping("/armamento")
@RequiredArgsConstructor
public class ArmamentoController {

    private final ArmaService armaService;
    private final MunicaoService municaoService;
    private final CautelaArmaService cautelaService;
    private final ManutencaoArmaService manutencaoService;

    // === DASHBOARD ===

    @GetMapping
    public String dashboardRedirect() {
        return "redirect:/gestao/armamento";
    }

    // === ARMAS ===

    @GetMapping("/armas")
    public String listarArmas(
            @RequestParam(required = false) StatusArma status,
            @RequestParam(required = false) CalibreArma calibre,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) String busca,
            Model model) {
        model.addAttribute("currentPage", "armas");

        if (status != null || calibre != null || ativo != null || (busca != null && !busca.trim().isEmpty())) {
            model.addAttribute("armas", armaService.listarComFiltros(status, calibre, ativo, busca));
        } else {
            model.addAttribute("armas", armaService.listarAtivas());
        }

        model.addAttribute("statusSelecionado", status);
        model.addAttribute("calibreSelecionado", calibre);
        model.addAttribute("ativoSelecionado", ativo);
        model.addAttribute("buscaAtual", busca);
        model.addAttribute("statusDisponiveis", armaService.getStatusDisponiveis());
        model.addAttribute("calibresDisponiveis", armaService.getCalibresDisponiveis());
        model.addAttribute("estatisticas", armaService.getEstatisticas());
        model.addAttribute("alertas", armaService.getAlertas());

        return "armamento/armas/lista";
    }

    @GetMapping("/armas/novo")
    public String novaArma(Model model) {
        model.addAttribute("currentPage", "armas");
        Arma arma = new Arma();
        arma.setStatus(StatusArma.OPERACIONAL);
        arma.setAtivo(true);
        model.addAttribute("arma", arma);
        model.addAttribute("statusDisponiveis", armaService.getStatusDisponiveis());
        model.addAttribute("calibresDisponiveis", armaService.getCalibresDisponiveis());
        return "armamento/armas/form";
    }

    @GetMapping("/armas/editar/{id}")
    public String editarArma(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "armas");
        model.addAttribute("arma", armaService.buscarPorIdOuErro(id));
        model.addAttribute("statusDisponiveis", armaService.getStatusDisponiveis());
        model.addAttribute("calibresDisponiveis", armaService.getCalibresDisponiveis());
        return "armamento/armas/form";
    }

    @GetMapping("/armas/ver/{id}")
    public String verArma(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "armas");
        ArmaDetalheDTO arma = armaService.buscarDetalhePorId(id);
        model.addAttribute("arma", arma);
        model.addAttribute("cautelas", cautelaService.listarPorArma(id));
        model.addAttribute("manutencoes", manutencaoService.listarPorArma(id));
        return "armamento/armas/ver";
    }

    @PostMapping("/armas/salvar")
    public String salvarArma(@ModelAttribute Arma arma,
                              @RequestParam(required = false) MultipartFile fotoFile,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataAquisicao,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataRegistro,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate validadeRegistro,
                              RedirectAttributes redirectAttributes) {
        try {
            arma.setDataAquisicao(dataAquisicao);
            arma.setDataRegistro(dataRegistro);
            arma.setValidadeRegistro(validadeRegistro);

            // Processa foto se enviada
            if (fotoFile != null && !fotoFile.isEmpty()) {
                arma.setFoto(fotoFile.getBytes());
                arma.setFotoTipo(fotoFile.getContentType());
            }

            armaService.salvar(arma);
            redirectAttributes.addFlashAttribute("mensagem", "Arma salva com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar arma: " + e.getMessage());
        }
        return "redirect:/armamento/armas";
    }

    @PostMapping("/armas/status/{id}")
    public String alterarStatusArma(@PathVariable Long id,
                                     @RequestParam StatusArma status,
                                     RedirectAttributes redirectAttributes) {
        armaService.alterarStatus(id, status);
        redirectAttributes.addFlashAttribute("mensagem", "Status da arma atualizado!");
        return "redirect:/armamento/armas";
    }

    @PostMapping("/armas/desativar/{id}")
    public String desativarArma(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        armaService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Arma desativada!");
        return "redirect:/armamento/armas";
    }

    @PostMapping("/armas/ativar/{id}")
    public String ativarArma(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        armaService.ativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Arma ativada!");
        return "redirect:/armamento/armas";
    }

    @GetMapping("/armas/foto/{id}")
    public ResponseEntity<byte[]> getFotoArma(@PathVariable Long id) {
        return armaService.buscarPorId(id)
            .filter(Arma::temFoto)
            .map(arma -> ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(arma.getFotoTipo()))
                .body(arma.getFoto()))
            .orElse(ResponseEntity.notFound().build());
    }

    // === MANUTENCOES DE ARMAS ===

    @GetMapping("/armas/{armaId}/manutencoes")
    public String manutencoes(@PathVariable Long armaId, Model model) {
        model.addAttribute("currentPage", "armas");
        model.addAttribute("arma", armaService.buscarPorIdOuErro(armaId));
        model.addAttribute("manutencoes", manutencaoService.listarPorArma(armaId));
        return "armamento/armas/manutencoes";
    }

    @GetMapping("/armas/{armaId}/manutencoes/nova")
    public String novaManutencao(@PathVariable Long armaId, Model model) {
        model.addAttribute("currentPage", "armas");
        Arma arma = armaService.buscarPorIdOuErro(armaId);
        model.addAttribute("arma", arma);
        ManutencaoArma manutencao = new ManutencaoArma();
        manutencao.setArma(arma);
        manutencao.setDataEntrada(LocalDate.now());
        model.addAttribute("manutencao", manutencao);
        return "armamento/armas/manutencao-form";
    }

    @PostMapping("/armas/{armaId}/manutencoes/salvar")
    public String salvarManutencao(@PathVariable Long armaId,
                                    @ModelAttribute ManutencaoArma manutencao,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataEntrada,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataPrevisao,
                                    @RequestParam(required = false) BigDecimal custo,
                                    @RequestParam(defaultValue = "true") boolean atualizarStatusArma,
                                    RedirectAttributes redirectAttributes) {
        try {
            Arma arma = armaService.buscarPorIdOuErro(armaId);

            manutencao.setArma(arma);
            manutencao.setDataEntrada(dataEntrada != null ? dataEntrada : LocalDate.now());
            manutencao.setDataPrevisao(dataPrevisao);
            manutencao.setCusto(custo);

            manutencaoService.salvar(manutencao, atualizarStatusArma);
            redirectAttributes.addFlashAttribute("mensagem", "Manutencao registrada com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao registrar manutencao para arma {}: {}", armaId, e.getMessage());
            redirectAttributes.addFlashAttribute("erro", "Erro ao registrar manutencao: " + e.getMessage());
        }
        return "redirect:/armamento/armas/" + armaId + "/manutencoes";
    }

    @PostMapping("/manutencoes/{id}/concluir")
    public String concluirManutencao(@PathVariable Long id,
                                      @RequestParam(required = false) String servicoRealizado,
                                      @RequestParam(required = false) BigDecimal custoFinal,
                                      RedirectAttributes redirectAttributes) {
        try {
            ManutencaoArma manutencao = manutencaoService.concluir(id, servicoRealizado, custoFinal);
            redirectAttributes.addFlashAttribute("mensagem", "Manutencao concluida!");
            return "redirect:/armamento/armas/" + manutencao.getArma().getId() + "/manutencoes";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao concluir manutencao: " + e.getMessage());
            return "redirect:/armamento";
        }
    }

    @PostMapping("/manutencoes/{id}/excluir")
    public String excluirManutencao(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ManutencaoArma manutencao = manutencaoService.buscarPorId(id).orElse(null);
            Long armaId = manutencao != null ? manutencao.getArma().getId() : null;
            manutencaoService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagem", "Manutencao excluida!");
            if (armaId != null) {
                return "redirect:/armamento/armas/" + armaId + "/manutencoes";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao excluir manutencao: " + e.getMessage());
        }
        return "redirect:/armamento";
    }

    // === MANUTENCOES (lista geral) ===

    @GetMapping("/manutencoes")
    public String listarManutencoes(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tipo,
            Model model) {
        model.addAttribute("currentPage", "manutencoes-armas");

        if ("EM_ANDAMENTO".equals(status)) {
            model.addAttribute("manutencoes", manutencaoService.listarPendentes());
        } else if ("CONCLUIDA".equals(status)) {
            model.addAttribute("manutencoes", manutencaoService.listarConcluidas());
        } else if ("ATRASADA".equals(status)) {
            model.addAttribute("manutencoes", manutencaoService.listarAtrasadas());
        } else {
            model.addAttribute("manutencoes", manutencaoService.listarTodas());
        }

        model.addAttribute("statusSelecionado", status);
        model.addAttribute("tipoSelecionado", tipo);
        model.addAttribute("estatisticas", manutencaoService.getEstatisticas());

        return "armamento/manutencoes/lista";
    }

    @GetMapping("/manutencoes/nova")
    public String novaManutencaoGeral(@RequestParam(required = false) Long armaId, Model model) {
        model.addAttribute("currentPage", "manutencoes-armas");
        ManutencaoArma manutencao = new ManutencaoArma();
        manutencao.setDataEntrada(LocalDate.now());

        if (armaId != null) {
            Arma arma = armaService.buscarPorIdOuErro(armaId);
            manutencao.setArma(arma);
        }

        model.addAttribute("manutencao", manutencao);
        model.addAttribute("armas", armaService.listarAtivas());
        model.addAttribute("armaId", armaId);

        return "armamento/manutencoes/form";
    }

    @PostMapping("/manutencoes/salvar")
    public String salvarManutencaoGeral(@RequestParam Long armaId,
                                         @ModelAttribute ManutencaoArma manutencao,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataEntrada,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataPrevisao,
                                         @RequestParam(required = false) BigDecimal custo,
                                         @RequestParam(defaultValue = "true") boolean atualizarStatusArma,
                                         RedirectAttributes redirectAttributes) {
        try {
            Arma arma = armaService.buscarPorIdOuErro(armaId);

            manutencao.setArma(arma);
            manutencao.setDataEntrada(dataEntrada != null ? dataEntrada : LocalDate.now());
            manutencao.setDataPrevisao(dataPrevisao);
            manutencao.setCusto(custo);

            manutencaoService.salvar(manutencao, atualizarStatusArma);
            redirectAttributes.addFlashAttribute("mensagem", "Manutencao registrada com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao registrar manutencao para arma {}: {}", armaId, e.getMessage());
            redirectAttributes.addFlashAttribute("erro", "Erro ao registrar manutencao: " + e.getMessage());
        }
        return "redirect:/armamento/manutencoes";
    }

    @GetMapping("/manutencoes/{id}")
    public String verManutencao(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "manutencoes-armas");
        model.addAttribute("manutencao", manutencaoService.buscarPorId(id).orElse(null));
        return "armamento/manutencoes/ver";
    }

    @GetMapping("/manutencoes/concluir/{id}")
    public String formConcluirManutencao(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "manutencoes-armas");
        model.addAttribute("manutencao", manutencaoService.buscarPorId(id).orElse(null));
        return "armamento/manutencoes/concluir";
    }

    @PostMapping("/manutencoes/concluir/{id}")
    public String concluirManutencaoGeral(@PathVariable Long id,
                                           @RequestParam(required = false) String servicoRealizado,
                                           @RequestParam(required = false) BigDecimal custoFinal,
                                           RedirectAttributes redirectAttributes) {
        try {
            manutencaoService.concluir(id, servicoRealizado, custoFinal);
            redirectAttributes.addFlashAttribute("mensagem", "Manutencao concluida!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao concluir manutencao: " + e.getMessage());
        }
        return "redirect:/armamento/manutencoes";
    }

    // === ALERTAS ===

    @GetMapping("/alertas")
    public String alertas(Model model) {
        model.addAttribute("currentPage", "armamento");
        model.addAttribute("alertasArmas", armaService.getAlertas());
        model.addAttribute("alertasMunicao", municaoService.getAlertas());
        model.addAttribute("cautelasAtrasadas", cautelaService.listarAtrasadas());
        model.addAttribute("manutencoesAtrasadas", manutencaoService.listarAtrasadas());
        return "armamento/alertas";
    }

    // === ENDPOINTS HTMX - KPIs ===

    @GetMapping("/api/kpi/cautelas")
    public String kpiCautelas(Model model) {
        model.addAttribute("stats", armaService.getEstatisticasGestaoArmamento());
        return "armamento/fragments/kpi-cautelas";
    }

    @GetMapping("/api/kpi/operacionais")
    public String kpiOperacionais(Model model) {
        model.addAttribute("stats", armaService.getEstatisticasGestaoArmamento());
        return "armamento/fragments/kpi-operacionais";
    }
}
