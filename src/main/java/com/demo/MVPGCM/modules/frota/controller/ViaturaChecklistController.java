package com.demo.MVPGCM.modules.frota.controller;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.model.StatusItem;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.frota.model.*;
import com.demo.MVPGCM.modules.frota.service.ViaturaChecklistService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Iterator;

@Controller
@RequestMapping("/checklists")
@RequiredArgsConstructor
public class ViaturaChecklistController {

    private static final int MAX_IMAGE_WIDTH = 1024;
    private static final float COMPRESSION_QUALITY = 0.70f;

    private final ViaturaChecklistService checklistService;

    private final ViaturaService viaturaService;

    private final UsuarioService usuarioService;

    private final RelatorioService relatorioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "checklists");
        model.addAttribute("checklists", checklistService.listarTodos());
        model.addAttribute("estatisticas", checklistService.getEstatisticasHoje());
        return "checklists/lista";
    }

    @GetMapping("/hoje")
    public String listarHoje(Model model) {
        model.addAttribute("currentPage", "checklists");
        model.addAttribute("checklists", checklistService.listarHoje());
        model.addAttribute("estatisticas", checklistService.getEstatisticasHoje());
        model.addAttribute("filtroHoje", true);
        return "checklists/lista";
    }

    @GetMapping("/problemas")
    public String listarProblemas(Model model) {
        model.addAttribute("currentPage", "checklists");
        model.addAttribute("checklists", checklistService.listarComProblemas());
        model.addAttribute("estatisticas", checklistService.getEstatisticasHoje());
        model.addAttribute("filtroProblemas", true);
        return "checklists/lista";
    }

    @GetMapping("/viatura/{viaturaId}")
    public String listarPorViatura(@PathVariable Long viaturaId, Model model) {
        model.addAttribute("currentPage", "checklists");
        model.addAttribute("checklists", checklistService.listarPorViatura(viaturaId));
        model.addAttribute("viatura", viaturaService.buscarPorId(viaturaId).orElse(null));
        return "checklists/lista";
    }

    @GetMapping("/novo")
    public String novo(@RequestParam(required = false) Long viaturaId, Model model) {
        model.addAttribute("currentPage", "checklists");
        ViaturaChecklist checklist = new ViaturaChecklist();
        checklist.setDataHora(LocalDateTime.now());

        if (viaturaId != null) {
            viaturaService.buscarPorId(viaturaId).ifPresent(v -> {
                checklist.setViatura(v);
                if (v.getKmAtual() != null) {
                    checklist.setKmRegistrado(v.getKmAtual());
                }
                // Sugerir tipo baseado no ultimo checklist
                checklist.setTipo(checklistService.sugerirTipo(viaturaId));
            });
        } else {
            checklist.setTipo(TipoChecklist.SAIDA);
        }

        model.addAttribute("checklist", checklist);
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tipos", TipoChecklist.values());
        model.addAttribute("statusItems", StatusItem.values());
        return "checklists/form";
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "checklists");
        ViaturaChecklist checklist = checklistService.buscarPorId(id).orElse(null);
        if (checklist == null) {
            return "redirect:/checklists";
        }
        model.addAttribute("checklist", checklist);
        return "checklists/ver";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute ViaturaChecklist checklist,
                         @RequestParam Long viaturaId,
                         @RequestParam TipoChecklist tipo,
                         @RequestParam Integer kmRegistrado,
                         @RequestParam(required = false) StatusItem pneus,
                         @RequestParam(required = false) StatusItem farois,
                         @RequestParam(required = false) StatusItem lanternas,
                         @RequestParam(required = false) StatusItem retrovisores,
                         @RequestParam(required = false) StatusItem frente,
                         @RequestParam(required = false) StatusItem tras,
                         @RequestParam(required = false) StatusItem direita,
                         @RequestParam(required = false) StatusItem esquerda,
                         @RequestParam(required = false) StatusItem teto,
                         @RequestParam(required = false) StatusItem vidros,
                         @RequestParam(required = false) StatusItem giroflex,
                         @RequestParam(required = false) StatusItem sirene,
                         @RequestParam(required = false) StatusItem estepe,
                         @RequestParam(required = false) StatusItem macaco,
                         @RequestParam(required = false) StatusItem triangulo,
                         @RequestParam(required = false) StatusItem extintor,
                         @RequestParam(required = false) StatusItem limpezaInterna,
                         @RequestParam(required = false) StatusItem limpezaExterna,
                         @RequestParam(required = false) StatusItem arCondicionado,
                         @RequestParam(required = false) StatusItem radio,
                         @RequestParam(required = false) StatusItem nivelCombustivel,
                         @RequestParam(required = false) StatusItem nivelOleo,
                         @RequestParam(required = false) StatusItem nivelAgua,
                         @RequestParam(required = false) Boolean possuiAvaria,
                         @RequestParam(required = false) String descricaoAvaria,
                         @RequestParam(required = false) String observacoes,
                         @RequestParam(required = false, name = "fotoFile") MultipartFile fotoFile,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {

        // Setar viatura
        viaturaService.buscarPorId(viaturaId).ifPresent(checklist::setViatura);

        // Setar dados basicos
        checklist.setTipo(tipo);
        checklist.setKmRegistrado(kmRegistrado);
        if (checklist.getDataHora() == null) {
            checklist.setDataHora(LocalDateTime.now());
        }

        // Setar responsavel
        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        checklist.setResponsavel(usuario);

        // Setar itens do checklist
        checklist.setPneus(pneus != null ? pneus : StatusItem.NAO_VERIFICADO);
        checklist.setFarois(farois != null ? farois : StatusItem.NAO_VERIFICADO);
        checklist.setLanternas(lanternas != null ? lanternas : StatusItem.NAO_VERIFICADO);
        checklist.setRetrovisores(retrovisores != null ? retrovisores : StatusItem.NAO_VERIFICADO);
        checklist.setFrente(frente != null ? frente : StatusItem.NAO_VERIFICADO);
        checklist.setTras(tras != null ? tras : StatusItem.NAO_VERIFICADO);
        checklist.setDireita(direita != null ? direita : StatusItem.NAO_VERIFICADO);
        checklist.setEsquerda(esquerda != null ? esquerda : StatusItem.NAO_VERIFICADO);
        checklist.setTeto(teto != null ? teto : StatusItem.NAO_VERIFICADO);
        checklist.setVidros(vidros != null ? vidros : StatusItem.NAO_VERIFICADO);
        checklist.setGiroflex(giroflex != null ? giroflex : StatusItem.NAO_VERIFICADO);
        checklist.setSirene(sirene != null ? sirene : StatusItem.NAO_VERIFICADO);
        checklist.setEstepe(estepe != null ? estepe : StatusItem.NAO_VERIFICADO);
        checklist.setMacaco(macaco != null ? macaco : StatusItem.NAO_VERIFICADO);
        checklist.setTriangulo(triangulo != null ? triangulo : StatusItem.NAO_VERIFICADO);
        checklist.setExtintor(extintor != null ? extintor : StatusItem.NAO_VERIFICADO);
        checklist.setLimpezaInterna(limpezaInterna != null ? limpezaInterna : StatusItem.NAO_VERIFICADO);
        checklist.setLimpezaExterna(limpezaExterna != null ? limpezaExterna : StatusItem.NAO_VERIFICADO);
        checklist.setArCondicionado(arCondicionado != null ? arCondicionado : StatusItem.NAO_VERIFICADO);
        checklist.setRadio(radio != null ? radio : StatusItem.NAO_VERIFICADO);
        checklist.setNivelCombustivel(nivelCombustivel != null ? nivelCombustivel : StatusItem.NAO_VERIFICADO);
        checklist.setNivelOleo(nivelOleo != null ? nivelOleo : StatusItem.NAO_VERIFICADO);
        checklist.setNivelAgua(nivelAgua != null ? nivelAgua : StatusItem.NAO_VERIFICADO);

        // Avarias
        checklist.setPossuiAvaria(possuiAvaria != null && possuiAvaria);
        checklist.setDescricaoAvaria(descricaoAvaria);
        checklist.setObservacoes(observacoes);

        // Processar foto de avaria
        if (fotoFile != null && !fotoFile.isEmpty()) {
            try {
                byte[] imagemComprimida = comprimirImagem(fotoFile);
                checklist.setFotoAvaria(imagemComprimida);
                checklist.setFotoNome(fotoFile.getOriginalFilename());
                checklist.setFotoTipo(fotoFile.getContentType());
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("erro", "Erro ao processar foto: " + e.getMessage());
            }
        }

        checklistService.salvar(checklist);

        String msg = checklist.temProblemasCriticos()
            ? "Checklist registrado com " + checklist.contarProblemas() + " problema(s) identificado(s)!"
            : "Checklist registrado com sucesso!";
        redirectAttributes.addFlashAttribute("mensagem", msg);

        return "redirect:/checklists";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        checklistService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Checklist excluido!");
        return "redirect:/checklists";
    }

    // Endpoint para servir imagem de avaria
    @GetMapping("/foto/{id}")
    @ResponseBody
    public ResponseEntity<byte[]> getFoto(@PathVariable Long id) {
        return checklistService.buscarPorId(id)
                .filter(ViaturaChecklist::temFoto)
                .map(c -> {
                    HttpHeaders headers = new HttpHeaders();
                    String contentType = c.getFotoTipo();
                    if (contentType == null || contentType.isEmpty()) {
                        contentType = "image/jpeg";
                    }
                    headers.setContentType(MediaType.parseMediaType(contentType));
                    headers.setCacheControl("max-age=3600");
                    return new ResponseEntity<>(c.getFotoAvaria(), headers, HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // ==================== EXPORTACAO ====================

    @GetMapping("/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel(
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @RequestParam(required = false) Long viaturaId) {
        try {
            List<ViaturaChecklist> checklists = obterChecklistsFiltrados(dataInicio, dataFim, viaturaId);

            byte[] excel = relatorioService.gerarExcelChecklists(checklists);

            String filename = "checklists_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excel, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/exportar/pdf")
    public ResponseEntity<byte[]> exportarPdf(
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @RequestParam(required = false) Long viaturaId) {
        try {
            List<ViaturaChecklist> checklists = obterChecklistsFiltrados(dataInicio, dataFim, viaturaId);

            byte[] pdf = relatorioService.gerarPdfChecklists(checklists);

            String filename = "checklists_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/exportar/pdf/{id}")
    public ResponseEntity<byte[]> exportarPdfIndividual(@PathVariable Long id) {
        try {
            ViaturaChecklist checklist = checklistService.buscarPorId(id).orElse(null);
            if (checklist == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            byte[] pdf = relatorioService.gerarPdfChecklistIndividual(checklist);

            String filename = "checklist_" + checklist.getViatura().getPrefixo() + "_" + 
                             checklist.getDataHora().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private List<ViaturaChecklist> obterChecklistsFiltrados(String dataInicio, String dataFim, Long viaturaId) {
        List<ViaturaChecklist> checklists;

        if (viaturaId != null) {
            checklists = checklistService.listarPorViatura(viaturaId);
        } else if (dataInicio != null && dataFim != null && !dataInicio.isEmpty() && !dataFim.isEmpty()) {
            LocalDate inicio = LocalDate.parse(dataInicio);
            LocalDate fim = LocalDate.parse(dataFim);
            checklists = checklistService.listarPorPeriodo(inicio, fim);
        } else {
            checklists = checklistService.listarTodos();
        }

        return checklists;
    }

    private byte[] comprimirImagem(MultipartFile file) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(file.getBytes()));

        if (originalImage == null) {
            return file.getBytes();
        }

        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        int newWidth = originalWidth;
        int newHeight = originalHeight;

        if (originalWidth > MAX_IMAGE_WIDTH) {
            newWidth = MAX_IMAGE_WIDTH;
            newHeight = (int) (originalHeight * ((double) MAX_IMAGE_WIDTH / originalWidth));
        }

        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, newWidth, newHeight);
        g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g.dispose();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");

        if (writers.hasNext()) {
            ImageWriter writer = writers.next();
            ImageOutputStream ios = ImageIO.createImageOutputStream(outputStream);
            writer.setOutput(ios);

            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(COMPRESSION_QUALITY);

            writer.write(null, new IIOImage(resizedImage, null, null), param);
            writer.dispose();
            ios.close();
        } else {
            ImageIO.write(resizedImage, "jpg", outputStream);
        }

        return outputStream.toByteArray();
    }
}
