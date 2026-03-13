package com.demo.MVPGCM.modules.corregedoria.service;
import com.demo.MVPGCM.modules.corregedoria.service.DenunciaService;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.corregedoria.model.*;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaAnexoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DenunciaService {

    @Autowired
    private DenunciaRepository denunciaRepository;

    @Autowired
    private DenunciaAnexoRepository anexoRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private AuditoriaCorregedoriaService auditoriaService;

    // === LISTAGENS ===

    public List<Denuncia> listarTodas() {
        return denunciaRepository.findAllWithRelations();
    }

    public List<Denuncia> listarPorStatus(StatusDenuncia status) {
        return denunciaRepository.findByStatusWithRelations(status);
    }

    public List<Denuncia> listarPendentes() {
        return denunciaRepository.findByStatusWithRelations(StatusDenuncia.RECEBIDA);
    }

    public List<Denuncia> listarEmAnalise() {
        return denunciaRepository.findByStatusWithRelations(StatusDenuncia.EM_ANALISE);
    }

    public Page<Denuncia> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return denunciaRepository.findByStatusOrderByDataRecebimentoDesc(null, pageable);
    }

    public Page<Denuncia> listarComFiltros(StatusDenuncia status, TipoDenuncia tipo,
                                           Long gcmId, LocalDate dataInicio, LocalDate dataFim,
                                           int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime fim = dataFim != null ? dataFim.atTime(LocalTime.MAX) : LocalDateTime.now();
        String statusStr = status != null ? status.name() : null;
        String tipoStr = tipo != null ? tipo.name() : null;
        return denunciaRepository.findComFiltros(statusStr, tipoStr, gcmId, inicio, fim, pageable);
    }

    // === BUSCAS ===

    public Optional<Denuncia> buscarPorId(Long id) {
        return denunciaRepository.findByIdWithRelations(id);
    }

    public Optional<Denuncia> buscarPorProtocolo(String protocolo) {
        return denunciaRepository.findByProtocolo(protocolo);
    }

    public List<Denuncia> buscarPorGcm(Long gcmId) {
        return denunciaRepository.findByGcmDenunciadoIdOrderByDataRecebimentoDesc(gcmId);
    }

    public List<Denuncia> buscarGeral(String texto) {
        return denunciaRepository.buscarGeral(texto);
    }

    // === OPERACOES ===

    @Transactional
    public Denuncia registrar(Denuncia denuncia) {
        return registrar(denuncia, null);
    }

    @Transactional
    public Denuncia registrar(Denuncia denuncia, Usuario usuarioLogado) {
        // Gerar protocolo
        denuncia.setProtocolo(gerarProtocolo());
        denuncia.setDataRecebimento(LocalDateTime.now());
        denuncia.setStatus(StatusDenuncia.RECEBIDA);

        Denuncia salva = denunciaRepository.save(denuncia);

        // Registrar auditoria
        auditoriaService.registrarCriacaoDenuncia(salva, usuarioLogado);

        return salva;
    }

    @Transactional
    public Denuncia atualizar(Denuncia denuncia) {
        Denuncia existente = denunciaRepository.findById(denuncia.getId())
                .orElseThrow(() -> new RuntimeException("Denuncia nao encontrada"));

        if (!existente.permiteEdicao()) {
            throw new RuntimeException("Denuncia nao pode ser editada neste status");
        }

        existente.setTipo(denuncia.getTipo());
        existente.setDescricao(denuncia.getDescricao());
        existente.setDataFatos(denuncia.getDataFatos());
        existente.setLocalFatos(denuncia.getLocalFatos());
        existente.setDenuncianteNome(denuncia.getDenuncianteNome());
        existente.setDenuncianteCpf(denuncia.getDenuncianteCpf());
        existente.setDenuncianteTelefone(denuncia.getDenuncianteTelefone());
        existente.setDenuncianteEmail(denuncia.getDenuncianteEmail());
        existente.setDenuncianteEndereco(denuncia.getDenuncianteEndereco());
        existente.setObservacoes(denuncia.getObservacoes());

        return denunciaRepository.save(existente);
    }

    @Transactional
    public Denuncia iniciarAnalise(Long id, Usuario usuario) {
        Denuncia denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Denuncia nao encontrada"));

        if (denuncia.getStatus() != StatusDenuncia.RECEBIDA) {
            throw new RuntimeException("Apenas denuncias recebidas podem ser analisadas");
        }

        denuncia.setStatus(StatusDenuncia.EM_ANALISE);
        Denuncia salva = denunciaRepository.save(denuncia);

        // Registrar auditoria
        auditoriaService.registrarInicioAnaliseDenuncia(salva, usuario);

        return salva;
    }

    @Transactional
    public Denuncia emitirParecer(Long id, String parecer, StatusDenuncia novoStatus, Usuario usuario) {
        Denuncia denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Denuncia nao encontrada"));

        if (denuncia.getStatus() != StatusDenuncia.EM_ANALISE) {
            throw new RuntimeException("Apenas denuncias em analise podem receber parecer");
        }

        String statusAnterior = denuncia.getStatus().name();

        denuncia.setParecerAdmissibilidade(parecer);
        denuncia.setDataParecer(LocalDateTime.now());
        denuncia.setUsuarioParecer(usuario);
        denuncia.setStatus(novoStatus);

        if (novoStatus == StatusDenuncia.ARQUIVADA || novoStatus == StatusDenuncia.IMPROCEDENTE) {
            denuncia.setMotivoArquivamento(parecer);
            denuncia.setDataArquivamento(LocalDateTime.now());
        }

        Denuncia salva = denunciaRepository.save(denuncia);

        // Registrar auditoria
        auditoriaService.registrarParecerDenuncia(salva, statusAnterior, usuario);

        return salva;
    }

    @Transactional
    public Denuncia arquivar(Long id, String motivo, Usuario usuario) {
        return emitirParecer(id, motivo, StatusDenuncia.ARQUIVADA, usuario);
    }

    @Transactional
    public Denuncia marcarImprocedente(Long id, String motivo, Usuario usuario) {
        return emitirParecer(id, motivo, StatusDenuncia.IMPROCEDENTE, usuario);
    }

    @Transactional
    public Denuncia marcarSindicanciaInstaurada(Long id) {
        Denuncia denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Denuncia nao encontrada"));

        denuncia.setStatus(StatusDenuncia.SINDICANCIA_INSTAURADA);
        return denunciaRepository.save(denuncia);
    }

    @Transactional
    public Denuncia marcarPADInstaurado(Long id) {
        Denuncia denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Denuncia nao encontrada"));

        denuncia.setStatus(StatusDenuncia.PAD_INSTAURADO);
        return denunciaRepository.save(denuncia);
    }

    @Transactional
    public void excluir(Long id) {
        Denuncia denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Denuncia nao encontrada"));

        if (!denuncia.permiteEdicao()) {
            throw new RuntimeException("Denuncia nao pode ser excluida neste status");
        }

        if (denuncia.temSindicancia() || denuncia.temPAD()) {
            throw new RuntimeException("Denuncia possui processos vinculados");
        }

        anexoRepository.deleteByDenunciaId(id);
        denunciaRepository.delete(denuncia);
    }

    // === ANEXOS ===

    @Transactional
    public DenunciaAnexo adicionarAnexo(Long denunciaId, MultipartFile arquivo, String descricao) throws IOException {
        Denuncia denuncia = denunciaRepository.findById(denunciaId)
                .orElseThrow(() -> new RuntimeException("Denuncia nao encontrada"));

        DenunciaAnexo anexo = new DenunciaAnexo();
        anexo.setDenuncia(denuncia);
        anexo.setNomeArquivo(arquivo.getOriginalFilename());
        anexo.setTipoArquivo(arquivo.getContentType());
        anexo.setTamanho(arquivo.getSize());
        anexo.setDados(arquivo.getBytes());
        anexo.setDescricao(descricao);

        return anexoRepository.save(anexo);
    }

    public List<DenunciaAnexo> listarAnexos(Long denunciaId) {
        return anexoRepository.findByDenunciaIdOrderByCreatedAtDesc(denunciaId);
    }

    public Optional<DenunciaAnexo> buscarAnexo(Long anexoId) {
        return anexoRepository.findById(anexoId);
    }

    @Transactional
    public void removerAnexo(Long anexoId) {
        anexoRepository.deleteById(anexoId);
    }

    // === ESTATISTICAS ===

    public long contarPorStatus(StatusDenuncia status) {
        return denunciaRepository.countByStatus(status);
    }

    public long contarPendentes() {
        return denunciaRepository.countByStatus(StatusDenuncia.RECEBIDA);
    }

    public long contarEmAnalise() {
        return denunciaRepository.countByStatus(StatusDenuncia.EM_ANALISE);
    }

    public long contarTotal() {
        return denunciaRepository.count();
    }

    public long contarNoMes() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return denunciaRepository.countByDataRecebimentoAfter(inicioMes);
    }

    public List<Object[]> estatisticasPorTipo(LocalDateTime inicio) {
        return denunciaRepository.countByTipoAfter(inicio);
    }

    public List<Object[]> estatisticasPorStatus(LocalDateTime inicio) {
        return denunciaRepository.countByStatusAfter(inicio);
    }

    // === ALERTAS ===

    public List<Denuncia> listarPendentesAntigas(int dias) {
        LocalDateTime limite = LocalDateTime.now().minusDays(dias);
        return denunciaRepository.findPendentesAntigas(limite);
    }

    public List<Denuncia> listarEmAnaliseAntigas(int dias) {
        LocalDateTime limite = LocalDateTime.now().minusDays(dias);
        return denunciaRepository.findEmAnaliseAntigas(limite);
    }

    // === UTILITARIOS ===

    private String gerarProtocolo() {
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(LocalTime.MAX);

        long sequencial = denunciaRepository.countByDataRecebimentoBetween(inicioDia, fimDia) + 1;
        return Denuncia.gerarProtocolo((int) sequencial);
    }
}
