package com.demo.MVPGCM.modules.corregedoria.service;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.model.TipoAcaoAuditoria;
import com.demo.MVPGCM.model.TipoEntidadeAuditoria;
import com.demo.MVPGCM.model.Usuario;

import com.demo.MVPGCM.modules.corregedoria.model.*;
import com.demo.MVPGCM.modules.corregedoria.repository.AuditoriaCorregedoriaRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service para gerenciamento de auditoria do modulo Corregedoria.
 * Registra todas as acoes realizadas nos processos disciplinares.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditoriaCorregedoriaService {

    private final AuditoriaCorregedoriaRepository auditoriaRepository;
    private final ObjectMapper objectMapper;

    // === REGISTRO DE AUDITORIA ===

    /**
     * Registra uma acao de auditoria de forma sincrona.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditoriaCorregedoria registrar(AuditoriaCorregedoria auditoria) {
        preencherContexto(auditoria);
        return auditoriaRepository.save(auditoria);
    }

    /**
     * Registra uma acao de auditoria de forma assincrona (nao bloqueia a operacao principal).
     */
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAsync(AuditoriaCorregedoria auditoria) {
        try {
            preencherContexto(auditoria);
            auditoriaRepository.save(auditoria);
        } catch (Exception e) {
            log.error("Erro ao registrar auditoria async: {}", e.getMessage(), e);
        }
    }

    // === METODOS CONVENIENTES PARA DENUNCIA ===

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarCriacaoDenuncia(Denuncia denuncia, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.DENUNCIA)
                .entidadeId(denuncia.getId())
                .entidadeIdentificador(denuncia.getProtocolo())
                .tipoAcao(TipoAcaoAuditoria.REGISTRAR_DENUNCIA)
                .descricao("Denuncia registrada: " + denuncia.getProtocolo())
                .valoresNovos(toJson(mapDenuncia(denuncia)))
                .gcmRelacionado(denuncia.getGcmDenunciado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarInicioAnaliseDenuncia(Denuncia denuncia, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.DENUNCIA)
                .entidadeId(denuncia.getId())
                .entidadeIdentificador(denuncia.getProtocolo())
                .tipoAcao(TipoAcaoAuditoria.INICIAR_ANALISE)
                .descricao("Analise iniciada para denuncia " + denuncia.getProtocolo())
                .statusAnterior(StatusDenuncia.RECEBIDA.name())
                .statusNovo(StatusDenuncia.EM_ANALISE.name())
                .gcmRelacionado(denuncia.getGcmDenunciado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarParecerDenuncia(Denuncia denuncia, String statusAnterior, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.DENUNCIA)
                .entidadeId(denuncia.getId())
                .entidadeIdentificador(denuncia.getProtocolo())
                .tipoAcao(TipoAcaoAuditoria.EMITIR_PARECER)
                .descricao("Parecer emitido para denuncia " + denuncia.getProtocolo())
                .detalhes(denuncia.getParecerAdmissibilidade())
                .statusAnterior(statusAnterior)
                .statusNovo(denuncia.getStatus().name())
                .gcmRelacionado(denuncia.getGcmDenunciado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAtualizacaoDenuncia(Denuncia denuncia, Map<String, Object> valoresAnteriores,
                                              List<String> camposAlterados, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.DENUNCIA)
                .entidadeId(denuncia.getId())
                .entidadeIdentificador(denuncia.getProtocolo())
                .tipoAcao(TipoAcaoAuditoria.ATUALIZAR)
                .descricao("Denuncia atualizada: " + denuncia.getProtocolo())
                .valoresAnteriores(toJson(valoresAnteriores))
                .valoresNovos(toJson(mapDenuncia(denuncia)))
                .camposAlterados(String.join(", ", camposAlterados))
                .gcmRelacionado(denuncia.getGcmDenunciado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    // === METODOS CONVENIENTES PARA SINDICANCIA ===

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarInstauracaoSindicancia(Sindicancia sindicancia, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.SINDICANCIA)
                .entidadeId(sindicancia.getId())
                .entidadeIdentificador(sindicancia.getNumero())
                .tipoAcao(TipoAcaoAuditoria.INSTAURAR_SINDICANCIA)
                .descricao("Sindicancia instaurada: " + sindicancia.getNumero())
                .detalhes("Sindicado: " + sindicancia.getGcmSindicado().getNome() +
                         ", Sindicante: " + sindicancia.getGcmSindicante().getNome())
                .valoresNovos(toJson(mapSindicancia(sindicancia)))
                .gcmRelacionado(sindicancia.getGcmSindicado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarProrrogacaoSindicancia(Sindicancia sindicancia, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.SINDICANCIA)
                .entidadeId(sindicancia.getId())
                .entidadeIdentificador(sindicancia.getNumero())
                .tipoAcao(TipoAcaoAuditoria.PRORROGAR_SINDICANCIA)
                .descricao("Sindicancia prorrogada: " + sindicancia.getNumero())
                .detalhes("Motivo: " + sindicancia.getMotivoProrrogacao() +
                         ", Novo prazo: " + sindicancia.getPrazo())
                .statusAnterior(StatusSindicancia.EM_ANDAMENTO.name())
                .statusNovo(StatusSindicancia.PRORROGADA.name())
                .gcmRelacionado(sindicancia.getGcmSindicado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarConclusaoSindicancia(Sindicancia sindicancia, String statusAnterior, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.SINDICANCIA)
                .entidadeId(sindicancia.getId())
                .entidadeIdentificador(sindicancia.getNumero())
                .tipoAcao(TipoAcaoAuditoria.CONCLUIR_SINDICANCIA)
                .descricao("Sindicancia concluida: " + sindicancia.getNumero())
                .detalhes("Conclusao: " + sindicancia.getConclusao())
                .statusAnterior(statusAnterior)
                .statusNovo(sindicancia.getStatus().name())
                .gcmRelacionado(sindicancia.getGcmSindicado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    // === METODOS CONVENIENTES PARA PAD ===

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarInstauracaoPAD(PAD pad, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.PAD)
                .entidadeId(pad.getId())
                .entidadeIdentificador(pad.getNumero())
                .tipoAcao(TipoAcaoAuditoria.INSTAURAR_PAD)
                .descricao("PAD instaurado: " + pad.getNumero())
                .detalhes("Acusado: " + pad.getGcmAcusado().getNome() +
                         ", Relator: " + pad.getGcmRelator().getNome())
                .valoresNovos(toJson(mapPAD(pad)))
                .gcmRelacionado(pad.getGcmAcusado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarMudancaStatusPAD(PAD pad, String statusAnterior, TipoAcaoAuditoria tipoAcao,
                                           String detalhes, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.PAD)
                .entidadeId(pad.getId())
                .entidadeIdentificador(pad.getNumero())
                .tipoAcao(tipoAcao)
                .descricao(tipoAcao.getDescricao() + ": " + pad.getNumero())
                .detalhes(detalhes)
                .statusAnterior(statusAnterior)
                .statusNovo(pad.getStatus().name())
                .gcmRelacionado(pad.getGcmAcusado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarJulgamentoPAD(PAD pad, String statusAnterior, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.PAD)
                .entidadeId(pad.getId())
                .entidadeIdentificador(pad.getNumero())
                .tipoAcao(TipoAcaoAuditoria.JULGAR_PAD)
                .descricao("PAD julgado: " + pad.getNumero() + " - " + pad.getStatus().getDescricao())
                .detalhes("Decisao: " + pad.getDecisao() + "\nFundamentacao: " + pad.getFundamentacao())
                .statusAnterior(statusAnterior)
                .statusNovo(pad.getStatus().name())
                .gcmRelacionado(pad.getGcmAcusado())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    // === METODOS CONVENIENTES PARA PENALIDADE ===

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAplicacaoPenalidade(Penalidade penalidade, Usuario usuario) {
        String detalhes = "Tipo: " + penalidade.getTipo().getDescricao();
        if (penalidade.getDiasSuspensao() != null) {
            detalhes += ", Dias: " + penalidade.getDiasSuspensao();
        }
        detalhes += "\nOrigem: " + penalidade.getOrigem();

        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.PENALIDADE)
                .entidadeId(penalidade.getId())
                .entidadeIdentificador(penalidade.getTipo().getDescricao())
                .tipoAcao(TipoAcaoAuditoria.APLICAR_PENALIDADE)
                .descricao("Penalidade aplicada: " + penalidade.getTipo().getDescricao() +
                          " - " + penalidade.getGcm().getNome())
                .detalhes(detalhes)
                .valoresNovos(toJson(mapPenalidade(penalidade)))
                .gcmRelacionado(penalidade.getGcm())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarCumprimentoPenalidade(Penalidade penalidade, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.PENALIDADE)
                .entidadeId(penalidade.getId())
                .entidadeIdentificador(penalidade.getTipo().getDescricao())
                .tipoAcao(TipoAcaoAuditoria.MARCAR_CUMPRIDA)
                .descricao("Penalidade marcada como cumprida: " + penalidade.getTipo().getDescricao())
                .detalhes(penalidade.getObservacoesCumprimento())
                .gcmRelacionado(penalidade.getGcm())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarRecursoPenalidade(Penalidade penalidade, boolean provido, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.PENALIDADE)
                .entidadeId(penalidade.getId())
                .entidadeIdentificador(penalidade.getTipo().getDescricao())
                .tipoAcao(TipoAcaoAuditoria.REGISTRAR_RECURSO)
                .descricao("Recurso registrado para penalidade: " + penalidade.getTipo().getDescricao() +
                          " - " + (provido ? "PROVIDO" : "IMPROVIDO"))
                .detalhes("Resultado: " + penalidade.getResultadoRecurso())
                .gcmRelacionado(penalidade.getGcm())
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    // === METODOS PARA DEPOIMENTOS E ANEXOS ===

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarDepoimento(TipoEntidadeAuditoria tipoProcesso, Long processoId,
                                     String processoIdentificador, Depoimento depoimento, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.DEPOIMENTO)
                .entidadeId(depoimento.getId())
                .entidadeIdentificador(processoIdentificador)
                .tipoAcao(TipoAcaoAuditoria.ADICIONAR_DEPOIMENTO)
                .descricao("Depoimento adicionado ao processo " + processoIdentificador)
                .detalhes("Depoente: " + depoimento.getDeponenteDisplay() +
                         ", Tipo: " + (depoimento.getTipoDepoente() != null ?
                                      depoimento.getTipoDepoente().name() : "N/I"))
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAnexo(TipoEntidadeAuditoria tipoProcesso, Long processoId,
                                String processoIdentificador, String nomeArquivo, Usuario usuario) {
        AuditoriaCorregedoria auditoria = AuditoriaCorregedoria.builder()
                .tipoEntidade(TipoEntidadeAuditoria.ANEXO)
                .entidadeId(processoId)
                .entidadeIdentificador(processoIdentificador)
                .tipoAcao(TipoAcaoAuditoria.ADICIONAR_ANEXO)
                .descricao("Anexo adicionado ao processo " + processoIdentificador)
                .detalhes("Arquivo: " + nomeArquivo)
                .dataHora(LocalDateTime.now())
                .build();

        setUsuario(auditoria, usuario);
        registrar(auditoria);
    }

    // === CONSULTAS ===

    public List<AuditoriaCorregedoria> listarPorEntidade(TipoEntidadeAuditoria tipo, Long id) {
        return auditoriaRepository.findByEntidade(tipo, id);
    }

    public Page<AuditoriaCorregedoria> listarPorEntidadePaginado(TipoEntidadeAuditoria tipo, Long id,
                                                                   int page, int size) {
        return auditoriaRepository.findByTipoEntidadeAndEntidadeIdOrderByDataHoraDesc(
                tipo, id, PageRequest.of(page, size));
    }

    public List<AuditoriaCorregedoria> listarUltimasAcoes(int limite) {
        return auditoriaRepository.findUltimasAcoes(PageRequest.of(0, limite));
    }

    public List<AuditoriaCorregedoria> listarUltimasAcoesCriticas(int limite) {
        return auditoriaRepository.findUltimasAcoesCriticas(PageRequest.of(0, limite));
    }

    public Page<AuditoriaCorregedoria> listarComFiltros(TipoEntidadeAuditoria tipoEntidade,
                                                         TipoAcaoAuditoria tipoAcao,
                                                         Long usuarioId,
                                                         LocalDateTime inicio,
                                                         LocalDateTime fim,
                                                         int page, int size) {
        if (inicio == null) inicio = LocalDateTime.of(2000, 1, 1, 0, 0);
        if (fim == null) fim = LocalDateTime.now();
        String tipoEntidadeStr = tipoEntidade != null ? tipoEntidade.name() : null;
        String tipoAcaoStr = tipoAcao != null ? tipoAcao.name() : null;

        return auditoriaRepository.findComFiltros(tipoEntidadeStr, tipoAcaoStr, usuarioId,
                inicio, fim, PageRequest.of(page, size));
    }

    public List<AuditoriaCorregedoria> listarPorGcm(Long gcmId) {
        return auditoriaRepository.findByGcmRelacionado(gcmId);
    }

    // === ESTATISTICAS ===

    public long contarTotal() {
        return auditoriaRepository.count();
    }

    public long contarHoje() {
        return auditoriaRepository.countByDataHoraAfter(LocalDate.now().atStartOfDay());
    }

    public List<Object[]> estatisticasPorTipoAcao(LocalDateTime inicio) {
        return auditoriaRepository.countByTipoAcao(inicio);
    }

    public List<Object[]> estatisticasPorTipoEntidade(LocalDateTime inicio) {
        return auditoriaRepository.countByTipoEntidade(inicio);
    }

    public List<Object[]> estatisticasPorUsuario(LocalDateTime inicio) {
        return auditoriaRepository.countByUsuario(inicio);
    }

    // === METODOS AUXILIARES ===

    private void preencherContexto(AuditoriaCorregedoria auditoria) {
        if (auditoria.getDataHora() == null) {
            auditoria.setDataHora(LocalDateTime.now());
        }

        // Tentar obter informacoes do request
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                auditoria.setIpAddress(getClientIP(request));
                auditoria.setUserAgent(truncate(request.getHeader("User-Agent"), 500));
                auditoria.setSessionId(request.getSession(false) != null ?
                        request.getSession().getId() : null);
            }
        } catch (Exception e) {
            log.debug("Nao foi possivel obter contexto HTTP: {}", e.getMessage());
        }
    }

    private void setUsuario(AuditoriaCorregedoria auditoria, Usuario usuario) {
        if (usuario != null) {
            auditoria.setUsuario(usuario);
            auditoria.setUsuarioNome(usuario.getNome());
            auditoria.setUsuarioLogin(usuario.getLogin());
        }
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }

    private String truncate(String str, int maxLength) {
        if (str == null) return null;
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }

    private String toJson(Object obj) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Erro ao converter para JSON: {}", e.getMessage());
            return null;
        }
    }

    // === MAPEAMENTO DE ENTIDADES ===

    private Map<String, Object> mapDenuncia(Denuncia d) {
        Map<String, Object> map = new HashMap<>();
        map.put("protocolo", d.getProtocolo());
        map.put("tipo", d.getTipo() != null ? d.getTipo().name() : null);
        map.put("status", d.getStatus() != null ? d.getStatus().name() : null);
        map.put("gcmDenunciado", d.getGcmDenunciado() != null ? d.getGcmDenunciado().getNome() : null);
        map.put("descricao", truncate(d.getDescricao(), 200));
        return map;
    }

    private Map<String, Object> mapSindicancia(Sindicancia s) {
        Map<String, Object> map = new HashMap<>();
        map.put("numero", s.getNumero());
        map.put("status", s.getStatus() != null ? s.getStatus().name() : null);
        map.put("gcmSindicado", s.getGcmSindicado() != null ? s.getGcmSindicado().getNome() : null);
        map.put("gcmSindicante", s.getGcmSindicante() != null ? s.getGcmSindicante().getNome() : null);
        map.put("prazo", s.getPrazo() != null ? s.getPrazo().toString() : null);
        return map;
    }

    private Map<String, Object> mapPAD(PAD p) {
        Map<String, Object> map = new HashMap<>();
        map.put("numero", p.getNumero());
        map.put("status", p.getStatus() != null ? p.getStatus().name() : null);
        map.put("gcmAcusado", p.getGcmAcusado() != null ? p.getGcmAcusado().getNome() : null);
        map.put("gcmRelator", p.getGcmRelator() != null ? p.getGcmRelator().getNome() : null);
        map.put("prazo", p.getPrazo() != null ? p.getPrazo().toString() : null);
        return map;
    }

    private Map<String, Object> mapPenalidade(Penalidade p) {
        Map<String, Object> map = new HashMap<>();
        map.put("tipo", p.getTipo() != null ? p.getTipo().name() : null);
        map.put("gcm", p.getGcm() != null ? p.getGcm().getNome() : null);
        map.put("dataAplicacao", p.getDataAplicacao() != null ? p.getDataAplicacao().toString() : null);
        map.put("diasSuspensao", p.getDiasSuspensao());
        map.put("origem", p.getOrigem());
        return map;
    }
}
