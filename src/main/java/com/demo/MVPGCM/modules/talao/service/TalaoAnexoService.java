package com.demo.MVPGCM.modules.talao.service;
import com.demo.MVPGCM.modules.talao.service.TalaoAnexoService;

import com.demo.MVPGCM.modules.talao.model.TalaoAnexo;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.talao.repository.TalaoAnexoRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class TalaoAnexoService {

    // Magic bytes para validacao de tipo real do arquivo
    private static final byte[] JPEG_SIGNATURE = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_SIGNATURE = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47};
    private static final byte[] GIF_SIGNATURE = new byte[]{0x47, 0x49, 0x46};
    private static final byte[] PDF_SIGNATURE = new byte[]{0x25, 0x50, 0x44, 0x46};

    // Extensoes permitidas
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
        ".jpg", ".jpeg", ".png", ".gif", ".pdf"
    );

    // Tamanho maximo: 5MB
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Autowired
    private TalaoAnexoRepository anexoRepository;

    @Autowired
    private TalaoRepository talaoRepository;

    private Path uploadPath;

    @PostConstruct
    public void init() {
        try {
            uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Nao foi possivel criar diretorio de uploads", e);
        }
    }

    public List<TalaoAnexo> listarPorTalao(Long talaoId) {
        return anexoRepository.findByTalaoIdOrderByDataUploadDesc(talaoId);
    }

    public Optional<TalaoAnexo> buscarPorId(Long id) {
        return anexoRepository.findById(id);
    }

    public TalaoAnexo salvar(Long talaoId, MultipartFile arquivo, Usuario usuario, String descricao) throws IOException {
        Talao talao = talaoRepository.findById(talaoId)
            .orElseThrow(() -> new RuntimeException("Talao nao encontrado"));

        // 1. Validar se arquivo nao esta vazio
        if (arquivo.isEmpty()) {
            throw new RuntimeException("Arquivo vazio.");
        }

        // 2. Validar tamanho (max 5MB)
        if (arquivo.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("Arquivo muito grande. Tamanho maximo: 5MB");
        }

        // 3. Validar extensao
        String extensao = getExtensao(arquivo.getOriginalFilename()).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extensao)) {
            throw new RuntimeException("Extensao nao permitida. Use: JPG, PNG, GIF ou PDF.");
        }

        // 4. Validar Content-Type
        String contentType = arquivo.getContentType();
        if (!isContentTypePermitido(contentType)) {
            throw new RuntimeException("Tipo de arquivo nao permitido.");
        }

        // 5. Validar magic bytes (assinatura real do arquivo)
        byte[] header = new byte[8];
        try (InputStream is = arquivo.getInputStream()) {
            is.read(header);
        }

        String tipoDetectado = detectarTipoReal(header);
        if (tipoDetectado == null) {
            throw new RuntimeException("Arquivo invalido. Assinatura nao reconhecida.");
        }

        // 6. Verificar se extensao corresponde ao tipo real
        if (!extensaoCorrespondeAoTipo(extensao, tipoDetectado)) {
            throw new RuntimeException("Extensao do arquivo nao corresponde ao conteudo.");
        }

        // 7. Sanitizar nome original do arquivo
        String nomeOriginalLimpo = sanitizarNomeArquivo(arquivo.getOriginalFilename());

        // 8. Gerar nome unico para armazenamento
        String nomeArquivo = UUID.randomUUID().toString() + extensao;

        // 9. Criar subpasta por talao
        Path talaoPath = uploadPath.resolve("talao_" + talaoId);
        Files.createDirectories(talaoPath);

        // 10. Salvar arquivo
        Path destino = talaoPath.resolve(nomeArquivo);
        Files.copy(arquivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        // 11. Salvar metadados
        TalaoAnexo anexo = new TalaoAnexo(
            talao,
            nomeOriginalLimpo,
            nomeArquivo,
            tipoDetectado,
            arquivo.getSize(),
            usuario
        );
        anexo.setDescricao(descricao);

        return anexoRepository.save(anexo);
    }

    public byte[] getArquivo(TalaoAnexo anexo) throws IOException {
        Path arquivo = uploadPath.resolve("talao_" + anexo.getTalao().getId()).resolve(anexo.getNomeArquivo());
        return Files.readAllBytes(arquivo);
    }

    public void excluir(Long id) throws IOException {
        TalaoAnexo anexo = anexoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Anexo nao encontrado"));

        // Excluir arquivo fisico
        Path arquivo = uploadPath.resolve("talao_" + anexo.getTalao().getId()).resolve(anexo.getNomeArquivo());
        Files.deleteIfExists(arquivo);

        // Excluir registro
        anexoRepository.delete(anexo);
    }

    public long contarPorTalao(Long talaoId) {
        return anexoRepository.countByTalaoId(talaoId);
    }

    /**
     * Valida o Content-Type declarado pelo navegador
     */
    private boolean isContentTypePermitido(String contentType) {
        if (contentType == null) return false;
        return contentType.equals("image/jpeg") ||
               contentType.equals("image/png") ||
               contentType.equals("image/gif") ||
               contentType.equals("application/pdf");
    }

    /**
     * Detecta o tipo real do arquivo pelos magic bytes (assinatura)
     */
    private String detectarTipoReal(byte[] header) {
        if (header.length >= 3) {
            // JPEG: FF D8 FF
            if (header[0] == JPEG_SIGNATURE[0] &&
                header[1] == JPEG_SIGNATURE[1] &&
                header[2] == JPEG_SIGNATURE[2]) {
                return "image/jpeg";
            }
            // GIF: 47 49 46 (GIF)
            if (header[0] == GIF_SIGNATURE[0] &&
                header[1] == GIF_SIGNATURE[1] &&
                header[2] == GIF_SIGNATURE[2]) {
                return "image/gif";
            }
        }
        if (header.length >= 4) {
            // PNG: 89 50 4E 47
            if (header[0] == PNG_SIGNATURE[0] &&
                header[1] == PNG_SIGNATURE[1] &&
                header[2] == PNG_SIGNATURE[2] &&
                header[3] == PNG_SIGNATURE[3]) {
                return "image/png";
            }
            // PDF: 25 50 44 46 (%PDF)
            if (header[0] == PDF_SIGNATURE[0] &&
                header[1] == PDF_SIGNATURE[1] &&
                header[2] == PDF_SIGNATURE[2] &&
                header[3] == PDF_SIGNATURE[3]) {
                return "application/pdf";
            }
        }
        return null;
    }

    /**
     * Verifica se a extensao do arquivo corresponde ao tipo detectado
     */
    private boolean extensaoCorrespondeAoTipo(String extensao, String tipoDetectado) {
        return switch (tipoDetectado) {
            case "image/jpeg" -> extensao.equals(".jpg") || extensao.equals(".jpeg");
            case "image/png" -> extensao.equals(".png");
            case "image/gif" -> extensao.equals(".gif");
            case "application/pdf" -> extensao.equals(".pdf");
            default -> false;
        };
    }

    /**
     * Sanitiza o nome do arquivo removendo caracteres perigosos
     */
    private String sanitizarNomeArquivo(String nomeOriginal) {
        if (nomeOriginal == null || nomeOriginal.isBlank()) {
            return "arquivo";
        }
        // Remove path traversal e caracteres especiais
        String limpo = nomeOriginal
            .replaceAll("[\\\\/:*?\"<>|]", "_")  // Caracteres invalidos em Windows/Unix
            .replaceAll("\\.\\.", "_")            // Path traversal
            .replaceAll("^\\.", "_")              // Arquivos ocultos
            .trim();

        // Limita tamanho do nome
        if (limpo.length() > 100) {
            String ext = getExtensao(limpo);
            limpo = limpo.substring(0, 100 - ext.length()) + ext;
        }

        return limpo.isEmpty() ? "arquivo" : limpo;
    }

    private String getExtensao(String nomeArquivo) {
        if (nomeArquivo == null || !nomeArquivo.contains(".")) {
            return "";
        }
        return nomeArquivo.substring(nomeArquivo.lastIndexOf("."));
    }
}
