package com.demo.MVPGCM.modules.frota.controller;
import com.demo.MVPGCM.modules.frota.model.Viatura;

import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

@Controller
@RequestMapping("/manutencoes")
@RequiredArgsConstructor
public class ManutencaoController {

    private final ManutencaoService manutencaoService;

    private final ViaturaService viaturaService;

    @GetMapping
    public String listar(
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            Model model) {

        model.addAttribute("currentPage", "manutencoes");

        // Converter status para Boolean
        Boolean concluida = null;
        if ("pendente".equals(status)) {
            concluida = false;
        } else if ("concluida".equals(status)) {
            concluida = true;
        }

        // Buscar manutenções com filtros
        List<Manutencao> manutencoes;
        boolean temFiltros = viaturaId != null || tipo != null || categoria != null ||
                            status != null || dataInicio != null || dataFim != null;

        if (temFiltros) {
            manutencoes = manutencaoService.listarComFiltros(viaturaId, tipo, categoria, concluida, dataInicio, dataFim);
        } else {
            manutencoes = manutencaoService.listarTodas();
        }

        // KPIs
        model.addAttribute("kpis", manutencaoService.getKPIs());
        model.addAttribute("contagemPorTipo", manutencaoService.getContagemPorTipo());
        model.addAttribute("custoPorTipo", manutencaoService.getCustoPorTipo());

        // Alertas
        model.addAttribute("atrasadas", manutencaoService.listarAtrasadas());
        model.addAttribute("proximasVencer", manutencaoService.listarProximasVencer(7));

        // Dados para lista
        model.addAttribute("manutencoes", manutencoes);
        model.addAttribute("custoTotal", manutencaoService.calcularCustoTotal(manutencoes));

        // Dados para filtros
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", manutencaoService.getTiposPadrao());
        model.addAttribute("categorias", manutencaoService.getCategorias());

        // Valores dos filtros atuais
        model.addAttribute("filtroViaturaId", viaturaId);
        model.addAttribute("filtroTipo", tipo);
        model.addAttribute("filtroCategoria", categoria);
        model.addAttribute("filtroStatus", status);
        model.addAttribute("filtroDataInicio", dataInicio);
        model.addAttribute("filtroDataFim", dataFim);
        model.addAttribute("temFiltros", temFiltros);

        return "manutencoes/lista";
    }

    @GetMapping("/viatura/{viaturaId}")
    public String listarPorViatura(@PathVariable Long viaturaId, Model model) {
        model.addAttribute("currentPage", "manutencoes");
        model.addAttribute("manutencoes", manutencaoService.listarPorViatura(viaturaId));
        model.addAttribute("viatura", viaturaService.buscarPorId(viaturaId).orElse(null));
        model.addAttribute("kpis", manutencaoService.getKPIs());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", manutencaoService.getTiposPadrao());
        model.addAttribute("categorias", manutencaoService.getCategorias());
        return "manutencoes/lista";
    }

    @GetMapping("/agendadas")
    public String listarAgendadas(Model model) {
        model.addAttribute("currentPage", "manutencoes");
        model.addAttribute("manutencoes", manutencaoService.listarAgendadas());
        model.addAttribute("kpis", manutencaoService.getKPIs());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", manutencaoService.getTiposPadrao());
        model.addAttribute("categorias", manutencaoService.getCategorias());
        model.addAttribute("filtroAgendadas", true);
        return "manutencoes/lista";
    }

    @GetMapping("/atrasadas")
    public String listarAtrasadas(Model model) {
        model.addAttribute("currentPage", "manutencoes");
        model.addAttribute("manutencoes", manutencaoService.listarAtrasadas());
        model.addAttribute("kpis", manutencaoService.getKPIs());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", manutencaoService.getTiposPadrao());
        model.addAttribute("categorias", manutencaoService.getCategorias());
        model.addAttribute("filtroAtrasadas", true);
        return "manutencoes/lista";
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "manutencoes");
        Manutencao manutencao = manutencaoService.buscarPorId(id).orElse(null);
        if (manutencao == null) {
            return "redirect:/manutencoes";
        }
        model.addAttribute("manutencao", manutencao);

        // Histórico de manutenções da mesma viatura
        List<Manutencao> historicoViatura = manutencaoService.listarPorViatura(manutencao.getViatura().getId());
        model.addAttribute("historicoViatura", historicoViatura);

        // Última manutenção do mesmo tipo
        manutencaoService.getUltimaManutencaoPorTipo(manutencao.getViatura().getId(), manutencao.getTipo())
                .ifPresent(m -> model.addAttribute("ultimaMesmoTipo", m));

        return "manutencoes/ver";
    }

    @GetMapping("/nova")
    public String nova(@RequestParam(required = false) Long viaturaId, Model model) {
        model.addAttribute("currentPage", "manutencoes");
        Manutencao manutencao = new Manutencao();
        manutencao.setData(LocalDate.now());
        manutencao.setCategoria("CORRETIVA");
        manutencao.setPrioridade("MEDIA");

        if (viaturaId != null) {
            viaturaService.buscarPorId(viaturaId).ifPresent(v -> {
                manutencao.setViatura(v);
                manutencao.setKmAtual(v.getKmAtual());
            });
        }

        model.addAttribute("manutencao", manutencao);
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", manutencaoService.getTiposPadrao());
        model.addAttribute("categorias", manutencaoService.getCategorias());
        model.addAttribute("prioridades", manutencaoService.getPrioridades());
        return "manutencoes/form";
    }

    @GetMapping("/agendar")
    public String agendar(@RequestParam(required = false) Long viaturaId, Model model) {
        model.addAttribute("currentPage", "manutencoes");
        Manutencao manutencao = new Manutencao();
        manutencao.setCategoria("PREVENTIVA");
        manutencao.setPrioridade("MEDIA");
        manutencao.setConcluida(false);

        if (viaturaId != null) {
            viaturaService.buscarPorId(viaturaId).ifPresent(v -> {
                manutencao.setViatura(v);
                manutencao.setKmAtual(v.getKmAtual());
            });
        }

        model.addAttribute("manutencao", manutencao);
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", manutencaoService.getTiposPadrao());
        model.addAttribute("categorias", manutencaoService.getCategorias());
        model.addAttribute("prioridades", manutencaoService.getPrioridades());
        model.addAttribute("modoAgendamento", true);
        return "manutencoes/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "manutencoes");
        Manutencao manutencao = manutencaoService.buscarPorId(id).orElse(null);
        if (manutencao == null) {
            return "redirect:/manutencoes";
        }
        model.addAttribute("manutencao", manutencao);
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", manutencaoService.getTiposPadrao());
        model.addAttribute("categorias", manutencaoService.getCategorias());
        model.addAttribute("prioridades", manutencaoService.getPrioridades());
        return "manutencoes/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Manutencao manutencao,
                         @RequestParam Long viaturaId,
                         @RequestParam(required = false) MultipartFile foto,
                         RedirectAttributes redirectAttributes) {

        viaturaService.buscarPorId(viaturaId).ifPresent(manutencao::setViatura);

        // Upload de foto
        if (foto != null && !foto.isEmpty()) {
            try {
                manutencao.setFotoComprovante(foto.getBytes());
                manutencao.setFotoContentType(foto.getContentType());
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("erro", "Erro ao processar imagem.");
            }
        }

        manutencaoService.salvar(manutencao);
        redirectAttributes.addFlashAttribute("mensagem", "Manutenção salva com sucesso!");
        return "redirect:/manutencoes";
    }

    @GetMapping("/concluir/{id}")
    public String concluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        manutencaoService.marcarConcluida(id);
        redirectAttributes.addFlashAttribute("mensagem", "Manutenção marcada como concluída!");
        return "redirect:/manutencoes";
    }

    @GetMapping("/reabrir/{id}")
    public String reabrir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        manutencaoService.reabrirManutencao(id);
        redirectAttributes.addFlashAttribute("mensagem", "Manutenção reaberta!");
        return "redirect:/manutencoes";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        manutencaoService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Manutenção excluída!");
        return "redirect:/manutencoes";
    }

    // Endpoint para imagem
    @GetMapping("/foto/{id}")
    public ResponseEntity<byte[]> getFoto(@PathVariable Long id) {
        return manutencaoService.buscarPorId(id)
                .filter(m -> m.getFotoComprovante() != null)
                .map(m -> ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, m.getFotoContentType() != null ? m.getFotoContentType() : "image/jpeg")
                        .body(m.getFotoComprovante()))
                .orElse(ResponseEntity.notFound().build());
    }
}
