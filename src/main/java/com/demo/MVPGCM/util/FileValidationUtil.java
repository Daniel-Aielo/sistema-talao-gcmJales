package com.demo.MVPGCM.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;

/**
 * Utilitario para validacao segura de arquivos de upload.
 * Previne ataques de upload malicioso validando extensao e magic bytes.
 */
public final class FileValidationUtil {

    private FileValidationUtil() {
        // Utility class
    }

    // Extensoes permitidas para imagens
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "webp"
    );

    // Extensoes permitidas para documentos
    private static final Set<String> ALLOWED_DOCUMENT_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "odt", "txt"
    );

    // Magic bytes para tipos de arquivo comuns
    private static final byte[] JPEG_MAGIC = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_MAGIC = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47};
    private static final byte[] GIF_MAGIC = new byte[]{0x47, 0x49, 0x46};
    private static final byte[] PDF_MAGIC = new byte[]{0x25, 0x50, 0x44, 0x46}; // %PDF
    private static final byte[] WEBP_MAGIC = new byte[]{0x52, 0x49, 0x46, 0x46}; // RIFF (WebP container)

    // Tamanho maximo de arquivo (10MB)
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    /**
     * Valida se o arquivo e uma imagem valida.
     * Verifica extensao, magic bytes e tamanho.
     *
     * @param file Arquivo para validar
     * @return true se for uma imagem valida
     */
    public static boolean isValidImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return true; // Arquivo vazio e valido (opcional)
        }

        // Verificar tamanho
        if (file.getSize() > MAX_FILE_SIZE) {
            return false;
        }

        // Verificar extensao
        String extension = getFileExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_IMAGE_EXTENSIONS.contains(extension.toLowerCase())) {
            return false;
        }

        // Verificar magic bytes
        try {
            byte[] bytes = file.getBytes();
            if (bytes.length < 4) {
                return false;
            }

            return isJpeg(bytes) || isPng(bytes) || isGif(bytes) || isWebp(bytes);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Valida se o arquivo e um documento valido.
     * Verifica extensao, magic bytes e tamanho.
     *
     * @param file Arquivo para validar
     * @return true se for um documento valido
     */
    public static boolean isValidDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return true; // Arquivo vazio e valido (opcional)
        }

        // Verificar tamanho
        if (file.getSize() > MAX_FILE_SIZE) {
            return false;
        }

        // Verificar extensao
        String extension = getFileExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_DOCUMENT_EXTENSIONS.contains(extension.toLowerCase())) {
            return false;
        }

        // Para PDF, verificar magic bytes
        if ("pdf".equalsIgnoreCase(extension)) {
            try {
                byte[] bytes = file.getBytes();
                return isPdf(bytes);
            } catch (IOException e) {
                return false;
            }
        }

        // Para outros documentos (doc, docx, odt, txt), aceitar baseado na extensao
        // Nota: Validacao completa de OOXML/ODF requer parsing mais complexo
        return true;
    }

    /**
     * Valida imagem e retorna mensagem de erro se invalida.
     *
     * @param file Arquivo para validar
     * @return null se valido, mensagem de erro se invalido
     */
    public static String validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return "Arquivo muito grande. Tamanho maximo: 10MB";
        }

        String extension = getFileExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_IMAGE_EXTENSIONS.contains(extension.toLowerCase())) {
            return "Tipo de arquivo nao permitido. Use: " + String.join(", ", ALLOWED_IMAGE_EXTENSIONS);
        }

        try {
            byte[] bytes = file.getBytes();
            if (bytes.length < 4) {
                return "Arquivo de imagem invalido";
            }

            if (!isJpeg(bytes) && !isPng(bytes) && !isGif(bytes) && !isWebp(bytes)) {
                return "Arquivo nao e uma imagem valida. O conteudo nao corresponde ao tipo declarado.";
            }
        } catch (IOException e) {
            return "Erro ao processar arquivo: " + e.getMessage();
        }

        return null;
    }

    /**
     * Valida documento e retorna mensagem de erro se invalido.
     *
     * @param file Arquivo para validar
     * @return null se valido, mensagem de erro se invalido
     */
    public static String validateDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return "Arquivo muito grande. Tamanho maximo: 10MB";
        }

        String extension = getFileExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_DOCUMENT_EXTENSIONS.contains(extension.toLowerCase())) {
            return "Tipo de arquivo nao permitido. Use: " + String.join(", ", ALLOWED_DOCUMENT_EXTENSIONS);
        }

        if ("pdf".equalsIgnoreCase(extension)) {
            try {
                byte[] bytes = file.getBytes();
                if (!isPdf(bytes)) {
                    return "Arquivo nao e um PDF valido. O conteudo nao corresponde ao tipo declarado.";
                }
            } catch (IOException e) {
                return "Erro ao processar arquivo: " + e.getMessage();
            }
        }

        return null;
    }

    /**
     * Detecta o Content-Type real de uma imagem baseado nos magic bytes.
     *
     * @param bytes Bytes do arquivo
     * @return Content-Type ou "application/octet-stream" se nao reconhecido
     */
    public static String detectImageContentType(byte[] bytes) {
        if (bytes == null || bytes.length < 4) {
            return "application/octet-stream";
        }

        if (isJpeg(bytes)) {
            return "image/jpeg";
        } else if (isPng(bytes)) {
            return "image/png";
        } else if (isGif(bytes)) {
            return "image/gif";
        } else if (isWebp(bytes)) {
            return "image/webp";
        }

        return "application/octet-stream";
    }

    private static String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return null;
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }

    private static boolean isJpeg(byte[] bytes) {
        return bytes.length >= 3 &&
                bytes[0] == JPEG_MAGIC[0] &&
                bytes[1] == JPEG_MAGIC[1] &&
                bytes[2] == JPEG_MAGIC[2];
    }

    private static boolean isPng(byte[] bytes) {
        return bytes.length >= 4 &&
                bytes[0] == PNG_MAGIC[0] &&
                bytes[1] == PNG_MAGIC[1] &&
                bytes[2] == PNG_MAGIC[2] &&
                bytes[3] == PNG_MAGIC[3];
    }

    private static boolean isGif(byte[] bytes) {
        return bytes.length >= 3 &&
                bytes[0] == GIF_MAGIC[0] &&
                bytes[1] == GIF_MAGIC[1] &&
                bytes[2] == GIF_MAGIC[2];
    }

    private static boolean isPdf(byte[] bytes) {
        return bytes.length >= 4 &&
                bytes[0] == PDF_MAGIC[0] &&
                bytes[1] == PDF_MAGIC[1] &&
                bytes[2] == PDF_MAGIC[2] &&
                bytes[3] == PDF_MAGIC[3];
    }

    private static boolean isWebp(byte[] bytes) {
        // WebP: RIFF....WEBP
        return bytes.length >= 12 &&
                bytes[0] == WEBP_MAGIC[0] &&
                bytes[1] == WEBP_MAGIC[1] &&
                bytes[2] == WEBP_MAGIC[2] &&
                bytes[3] == WEBP_MAGIC[3] &&
                bytes[8] == 'W' &&
                bytes[9] == 'E' &&
                bytes[10] == 'B' &&
                bytes[11] == 'P';
    }
}
