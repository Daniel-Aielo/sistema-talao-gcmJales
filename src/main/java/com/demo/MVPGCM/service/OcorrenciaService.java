package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.EscalaOcorrenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OcorrenciaService {

    @Autowired
    private EscalaOcorrenciaRepository ocorrenciaRepository;

    @Autowired
    private EscalaService escalaService;

    @Autowired
    private GcmService gcmService;

    @Autowired
    private BancoHorasService bancoHorasService;

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    // === CRUD ===

    public List<EscalaOcorrencia> listarPorEscala(Long escalaId) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        if (escala == null) return List.of();
        return ocorrenciaRepository.findByEscalaOrderByDataDescCriadoEmDesc(escala);
    }

    public List<EscalaOcorrencia> listarPorData(Long escalaId, LocalDate data) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        if (escala == null) return List.of();
        return ocorrenciaRepository.findByEscalaAndDataOrderByCriadoEmDesc(escala, data);
    }

    public List<EscalaOcorrencia> listarPorGcm(Long gcmId) {
        Gcm gcm = gcmService.buscarPorId(gcmId).orElse(null);
        if (gcm == null) return List.of();
        return ocorrenciaRepository.findByGcmEnvolvido(gcm);
    }

    public Optional<EscalaOcorrencia> buscarPorId(Long id) {
        return ocorrenciaRepository.findById(id);
    }

    @Transactional
    public EscalaOcorrencia registrar(Long escalaId, LocalDate data, TipoOcorrencia tipo,
                                       Long gcmOriginalId, Long gcmSubstitutoId,
                                       String motivo, MultipartFile anexo,
                                       Usuario usuario) throws IOException {

        Escala escala = escalaService.buscarPorId(escalaId)
            .orElseThrow(() -> new RuntimeException("Escala nao encontrada"));

        Gcm gcmOriginal = gcmService.buscarPorId(gcmOriginalId)
            .orElseThrow(() -> new RuntimeException("GCM nao encontrado"));

        Gcm gcmSubstituto = null;
        if (gcmSubstitutoId != null) {
            gcmSubstituto = gcmService.buscarPorId(gcmSubstitutoId).orElse(null);
        }

        // Validar se tipo exige substituto
        if (tipo.isExigeSubstituto() && gcmSubstituto == null && tipo != TipoOcorrencia.ATESTADO) {
            throw new RuntimeException("Este tipo de ocorrencia exige um substituto");
        }

        // Verificar se GCM estava realmente escalado nesta data
        // (opcional - pode ser flexibilizado)

        EscalaOcorrencia ocorrencia = new EscalaOcorrencia();
        ocorrencia.setEscala(escala);
        ocorrencia.setData(data);
        ocorrencia.setTipo(tipo);
        ocorrencia.setGcmOriginal(gcmOriginal);
        ocorrencia.setGcmSubstituto(gcmSubstituto);
        ocorrencia.setMotivo(motivo);
        ocorrencia.setCriadoPor(usuario);
        ocorrencia.setResolvida(gcmSubstituto != null);

        // Processar anexo
        if (anexo != null && !anexo.isEmpty()) {
            String nomeArquivo = salvarAnexo(anexo, escalaId, data);
            ocorrencia.setAnexo(nomeArquivo);
            ocorrencia.setAnexoNome(anexo.getOriginalFilename());
        }

        EscalaOcorrencia salva = ocorrenciaRepository.save(ocorrencia);

        // Registrar no banco de horas se tem substituto
        if (salva.getGcmSubstituto() != null) {
            bancoHorasService.registrarDeOcorrencia(salva);
        }

        return salva;
    }

    @Transactional
    public EscalaOcorrencia atribuirSubstituto(Long ocorrenciaId, Long gcmSubstitutoId, Usuario usuario) {
        EscalaOcorrencia ocorrencia = buscarPorId(ocorrenciaId)
            .orElseThrow(() -> new RuntimeException("Ocorrencia nao encontrada"));

        Gcm gcmSubstituto = gcmService.buscarPorId(gcmSubstitutoId)
            .orElseThrow(() -> new RuntimeException("GCM substituto nao encontrado"));

        ocorrencia.setGcmSubstituto(gcmSubstituto);
        ocorrencia.setResolvida(true);
        ocorrencia.setAtualizadoPor(usuario);
        ocorrencia.setAtualizadoEm(LocalDateTime.now());

        EscalaOcorrencia salva = ocorrenciaRepository.save(ocorrencia);

        // Atualizar banco de horas (remove antigo se existia, cria novo)
        bancoHorasService.atualizarDeOcorrencia(salva);

        return salva;
    }

    @Transactional
    public void excluir(Long id) {
        EscalaOcorrencia ocorrencia = buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Ocorrencia nao encontrada"));

        // Remover registro do banco de horas se existir
        bancoHorasService.removerDeOcorrencia(ocorrencia);

        // Excluir anexo se existir
        if (ocorrencia.temAnexo()) {
            excluirAnexo(ocorrencia.getAnexo());
        }

        ocorrenciaRepository.delete(ocorrencia);
    }

    // === Estatisticas ===

    public Map<String, Object> getEstatisticasEscala(Long escalaId) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalOcorrencias", ocorrenciaRepository.countByEscala(escala));
        stats.put("atestados", ocorrenciaRepository.countByEscalaAndTipo(escala, TipoOcorrencia.ATESTADO));
        stats.put("faltas", ocorrenciaRepository.countByEscalaAndTipo(escala, TipoOcorrencia.FALTA));
        stats.put("trocas", ocorrenciaRepository.countByEscalaAndTipo(escala, TipoOcorrencia.TROCA));
        stats.put("dispensas", ocorrenciaRepository.countByEscalaAndTipo(escala, TipoOcorrencia.DISPENSA));
        stats.put("ausenciasSemCobertura", ocorrenciaRepository.findAusenciasSemCobertura(escala).size());

        return stats;
    }

    public Map<Gcm, Long> getCoberturasPorGcm(Long escalaId) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();

        List<Object[]> resultados = ocorrenciaRepository.countCoberturasPorGcm(escala);
        Map<Gcm, Long> coberturas = new LinkedHashMap<>();

        for (Object[] row : resultados) {
            Gcm gcm = (Gcm) row[0];
            Long count = (Long) row[1];
            coberturas.put(gcm, count);
        }

        return coberturas;
    }

    public Map<Gcm, Long> getAusenciasPorGcm(Long escalaId) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        if (escala == null) return Map.of();

        List<Object[]> resultados = ocorrenciaRepository.countAusenciasPorGcm(escala);
        Map<Gcm, Long> ausencias = new LinkedHashMap<>();

        for (Object[] row : resultados) {
            Gcm gcm = (Gcm) row[0];
            Long count = (Long) row[1];
            ausencias.put(gcm, count);
        }

        return ausencias;
    }

    // Saldo de cada GCM (coberturas - ausencias)
    public Map<Gcm, Long> getSaldoPorGcm(Long escalaId) {
        Map<Gcm, Long> coberturas = getCoberturasPorGcm(escalaId);
        Map<Gcm, Long> ausencias = getAusenciasPorGcm(escalaId);

        Set<Gcm> todosGcms = new HashSet<>();
        todosGcms.addAll(coberturas.keySet());
        todosGcms.addAll(ausencias.keySet());

        Map<Gcm, Long> saldo = new LinkedHashMap<>();
        for (Gcm gcm : todosGcms) {
            long cob = coberturas.getOrDefault(gcm, 0L);
            long aus = ausencias.getOrDefault(gcm, 0L);
            saldo.put(gcm, cob - aus);
        }

        return saldo.entrySet().stream()
            .sorted(Map.Entry.<Gcm, Long>comparingByValue().reversed())
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (e1, e2) -> e1,
                LinkedHashMap::new
            ));
    }

    public List<EscalaOcorrencia> getAusenciasSemCobertura(Long escalaId) {
        Escala escala = escalaService.buscarPorId(escalaId).orElse(null);
        if (escala == null) return List.of();
        return ocorrenciaRepository.findAusenciasSemCobertura(escala);
    }

    // === Ocorrencias por dia (para visualizacao no calendario) ===

    public Map<LocalDate, List<EscalaOcorrencia>> getOcorrenciasPorDia(Long escalaId) {
        List<EscalaOcorrencia> ocorrencias = listarPorEscala(escalaId);
        return ocorrencias.stream()
            .collect(Collectors.groupingBy(EscalaOcorrencia::getData));
    }

    // === Anexos ===

    private String salvarAnexo(MultipartFile arquivo, Long escalaId, LocalDate data) throws IOException {
        String diretorio = uploadPath + "/ocorrencias/" + escalaId;
        Path path = Paths.get(diretorio);

        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }

        String extensao = "";
        String nomeOriginal = arquivo.getOriginalFilename();
        if (nomeOriginal != null && nomeOriginal.contains(".")) {
            extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf("."));
        }

        String nomeArquivo = data.toString() + "_" + System.currentTimeMillis() + extensao;
        Path arquivoPath = path.resolve(nomeArquivo);
        Files.copy(arquivo.getInputStream(), arquivoPath);

        return "ocorrencias/" + escalaId + "/" + nomeArquivo;
    }

    private void excluirAnexo(String caminho) {
        try {
            Path path = Paths.get(uploadPath, caminho);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            // Log error but don't throw
        }
    }

    // === Listas auxiliares ===

    public TipoOcorrencia[] getTiposDisponiveis() {
        return TipoOcorrencia.values();
    }
}
