package com.demo.MVPGCM.modules.frota.controller;

import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaEquipamentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/cadastros/viaturas")
@RequiredArgsConstructor
public class ViaturaController {

    private final ViaturaService viaturaService;
    private final AbastecimentoService abastecimentoService;
    private final ManutencaoService manutencaoService;
    private final ViaturaEquipamentoService equipamentoService;

    @GetMapping
    public String listar(
            @RequestParam(required = false) StatusViatura status,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) String busca,
            Model model) {
        model.addAttribute("currentPage", "viaturas");

        // Aplicar filtros se houver algum parâmetro
        if (status != null || ativo != null || (busca != null && !busca.trim().isEmpty())) {
            model.addAttribute("viaturas", viaturaService.listarComFiltros(status, ativo, busca));
        } else {
            model.addAttribute("viaturas", viaturaService.listarTodas());
        }

        // Filtros selecionados para manter estado
        model.addAttribute("statusSelecionado", status);
        model.addAttribute("ativoSelecionado", ativo);
        model.addAttribute("buscaAtual", busca);
        model.addAttribute("statusDisponiveis", viaturaService.getStatusDisponiveis());

        model.addAttribute("kmRodadosMes", viaturaService.getKmRodadosMes());
        model.addAttribute("manutencoesPorViatura", viaturaService.getManutencoesPorViatura());
        model.addAttribute("abastecimentosPorViatura", viaturaService.getAbastecimentosPorViaturaMes());
        model.addAttribute("alertas", viaturaService.getAlertas());
        model.addAttribute("estatisticas", viaturaService.getEstatisticas());
        model.addAttribute("viaturasComAlertas", viaturaService.listarComAlertas());
        return "cadastros/viaturas/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("currentPage", "viaturas");
        Viatura viatura = new Viatura();
        viatura.setStatus(StatusViatura.OPERACIONAL);
        model.addAttribute("viatura", viatura);
        model.addAttribute("statusDisponiveis", viaturaService.getStatusDisponiveis());
        return "cadastros/viaturas/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "viaturas");
        model.addAttribute("viatura", viaturaService.buscarPorId(id).orElse(null));
        model.addAttribute("statusDisponiveis", viaturaService.getStatusDisponiveis());
        return "cadastros/viaturas/form";
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "viaturas");
        Viatura viatura = viaturaService.buscarPorId(id).orElse(null);
        model.addAttribute("viatura", viatura);

        var abastecimentos = abastecimentoService.listarPorViatura(id);
        model.addAttribute("abastecimentos", abastecimentos != null ? abastecimentos : java.util.Collections.emptyList());

        var manutencoes = manutencaoService.listarPorViatura(id);
        model.addAttribute("manutencoes", manutencoes != null ? manutencoes : java.util.Collections.emptyList());

        var equipamentos = equipamentoService.listarPorViatura(id);
        model.addAttribute("equipamentos", equipamentos != null ? equipamentos : java.util.Collections.emptyList());

        model.addAttribute("consumoMedio", abastecimentoService.calcularConsumoMedio(id));
        model.addAttribute("kmRodadosMes", viaturaService.getKmRodadosMes().get(id));
        return "cadastros/viaturas/ver";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Viatura viatura,
                         @RequestParam(required = false) StatusViatura status,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataAquisicao,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vencimentoLicenciamento,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vencimentoSeguro,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataProximaRevisao,
                         RedirectAttributes redirectAttributes) {

        // Normalizar placa para maiusculas
        if (viatura.getPlaca() != null) {
            viatura.setPlaca(viatura.getPlaca().toUpperCase().trim());
        }

        // Normalizar prefixo
        if (viatura.getPrefixo() != null) {
            viatura.setPrefixo(viatura.getPrefixo().trim());
        }

        if (status != null) {
            viatura.setStatus(status);
        } else if (viatura.getStatus() == null) {
            viatura.setStatus(StatusViatura.OPERACIONAL);
        }

        viatura.setDataAquisicao(dataAquisicao);
        viatura.setVencimentoLicenciamento(vencimentoLicenciamento);
        viatura.setVencimentoSeguro(vencimentoSeguro);
        viatura.setDataProximaRevisao(dataProximaRevisao);

        try {
            viaturaService.salvar(viatura);
            redirectAttributes.addFlashAttribute("mensagem", "Viatura salva com sucesso!");
        } catch (Exception e) {
            String msg = e.getMessage();
            if (msg != null && msg.toLowerCase().contains("placa")) {
                redirectAttributes.addFlashAttribute("erro", "Ja existe uma viatura com esta placa.");
            } else if (msg != null && msg.toLowerCase().contains("prefixo")) {
                redirectAttributes.addFlashAttribute("erro", "Ja existe uma viatura com este prefixo.");
            } else {
                redirectAttributes.addFlashAttribute("erro", "Erro ao salvar viatura: " + (msg != null ? msg : "verifique os dados informados"));
            }
            return "redirect:/cadastros/viaturas/novo";
        }
        return "redirect:/cadastros/viaturas";
    }

    @GetMapping("/status/{id}")
    public String alterarStatus(@PathVariable Long id,
                                 @RequestParam StatusViatura status,
                                 RedirectAttributes redirectAttributes) {
        viaturaService.alterarStatus(id, status);
        redirectAttributes.addFlashAttribute("mensagem", "Status da viatura atualizado!");
        return "redirect:/cadastros/viaturas";
    }

    @PostMapping("/desativar/{id}")
    public String desativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        viaturaService.desativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Viatura desativada!");
        return "redirect:/cadastros/viaturas";
    }

    @PostMapping("/ativar/{id}")
    public String ativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        viaturaService.ativar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Viatura ativada!");
        return "redirect:/cadastros/viaturas";
    }

    @PostMapping("/atualizar-km/{id}")
    public String atualizarKm(@PathVariable Long id,
                               @RequestParam Integer km,
                               RedirectAttributes redirectAttributes) {
        viaturaService.atualizarKm(id, km);
        redirectAttributes.addFlashAttribute("mensagem", "KM atualizado!");
        return "redirect:/cadastros/viaturas/ver/" + id;
    }

    @PostMapping("/troca-oleo/{id}")
    public String registrarTrocaOleo(@PathVariable Long id,
                                      @RequestParam Integer kmAtual,
                                      @RequestParam(defaultValue = "5000") Integer intervaloKm,
                                      RedirectAttributes redirectAttributes) {
        viaturaService.registrarTrocaOleo(id, kmAtual, intervaloKm);
        redirectAttributes.addFlashAttribute("mensagem", "Troca de óleo registrada! Próxima em " + intervaloKm + " km.");
        return "redirect:/cadastros/viaturas/ver/" + id;
    }

    @PostMapping("/revisao/{id}")
    public String registrarRevisao(@PathVariable Long id,
                                    @RequestParam Integer kmAtual,
                                    @RequestParam(required = false) Integer intervaloKm,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate proximaData,
                                    RedirectAttributes redirectAttributes) {
        viaturaService.registrarRevisao(id, kmAtual, intervaloKm, proximaData);
        redirectAttributes.addFlashAttribute("mensagem", "Revisão registrada!");
        return "redirect:/cadastros/viaturas/ver/" + id;
    }

    // Alertas em destaque
    @GetMapping("/alertas")
    public String alertas(Model model) {
        model.addAttribute("currentPage", "viaturas");

        var licenciamentoVencendo = viaturaService.listarComLicenciamentoVencendo();
        var seguroVencendo = viaturaService.listarComSeguroVencendo();
        var precisandoTrocaOleo = viaturaService.listarPrecisandoTrocaOleo();
        var precisandoRevisao = viaturaService.listarPrecisandoRevisao();
        var revisaoProxima = viaturaService.listarComRevisaoProxima();
        var equipamentosComProblema = equipamentoService.listarComProblemas();

        model.addAttribute("licenciamentoVencendo", licenciamentoVencendo != null ? licenciamentoVencendo : java.util.Collections.emptyList());
        model.addAttribute("seguroVencendo", seguroVencendo != null ? seguroVencendo : java.util.Collections.emptyList());
        model.addAttribute("precisandoTrocaOleo", precisandoTrocaOleo != null ? precisandoTrocaOleo : java.util.Collections.emptyList());
        model.addAttribute("precisandoRevisao", precisandoRevisao != null ? precisandoRevisao : java.util.Collections.emptyList());
        model.addAttribute("revisaoProxima", revisaoProxima != null ? revisaoProxima : java.util.Collections.emptyList());
        model.addAttribute("equipamentosComProblema", equipamentosComProblema != null ? equipamentosComProblema : java.util.Collections.emptyList());

        return "cadastros/viaturas/alertas";
    }
}
