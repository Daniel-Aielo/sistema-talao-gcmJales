package com.demo.MVPGCM.modules.mariapenha.controller;
import com.demo.MVPGCM.modules.mariapenha.model.TipoOcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.MedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;

import com.demo.MVPGCM.modules.mariapenha.model.*;
import com.demo.MVPGCM.modules.mariapenha.service.MariaPenhaService;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.repository.UsuarioRepository;
import com.demo.MVPGCM.util.FileValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/maria-penha")
public class MariaPenhaController {

    @Autowired
    private MariaPenhaService mariaPenhaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ============================================
    // DASHBOARD
    // ============================================

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("currentPage", "maria-penha");
        model.addAttribute("kpis", mariaPenhaService.getKPIs());
        model.addAttribute("alertas", mariaPenhaService.getAlertas());
        model.addAttribute("vitimasPrioridade", mariaPenhaService.listarVitimasPorPrioridade());
        model.addAttribute("visitasHoje", mariaPenhaService.listarVisitasHoje());
        model.addAttribute("ocorrenciasRecentes", mariaPenhaService.listarOcorrenciasGraves());
        return "maria-penha/dashboard";
    }

    // ============================================
    // VITIMAS
    // ============================================

    @GetMapping("/vitimas")
    public String listarVitimas(
            @RequestParam(required = false) String situacao,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            Model model) {

        // KPIs por status
        Map<String, Long> contadores = mariaPenhaService.getContadoresVitimasPorStatus();
        model.addAttribute("urgentes", contadores.get("urgentes"));
        model.addAttribute("atrasadas", contadores.get("atrasadas"));
        model.addAttribute("emDia", contadores.get("emDia"));
        model.addAttribute("pendentes", contadores.get("pendentes"));
        model.addAttribute("total", contadores.get("total"));

        // Lista filtrada, ordenada por prioridade e paginada
        Pageable pageable = PageRequest.of(page, size);
        Page<VitimaMariaPenha> vitimas = mariaPenhaService.listarVitimasPorStatusFiltradoPaginado(situacao, busca, pageable);

        model.addAttribute("currentPage", "vitimas");
        model.addAttribute("vitimas", vitimas);
        model.addAttribute("situacaoFiltro", situacao);
        model.addAttribute("busca", busca);
        return "maria-penha/vitimas/lista";
    }

    @GetMapping("/vitimas/nova")
    public String novaVitima(Model model) {
        model.addAttribute("currentPage", "vitimas");
        model.addAttribute("vitima", new VitimaMariaPenha());
        model.addAttribute("bairros", mariaPenhaService.getBairros());
        return "maria-penha/vitimas/form";
    }

    @GetMapping("/vitimas/{id}")
    public String verVitima(@PathVariable Long id, Model model) {
        Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(id);
        if (vitimaOpt.isEmpty()) {
            return "redirect:/maria-penha/vitimas";
        }

        VitimaMariaPenha vitima = vitimaOpt.get();
        model.addAttribute("currentPage", "vitimas");
        model.addAttribute("vitima", vitima);
        model.addAttribute("agressores", mariaPenhaService.listarAgressoresPorVitima(id));
        model.addAttribute("medidas", mariaPenhaService.listarMedidasPorVitima(id));
        model.addAttribute("visitas", mariaPenhaService.listarVisitasPorVitima(id));
        model.addAttribute("ocorrencias", mariaPenhaService.listarOcorrenciasPorVitima(id));
        return "maria-penha/vitimas/ver";
    }

    @GetMapping("/vitimas/{id}/editar")
    public String editarVitima(@PathVariable Long id, Model model) {
        Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(id);
        if (vitimaOpt.isEmpty()) {
            return "redirect:/maria-penha/vitimas";
        }

        model.addAttribute("currentPage", "vitimas");
        model.addAttribute("vitima", vitimaOpt.get());
        model.addAttribute("bairros", mariaPenhaService.getBairros());
        return "maria-penha/vitimas/form";
    }

    @PostMapping("/vitimas/salvar")
    public String salvarVitima(
            @ModelAttribute VitimaMariaPenha vitima,
            @RequestParam(required = false) MultipartFile fotoFile,
            RedirectAttributes redirectAttributes) {

        try {
            // Validacao de seguranca do arquivo de imagem
            if (fotoFile != null && !fotoFile.isEmpty()) {
                String validationError = FileValidationUtil.validateImage(fotoFile);
                if (validationError != null) {
                    redirectAttributes.addFlashAttribute("mensagem", validationError);
                    redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
                    return "redirect:/maria-penha/vitimas";
                }
                vitima.setFoto(fotoFile.getBytes());
            }

            mariaPenhaService.salvarVitima(vitima);
            redirectAttributes.addFlashAttribute("mensagem", "Vitima salva com sucesso!");
            redirectAttributes.addFlashAttribute("tipoMensagem", "success");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("mensagem", "Erro ao processar foto: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
        }

        return "redirect:/maria-penha/vitimas";
    }

    @PostMapping("/vitimas/{id}/ativar")
    public String ativarVitima(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        mariaPenhaService.ativarVitima(id);
        redirectAttributes.addFlashAttribute("mensagem", "Vitima ativada com sucesso!");
        redirectAttributes.addFlashAttribute("tipoMensagem", "success");
        return "redirect:/maria-penha/vitimas/" + id;
    }

    @PostMapping("/vitimas/{id}/desativar")
    public String desativarVitima(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        mariaPenhaService.desativarVitima(id);
        redirectAttributes.addFlashAttribute("mensagem", "Vitima desativada com sucesso!");
        redirectAttributes.addFlashAttribute("tipoMensagem", "warning");
        return "redirect:/maria-penha/vitimas/" + id;
    }

    @PostMapping("/vitimas/{id}/marcar-urgente")
    public String marcarVitimaUrgente(
            @PathVariable Long id,
            @RequestParam String motivo,
            RedirectAttributes redirectAttributes) {
        mariaPenhaService.marcarVisitaUrgente(id, motivo);
        redirectAttributes.addFlashAttribute("mensagem", "Vitima marcada como urgente!");
        redirectAttributes.addFlashAttribute("tipoMensagem", "warning");
        return "redirect:/maria-penha/vitimas/" + id;
    }

    @GetMapping("/vitimas/{id}/foto")
    public ResponseEntity<byte[]> getFotoVitima(@PathVariable Long id) {
        Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(id);
        if (vitimaOpt.isPresent() && vitimaOpt.get().temFoto()) {
            byte[] foto = vitimaOpt.get().getFoto();
            String contentType = FileValidationUtil.detectImageContentType(foto);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(foto);
        }
        return ResponseEntity.notFound().build();
    }

    // ============================================
    // AGRESSORES
    // ============================================

    @GetMapping("/vitimas/{vitimaId}/agressores/novo")
    public String novoAgressor(@PathVariable Long vitimaId, Model model) {
        Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(vitimaId);
        if (vitimaOpt.isEmpty()) {
            return "redirect:/maria-penha/vitimas";
        }

        AgressorMariaPenha agressor = new AgressorMariaPenha();
        agressor.setVitima(vitimaOpt.get());

        model.addAttribute("currentPage", "maria-penha");
        model.addAttribute("agressor", agressor);
        model.addAttribute("vitima", vitimaOpt.get());
        model.addAttribute("vinculos", mariaPenhaService.getVinculosAgressor());
        return "maria-penha/agressores/form";
    }

    @GetMapping("/agressores/{id}/editar")
    public String editarAgressor(@PathVariable Long id, Model model) {
        Optional<AgressorMariaPenha> agressorOpt = mariaPenhaService.buscarAgressorPorId(id);
        if (agressorOpt.isEmpty()) {
            return "redirect:/maria-penha/vitimas";
        }

        model.addAttribute("currentPage", "maria-penha");
        model.addAttribute("agressor", agressorOpt.get());
        model.addAttribute("vitima", agressorOpt.get().getVitima());
        model.addAttribute("vinculos", mariaPenhaService.getVinculosAgressor());
        return "maria-penha/agressores/form";
    }

    @PostMapping("/agressores/salvar")
    public String salvarAgressor(
            @ModelAttribute AgressorMariaPenha agressor,
            @RequestParam Long vitimaId,
            @RequestParam(required = false) MultipartFile fotoFile,
            RedirectAttributes redirectAttributes) {

        try {
            Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(vitimaId);
            if (vitimaOpt.isEmpty()) {
                return "redirect:/maria-penha/vitimas";
            }

            agressor.setVitima(vitimaOpt.get());

            // Validacao de seguranca do arquivo de imagem
            if (fotoFile != null && !fotoFile.isEmpty()) {
                String validationError = FileValidationUtil.validateImage(fotoFile);
                if (validationError != null) {
                    redirectAttributes.addFlashAttribute("mensagem", validationError);
                    redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
                    return "redirect:/maria-penha/vitimas/" + vitimaId;
                }
                agressor.setFoto(fotoFile.getBytes());
            }

            mariaPenhaService.salvarAgressor(agressor);
            redirectAttributes.addFlashAttribute("mensagem", "Agressor salvo com sucesso!");
            redirectAttributes.addFlashAttribute("tipoMensagem", "success");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("mensagem", "Erro ao processar foto: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
        }

        return "redirect:/maria-penha/vitimas/" + vitimaId;
    }

    @PostMapping("/agressores/{id}/excluir")
    public String excluirAgressor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<AgressorMariaPenha> agressorOpt = mariaPenhaService.buscarAgressorPorId(id);
        if (agressorOpt.isPresent()) {
            Long vitimaId = agressorOpt.get().getVitima().getId();
            mariaPenhaService.excluirAgressor(id);
            redirectAttributes.addFlashAttribute("mensagem", "Agressor excluido com sucesso!");
            redirectAttributes.addFlashAttribute("tipoMensagem", "success");
            return "redirect:/maria-penha/vitimas/" + vitimaId;
        }
        return "redirect:/maria-penha/vitimas";
    }

    @GetMapping("/agressores/{id}/foto")
    public ResponseEntity<byte[]> getFotoAgressor(@PathVariable Long id) {
        Optional<AgressorMariaPenha> agressorOpt = mariaPenhaService.buscarAgressorPorId(id);
        if (agressorOpt.isPresent() && agressorOpt.get().temFoto()) {
            byte[] foto = agressorOpt.get().getFoto();
            String contentType = FileValidationUtil.detectImageContentType(foto);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(foto);
        }
        return ResponseEntity.notFound().build();
    }

    // ============================================
    // MEDIDAS PROTETIVAS
    // ============================================

    @GetMapping("/medidas")
    public String listarMedidas(
            @RequestParam(required = false) StatusMedidaProtetiva status,
            @RequestParam(required = false) TipoMedidaProtetiva tipo,
            @RequestParam(required = false) Long vitimaId,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<MedidaProtetiva> medidas = mariaPenhaService.buscarMedidasComFiltros(status, tipo, vitimaId, busca, pageable);

        model.addAttribute("currentPage", "medidas");
        model.addAttribute("medidas", medidas);
        model.addAttribute("kpis", mariaPenhaService.getKPIsMedidasProtetivas());
        model.addAttribute("statusList", mariaPenhaService.getStatusMedidaProtetiva());
        model.addAttribute("tiposList", mariaPenhaService.getTiposMedidaProtetiva());
        model.addAttribute("vitimas", mariaPenhaService.listarVitimasAtivas());
        model.addAttribute("filtroStatus", status);
        model.addAttribute("filtroTipo", tipo);
        model.addAttribute("filtroVitimaId", vitimaId);
        model.addAttribute("filtroBusca", busca);
        return "maria-penha/medidas/lista";
    }

    @GetMapping("/vitimas/{vitimaId}/medidas/nova")
    public String novaMedida(@PathVariable Long vitimaId, Model model) {
        Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(vitimaId);
        if (vitimaOpt.isEmpty()) {
            return "redirect:/maria-penha/vitimas";
        }

        MedidaProtetiva medida = new MedidaProtetiva();
        medida.setVitima(vitimaOpt.get());

        model.addAttribute("currentPage", "medidas");
        model.addAttribute("medida", medida);
        model.addAttribute("vitima", vitimaOpt.get());
        model.addAttribute("tiposList", mariaPenhaService.getTiposMedidaProtetiva());
        model.addAttribute("statusList", mariaPenhaService.getStatusMedidaProtetiva());
        model.addAttribute("agressores", mariaPenhaService.listarAgressoresPorVitima(vitimaId));
        return "maria-penha/medidas/form";
    }

    @GetMapping("/medidas/{id}")
    public String verMedida(@PathVariable Long id, Model model) {
        Optional<MedidaProtetiva> medidaOpt = mariaPenhaService.buscarMedidaPorId(id);
        if (medidaOpt.isEmpty()) {
            return "redirect:/maria-penha/medidas";
        }

        MedidaProtetiva medida = medidaOpt.get();
        model.addAttribute("currentPage", "medidas");
        model.addAttribute("medida", medida);
        return "maria-penha/medidas/ver";
    }

    @GetMapping("/medidas/{id}/editar")
    public String editarMedida(@PathVariable Long id, Model model) {
        Optional<MedidaProtetiva> medidaOpt = mariaPenhaService.buscarMedidaPorId(id);
        if (medidaOpt.isEmpty()) {
            return "redirect:/maria-penha/medidas";
        }

        MedidaProtetiva medida = medidaOpt.get();
        model.addAttribute("currentPage", "medidas");
        model.addAttribute("medida", medida);
        model.addAttribute("vitima", medida.getVitima());
        model.addAttribute("tiposList", mariaPenhaService.getTiposMedidaProtetiva());
        model.addAttribute("statusList", mariaPenhaService.getStatusMedidaProtetiva());
        model.addAttribute("agressores", mariaPenhaService.listarAgressoresPorVitima(medida.getVitima().getId()));
        return "maria-penha/medidas/form";
    }

    @PostMapping("/medidas/salvar")
    public String salvarMedida(
            @ModelAttribute MedidaProtetiva medida,
            @RequestParam Long vitimaId,
            @RequestParam(required = false) Long agressorId,
            @RequestParam(required = false) MultipartFile documentoFile,
            RedirectAttributes redirectAttributes) {

        try {
            Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(vitimaId);
            if (vitimaOpt.isEmpty()) {
                return "redirect:/maria-penha/vitimas";
            }

            medida.setVitima(vitimaOpt.get());

            if (agressorId != null) {
                mariaPenhaService.buscarAgressorPorId(agressorId).ifPresent(medida::setAgressor);
            }

            // Validacao de seguranca do documento
            if (documentoFile != null && !documentoFile.isEmpty()) {
                String validationError = FileValidationUtil.validateDocument(documentoFile);
                if (validationError != null) {
                    redirectAttributes.addFlashAttribute("mensagem", validationError);
                    redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
                    return "redirect:/maria-penha/vitimas/" + vitimaId;
                }
                medida.setDocumento(documentoFile.getBytes());
                medida.setNomeDocumento(documentoFile.getOriginalFilename());
            }

            mariaPenhaService.salvarMedida(medida);
            redirectAttributes.addFlashAttribute("mensagem", "Medida protetiva salva com sucesso!");
            redirectAttributes.addFlashAttribute("tipoMensagem", "success");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("mensagem", "Erro ao processar documento: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
        }

        return "redirect:/maria-penha/vitimas/" + vitimaId;
    }

    @GetMapping("/medidas/{id}/documento")
    public ResponseEntity<byte[]> getDocumentoMedida(@PathVariable Long id) {
        Optional<MedidaProtetiva> medidaOpt = mariaPenhaService.buscarMedidaPorId(id);
        if (medidaOpt.isPresent() && medidaOpt.get().temDocumento()) {
            MedidaProtetiva medida = medidaOpt.get();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + medida.getNomeDocumento() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(medida.getDocumento());
        }
        return ResponseEntity.notFound().build();
    }

    // ============================================
    // VISITAS
    // ============================================

    @GetMapping("/visitas")
    public String listarVisitas(
            @RequestParam(required = false) SituacaoVisita situacao,
            @RequestParam(required = false) Long vitimaId,
            @RequestParam(required = false) Long gcmId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime dataInicioTime = dataInicio != null ? dataInicio.atStartOfDay() : null;
        LocalDateTime dataFimTime = dataFim != null ? dataFim.plusDays(1).atStartOfDay() : null;

        Page<VisitaMariaPenha> visitas = mariaPenhaService.buscarVisitasComFiltros(situacao, vitimaId, gcmId, dataInicioTime, dataFimTime, pageable);

        model.addAttribute("currentPage", "visitas");
        model.addAttribute("visitas", visitas);
        model.addAttribute("situacoesList", mariaPenhaService.getSituacoesVisita());
        model.addAttribute("vitimas", mariaPenhaService.listarVitimasAtivas());
        model.addAttribute("gcms", mariaPenhaService.getGcmsAtivos());
        model.addAttribute("filtroSituacao", situacao);
        model.addAttribute("filtroVitimaId", vitimaId);
        model.addAttribute("filtroGcmId", gcmId);
        model.addAttribute("filtroDataInicio", dataInicio);
        model.addAttribute("filtroDataFim", dataFim);
        return "maria-penha/visitas/lista";
    }

    @GetMapping("/vitimas/{vitimaId}/visitas/nova")
    public String novaVisita(@PathVariable Long vitimaId, Model model) {
        Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(vitimaId);
        if (vitimaOpt.isEmpty()) {
            return "redirect:/maria-penha/vitimas";
        }

        VisitaMariaPenha visita = new VisitaMariaPenha();
        visita.setVitima(vitimaOpt.get());
        visita.setDataHora(LocalDateTime.now());

        model.addAttribute("currentPage", "visitas");
        model.addAttribute("visita", visita);
        model.addAttribute("vitima", vitimaOpt.get());
        model.addAttribute("situacoesList", mariaPenhaService.getSituacoesVisita());
        model.addAttribute("gcms", mariaPenhaService.getGcmsAtivos());
        model.addAttribute("viaturas", mariaPenhaService.getViaturasAtivas());
        return "maria-penha/visitas/form";
    }

    @GetMapping("/visitas/{id}")
    public String verVisita(@PathVariable Long id, Model model) {
        Optional<VisitaMariaPenha> visitaOpt = mariaPenhaService.buscarVisitaPorId(id);
        if (visitaOpt.isEmpty()) {
            return "redirect:/maria-penha/visitas";
        }

        model.addAttribute("currentPage", "visitas");
        model.addAttribute("visita", visitaOpt.get());
        return "maria-penha/visitas/ver";
    }

    @GetMapping("/visitas/{id}/editar")
    public String editarVisita(@PathVariable Long id, Model model) {
        Optional<VisitaMariaPenha> visitaOpt = mariaPenhaService.buscarVisitaPorId(id);
        if (visitaOpt.isEmpty()) {
            return "redirect:/maria-penha/visitas";
        }

        VisitaMariaPenha visita = visitaOpt.get();
        model.addAttribute("currentPage", "visitas");
        model.addAttribute("visita", visita);
        model.addAttribute("vitima", visita.getVitima());
        model.addAttribute("situacoesList", mariaPenhaService.getSituacoesVisita());
        model.addAttribute("gcms", mariaPenhaService.getGcmsAtivos());
        model.addAttribute("viaturas", mariaPenhaService.getViaturasAtivas());
        return "maria-penha/visitas/form";
    }

    @PostMapping("/visitas/salvar")
    public String salvarVisita(
            @ModelAttribute VisitaMariaPenha visita,
            @RequestParam Long vitimaId,
            @RequestParam Long gcmId,
            @RequestParam(required = false) Long viaturaId,
            @RequestParam(required = false) MultipartFile fotoFile,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double precisao,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(vitimaId);
            if (vitimaOpt.isEmpty()) {
                return "redirect:/maria-penha/vitimas";
            }

            visita.setVitima(vitimaOpt.get());

            mariaPenhaService.getGcmsAtivos().stream()
                    .filter(g -> g.getId().equals(gcmId))
                    .findFirst()
                    .ifPresent(visita::setGcm);

            if (viaturaId != null) {
                mariaPenhaService.getViaturasAtivas().stream()
                        .filter(v -> v.getId().equals(viaturaId))
                        .findFirst()
                        .ifPresent(visita::setViatura);
            }

            if (latitude != null && longitude != null) {
                visita.setCoordenadas(latitude, longitude, precisao);
            }

            // Validacao de seguranca do arquivo de imagem
            if (fotoFile != null && !fotoFile.isEmpty()) {
                String validationError = FileValidationUtil.validateImage(fotoFile);
                if (validationError != null) {
                    redirectAttributes.addFlashAttribute("mensagem", validationError);
                    redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
                    return "redirect:/maria-penha/vitimas/" + vitimaId;
                }
                visita.setFoto(fotoFile.getBytes());
            }

            // Auditoria: registrar quem cadastrou/atualizou
            if (authentication != null) {
                usuarioRepository.findByLogin(authentication.getName()).ifPresent(usuario -> {
                    if (visita.getId() == null) {
                        visita.setRegistradoPor(usuario);
                    }
                    visita.setAtualizadoPor(usuario);
                });
            }

            mariaPenhaService.salvarVisita(visita);
            redirectAttributes.addFlashAttribute("mensagem", "Visita registrada com sucesso!");
            redirectAttributes.addFlashAttribute("tipoMensagem", "success");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("mensagem", "Erro ao processar foto: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
        }

        return "redirect:/maria-penha/vitimas/" + vitimaId;
    }

    @GetMapping("/visitas/{id}/foto")
    public ResponseEntity<byte[]> getFotoVisita(@PathVariable Long id) {
        Optional<VisitaMariaPenha> visitaOpt = mariaPenhaService.buscarVisitaPorId(id);
        if (visitaOpt.isPresent() && visitaOpt.get().temFoto()) {
            byte[] foto = visitaOpt.get().getFoto();
            String contentType = FileValidationUtil.detectImageContentType(foto);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(foto);
        }
        return ResponseEntity.notFound().build();
    }

    // ============================================
    // OCORRENCIAS
    // ============================================

    @GetMapping("/ocorrencias")
    public String listarOcorrencias(
            @RequestParam(required = false) TipoOcorrenciaMariaPenha tipo,
            @RequestParam(required = false) Long vitimaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime dataInicioTime = dataInicio != null ? dataInicio.atStartOfDay() : null;
        LocalDateTime dataFimTime = dataFim != null ? dataFim.plusDays(1).atStartOfDay() : null;

        Page<OcorrenciaMariaPenha> ocorrencias = mariaPenhaService.buscarOcorrenciasComFiltros(tipo, vitimaId, dataInicioTime, dataFimTime, pageable);

        model.addAttribute("currentPage", "ocorrencias-mp");
        model.addAttribute("ocorrencias", ocorrencias);
        model.addAttribute("tiposList", mariaPenhaService.getTiposOcorrencia());
        model.addAttribute("vitimas", mariaPenhaService.listarVitimasAtivas());
        model.addAttribute("filtroTipo", tipo);
        model.addAttribute("filtroVitimaId", vitimaId);
        model.addAttribute("filtroDataInicio", dataInicio);
        model.addAttribute("filtroDataFim", dataFim);
        return "maria-penha/ocorrencias/lista";
    }

    @GetMapping("/vitimas/{vitimaId}/ocorrencias/nova")
    public String novaOcorrencia(@PathVariable Long vitimaId, Model model) {
        Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(vitimaId);
        if (vitimaOpt.isEmpty()) {
            return "redirect:/maria-penha/vitimas";
        }

        OcorrenciaMariaPenha ocorrencia = new OcorrenciaMariaPenha();
        ocorrencia.setVitima(vitimaOpt.get());
        ocorrencia.setDataHora(LocalDateTime.now());

        model.addAttribute("currentPage", "ocorrencias-mp");
        model.addAttribute("ocorrencia", ocorrencia);
        model.addAttribute("vitima", vitimaOpt.get());
        model.addAttribute("vitimas", mariaPenhaService.listarVitimasAtivas());
        model.addAttribute("tipos", mariaPenhaService.getTiposOcorrencia());
        model.addAttribute("gcms", mariaPenhaService.getGcmsAtivos());
        model.addAttribute("agressores", mariaPenhaService.listarAgressoresPorVitima(vitimaId));
        return "maria-penha/ocorrencias/form";
    }

    @GetMapping("/ocorrencias/{id}/editar")
    public String editarOcorrencia(@PathVariable Long id, Model model) {
        Optional<OcorrenciaMariaPenha> ocorrenciaOpt = mariaPenhaService.buscarOcorrenciaPorId(id);
        if (ocorrenciaOpt.isEmpty()) {
            return "redirect:/maria-penha/ocorrencias";
        }

        OcorrenciaMariaPenha ocorrencia = ocorrenciaOpt.get();
        model.addAttribute("currentPage", "ocorrencias-mp");
        model.addAttribute("ocorrencia", ocorrencia);
        model.addAttribute("vitima", ocorrencia.getVitima());
        model.addAttribute("vitimas", mariaPenhaService.listarVitimasAtivas());
        model.addAttribute("tipos", mariaPenhaService.getTiposOcorrencia());
        model.addAttribute("gcms", mariaPenhaService.getGcmsAtivos());
        model.addAttribute("agressores", mariaPenhaService.listarAgressoresPorVitima(ocorrencia.getVitima().getId()));
        return "maria-penha/ocorrencias/form";
    }

    @GetMapping("/ocorrencias/{id}")
    public String verOcorrencia(@PathVariable Long id, Model model) {
        Optional<OcorrenciaMariaPenha> ocorrenciaOpt = mariaPenhaService.buscarOcorrenciaPorId(id);
        if (ocorrenciaOpt.isEmpty()) {
            return "redirect:/maria-penha/ocorrencias";
        }

        model.addAttribute("currentPage", "ocorrencias-mp");
        model.addAttribute("ocorrencia", ocorrenciaOpt.get());
        return "maria-penha/ocorrencias/ver";
    }

    @PostMapping("/ocorrencias/salvar")
    public String salvarOcorrencia(
            @ModelAttribute OcorrenciaMariaPenha ocorrencia,
            @RequestParam Long vitimaId,
            @RequestParam Long gcmId,
            @RequestParam(required = false) Long agressorId,
            @RequestParam(required = false) MultipartFile foto1File,
            @RequestParam(required = false) MultipartFile foto2File,
            @RequestParam(required = false) MultipartFile foto3File,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            RedirectAttributes redirectAttributes) {

        try {
            Optional<VitimaMariaPenha> vitimaOpt = mariaPenhaService.buscarVitimaPorId(vitimaId);
            if (vitimaOpt.isEmpty()) {
                return "redirect:/maria-penha/vitimas";
            }

            ocorrencia.setVitima(vitimaOpt.get());

            mariaPenhaService.getGcmsAtivos().stream()
                    .filter(g -> g.getId().equals(gcmId))
                    .findFirst()
                    .ifPresent(ocorrencia::setGcm);

            if (agressorId != null) {
                mariaPenhaService.buscarAgressorPorId(agressorId).ifPresent(ocorrencia::setAgressor);
            }

            if (latitude != null && longitude != null) {
                ocorrencia.setLatitude(latitude);
                ocorrencia.setLongitude(longitude);
            }

            // Validacao de seguranca dos arquivos de imagem
            for (MultipartFile fotoFile : new MultipartFile[]{foto1File, foto2File, foto3File}) {
                if (fotoFile != null && !fotoFile.isEmpty()) {
                    String validationError = FileValidationUtil.validateImage(fotoFile);
                    if (validationError != null) {
                        redirectAttributes.addFlashAttribute("mensagem", validationError);
                        redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
                        return "redirect:/maria-penha/vitimas/" + vitimaId;
                    }
                }
            }

            if (foto1File != null && !foto1File.isEmpty()) {
                ocorrencia.setFoto1(foto1File.getBytes());
            }
            if (foto2File != null && !foto2File.isEmpty()) {
                ocorrencia.setFoto2(foto2File.getBytes());
            }
            if (foto3File != null && !foto3File.isEmpty()) {
                ocorrencia.setFoto3(foto3File.getBytes());
            }

            mariaPenhaService.salvarOcorrencia(ocorrencia);
            redirectAttributes.addFlashAttribute("mensagem", "Ocorrencia registrada com sucesso!");
            redirectAttributes.addFlashAttribute("tipoMensagem", "success");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("mensagem", "Erro ao processar fotos: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensagem", "danger");
        }

        return "redirect:/maria-penha/vitimas/" + vitimaId;
    }

    @PostMapping("/ocorrencias/{id}/concluir-acompanhamento")
    public String concluirAcompanhamento(
            @PathVariable Long id,
            @RequestParam String observacoes,
            RedirectAttributes redirectAttributes) {

        mariaPenhaService.concluirAcompanhamento(id, observacoes);
        redirectAttributes.addFlashAttribute("mensagem", "Acompanhamento concluido com sucesso!");
        redirectAttributes.addFlashAttribute("tipoMensagem", "success");
        return "redirect:/maria-penha/ocorrencias/" + id;
    }

    @GetMapping("/ocorrencias/{id}/foto/{numero}")
    public ResponseEntity<byte[]> getFotoOcorrencia(@PathVariable Long id, @PathVariable int numero) {
        Optional<OcorrenciaMariaPenha> ocorrenciaOpt = mariaPenhaService.buscarOcorrenciaPorId(id);
        if (ocorrenciaOpt.isPresent()) {
            OcorrenciaMariaPenha o = ocorrenciaOpt.get();
            byte[] foto = switch (numero) {
                case 1 -> o.getFoto1();
                case 2 -> o.getFoto2();
                case 3 -> o.getFoto3();
                default -> null;
            };
            if (foto != null && foto.length > 0) {
                String contentType = FileValidationUtil.detectImageContentType(foto);
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(foto);
            }
        }
        return ResponseEntity.notFound().build();
    }

    // ============================================
    // MAPA
    // ============================================

    @GetMapping("/mapa")
    public String mapa(Model model) {
        model.addAttribute("currentPage", "mapa-mp");
        return "maria-penha/mapa";
    }

    @GetMapping("/api/vitimas-mapa")
    @ResponseBody
    public List<Map<String, Object>> getVitimasParaMapa() {
        return mariaPenhaService.getVitimasParaMapa();
    }

    @GetMapping("/api/visitas-mapa")
    @ResponseBody
    public List<Map<String, Object>> getVisitasParaMapa(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return mariaPenhaService.getVisitasParaMapa(data);
    }

    // ============================================
    // API
    // ============================================

    @GetMapping("/api/kpis")
    @ResponseBody
    public Map<String, Object> getKPIs() {
        return mariaPenhaService.getKPIs();
    }

    @GetMapping("/api/alertas")
    @ResponseBody
    public List<Map<String, Object>> getAlertas() {
        return mariaPenhaService.getAlertas();
    }

    @GetMapping("/api/buscar-vitimas")
    @ResponseBody
    public List<Map<String, Object>> buscarVitimas(@RequestParam String termo) {
        return mariaPenhaService.buscarVitimasPorNomeOuCpf(termo).stream()
                .map(vitima -> {
                    Map<String, Object> item = new java.util.LinkedHashMap<>();
                    item.put("id", vitima.getId());
                    item.put("nome", vitima.getNome());
                    item.put("cpf", vitima.getCpf());
                    item.put("telefone", vitima.getTelefone());
                    item.put("statusVisita", vitima.getStatusVisita());
                    return item;
                })
                .toList();
    }
}
