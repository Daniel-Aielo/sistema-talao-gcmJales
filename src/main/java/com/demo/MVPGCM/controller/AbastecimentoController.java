package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.Abastecimento;
import com.demo.MVPGCM.model.TipoCombustivel;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.AbastecimentoService;
import com.demo.MVPGCM.service.ViaturaService;
import com.demo.MVPGCM.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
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
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.Iterator;

@Controller
@RequestMapping("/abastecimentos")
public class AbastecimentoController {

    private static final int MAX_IMAGE_WIDTH = 800;
    private static final float COMPRESSION_QUALITY = 0.65f;

    @Autowired
    private AbastecimentoService abastecimentoService;

    @Autowired
    private ViaturaService viaturaService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("currentPage", "abastecimentos");
        model.addAttribute("abastecimentos", abastecimentoService.listarTodos());
        model.addAttribute("totalGastoMes", abastecimentoService.getTotalGastoMes());
        model.addAttribute("totalLitrosMes", abastecimentoService.getTotalLitrosMes());
        model.addAttribute("gastoPorViatura", abastecimentoService.getGastoPorViaturaMes());
        return "abastecimentos/lista";
    }

    @GetMapping("/viatura/{viaturaId}")
    public String listarPorViatura(@PathVariable Long viaturaId, Model model) {
        model.addAttribute("currentPage", "abastecimentos");
        model.addAttribute("abastecimentos", abastecimentoService.listarPorViatura(viaturaId));
        model.addAttribute("viatura", viaturaService.buscarPorId(viaturaId).orElse(null));
        model.addAttribute("consumoMedio", abastecimentoService.calcularConsumoMedio(viaturaId));
        return "abastecimentos/lista";
    }

    @GetMapping("/novo")
    public String novo(@RequestParam(required = false) Long viaturaId, Model model) {
        model.addAttribute("currentPage", "abastecimentos");
        Abastecimento abastecimento = new Abastecimento();
        abastecimento.setDataHora(LocalDateTime.now());

        if (viaturaId != null) {
            viaturaService.buscarPorId(viaturaId).ifPresent(v -> {
                abastecimento.setViatura(v);
                // Pré-preencher KM com o último KM da viatura
                if (v.getKmAtual() != null) {
                    abastecimento.setKmAtual(v.getKmAtual());
                }
            });
        }

        model.addAttribute("abastecimento", abastecimento);
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tiposCombustivel", TipoCombustivel.values());
        return "abastecimentos/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "abastecimentos");
        model.addAttribute("abastecimento", abastecimentoService.buscarPorId(id).orElse(null));
        model.addAttribute("viaturas", viaturaService.listarAtivas());
        model.addAttribute("tiposCombustivel", TipoCombustivel.values());
        return "abastecimentos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Abastecimento abastecimento,
                         @RequestParam Long viaturaId,
                         @RequestParam BigDecimal litros,
                         @RequestParam(required = false) BigDecimal valorTotal,
                         @RequestParam Integer kmAtual,
                         @RequestParam(required = false) String posto,
                         @RequestParam(required = false, name = "fotoFile") MultipartFile fotoFile,
                         @RequestParam(required = false) TipoCombustivel tipoCombustivel,
                         @RequestParam(required = false) String observacao,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {

        viaturaService.buscarPorId(viaturaId).ifPresent(abastecimento::setViatura);

        abastecimento.setLitros(litros);
        abastecimento.setValorTotal(valorTotal);
        abastecimento.setKmAtual(kmAtual);
        abastecimento.setPosto(posto);
        abastecimento.setTipoCombustivel(tipoCombustivel != null ? tipoCombustivel : TipoCombustivel.GASOLINA);
        abastecimento.setObservacao(observacao);

        // Processar upload de foto - comprimir e salvar no banco
        if (fotoFile != null && !fotoFile.isEmpty()) {
            try {
                byte[] imagemComprimida = comprimirImagem(fotoFile);
                abastecimento.setFotoComprovante(imagemComprimida);
                abastecimento.setFotoNome(fotoFile.getOriginalFilename());
                abastecimento.setFotoTipo(fotoFile.getContentType());
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("erro", "Erro ao processar foto: " + e.getMessage());
            }
        }

        if (abastecimento.getDataHora() == null) {
            abastecimento.setDataHora(LocalDateTime.now());
        }

        Usuario usuario = usuarioService.buscarPorLogin(userDetails.getUsername()).orElse(null);
        abastecimento.setResponsavel(usuario);

        abastecimentoService.salvar(abastecimento);
        redirectAttributes.addFlashAttribute("mensagem", "Abastecimento registrado com sucesso!");
        return "redirect:/abastecimentos";
    }

    /**
     * Comprime e redimensiona a imagem para economizar espaço no banco
     * - Redimensiona para max 800px de largura
     * - Comprime com qualidade 65%
     * - Resultado: imagem de 3MB vira ~80-150KB
     */
    private byte[] comprimirImagem(MultipartFile file) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(file.getBytes()));

        if (originalImage == null) {
            // Se não conseguir ler como imagem, retorna os bytes originais
            return file.getBytes();
        }

        // Calcular novo tamanho mantendo proporção
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        int newWidth = originalWidth;
        int newHeight = originalHeight;

        if (originalWidth > MAX_IMAGE_WIDTH) {
            newWidth = MAX_IMAGE_WIDTH;
            newHeight = (int) (originalHeight * ((double) MAX_IMAGE_WIDTH / originalWidth));
        }

        // Redimensionar
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, newWidth, newHeight);
        g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g.dispose();

        // Comprimir como JPEG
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

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        abastecimentoService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Abastecimento excluído!");
        return "redirect:/abastecimentos";
    }
}
