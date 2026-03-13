package com.demo.MVPGCM.modules.corregedoria.controller;
import com.demo.MVPGCM.modules.corregedoria.service.PenalidadeService;
import com.demo.MVPGCM.modules.corregedoria.service.DenunciaService;
import com.demo.MVPGCM.modules.corregedoria.service.PADService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.service.SindicanciaService;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.model.TipoAcaoAuditoria;
import com.demo.MVPGCM.model.TipoEntidadeAuditoria;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.UsuarioService;

import com.demo.MVPGCM.modules.corregedoria.model.*;
import com.demo.MVPGCM.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/corregedoria")
@RequiredArgsConstructor
public class CorregedoriaController {

    private final DenunciaService denunciaService;
    private final SindicanciaService sindicanciaService;
    private final PADService padService;
    private final PenalidadeService penalidadeService;
    private final GcmService gcmService;
    private final UsuarioService usuarioService;
    private final AuditoriaCorregedoriaService auditoriaService;

    // ===== VERIFICACAO DE ACESSO =====

    private boolean verificarAcessoCorregedoria(UserDetails userDetails, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        if (usuario == null || !usuario.getPerfil().podeAcessarCorregedoria()) {
            redirectAttributes.addFlashAttribute("erro", "Acesso restrito a Corregedoria");
            return true;
        }
        return false;
    }

    // ===== DASHBOARD DA CORREGEDORIA =====

    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails,
                           Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        // Estatisticas de denuncias
        model.addAttribute("denunciasPendentes", denunciaService.contarPendentes());
        model.addAttribute("denunciasEmAnalise", denunciaService.contarEmAnalise());
        model.addAttribute("denunciasTotal", denunciaService.contarTotal());

        // Estatisticas de sindicancias
        model.addAttribute("sindicanciasEmAndamento", sindicanciaService.contarEmAndamento());
        model.addAttribute("sindicanciasTotal", sindicanciaService.contarTotal());

        // Estatisticas de PADs
        model.addAttribute("padsEmAndamento", padService.contarEmAndamento());
        model.addAttribute("padsTotal", padService.contarTotal());

        // Estatisticas de penalidades
        model.addAttribute("penalidadesTotal", penalidadeService.contarTotal());
        model.addAttribute("penalidadesPendentes", penalidadeService.contarPendentesCumprimento());

        // Alertas
        model.addAttribute("sindicanciasVencidas", sindicanciaService.listarComPrazoVencido());
        model.addAttribute("sindicanciasProximasVencer", sindicanciaService.listarComPrazoProximoVencer());
        model.addAttribute("padsVencidos", padService.listarComPrazoVencido());
        model.addAttribute("padsProximosVencer", padService.listarComPrazoProximoVencer());

        // Ultimas denuncias
        model.addAttribute("ultimasDenuncias", denunciaService.listarPendentes());

        model.addAttribute("currentPage", "corregedoria");
        return "corregedoria/dashboard";
    }

    // ===== DENUNCIAS =====

    @GetMapping("/denuncias")
    public String listarDenuncias(@AuthenticationPrincipal UserDetails userDetails,
                                  @RequestParam(required = false) StatusDenuncia status,
                                  @RequestParam(required = false) TipoDenuncia tipo,
                                  @RequestParam(required = false) Long gcmId,
                                  @RequestParam(defaultValue = "0") int page,
                                  Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        if (status != null || tipo != null || gcmId != null) {
            model.addAttribute("denuncias", denunciaService.listarComFiltros(status, tipo, gcmId, null, null, page, 20).getContent());
        } else {
            model.addAttribute("denuncias", denunciaService.listarTodas());
        }

        model.addAttribute("statusList", StatusDenuncia.values());
        model.addAttribute("tiposList", TipoDenuncia.values());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("statusFiltro", status);
        model.addAttribute("tipoFiltro", tipo);
        model.addAttribute("gcmIdFiltro", gcmId);

        model.addAttribute("currentPage", "denuncias");
        return "corregedoria/denuncias/lista";
    }

    @GetMapping("/denuncias/nova")
    public String novaDenuncia(@AuthenticationPrincipal UserDetails userDetails,
                               Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        model.addAttribute("denuncia", new Denuncia());
        model.addAttribute("tiposList", TipoDenuncia.values());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("currentPage", "denuncias");
        return "corregedoria/denuncias/form";
    }

    @PostMapping("/denuncias/salvar")
    public String salvarDenuncia(@AuthenticationPrincipal UserDetails userDetails,
                                 @ModelAttribute Denuncia denuncia,
                                 @RequestParam Long gcmDenunciadoId,
                                 RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            Gcm gcm = gcmService.buscarPorId(gcmDenunciadoId)
                    .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));
            denuncia.setGcmDenunciado(gcm);

            if (denuncia.getId() == null) {
                denunciaService.registrar(denuncia);
                redirectAttributes.addFlashAttribute("mensagem", "Denuncia registrada com sucesso");
            } else {
                denunciaService.atualizar(denuncia);
                redirectAttributes.addFlashAttribute("mensagem", "Denuncia atualizada com sucesso");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar denuncia: " + e.getMessage());
        }

        return "redirect:/corregedoria/denuncias";
    }

    @GetMapping("/denuncias/{id}")
    public String verDenuncia(@AuthenticationPrincipal UserDetails userDetails,
                              @PathVariable Long id,
                              Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<Denuncia> denunciaOpt = denunciaService.buscarPorId(id);
        if (denunciaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Denuncia nao encontrada");
            return "redirect:/corregedoria/denuncias";
        }

        model.addAttribute("denuncia", denunciaOpt.get());
        model.addAttribute("anexos", denunciaService.listarAnexos(id));
        model.addAttribute("currentPage", "denuncias");
        return "corregedoria/denuncias/ver";
    }

    @GetMapping("/denuncias/{id}/editar")
    public String editarDenuncia(@AuthenticationPrincipal UserDetails userDetails,
                                 @PathVariable Long id,
                                 Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<Denuncia> denunciaOpt = denunciaService.buscarPorId(id);
        if (denunciaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Denuncia nao encontrada");
            return "redirect:/corregedoria/denuncias";
        }

        Denuncia denuncia = denunciaOpt.get();
        if (!denuncia.permiteEdicao()) {
            redirectAttributes.addFlashAttribute("erro", "Denuncia nao pode ser editada");
            return "redirect:/corregedoria/denuncias/" + id;
        }

        model.addAttribute("denuncia", denuncia);
        model.addAttribute("tiposList", TipoDenuncia.values());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("currentPage", "denuncias");
        return "corregedoria/denuncias/form";
    }

    @PostMapping("/denuncias/{id}/iniciar-analise")
    public String iniciarAnaliseDenuncia(@AuthenticationPrincipal UserDetails userDetails,
                                         @PathVariable Long id,
                                         RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            denunciaService.iniciarAnalise(id, usuario);
            redirectAttributes.addFlashAttribute("mensagem", "Analise iniciada");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/denuncias/" + id;
    }

    @GetMapping("/denuncias/{id}/parecer")
    public String formParecer(@AuthenticationPrincipal UserDetails userDetails,
                              @PathVariable Long id,
                              Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<Denuncia> denunciaOpt = denunciaService.buscarPorId(id);
        if (denunciaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Denuncia nao encontrada");
            return "redirect:/corregedoria/denuncias";
        }

        model.addAttribute("denuncia", denunciaOpt.get());
        model.addAttribute("statusList", new StatusDenuncia[]{
                StatusDenuncia.IMPROCEDENTE, StatusDenuncia.ARQUIVADA,
                StatusDenuncia.SINDICANCIA_INSTAURADA, StatusDenuncia.PAD_INSTAURADO});
        model.addAttribute("gcmsGraduados", gcmService.listarGraduados());
        model.addAttribute("currentPage", "denuncias");
        return "corregedoria/denuncias/parecer";
    }

    @PostMapping("/denuncias/{id}/parecer")
    public String emitirParecer(@AuthenticationPrincipal UserDetails userDetails,
                                @PathVariable Long id,
                                @RequestParam String parecer,
                                @RequestParam StatusDenuncia novoStatus,
                                RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            denunciaService.emitirParecer(id, parecer, novoStatus, usuario);
            redirectAttributes.addFlashAttribute("mensagem", "Parecer emitido com sucesso");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/denuncias/" + id;
    }

    @PostMapping("/denuncias/{id}/anexo")
    public String adicionarAnexoDenuncia(@AuthenticationPrincipal UserDetails userDetails,
                                          @PathVariable Long id,
                                          @RequestParam MultipartFile arquivo,
                                          @RequestParam(required = false) String descricao,
                                          RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            denunciaService.adicionarAnexo(id, arquivo, descricao);
            redirectAttributes.addFlashAttribute("mensagem", "Anexo adicionado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao adicionar anexo: " + e.getMessage());
        }

        return "redirect:/corregedoria/denuncias/" + id;
    }

    @GetMapping("/denuncias/anexo/{anexoId}")
    public ResponseEntity<byte[]> downloadAnexoDenuncia(@PathVariable Long anexoId) {
        Optional<DenunciaAnexo> anexoOpt = denunciaService.buscarAnexo(anexoId);
        if (anexoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        DenunciaAnexo anexo = anexoOpt.get();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(anexo.getTipoArquivo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + anexo.getNomeArquivo() + "\"")
                .body(anexo.getDados());
    }

    @PostMapping("/denuncias/anexo/{anexoId}/excluir")
    public String excluirAnexoDenuncia(@AuthenticationPrincipal UserDetails userDetails,
                                        @PathVariable Long anexoId,
                                        @RequestParam Long denunciaId,
                                        RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            denunciaService.removerAnexo(anexoId);
            redirectAttributes.addFlashAttribute("mensagem", "Anexo removido");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/denuncias/" + denunciaId;
    }

    // ===== SINDICANCIAS =====

    @GetMapping("/sindicancias")
    public String listarSindicancias(@AuthenticationPrincipal UserDetails userDetails,
                                     @RequestParam(required = false) StatusSindicancia status,
                                     @RequestParam(required = false) Long gcmSindicadoId,
                                     @RequestParam(defaultValue = "0") int page,
                                     Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        if (status != null || gcmSindicadoId != null) {
            model.addAttribute("sindicancias", sindicanciaService.listarComFiltros(
                    status, gcmSindicadoId, null, null, null, page, 20).getContent());
        } else {
            model.addAttribute("sindicancias", sindicanciaService.listarTodas());
        }

        model.addAttribute("statusList", StatusSindicancia.values());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("statusFiltro", status);
        model.addAttribute("gcmSindicadoIdFiltro", gcmSindicadoId);

        model.addAttribute("currentPage", "sindicancias");
        return "corregedoria/sindicancias/lista";
    }

    @GetMapping("/sindicancias/nova")
    public String novaSindicancia(@AuthenticationPrincipal UserDetails userDetails,
                                  @RequestParam(required = false) Long denunciaId,
                                  Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Sindicancia sindicancia = new Sindicancia();

        // Se veio de uma denuncia, pre-popular dados
        if (denunciaId != null) {
            Optional<Denuncia> denunciaOpt = denunciaService.buscarPorId(denunciaId);
            if (denunciaOpt.isPresent()) {
                Denuncia denuncia = denunciaOpt.get();
                sindicancia.setDenuncia(denuncia);
                sindicancia.setGcmSindicado(denuncia.getGcmDenunciado());
                sindicancia.setFatos(denuncia.getDescricao());
                model.addAttribute("denuncia", denuncia);
            }
        }

        model.addAttribute("sindicancia", sindicancia);
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("gcmsGraduados", gcmService.listarGraduados());
        model.addAttribute("currentPage", "sindicancias");
        return "corregedoria/sindicancias/form";
    }

    @PostMapping("/sindicancias/salvar")
    public String salvarSindicancia(@AuthenticationPrincipal UserDetails userDetails,
                                    @ModelAttribute Sindicancia sindicancia,
                                    @RequestParam Long gcmSindicadoId,
                                    @RequestParam Long gcmSindicanteId,
                                    @RequestParam(required = false) Long denunciaId,
                                    RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            Gcm sindicado = gcmService.buscarPorId(gcmSindicadoId)
                    .orElseThrow(() -> new RuntimeException("GCM sindicado nao encontrado"));
            Gcm sindicante = gcmService.buscarPorId(gcmSindicanteId)
                    .orElseThrow(() -> new RuntimeException("GCM sindicante nao encontrado"));

            sindicancia.setGcmSindicado(sindicado);
            sindicancia.setGcmSindicante(sindicante);

            if (denunciaId != null) {
                Denuncia denuncia = denunciaService.buscarPorId(denunciaId).orElse(null);
                sindicancia.setDenuncia(denuncia);
            }

            if (sindicancia.getId() == null) {
                sindicanciaService.instaurar(sindicancia);
                redirectAttributes.addFlashAttribute("mensagem", "Sindicancia instaurada com sucesso");
            } else {
                sindicanciaService.atualizar(sindicancia);
                redirectAttributes.addFlashAttribute("mensagem", "Sindicancia atualizada");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro: " + e.getMessage());
        }

        return "redirect:/corregedoria/sindicancias";
    }

    @GetMapping("/sindicancias/{id}")
    public String verSindicancia(@AuthenticationPrincipal UserDetails userDetails,
                                 @PathVariable Long id,
                                 Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<Sindicancia> sindicanciaOpt = sindicanciaService.buscarPorId(id);
        if (sindicanciaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Sindicancia nao encontrada");
            return "redirect:/corregedoria/sindicancias";
        }

        Sindicancia sindicancia = sindicanciaOpt.get();
        model.addAttribute("sindicancia", sindicancia);
        model.addAttribute("depoimentos", sindicanciaService.listarDepoimentos(id));
        model.addAttribute("anexos", sindicanciaService.listarAnexos(id));
        model.addAttribute("tiposDepoente", TipoDepoente.values());
        model.addAttribute("tiposAnexo", TipoAnexoProcesso.values());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("gcmsGraduados", gcmService.listarGraduados());

        model.addAttribute("currentPage", "sindicancias");
        return "corregedoria/sindicancias/ver";
    }

    @PostMapping("/sindicancias/{id}/prorrogar")
    public String prorrogarSindicancia(@AuthenticationPrincipal UserDetails userDetails,
                                       @PathVariable Long id,
                                       @RequestParam String motivo,
                                       RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            sindicanciaService.prorrogar(id, motivo);
            redirectAttributes.addFlashAttribute("mensagem", "Sindicancia prorrogada");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/sindicancias/" + id;
    }

    @GetMapping("/sindicancias/{id}/concluir")
    public String formConcluirSindicancia(@AuthenticationPrincipal UserDetails userDetails,
                                          @PathVariable Long id,
                                          Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<Sindicancia> sindicanciaOpt = sindicanciaService.buscarPorId(id);
        if (sindicanciaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Sindicancia nao encontrada");
            return "redirect:/corregedoria/sindicancias";
        }

        model.addAttribute("sindicancia", sindicanciaOpt.get());
        model.addAttribute("statusList", new StatusSindicancia[]{
                StatusSindicancia.ARQUIVADA, StatusSindicancia.ADVERTENCIA_APLICADA,
                StatusSindicancia.CONVERTIDA_PAD, StatusSindicancia.CONCLUIDA});
        model.addAttribute("tiposPenalidade", TipoPenalidade.values());
        model.addAttribute("currentPage", "sindicancias");
        return "corregedoria/sindicancias/concluir";
    }

    @PostMapping("/sindicancias/{id}/concluir")
    public String concluirSindicancia(@AuthenticationPrincipal UserDetails userDetails,
                                      @PathVariable Long id,
                                      @RequestParam String conclusao,
                                      @RequestParam(required = false) String recomendacao,
                                      @RequestParam StatusSindicancia resultado,
                                      RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            sindicanciaService.concluir(id, conclusao, recomendacao, resultado);
            redirectAttributes.addFlashAttribute("mensagem", "Sindicancia concluida");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/sindicancias/" + id;
    }

    @PostMapping("/sindicancias/{id}/depoimento")
    public String adicionarDepoimentoSindicancia(@AuthenticationPrincipal UserDetails userDetails,
                                                  @PathVariable Long id,
                                                  @ModelAttribute Depoimento depoimento,
                                                  @RequestParam(required = false) Long gcmDepoenteId,
                                                  RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            if (gcmDepoenteId != null) {
                Gcm gcm = gcmService.buscarPorId(gcmDepoenteId).orElse(null);
                depoimento.setGcmDepoente(gcm);
                if (gcm != null) {
                    depoimento.setNomeDepoente(gcm.getNome());
                }
            }

            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            depoimento.setResponsavel(usuario);
            depoimento.setDataHora(LocalDateTime.now());

            sindicanciaService.adicionarDepoimento(id, depoimento);
            redirectAttributes.addFlashAttribute("mensagem", "Depoimento adicionado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/sindicancias/" + id;
    }

    @PostMapping("/sindicancias/{id}/anexo")
    public String adicionarAnexoSindicancia(@AuthenticationPrincipal UserDetails userDetails,
                                             @PathVariable Long id,
                                             @RequestParam MultipartFile arquivo,
                                             @RequestParam(required = false) String descricao,
                                             @RequestParam(required = false) TipoAnexoProcesso tipo,
                                             RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            sindicanciaService.adicionarAnexo(id, arquivo, descricao, tipo);
            redirectAttributes.addFlashAttribute("mensagem", "Anexo adicionado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/sindicancias/" + id;
    }

    // ===== PADs =====

    @GetMapping("/pads")
    public String listarPADs(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam(required = false) StatusPAD status,
                             @RequestParam(required = false) Long gcmAcusadoId,
                             @RequestParam(defaultValue = "0") int page,
                             Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        if (status != null || gcmAcusadoId != null) {
            model.addAttribute("pads", padService.listarComFiltros(
                    status, gcmAcusadoId, null, null, null, page, 20).getContent());
        } else {
            model.addAttribute("pads", padService.listarTodos());
        }

        model.addAttribute("statusList", StatusPAD.values());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("statusFiltro", status);
        model.addAttribute("gcmAcusadoIdFiltro", gcmAcusadoId);

        model.addAttribute("currentPage", "pads");
        return "corregedoria/pads/lista";
    }

    @GetMapping("/pads/novo")
    public String novoPAD(@AuthenticationPrincipal UserDetails userDetails,
                          @RequestParam(required = false) Long sindicanciaId,
                          Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        PAD pad = new PAD();

        // Se veio de uma sindicancia, pre-popular dados
        if (sindicanciaId != null) {
            Optional<Sindicancia> sindicanciaOpt = sindicanciaService.buscarPorId(sindicanciaId);
            if (sindicanciaOpt.isPresent()) {
                Sindicancia sindicancia = sindicanciaOpt.get();
                pad.setSindicancia(sindicancia);
                pad.setDenuncia(sindicancia.getDenuncia());
                pad.setGcmAcusado(sindicancia.getGcmSindicado());
                pad.setFatos(sindicancia.getFatos());
                pad.setEnquadramento(sindicancia.getEnquadramento());
                model.addAttribute("sindicancia", sindicancia);
            }
        }

        model.addAttribute("pad", pad);
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("gcmsGraduados", gcmService.listarGraduados());
        model.addAttribute("currentPage", "pads");
        return "corregedoria/pads/form";
    }

    @PostMapping("/pads/salvar")
    public String salvarPAD(@AuthenticationPrincipal UserDetails userDetails,
                            @ModelAttribute PAD pad,
                            @RequestParam Long gcmAcusadoId,
                            @RequestParam Long gcmRelatorId,
                            @RequestParam(required = false) Long sindicanciaId,
                            RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            Gcm acusado = gcmService.buscarPorId(gcmAcusadoId)
                    .orElseThrow(() -> new RuntimeException("GCM acusado nao encontrado"));
            Gcm relator = gcmService.buscarPorId(gcmRelatorId)
                    .orElseThrow(() -> new RuntimeException("GCM relator nao encontrado"));

            pad.setGcmAcusado(acusado);
            pad.setGcmRelator(relator);

            if (sindicanciaId != null) {
                Sindicancia sindicancia = sindicanciaService.buscarPorId(sindicanciaId).orElse(null);
                pad.setSindicancia(sindicancia);
                if (sindicancia != null) {
                    pad.setDenuncia(sindicancia.getDenuncia());
                }
            }

            if (pad.getId() == null) {
                padService.instaurar(pad);
                redirectAttributes.addFlashAttribute("mensagem", "PAD instaurado com sucesso");
            } else {
                padService.atualizar(pad);
                redirectAttributes.addFlashAttribute("mensagem", "PAD atualizado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro: " + e.getMessage());
        }

        return "redirect:/corregedoria/pads";
    }

    @GetMapping("/pads/{id}")
    public String verPAD(@AuthenticationPrincipal UserDetails userDetails,
                         @PathVariable Long id,
                         Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<PAD> padOpt = padService.buscarPorId(id);
        if (padOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "PAD nao encontrado");
            return "redirect:/corregedoria/pads";
        }

        PAD pad = padOpt.get();
        model.addAttribute("pad", pad);
        model.addAttribute("depoimentos", padService.listarDepoimentos(id));
        model.addAttribute("anexos", padService.listarAnexos(id));
        model.addAttribute("tiposDepoente", TipoDepoente.values());
        model.addAttribute("tiposAnexo", TipoAnexoProcesso.values());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("tiposPenalidade", TipoPenalidade.values());

        model.addAttribute("currentPage", "pads");
        return "corregedoria/pads/ver";
    }

    @PostMapping("/pads/{id}/iniciar-instrucao")
    public String iniciarInstrucaoPAD(@AuthenticationPrincipal UserDetails userDetails,
                                      @PathVariable Long id,
                                      RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            padService.iniciarInstrucao(id);
            redirectAttributes.addFlashAttribute("mensagem", "Instrucao iniciada");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/pads/" + id;
    }

    @PostMapping("/pads/{id}/indiciar")
    public String indiciarPAD(@AuthenticationPrincipal UserDetails userDetails,
                              @PathVariable Long id,
                              @RequestParam String transgressao,
                              RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            padService.indiciar(id, transgressao);
            redirectAttributes.addFlashAttribute("mensagem", "Acusado indiciado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/pads/" + id;
    }

    @PostMapping("/pads/{id}/defesa")
    public String registrarDefesaPAD(@AuthenticationPrincipal UserDetails userDetails,
                                     @PathVariable Long id,
                                     @RequestParam String defesa,
                                     RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            padService.registrarDefesa(id, defesa);
            redirectAttributes.addFlashAttribute("mensagem", "Defesa registrada");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/pads/" + id;
    }

    @GetMapping("/pads/{id}/julgar")
    public String formJulgarPAD(@AuthenticationPrincipal UserDetails userDetails,
                                @PathVariable Long id,
                                Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<PAD> padOpt = padService.buscarPorId(id);
        if (padOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "PAD nao encontrado");
            return "redirect:/corregedoria/pads";
        }

        model.addAttribute("pad", padOpt.get());
        model.addAttribute("statusList", new StatusPAD[]{
                StatusPAD.ARQUIVADO, StatusPAD.ABSOLVIDO, StatusPAD.CONDENADO});
        model.addAttribute("tiposPenalidade", TipoPenalidade.values());
        model.addAttribute("currentPage", "pads");
        return "corregedoria/pads/julgar";
    }

    @PostMapping("/pads/{id}/julgar")
    public String julgarPAD(@AuthenticationPrincipal UserDetails userDetails,
                            @PathVariable Long id,
                            @RequestParam String fundamentacao,
                            @RequestParam String decisao,
                            @RequestParam StatusPAD resultado,
                            RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            padService.julgar(id, fundamentacao, decisao, resultado);
            redirectAttributes.addFlashAttribute("mensagem", "PAD julgado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/pads/" + id;
    }

    @PostMapping("/pads/{id}/depoimento")
    public String adicionarDepoimentoPAD(@AuthenticationPrincipal UserDetails userDetails,
                                          @PathVariable Long id,
                                          @ModelAttribute Depoimento depoimento,
                                          @RequestParam(required = false) Long gcmDepoenteId,
                                          RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            if (gcmDepoenteId != null) {
                Gcm gcm = gcmService.buscarPorId(gcmDepoenteId).orElse(null);
                depoimento.setGcmDepoente(gcm);
                if (gcm != null) {
                    depoimento.setNomeDepoente(gcm.getNome());
                }
            }

            Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
            depoimento.setResponsavel(usuario);
            depoimento.setDataHora(LocalDateTime.now());

            padService.adicionarDepoimento(id, depoimento);
            redirectAttributes.addFlashAttribute("mensagem", "Depoimento adicionado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/pads/" + id;
    }

    // ===== PENALIDADES =====

    @GetMapping("/penalidades")
    public String listarPenalidades(@AuthenticationPrincipal UserDetails userDetails,
                                    @RequestParam(required = false) TipoPenalidade tipo,
                                    @RequestParam(required = false) Long gcmId,
                                    @RequestParam(defaultValue = "0") int page,
                                    Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        if (tipo != null || gcmId != null) {
            model.addAttribute("penalidades", penalidadeService.listarComFiltros(
                    tipo, gcmId, null, null, null, page, 20).getContent());
        } else {
            model.addAttribute("penalidades", penalidadeService.listarTodas());
        }

        model.addAttribute("tiposList", TipoPenalidade.values());
        model.addAttribute("gcms", gcmService.listarAtivos());
        model.addAttribute("tipoFiltro", tipo);
        model.addAttribute("gcmIdFiltro", gcmId);

        model.addAttribute("currentPage", "penalidades");
        return "corregedoria/penalidades/lista";
    }

    @GetMapping("/penalidades/{id}")
    public String verPenalidade(@AuthenticationPrincipal UserDetails userDetails,
                                @PathVariable Long id,
                                Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<Penalidade> penalidadeOpt = penalidadeService.buscarPorId(id);
        if (penalidadeOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Penalidade nao encontrada");
            return "redirect:/corregedoria/penalidades";
        }

        model.addAttribute("penalidade", penalidadeOpt.get());
        model.addAttribute("currentPage", "penalidades");
        return "corregedoria/penalidades/ver";
    }

    @PostMapping("/penalidades/aplicar")
    public String aplicarPenalidade(@AuthenticationPrincipal UserDetails userDetails,
                                    @RequestParam Long padId,
                                    @RequestParam TipoPenalidade tipo,
                                    @RequestParam String fundamentacao,
                                    @RequestParam(required = false) Integer diasSuspensao,
                                    RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            penalidadeService.aplicarDePAD(padId, tipo, fundamentacao, diasSuspensao);
            redirectAttributes.addFlashAttribute("mensagem", "Penalidade aplicada com sucesso");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/pads/" + padId;
    }

    @PostMapping("/penalidades/{id}/cumprida")
    public String marcarPenalidadeCumprida(@AuthenticationPrincipal UserDetails userDetails,
                                           @PathVariable Long id,
                                           @RequestParam(required = false) String observacoes,
                                           RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        try {
            penalidadeService.marcarComoCumprida(id, observacoes);
            redirectAttributes.addFlashAttribute("mensagem", "Penalidade marcada como cumprida");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/corregedoria/penalidades/" + id;
    }

    // ===== HISTORICO DISCIPLINAR DO GCM =====

    @GetMapping("/gcm/{gcmId}/historico")
    public String historicoDisciplinar(@AuthenticationPrincipal UserDetails userDetails,
                                       @PathVariable Long gcmId,
                                       Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<Gcm> gcmOpt = gcmService.buscarPorId(gcmId);
        if (gcmOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "GCM nao encontrado");
            return "redirect:/corregedoria";
        }

        Gcm gcm = gcmOpt.get();
        model.addAttribute("gcm", gcm);
        model.addAttribute("denuncias", denunciaService.buscarPorGcm(gcmId));
        model.addAttribute("sindicancias", sindicanciaService.buscarPorGcmSindicado(gcmId));
        model.addAttribute("pads", padService.buscarPorGcmAcusado(gcmId));
        model.addAttribute("penalidades", penalidadeService.buscarPorGcm(gcmId));
        model.addAttribute("totalDenuncias", denunciaService.buscarPorGcm(gcmId).size());
        model.addAttribute("totalSindicancias", sindicanciaService.buscarPorGcmSindicado(gcmId).size());
        model.addAttribute("totalPads", padService.buscarPorGcmAcusado(gcmId).size());
        model.addAttribute("totalPenalidades", penalidadeService.buscarPorGcm(gcmId).size());

        model.addAttribute("currentPage", "corregedoria");
        return "corregedoria/gcm-historico";
    }

    // ===== AUDITORIA =====

    @GetMapping("/auditoria")
    public String listarAuditoria(@AuthenticationPrincipal UserDetails userDetails,
                                  @RequestParam(required = false) TipoEntidadeAuditoria tipoEntidade,
                                  @RequestParam(required = false) TipoAcaoAuditoria tipoAcao,
                                  @RequestParam(required = false) Long usuarioId,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                                  @RequestParam(defaultValue = "0") int page,
                                  Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : null;
        LocalDateTime fim = dataFim != null ? dataFim.atTime(23, 59, 59) : null;

        model.addAttribute("auditorias", auditoriaService.listarComFiltros(
                tipoEntidade, tipoAcao, usuarioId, inicio, fim, page, 50));

        model.addAttribute("tiposEntidade", TipoEntidadeAuditoria.values());
        model.addAttribute("tiposAcao", TipoAcaoAuditoria.values());
        model.addAttribute("usuarios", usuarioService.listarTodos());

        // Estatisticas
        LocalDateTime ultimoMes = LocalDateTime.now().minusMonths(1);
        model.addAttribute("totalRegistros", auditoriaService.contarTotal());
        model.addAttribute("registrosHoje", auditoriaService.contarHoje());
        model.addAttribute("estatisticasPorTipo", auditoriaService.estatisticasPorTipoEntidade(ultimoMes));
        model.addAttribute("ultimasAcoesCriticas", auditoriaService.listarUltimasAcoesCriticas(5));

        // Filtros selecionados
        model.addAttribute("tipoEntidadeFiltro", tipoEntidade);
        model.addAttribute("tipoAcaoFiltro", tipoAcao);
        model.addAttribute("usuarioIdFiltro", usuarioId);
        model.addAttribute("dataInicioFiltro", dataInicio);
        model.addAttribute("dataFimFiltro", dataFim);

        model.addAttribute("currentPage", "auditoria");
        return "corregedoria/auditoria/lista";
    }

    @GetMapping("/auditoria/entidade/{tipo}/{id}")
    public String auditoriaEntidade(@AuthenticationPrincipal UserDetails userDetails,
                                    @PathVariable TipoEntidadeAuditoria tipo,
                                    @PathVariable Long id,
                                    @RequestParam(defaultValue = "0") int page,
                                    Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        model.addAttribute("auditorias", auditoriaService.listarPorEntidadePaginado(tipo, id, page, 20));
        model.addAttribute("tipoEntidade", tipo);
        model.addAttribute("entidadeId", id);

        // Buscar identificador da entidade
        String identificador = obterIdentificadorEntidade(tipo, id);
        model.addAttribute("entidadeIdentificador", identificador);

        model.addAttribute("currentPage", "auditoria");
        return "corregedoria/auditoria/entidade";
    }

    @GetMapping("/auditoria/gcm/{gcmId}")
    public String auditoriaGcm(@AuthenticationPrincipal UserDetails userDetails,
                               @PathVariable Long gcmId,
                               Model model, RedirectAttributes redirectAttributes) {
        if (verificarAcessoCorregedoria(userDetails, redirectAttributes)) {
            return "redirect:/";
        }

        Optional<Gcm> gcmOpt = gcmService.buscarPorId(gcmId);
        if (gcmOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "GCM nao encontrado");
            return "redirect:/corregedoria/auditoria";
        }

        model.addAttribute("gcm", gcmOpt.get());
        model.addAttribute("auditorias", auditoriaService.listarPorGcm(gcmId));

        model.addAttribute("currentPage", "auditoria");
        return "corregedoria/auditoria/gcm";
    }

    @GetMapping("/api/auditoria")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> apiAuditoria(
            @RequestParam(required = false) TipoEntidadeAuditoria tipoEntidade,
            @RequestParam(required = false) TipoAcaoAuditoria tipoAcao,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : null;
        LocalDateTime fim = dataFim != null ? dataFim.atTime(23, 59, 59) : null;

        var auditorias = auditoriaService.listarComFiltros(tipoEntidade, tipoAcao, usuarioId, inicio, fim, page, size);

        Map<String, Object> response = new HashMap<>();
        response.put("content", auditorias.getContent());
        response.put("totalElements", auditorias.getTotalElements());
        response.put("totalPages", auditorias.getTotalPages());
        response.put("currentPage", auditorias.getNumber());

        return ResponseEntity.ok(response);
    }

    private String obterIdentificadorEntidade(TipoEntidadeAuditoria tipo, Long id) {
        return switch (tipo) {
            case DENUNCIA -> denunciaService.buscarPorId(id)
                    .map(Denuncia::getProtocolo).orElse("Denuncia #" + id);
            case SINDICANCIA -> sindicanciaService.buscarPorId(id)
                    .map(Sindicancia::getNumero).orElse("Sindicancia #" + id);
            case PAD -> padService.buscarPorId(id)
                    .map(PAD::getNumero).orElse("PAD #" + id);
            case PENALIDADE -> penalidadeService.buscarPorId(id)
                    .map(p -> p.getTipo().getDescricao()).orElse("Penalidade #" + id);
            default -> tipo.getDescricao() + " #" + id;
        };
    }
}
