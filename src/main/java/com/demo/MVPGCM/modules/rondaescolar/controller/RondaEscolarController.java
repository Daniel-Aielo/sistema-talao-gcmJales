package com.demo.MVPGCM.modules.rondaescolar.controller;
import com.demo.MVPGCM.modules.rondaescolar.model.OcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoLocal;
import com.demo.MVPGCM.modules.rondaescolar.model.TipoOcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.GravidadeOcorrencia;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.rondaescolar.model.Escola;

import com.demo.MVPGCM.modules.rondaescolar.model.*;
import com.demo.MVPGCM.modules.rondaescolar.service.RondaEscolarService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/ronda-escolar")
@RequiredArgsConstructor
public class RondaEscolarController {

    private final RondaEscolarService rondaEscolarService;
    private final GcmService gcmService;
    private final ViaturaService viaturaService;

    // ============================================
    // DASHBOARD
    // ============================================

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("currentPage", "ronda-escolar");
        model.addAttribute("kpis", rondaEscolarService.getKPIs());
        model.addAttribute("rondasHoje", rondaEscolarService.listarRondasHoje());
        model.addAttribute("escolasSemRonda", rondaEscolarService.listarEscolasSemRondaRecente(7));
        model.addAttribute("ocorrenciasPendentes", rondaEscolarService.listarOcorrenciasPendentesAcompanhamento());
        model.addAttribute("contagemTipoEscola", rondaEscolarService.getContagemPorTipoEscola());
        model.addAttribute("contagemOcorrencias", rondaEscolarService.getContagemOcorrenciasPorTipo());
        return "ronda-escolar/dashboard";
    }

    // ============================================
    // ESCOLAS - CRUD
    // ============================================

    @GetMapping("/escolas")
    public String listarEscolas(
            @RequestParam(required = false) Boolean ativa,
            @RequestParam(required = false) TipoEscola tipo,
            @RequestParam(required = false) String bairro,
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Escola> escolas = rondaEscolarService.buscarEscolasComFiltros(ativa, tipo, bairro, texto, pageable);

        model.addAttribute("currentPage", "escolas");
        model.addAttribute("escolas", escolas);
        model.addAttribute("tipos", rondaEscolarService.getTiposEscola());
        model.addAttribute("bairros", rondaEscolarService.listarBairros());

        // Filtros ativos
        model.addAttribute("filtroAtiva", ativa);
        model.addAttribute("filtroTipo", tipo);
        model.addAttribute("filtroBairro", bairro);
        model.addAttribute("filtroTexto", texto);

        return "ronda-escolar/escolas/lista";
    }

    @GetMapping("/escolas/nova")
    public String novaEscola(Model model) {
        model.addAttribute("currentPage", "escolas");
        model.addAttribute("escola", new Escola());
        model.addAttribute("tipos", rondaEscolarService.getTiposEscola());
        model.addAttribute("prioridades", rondaEscolarService.getPrioridades());
        return "ronda-escolar/escolas/form";
    }

    @GetMapping("/escolas/editar/{id}")
    public String editarEscola(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Escola escola = rondaEscolarService.buscarEscolaPorId(id).orElse(null);
        if (escola == null) {
            attr.addFlashAttribute("erro", "Escola nao encontrada");
            return "redirect:/ronda-escolar/escolas";
        }

        model.addAttribute("currentPage", "escolas");
        model.addAttribute("escola", escola);
        model.addAttribute("tipos", rondaEscolarService.getTiposEscola());
        model.addAttribute("prioridades", rondaEscolarService.getPrioridades());
        return "ronda-escolar/escolas/form";
    }

    @PostMapping("/escolas/salvar")
    public String salvarEscola(@ModelAttribute Escola escola, RedirectAttributes attr) {
        try {
            rondaEscolarService.salvarEscola(escola);
            attr.addFlashAttribute("mensagem", "Escola salva com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao salvar escola: " + e.getMessage());
            return "redirect:/ronda-escolar/escolas/nova";
        }
        return "redirect:/ronda-escolar/escolas";
    }

    @GetMapping("/escolas/ver/{id}")
    public String verEscola(@PathVariable Long id, Model model, RedirectAttributes attr) {
        Escola escola = rondaEscolarService.buscarEscolaPorId(id).orElse(null);
        if (escola == null) {
            attr.addFlashAttribute("erro", "Escola nao encontrada");
            return "redirect:/ronda-escolar/escolas";
        }

        model.addAttribute("currentPage", "escolas");
        model.addAttribute("escola", escola);
        model.addAttribute("rondas", rondaEscolarService.listarRondasPorEscola(id));
        model.addAttribute("ocorrencias", rondaEscolarService.listarOcorrenciasPorEscola(id));
        model.addAttribute("ultimaRonda", rondaEscolarService.buscarUltimaRondaEscola(id).orElse(null));
        return "ronda-escolar/escolas/ver";
    }

    @PostMapping("/escolas/excluir/{id}")
    public String excluirEscola(@PathVariable Long id, RedirectAttributes attr) {
        try {
            rondaEscolarService.excluirEscola(id);
            attr.addFlashAttribute("mensagem", "Escola excluida com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao excluir escola: " + e.getMessage());
        }
        return "redirect:/ronda-escolar/escolas";
    }

    @PostMapping("/escolas/ativar/{id}")
    public String ativarDesativarEscola(@PathVariable Long id, RedirectAttributes attr) {
        try {
            rondaEscolarService.ativarDesativarEscola(id);
            attr.addFlashAttribute("mensagem", "Status da escola alterado!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/ronda-escolar/escolas";
    }

    // ============================================
    // RONDAS - CRUD
    // ============================================

    @GetMapping("/rondas")
    public String listarRondas(
            @RequestParam(required = false) StatusRonda status,
            @RequestParam(required = false) Long escolaId,
            @RequestParam(required = false) Long gcmId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);

        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : null;
        LocalDateTime fim = dataFim != null ? dataFim.atTime(LocalTime.MAX) : null;

        Page<RondaEscolar> rondas = rondaEscolarService.buscarRondasComFiltros(status, escolaId, gcmId, inicio, fim, pageable);

        model.addAttribute("currentPage", "rondas");
        model.addAttribute("rondas", rondas);
        model.addAttribute("escolas", rondaEscolarService.listarEscolasAtivas());
        model.addAttribute("gcms", gcmService.listarDisponiveis());
        model.addAttribute("statusList", rondaEscolarService.getStatusRonda());

        // Filtros ativos
        model.addAttribute("filtroStatus", status);
        model.addAttribute("filtroEscolaId", escolaId);
        model.addAttribute("filtroGcmId", gcmId);
        model.addAttribute("filtroDataInicio", dataInicio);
        model.addAttribute("filtroDataFim", dataFim);

        return "ronda-escolar/rondas/lista";
    }

    @GetMapping("/rondas/nova")
    public String novaRonda(Model model) {
        model.addAttribute("currentPage", "rondas");
        model.addAttribute("ronda", new RondaEscolar());
        model.addAttribute("escolas", rondaEscolarService.listarEscolasAtivas());
        model.addAttribute("gcms", gcmService.listarDisponiveis());
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        return "ronda-escolar/rondas/form";
    }

    @PostMapping("/rondas/salvar")
    public String salvarRonda(
            @RequestParam Long escolaId,
            @RequestParam Long gcmId,
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataHora,
            @RequestParam(required = false) String observacoes,
            @RequestParam(required = false) String situacaoLocal,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double precisao,
            @RequestParam(required = false) MultipartFile foto,
            RedirectAttributes attr) {
        try {
            Escola escola = rondaEscolarService.buscarEscolaPorId(escolaId).orElse(null);
            if (escola == null) {
                attr.addFlashAttribute("erro", "Escola nao encontrada");
                return "redirect:/ronda-escolar/rondas/nova";
            }

            Gcm gcm = gcmService.buscarPorId(gcmId).orElse(null);
            if (gcm == null) {
                attr.addFlashAttribute("erro", "GCM nao encontrado");
                return "redirect:/ronda-escolar/rondas/nova";
            }

            RondaEscolar ronda = new RondaEscolar();
            ronda.setEscola(escola);
            ronda.setGcm(gcm);

            if (viaturaId != null) {
                ronda.setViatura(viaturaService.buscarPorId(viaturaId).orElse(null));
            }

            ronda.setDataHora(dataHora != null ? dataHora : LocalDateTime.now());
            ronda.setObservacoes(observacoes);
            if (situacaoLocal != null && !situacaoLocal.isEmpty()) {
                ronda.setSituacaoLocal(SituacaoLocal.valueOf(situacaoLocal));
            }
            ronda.setStatus(StatusRonda.REALIZADA);

            if (latitude != null && longitude != null) {
                ronda.setLatitudeCheckin(latitude);
                ronda.setLongitudeCheckin(longitude);
                ronda.setPrecisaoGps(precisao);
            }

            if (foto != null && !foto.isEmpty()) {
                if (foto.getContentType() == null || !foto.getContentType().startsWith("image/")) {
                    attr.addFlashAttribute("erro", "Arquivo de foto invalido. Envie uma imagem.");
                    return "redirect:/ronda-escolar/rondas/nova";
                }
                ronda.setFoto(foto.getBytes());
                ronda.setFotoTipo(foto.getContentType());
            }

            rondaEscolarService.salvarRonda(ronda);
            attr.addFlashAttribute("mensagem", "Ronda registrada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao salvar ronda: " + e.getMessage());
        }
        return "redirect:/ronda-escolar/rondas";
    }

    @GetMapping("/rondas/ver/{id}")
    public String verRonda(@PathVariable Long id, Model model, RedirectAttributes attr) {
        RondaEscolar ronda = rondaEscolarService.buscarRondaPorId(id).orElse(null);
        if (ronda == null) {
            attr.addFlashAttribute("erro", "Ronda nao encontrada");
            return "redirect:/ronda-escolar/rondas";
        }

        model.addAttribute("currentPage", "rondas");
        model.addAttribute("ronda", ronda);
        model.addAttribute("ocorrencias", rondaEscolarService.listarOcorrenciasPorRonda(id));
        model.addAttribute("tiposOcorrencia", rondaEscolarService.getTiposOcorrencia());
        model.addAttribute("gravidades", rondaEscolarService.getGravidades());
        return "ronda-escolar/rondas/ver";
    }

    @PostMapping("/rondas/excluir/{id}")
    public String excluirRonda(@PathVariable Long id, RedirectAttributes attr) {
        try {
            rondaEscolarService.excluirRonda(id);
            attr.addFlashAttribute("mensagem", "Ronda excluida com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao excluir ronda: " + e.getMessage());
        }
        return "redirect:/ronda-escolar/rondas";
    }

    @PostMapping("/rondas/cancelar/{id}")
    public String cancelarRonda(@PathVariable Long id, @RequestParam(required = false) String motivo, RedirectAttributes attr) {
        try {
            rondaEscolarService.cancelarRonda(id, motivo);
            attr.addFlashAttribute("mensagem", "Ronda cancelada!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/ronda-escolar/rondas";
    }

    @GetMapping("/rondas/{id}/foto")
    public ResponseEntity<byte[]> getFotoRonda(@PathVariable Long id) {
        RondaEscolar ronda = rondaEscolarService.buscarRondaPorId(id).orElse(null);
        if (ronda == null || !ronda.temFoto()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(safeMediaType(ronda.getFotoTipo()))
                .body(ronda.getFoto());
    }

    // ============================================
    // OCORRENCIAS - CRUD
    // ============================================

    @GetMapping("/ocorrencias")
    public String listarOcorrencias(
            @RequestParam(required = false) TipoOcorrenciaEscolar tipo,
            @RequestParam(required = false) Long escolaId,
            @RequestParam(required = false) String gravidade,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);

        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : null;
        LocalDateTime fim = dataFim != null ? dataFim.atTime(LocalTime.MAX) : null;

        Page<OcorrenciaEscolar> ocorrencias = rondaEscolarService.buscarOcorrenciasComFiltros(tipo, escolaId, gravidade, inicio, fim, pageable);

        model.addAttribute("currentPage", "ocorrencias-escolar");
        model.addAttribute("ocorrencias", ocorrencias);
        model.addAttribute("escolas", rondaEscolarService.listarEscolasAtivas());
        model.addAttribute("tipos", rondaEscolarService.getTiposOcorrencia());
        model.addAttribute("gravidades", rondaEscolarService.getGravidades());

        // Filtros ativos
        model.addAttribute("filtroTipo", tipo);
        model.addAttribute("filtroEscolaId", escolaId);
        model.addAttribute("filtroGravidade", gravidade);
        model.addAttribute("filtroDataInicio", dataInicio);
        model.addAttribute("filtroDataFim", dataFim);

        return "ronda-escolar/ocorrencias/lista";
    }

    @PostMapping("/rondas/{rondaId}/ocorrencias/registrar")
    public String registrarOcorrencia(
            @PathVariable Long rondaId,
            @RequestParam TipoOcorrenciaEscolar tipo,
            @RequestParam String descricao,
            @RequestParam(required = false) String providencias,
            @RequestParam(required = false) String gravidade,
            @RequestParam(required = false) String envolvidos,
            @RequestParam(required = false) MultipartFile foto1,
            @RequestParam(required = false) MultipartFile foto2,
            RedirectAttributes attr) {
        try {
            GravidadeOcorrencia gravidadeEnum = null;
            if (gravidade != null && !gravidade.isEmpty()) {
                gravidadeEnum = GravidadeOcorrencia.valueOf(gravidade);
            }
            rondaEscolarService.registrarOcorrencia(rondaId, tipo, descricao, providencias, gravidadeEnum, envolvidos, foto1, foto2);
            attr.addFlashAttribute("mensagem", "Ocorrencia registrada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", "Erro ao registrar ocorrencia: " + e.getMessage());
        }
        return "redirect:/ronda-escolar/rondas/ver/" + rondaId;
    }

    @GetMapping("/ocorrencias/ver/{id}")
    public String verOcorrencia(@PathVariable Long id, Model model, RedirectAttributes attr) {
        OcorrenciaEscolar ocorrencia = rondaEscolarService.buscarOcorrenciaPorId(id).orElse(null);
        if (ocorrencia == null) {
            attr.addFlashAttribute("erro", "Ocorrencia nao encontrada");
            return "redirect:/ronda-escolar/ocorrencias";
        }

        model.addAttribute("currentPage", "ocorrencias-escolar");
        model.addAttribute("ocorrencia", ocorrencia);
        return "ronda-escolar/ocorrencias/ver";
    }

    @PostMapping("/ocorrencias/{id}/acompanhamento")
    public String concluirAcompanhamento(@PathVariable Long id, @RequestParam String observacoes, RedirectAttributes attr) {
        try {
            rondaEscolarService.concluirAcompanhamento(id, observacoes);
            attr.addFlashAttribute("mensagem", "Acompanhamento concluido!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/ronda-escolar/ocorrencias/ver/" + id;
    }

    @PostMapping("/ocorrencias/excluir/{id}")
    public String excluirOcorrencia(@PathVariable Long id, RedirectAttributes attr) {
        try {
            rondaEscolarService.excluirOcorrencia(id);
            attr.addFlashAttribute("mensagem", "Ocorrencia excluida!");
        } catch (Exception e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/ronda-escolar/ocorrencias";
    }

    @GetMapping("/ocorrencias/{id}/foto/{num}")
    public ResponseEntity<byte[]> getFotoOcorrencia(@PathVariable Long id, @PathVariable int num) {
        OcorrenciaEscolar ocorrencia = rondaEscolarService.buscarOcorrenciaPorId(id).orElse(null);
        if (ocorrencia == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] foto = num == 1 ? ocorrencia.getFoto1() : ocorrencia.getFoto2();
        String tipo = num == 1 ? ocorrencia.getFoto1Tipo() : ocorrencia.getFoto2Tipo();

        if (foto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(safeMediaType(tipo))
                .body(foto);
    }

    // ============================================
    // MAPA
    // ============================================

    @GetMapping("/mapa")
    public String mapa(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            Model model) {
        model.addAttribute("currentPage", "mapa-escolar");
        model.addAttribute("dataSelecionada", data != null ? data : LocalDate.now());
        return "ronda-escolar/mapa";
    }

    @GetMapping("/api/escolas-mapa")
    @ResponseBody
    public List<Map<String, Object>> getEscolasParaMapa() {
        return rondaEscolarService.getEscolasParaMapa();
    }

    @GetMapping("/api/rondas-mapa")
    @ResponseBody
    public List<Map<String, Object>> getRondasParaMapa(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return rondaEscolarService.getRondasParaMapa(data);
    }

    // ============================================
    // RELATORIOS
    // ============================================

    @GetMapping("/relatorios")
    public String relatorios(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            Model model) {

        LocalDate inicio = dataInicio != null ? dataInicio : LocalDate.now().withDayOfMonth(1);
        LocalDate fim = dataFim != null ? dataFim : LocalDate.now();

        LocalDateTime inicioDateTime = inicio.atStartOfDay();
        LocalDateTime fimDateTime = fim.atTime(LocalTime.MAX);

        model.addAttribute("currentPage", "relatorios-escolar");
        model.addAttribute("dataInicio", inicio);
        model.addAttribute("dataFim", fim);
        model.addAttribute("kpis", rondaEscolarService.getKPIs());
        model.addAttribute("rondasPorDia", rondaEscolarService.getRondasPorDia(30));
        model.addAttribute("rondasPorHora", rondaEscolarService.getRondasPorHora());
        model.addAttribute("ocorrenciasPorTipo", rondaEscolarService.getContagemOcorrenciasPorTipo());
        model.addAttribute("escolasPorTipo", rondaEscolarService.getContagemPorTipoEscola());
        model.addAttribute("escolasPorBairro", rondaEscolarService.getContagemPorBairro());

        return "ronda-escolar/relatorios";
    }

    private MediaType safeMediaType(String tipo) {
        try {
            return tipo != null ? MediaType.parseMediaType(tipo) : MediaType.APPLICATION_OCTET_STREAM;
        } catch (Exception e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
