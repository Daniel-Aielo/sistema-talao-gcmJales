package com.demo.MVPGCM.modules.corregedoria.service;
import com.demo.MVPGCM.modules.corregedoria.service.PADService;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.repository.PADRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.model.TipoAcaoAuditoria;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.corregedoria.model.*;
import com.demo.MVPGCM.modules.corregedoria.repository.PADAnexoRepository;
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
public class PADService {

    @Autowired
    private PADRepository padRepository;

    @Autowired
    private PADAnexoRepository anexoRepository;

    @Autowired
    private DepoimentoRepository depoimentoRepository;

    @Autowired
    private SindicanciaRepository sindicanciaRepository;

    @Autowired
    private DenunciaRepository denunciaRepository;

    @Autowired
    private GcmRepository gcmRepository;

    @Autowired
    private AuditoriaCorregedoriaService auditoriaService;

    // === LISTAGENS ===

    public List<PAD> listarTodos() {
        return padRepository.findAllWithRelations();
    }

    public List<PAD> listarPorStatus(StatusPAD status) {
        return padRepository.findByStatusWithRelations(status);
    }

    public List<PAD> listarEmAndamento() {
        return padRepository.findByStatusWithRelations(StatusPAD.EM_INSTRUCAO);
    }

    public Page<PAD> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return padRepository.findByStatusOrderByDataInstauracaoDesc(null, pageable);
    }

    public Page<PAD> listarComFiltros(StatusPAD status, Long gcmAcusadoId,
                                       Long gcmRelatorId, LocalDate dataInicio,
                                       LocalDate dataFim, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDate inicio = dataInicio != null ? dataInicio : LocalDate.of(2000, 1, 1);
        LocalDate fim = dataFim != null ? dataFim : LocalDate.now();
        String statusStr = status != null ? status.name() : null;
        return padRepository.findComFiltros(statusStr, gcmAcusadoId, gcmRelatorId, inicio, fim, pageable);
    }

    // === BUSCAS ===

    public Optional<PAD> buscarPorId(Long id) {
        return padRepository.findByIdWithRelations(id);
    }

    public Optional<PAD> buscarPorNumero(String numero) {
        return padRepository.findByNumero(numero);
    }

    public List<PAD> buscarPorGcmAcusado(Long gcmId) {
        return padRepository.findByGcmAcusadoIdOrderByDataInstauracaoDesc(gcmId);
    }

    public List<PAD> buscarPorGcmRelator(Long gcmId) {
        return padRepository.findByGcmRelatorIdOrderByDataInstauracaoDesc(gcmId);
    }

    public List<PAD> buscarGeral(String texto) {
        return padRepository.buscarGeral(texto);
    }

    // === OPERACOES ===

    @Transactional
    public PAD instaurar(PAD pad) {
        return instaurar(pad, null);
    }

    @Transactional
    public PAD instaurar(PAD pad, Usuario usuarioLogado) {
        // Gerar numero
        int ano = LocalDate.now().getYear();
        long sequencial = padRepository.countByAno(ano) + 1;
        pad.setNumero(PAD.gerarNumero(ano, (int) sequencial));

        // Definir datas
        pad.setDataInstauracao(LocalDate.now());
        pad.setPrazo(PAD.calcularPrazoInicial(pad.getDataInstauracao()));
        pad.setStatus(StatusPAD.INSTAURADO);
        pad.setProrrogado(false);

        PAD salvo = padRepository.save(pad);

        // Atualizar sindicancia se houver
        if (pad.getSindicancia() != null) {
            Sindicancia sindicancia = pad.getSindicancia();
            sindicancia.setStatus(StatusSindicancia.CONVERTIDA_PAD);
            sindicancia.setDataConclusao(LocalDate.now());
            sindicanciaRepository.save(sindicancia);
        }

        // Atualizar denuncia se houver
        if (pad.getDenuncia() != null) {
            Denuncia denuncia = pad.getDenuncia();
            denuncia.setStatus(StatusDenuncia.PAD_INSTAURADO);
            denunciaRepository.save(denuncia);
        }

        // Registrar auditoria
        auditoriaService.registrarInstauracaoPAD(salvo, usuarioLogado);

        return salvo;
    }

    @Transactional
    public PAD instaurarDeSindicancia(Long sindicanciaId, Long gcmRelatorId, String fatos) {
        Sindicancia sindicancia = sindicanciaRepository.findById(sindicanciaId)
                .orElseThrow(() -> new RuntimeException("Sindicancia nao encontrada"));

        if (!sindicancia.podeConverterPAD()) {
            throw new RuntimeException("Sindicancia nao pode ser convertida em PAD");
        }

        Gcm relator = gcmRepository.findById(gcmRelatorId)
                .orElseThrow(() -> new RuntimeException("GCM relator nao encontrado"));

        PAD pad = new PAD();
        pad.setSindicancia(sindicancia);
        pad.setDenuncia(sindicancia.getDenuncia());
        pad.setGcmAcusado(sindicancia.getGcmSindicado());
        pad.setGcmRelator(relator);
        pad.setFatos(fatos != null ? fatos : sindicancia.getFatos());
        pad.setEnquadramento(sindicancia.getEnquadramento());

        return instaurar(pad);
    }

    @Transactional
    public PAD atualizar(PAD pad) {
        PAD existente = padRepository.findById(pad.getId())
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        if (!existente.permiteEdicao()) {
            throw new RuntimeException("PAD nao pode ser editado neste status");
        }

        existente.setFatos(pad.getFatos());
        existente.setTransgressao(pad.getTransgressao());
        existente.setEnquadramento(pad.getEnquadramento());
        existente.setMembrosComissao(pad.getMembrosComissao());
        existente.setDefensor(pad.getDefensor());
        existente.setDefensorOab(pad.getDefensorOab());
        existente.setObservacoes(pad.getObservacoes());

        return padRepository.save(existente);
    }

    @Transactional
    public PAD iniciarInstrucao(Long id) {
        return iniciarInstrucao(id, null);
    }

    @Transactional
    public PAD iniciarInstrucao(Long id, Usuario usuarioLogado) {
        PAD pad = padRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        if (pad.getStatus() != StatusPAD.INSTAURADO) {
            throw new RuntimeException("PAD ja esta em instrucao ou finalizado");
        }

        String statusAnterior = pad.getStatus().name();
        pad.setStatus(StatusPAD.EM_INSTRUCAO);
        PAD salvo = padRepository.save(pad);

        // Registrar auditoria
        auditoriaService.registrarMudancaStatusPAD(salvo, statusAnterior,
                TipoAcaoAuditoria.INICIAR_INSTRUCAO, "Instrucao iniciada", usuarioLogado);

        return salvo;
    }

    @Transactional
    public PAD indiciar(Long id, String transgressao) {
        return indiciar(id, transgressao, null);
    }

    @Transactional
    public PAD indiciar(Long id, String transgressao, Usuario usuarioLogado) {
        PAD pad = padRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        if (!pad.podeIndiciar()) {
            throw new RuntimeException("PAD nao pode ser indiciado neste status");
        }

        String statusAnterior = pad.getStatus().name();
        pad.setTransgressao(transgressao);
        pad.setDataIndiciamento(LocalDate.now());
        pad.setPrazoDefesa(PAD.calcularPrazoDefesa(LocalDate.now()));
        pad.setStatus(StatusPAD.INDICIADO);

        PAD salvo = padRepository.save(pad);

        // Registrar auditoria
        auditoriaService.registrarMudancaStatusPAD(salvo, statusAnterior,
                TipoAcaoAuditoria.INDICIAR, "Transgressao: " + transgressao, usuarioLogado);

        return salvo;
    }

    @Transactional
    public PAD registrarDefesa(Long id, String defesa) {
        return registrarDefesa(id, defesa, null);
    }

    @Transactional
    public PAD registrarDefesa(Long id, String defesa, Usuario usuarioLogado) {
        PAD pad = padRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        if (!pad.podeRecusarDefesa()) {
            throw new RuntimeException("PAD nao esta em fase de defesa");
        }

        String statusAnterior = pad.getStatus().name();
        pad.setDefesaEscrita(defesa);
        pad.setDataDefesa(LocalDate.now());
        pad.setStatus(StatusPAD.EM_DEFESA);

        PAD salvo = padRepository.save(pad);

        // Registrar auditoria
        auditoriaService.registrarMudancaStatusPAD(salvo, statusAnterior,
                TipoAcaoAuditoria.REGISTRAR_DEFESA, "Defesa registrada", usuarioLogado);

        return salvo;
    }

    @Transactional
    public PAD enviarParaJulgamento(Long id, String relatorio) {
        return enviarParaJulgamento(id, relatorio, null);
    }

    @Transactional
    public PAD enviarParaJulgamento(Long id, String relatorio, Usuario usuarioLogado) {
        PAD pad = padRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        if (!pad.podeJulgar()) {
            throw new RuntimeException("PAD nao pode ir para julgamento neste status");
        }

        String statusAnterior = pad.getStatus().name();
        pad.setRelatorioFinal(relatorio);
        pad.setStatus(StatusPAD.EM_JULGAMENTO);

        PAD salvo = padRepository.save(pad);

        // Registrar auditoria
        auditoriaService.registrarMudancaStatusPAD(salvo, statusAnterior,
                TipoAcaoAuditoria.ENVIAR_JULGAMENTO, "Enviado para julgamento", usuarioLogado);

        return salvo;
    }

    @Transactional
    public PAD prorrogar(Long id, String motivo) {
        return prorrogar(id, motivo, null);
    }

    @Transactional
    public PAD prorrogar(Long id, String motivo, Usuario usuarioLogado) {
        PAD pad = padRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        if (!pad.podeProrrogar()) {
            throw new RuntimeException("PAD nao pode ser prorrogado");
        }

        String statusAnterior = pad.getStatus().name();
        pad.setProrrogado(true);
        pad.setDataProrrogacao(LocalDate.now());
        pad.setMotivoProrrogacao(motivo);
        pad.setPrazo(pad.getPrazo().plusDays(60));

        PAD salvo = padRepository.save(pad);

        // Registrar auditoria
        auditoriaService.registrarMudancaStatusPAD(salvo, statusAnterior,
                TipoAcaoAuditoria.PRORROGAR_PAD,
                "Motivo: " + motivo + ", Novo prazo: " + pad.getPrazo(), usuarioLogado);

        return salvo;
    }

    @Transactional
    public PAD julgar(Long id, String fundamentacao, String decisao, StatusPAD resultado) {
        return julgar(id, fundamentacao, decisao, resultado, null);
    }

    @Transactional
    public PAD julgar(Long id, String fundamentacao, String decisao, StatusPAD resultado, Usuario usuarioLogado) {
        PAD pad = padRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        String statusAnterior = pad.getStatus().name();
        pad.setFundamentacao(fundamentacao);
        pad.setDecisao(decisao);
        pad.setDataJulgamento(LocalDate.now());
        pad.setDataConclusao(LocalDate.now());
        pad.setStatus(resultado);

        PAD salvo = padRepository.save(pad);

        // Registrar auditoria
        auditoriaService.registrarJulgamentoPAD(salvo, statusAnterior, usuarioLogado);

        return salvo;
    }

    @Transactional
    public PAD absolver(Long id, String fundamentacao) {
        return absolver(id, fundamentacao, null);
    }

    @Transactional
    public PAD absolver(Long id, String fundamentacao, Usuario usuarioLogado) {
        return julgar(id, fundamentacao, "Absolvido", StatusPAD.ABSOLVIDO, usuarioLogado);
    }

    @Transactional
    public PAD arquivar(Long id, String fundamentacao) {
        return arquivar(id, fundamentacao, null);
    }

    @Transactional
    public PAD arquivar(Long id, String fundamentacao, Usuario usuarioLogado) {
        return julgar(id, fundamentacao, "Arquivado", StatusPAD.ARQUIVADO, usuarioLogado);
    }

    @Transactional
    public void excluir(Long id) {
        PAD pad = padRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        if (!pad.permiteEdicao()) {
            throw new RuntimeException("PAD nao pode ser excluido neste status");
        }

        if (pad.temPenalidade()) {
            throw new RuntimeException("PAD possui penalidade vinculada");
        }

        depoimentoRepository.deleteByPadId(id);
        anexoRepository.deleteByPadId(id);
        padRepository.delete(pad);
    }

    // === DEPOIMENTOS ===

    @Transactional
    public Depoimento adicionarDepoimento(Long padId, Depoimento depoimento) {
        PAD pad = padRepository.findById(padId)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        depoimento.setPad(pad);
        return depoimentoRepository.save(depoimento);
    }

    public List<Depoimento> listarDepoimentos(Long padId) {
        return depoimentoRepository.findByPadWithRelations(padId);
    }

    @Transactional
    public void removerDepoimento(Long depoimentoId) {
        depoimentoRepository.deleteById(depoimentoId);
    }

    // === ANEXOS ===

    @Transactional
    public PADAnexo adicionarAnexo(Long padId, MultipartFile arquivo,
                                    String descricao, TipoAnexoProcesso tipo) throws IOException {
        PAD pad = padRepository.findById(padId)
                .orElseThrow(() -> new RuntimeException("PAD nao encontrado"));

        PADAnexo anexo = new PADAnexo();
        anexo.setPad(pad);
        anexo.setNomeArquivo(arquivo.getOriginalFilename());
        anexo.setTipoArquivo(arquivo.getContentType());
        anexo.setTamanho(arquivo.getSize());
        anexo.setDados(arquivo.getBytes());
        anexo.setDescricao(descricao);
        anexo.setTipoAnexo(tipo);

        return anexoRepository.save(anexo);
    }

    public List<PADAnexo> listarAnexos(Long padId) {
        return anexoRepository.findByPadIdOrderByCreatedAtDesc(padId);
    }

    public Optional<PADAnexo> buscarAnexo(Long anexoId) {
        return anexoRepository.findById(anexoId);
    }

    @Transactional
    public void removerAnexo(Long anexoId) {
        anexoRepository.deleteById(anexoId);
    }

    // === ESTATISTICAS ===

    public long contarPorStatus(StatusPAD status) {
        return padRepository.countByStatus(status);
    }

    public long contarEmAndamento() {
        return padRepository.countEmAndamento();
    }

    public long contarTotal() {
        return padRepository.count();
    }

    public Double mediaTempoConclusa() {
        return padRepository.calcularMediaDiasConclusao();
    }

    public double taxaCondenacao(LocalDate inicio) {
        long condenados = padRepository.countCondenados(inicio);
        long finalizados = padRepository.countFinalizados(inicio);
        return finalizados > 0 ? (double) condenados / finalizados * 100 : 0;
    }

    // === ALERTAS ===

    public List<PAD> listarComPrazoVencido() {
        return padRepository.findComPrazoVencido(LocalDate.now());
    }

    public List<PAD> listarComPrazoProximoVencer() {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(10);
        return padRepository.findComPrazoProximoVencer(hoje, limite);
    }

    public List<PAD> listarComPrazoDefesaVencido() {
        return padRepository.findComPrazoDefesaVencido(LocalDate.now());
    }

    public long contarAlertas() {
        return listarComPrazoVencido().size() +
               listarComPrazoProximoVencer().size() +
               listarComPrazoDefesaVencido().size();
    }
}
