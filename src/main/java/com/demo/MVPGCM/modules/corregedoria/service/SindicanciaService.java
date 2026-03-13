package com.demo.MVPGCM.modules.corregedoria.service;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.service.SindicanciaService;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaRepository;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.corregedoria.model.*;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaAnexoRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.DepoimentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SindicanciaService {

    @Autowired
    private SindicanciaRepository sindicanciaRepository;

    @Autowired
    private SindicanciaAnexoRepository anexoRepository;

    @Autowired
    private DepoimentoRepository depoimentoRepository;

    @Autowired
    private DenunciaRepository denunciaRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private AuditoriaCorregedoriaService auditoriaService;

    // === LISTAGENS ===

    public List<Sindicancia> listarTodas() {
        return sindicanciaRepository.findAllWithRelations();
    }

    public List<Sindicancia> listarPorStatus(StatusSindicancia status) {
        return sindicanciaRepository.findByStatusWithRelations(status);
    }

    public List<Sindicancia> listarEmAndamento() {
        return sindicanciaRepository.findByStatusWithRelations(StatusSindicancia.EM_ANDAMENTO);
    }

    public Page<Sindicancia> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return sindicanciaRepository.findByStatusOrderByDataAberturaDesc(null, pageable);
    }

    public Page<Sindicancia> listarComFiltros(StatusSindicancia status, Long gcmSindicadoId,
                                               Long gcmSindicanteId, LocalDate dataInicio,
                                               LocalDate dataFim, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDate inicio = dataInicio != null ? dataInicio : LocalDate.of(2000, 1, 1);
        LocalDate fim = dataFim != null ? dataFim : LocalDate.now();
        String statusStr = status != null ? status.name() : null;
        return sindicanciaRepository.findComFiltros(statusStr, gcmSindicadoId, gcmSindicanteId, inicio, fim, pageable);
    }

    // === BUSCAS ===

    public Optional<Sindicancia> buscarPorId(Long id) {
        return sindicanciaRepository.findByIdWithRelations(id);
    }

    public Optional<Sindicancia> buscarPorNumero(String numero) {
        return sindicanciaRepository.findByNumero(numero);
    }

    public List<Sindicancia> buscarPorGcmSindicado(Long gcmId) {
        return sindicanciaRepository.findByGcmSindicadoIdOrderByDataAberturaDesc(gcmId);
    }

    public List<Sindicancia> buscarPorGcmSindicante(Long gcmId) {
        return sindicanciaRepository.findByGcmSindicanteIdOrderByDataAberturaDesc(gcmId);
    }

    public List<Sindicancia> buscarGeral(String texto) {
        return sindicanciaRepository.buscarGeral(texto);
    }

    // === OPERACOES ===

    @Transactional
    public Sindicancia instaurar(Sindicancia sindicancia) {
        return instaurar(sindicancia, null);
    }

    @Transactional
    public Sindicancia instaurar(Sindicancia sindicancia, Usuario usuarioLogado) {
        // Gerar numero
        int ano = LocalDate.now().getYear();
        long sequencial = sindicanciaRepository.countByAno(ano) + 1;
        sindicancia.setNumero(Sindicancia.gerarNumero(ano, (int) sequencial));

        // Definir datas
        sindicancia.setDataAbertura(LocalDate.now());
        sindicancia.setPrazo(Sindicancia.calcularPrazoInicial(sindicancia.getDataAbertura()));
        sindicancia.setStatus(StatusSindicancia.EM_ANDAMENTO);
        sindicancia.setProrrogada(false);

        Sindicancia salva = sindicanciaRepository.save(sindicancia);

        // Atualizar denuncia se houver
        if (sindicancia.getDenuncia() != null) {
            Denuncia denuncia = sindicancia.getDenuncia();
            denuncia.setStatus(StatusDenuncia.SINDICANCIA_INSTAURADA);
            denunciaRepository.save(denuncia);
        }

        // Registrar auditoria
        auditoriaService.registrarInstauracaoSindicancia(salva, usuarioLogado);

        return salva;
    }

    @Transactional
    public Sindicancia instaurarDeDenuncia(Long denunciaId, Long gcmSindicanteId, String fatos) {
        Denuncia denuncia = denunciaRepository.findById(denunciaId)
                .orElseThrow(() -> new RuntimeException("Denuncia nao encontrada"));

        if (!denuncia.podeInstaurarSindicancia()) {
            throw new RuntimeException("Denuncia nao pode gerar sindicancia neste status");
        }

        Gcm sindicante = gcmRepository.findById(gcmSindicanteId)
                .orElseThrow(() -> new RuntimeException("GCM sindicante nao encontrado"));

        Sindicancia sindicancia = new Sindicancia();
        sindicancia.setDenuncia(denuncia);
        sindicancia.setGcmSindicado(denuncia.getGcmDenunciado());
        sindicancia.setGcmSindicante(sindicante);
        sindicancia.setFatos(fatos != null ? fatos : denuncia.getDescricao());

        return instaurar(sindicancia);
    }

    @Transactional
    public Sindicancia atualizar(Sindicancia sindicancia) {
        Sindicancia existente = sindicanciaRepository.findById(sindicancia.getId())
                .orElseThrow(() -> new RuntimeException("Sindicancia nao encontrada"));

        if (!existente.permiteEdicao()) {
            throw new RuntimeException("Sindicancia nao pode ser editada neste status");
        }

        existente.setFatos(sindicancia.getFatos());
        existente.setEnquadramento(sindicancia.getEnquadramento());
        existente.setObservacoes(sindicancia.getObservacoes());

        return sindicanciaRepository.save(existente);
    }

    @Transactional
    public Sindicancia prorrogar(Long id, String motivo) {
        return prorrogar(id, motivo, null);
    }

    @Transactional
    public Sindicancia prorrogar(Long id, String motivo, Usuario usuarioLogado) {
        Sindicancia sindicancia = sindicanciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sindicancia nao encontrada"));

        if (!sindicancia.podeProrrogar()) {
            throw new RuntimeException("Sindicancia nao pode ser prorrogada");
        }

        sindicancia.setProrrogada(true);
        sindicancia.setDataProrrogacao(LocalDate.now());
        sindicancia.setMotivoProrrogacao(motivo);
        sindicancia.setPrazo(sindicancia.calcularNovoPrazo());
        sindicancia.setStatus(StatusSindicancia.PRORROGADA);

        Sindicancia salva = sindicanciaRepository.save(sindicancia);

        // Registrar auditoria
        auditoriaService.registrarProrrogacaoSindicancia(salva, usuarioLogado);

        return salva;
    }

    @Transactional
    public Sindicancia concluir(Long id, String conclusao, String recomendacao, StatusSindicancia resultado) {
        return concluir(id, conclusao, recomendacao, resultado, null);
    }

    @Transactional
    public Sindicancia concluir(Long id, String conclusao, String recomendacao, StatusSindicancia resultado,
                                 Usuario usuarioLogado) {
        Sindicancia sindicancia = sindicanciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sindicancia nao encontrada"));

        if (!sindicancia.podeConcluir()) {
            throw new RuntimeException("Sindicancia nao pode ser concluida neste status");
        }

        String statusAnterior = sindicancia.getStatus().name();

        sindicancia.setConclusao(conclusao);
        sindicancia.setRecomendacao(recomendacao);
        sindicancia.setDataConclusao(LocalDate.now());
        sindicancia.setStatus(resultado);

        Sindicancia salva = sindicanciaRepository.save(sindicancia);

        // Registrar auditoria
        auditoriaService.registrarConclusaoSindicancia(salva, statusAnterior, usuarioLogado);

        return salva;
    }

    @Transactional
    public Sindicancia arquivar(Long id, String conclusao) {
        return concluir(id, conclusao, null, StatusSindicancia.ARQUIVADA);
    }

    @Transactional
    public void excluir(Long id) {
        Sindicancia sindicancia = sindicanciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sindicancia nao encontrada"));

        if (!sindicancia.permiteEdicao()) {
            throw new RuntimeException("Sindicancia nao pode ser excluida neste status");
        }

        if (sindicancia.temPAD() || sindicancia.temPenalidade()) {
            throw new RuntimeException("Sindicancia possui processos vinculados");
        }

        depoimentoRepository.deleteBySindicanciaId(id);
        anexoRepository.deleteBySindicanciaId(id);
        sindicanciaRepository.delete(sindicancia);
    }

    // === DEPOIMENTOS ===

    @Transactional
    public Depoimento adicionarDepoimento(Long sindicanciaId, Depoimento depoimento) {
        Sindicancia sindicancia = sindicanciaRepository.findById(sindicanciaId)
                .orElseThrow(() -> new RuntimeException("Sindicancia nao encontrada"));

        depoimento.setSindicancia(sindicancia);
        return depoimentoRepository.save(depoimento);
    }

    public List<Depoimento> listarDepoimentos(Long sindicanciaId) {
        return depoimentoRepository.findBySindicanciaWithRelations(sindicanciaId);
    }

    @Transactional
    public void removerDepoimento(Long depoimentoId) {
        depoimentoRepository.deleteById(depoimentoId);
    }

    // === ANEXOS ===

    @Transactional
    public SindicanciaAnexo adicionarAnexo(Long sindicanciaId, MultipartFile arquivo,
                                            String descricao, TipoAnexoProcesso tipo) throws IOException {
        Sindicancia sindicancia = sindicanciaRepository.findById(sindicanciaId)
                .orElseThrow(() -> new RuntimeException("Sindicancia nao encontrada"));

        SindicanciaAnexo anexo = new SindicanciaAnexo();
        anexo.setSindicancia(sindicancia);
        anexo.setNomeArquivo(arquivo.getOriginalFilename());
        anexo.setTipoArquivo(arquivo.getContentType());
        anexo.setTamanho(arquivo.getSize());
        anexo.setDados(arquivo.getBytes());
        anexo.setDescricao(descricao);
        anexo.setTipoAnexo(tipo);

        return anexoRepository.save(anexo);
    }

    public List<SindicanciaAnexo> listarAnexos(Long sindicanciaId) {
        return anexoRepository.findBySindicanciaIdOrderByCreatedAtDesc(sindicanciaId);
    }

    public Optional<SindicanciaAnexo> buscarAnexo(Long anexoId) {
        return anexoRepository.findById(anexoId);
    }

    @Transactional
    public void removerAnexo(Long anexoId) {
        anexoRepository.deleteById(anexoId);
    }

    // === ESTATISTICAS ===

    public long contarPorStatus(StatusSindicancia status) {
        return sindicanciaRepository.countByStatus(status);
    }

    public long contarEmAndamento() {
        return sindicanciaRepository.countEmAndamento();
    }

    public long contarTotal() {
        return sindicanciaRepository.count();
    }

    public Double mediaTempoConclusa() {
        return sindicanciaRepository.calcularMediaDiasConclusao();
    }

    // === ALERTAS ===

    public List<Sindicancia> listarComPrazoVencido() {
        return sindicanciaRepository.findComPrazoVencido(LocalDate.now());
    }

    public List<Sindicancia> listarComPrazoProximoVencer() {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(5);
        return sindicanciaRepository.findComPrazoProximoVencer(hoje, limite);
    }

    public long contarAlertas() {
        return listarComPrazoVencido().size() + listarComPrazoProximoVencer().size();
    }
}
