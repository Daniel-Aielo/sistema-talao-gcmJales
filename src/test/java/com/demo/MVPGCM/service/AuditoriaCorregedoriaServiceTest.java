package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.corregedoria.model.StatusSindicancia;
import com.demo.MVPGCM.model.TipoAcaoAuditoria;
import com.demo.MVPGCM.modules.corregedoria.model.StatusPAD;
import com.demo.MVPGCM.modules.corregedoria.model.StatusDenuncia;
import com.demo.MVPGCM.modules.corregedoria.model.TipoPenalidade;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Penalidade;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.AuditoriaCorregedoria;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.TipoDenuncia;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.corregedoria.repository.AuditoriaCorregedoriaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do AuditoriaCorregedoriaService")
class AuditoriaCorregedoriaServiceTest {

    @Mock
    private AuditoriaCorregedoriaRepository auditoriaRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private AuditoriaCorregedoriaService auditoriaService;

    private Usuario usuario;
    private Gcm gcm;
    private Denuncia denuncia;
    private Sindicancia sindicancia;
    private PAD pad;
    private Penalidade penalidade;
    private AuditoriaCorregedoria auditoria;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Corregedor");
        usuario.setLogin("corregedor");
        usuario.setPerfil(Perfil.CORREGEDOR);

        denuncia = new Denuncia();
        denuncia.setId(1L);
        denuncia.setProtocolo("DEN-20260225-001");
        denuncia.setTipo(TipoDenuncia.EXTERNA);
        denuncia.setGcmDenunciado(gcm);
        denuncia.setDescricao("Descricao da denuncia");
        denuncia.setDataRecebimento(LocalDateTime.now());
        denuncia.setStatus(StatusDenuncia.RECEBIDA);

        sindicancia = new Sindicancia();
        sindicancia.setId(1L);
        sindicancia.setNumero("SIND-2026-001");
        sindicancia.setGcmSindicado(gcm);
        sindicancia.setGcmSindicante(gcm);
        sindicancia.setStatus(StatusSindicancia.EM_ANDAMENTO);
        sindicancia.setDataAbertura(LocalDate.now());
        sindicancia.setPrazo(LocalDate.now().plusDays(30));

        pad = new PAD();
        pad.setId(1L);
        pad.setNumero("PAD-2026-001");
        pad.setGcmAcusado(gcm);
        pad.setGcmRelator(gcm);
        pad.setStatus(StatusPAD.INSTAURADO);
        pad.setDataInstauracao(LocalDate.now());
        pad.setPrazo(LocalDate.now().plusDays(60));

        penalidade = new Penalidade();
        penalidade.setId(1L);
        penalidade.setGcm(gcm);
        penalidade.setTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);
        penalidade.setDataAplicacao(LocalDate.now());

        auditoria = AuditoriaCorregedoria.builder()
                .id(1L)
                .tipoEntidade(TipoEntidadeAuditoria.DENUNCIA)
                .entidadeId(1L)
                .entidadeIdentificador("DEN-20260225-001")
                .tipoAcao(TipoAcaoAuditoria.REGISTRAR_DENUNCIA)
                .descricao("Denuncia registrada")
                .dataHora(LocalDateTime.now())
                .build();
    }

    // ========== TESTES DE REGISTRO ==========

    @Test
    @DisplayName("Deve registrar auditoria de criacao de denuncia")
    void deveRegistrarCriacaoDenuncia() {
        // Arrange
        when(auditoriaRepository.save(any(AuditoriaCorregedoria.class))).thenReturn(auditoria);

        // Act
        auditoriaService.registrarCriacaoDenuncia(denuncia, usuario);

        // Assert
        ArgumentCaptor<AuditoriaCorregedoria> captor = ArgumentCaptor.forClass(AuditoriaCorregedoria.class);
        verify(auditoriaRepository, times(1)).save(captor.capture());

        AuditoriaCorregedoria auditoriaCapturada = captor.getValue();
        assertEquals(TipoEntidadeAuditoria.DENUNCIA, auditoriaCapturada.getTipoEntidade());
        assertEquals(TipoAcaoAuditoria.REGISTRAR_DENUNCIA, auditoriaCapturada.getTipoAcao());
        assertEquals(denuncia.getId(), auditoriaCapturada.getEntidadeId());
        assertEquals(denuncia.getProtocolo(), auditoriaCapturada.getEntidadeIdentificador());
        assertEquals(usuario, auditoriaCapturada.getUsuario());
        assertEquals(usuario.getNome(), auditoriaCapturada.getUsuarioNome());
    }

    @Test
    @DisplayName("Deve registrar auditoria de inicio de analise de denuncia")
    void deveRegistrarInicioAnaliseDenuncia() {
        // Arrange
        when(auditoriaRepository.save(any(AuditoriaCorregedoria.class))).thenReturn(auditoria);

        // Act
        auditoriaService.registrarInicioAnaliseDenuncia(denuncia, usuario);

        // Assert
        ArgumentCaptor<AuditoriaCorregedoria> captor = ArgumentCaptor.forClass(AuditoriaCorregedoria.class);
        verify(auditoriaRepository, times(1)).save(captor.capture());

        AuditoriaCorregedoria auditoriaCapturada = captor.getValue();
        assertEquals(TipoAcaoAuditoria.INICIAR_ANALISE, auditoriaCapturada.getTipoAcao());
        assertEquals(StatusDenuncia.RECEBIDA.name(), auditoriaCapturada.getStatusAnterior());
        assertEquals(StatusDenuncia.EM_ANALISE.name(), auditoriaCapturada.getStatusNovo());
    }

    @Test
    @DisplayName("Deve registrar auditoria de instauracao de sindicancia")
    void deveRegistrarInstauracaoSindicancia() {
        // Arrange
        when(auditoriaRepository.save(any(AuditoriaCorregedoria.class))).thenReturn(auditoria);

        // Act
        auditoriaService.registrarInstauracaoSindicancia(sindicancia, usuario);

        // Assert
        ArgumentCaptor<AuditoriaCorregedoria> captor = ArgumentCaptor.forClass(AuditoriaCorregedoria.class);
        verify(auditoriaRepository, times(1)).save(captor.capture());

        AuditoriaCorregedoria auditoriaCapturada = captor.getValue();
        assertEquals(TipoEntidadeAuditoria.SINDICANCIA, auditoriaCapturada.getTipoEntidade());
        assertEquals(TipoAcaoAuditoria.INSTAURAR_SINDICANCIA, auditoriaCapturada.getTipoAcao());
        assertEquals(sindicancia.getId(), auditoriaCapturada.getEntidadeId());
        assertEquals(sindicancia.getNumero(), auditoriaCapturada.getEntidadeIdentificador());
    }

    @Test
    @DisplayName("Deve registrar auditoria de instauracao de PAD")
    void deveRegistrarInstauracaoPAD() {
        // Arrange
        when(auditoriaRepository.save(any(AuditoriaCorregedoria.class))).thenReturn(auditoria);

        // Act
        auditoriaService.registrarInstauracaoPAD(pad, usuario);

        // Assert
        ArgumentCaptor<AuditoriaCorregedoria> captor = ArgumentCaptor.forClass(AuditoriaCorregedoria.class);
        verify(auditoriaRepository, times(1)).save(captor.capture());

        AuditoriaCorregedoria auditoriaCapturada = captor.getValue();
        assertEquals(TipoEntidadeAuditoria.PAD, auditoriaCapturada.getTipoEntidade());
        assertEquals(TipoAcaoAuditoria.INSTAURAR_PAD, auditoriaCapturada.getTipoAcao());
        assertEquals(pad.getId(), auditoriaCapturada.getEntidadeId());
        assertEquals(pad.getNumero(), auditoriaCapturada.getEntidadeIdentificador());
    }

    @Test
    @DisplayName("Deve registrar auditoria de julgamento de PAD")
    void deveRegistrarJulgamentoPAD() {
        // Arrange
        pad.setStatus(StatusPAD.ABSOLVIDO);
        pad.setDecisao("Absolvido");
        pad.setFundamentacao("Falta de provas");
        when(auditoriaRepository.save(any(AuditoriaCorregedoria.class))).thenReturn(auditoria);

        // Act
        auditoriaService.registrarJulgamentoPAD(pad, "EM_JULGAMENTO", usuario);

        // Assert
        ArgumentCaptor<AuditoriaCorregedoria> captor = ArgumentCaptor.forClass(AuditoriaCorregedoria.class);
        verify(auditoriaRepository, times(1)).save(captor.capture());

        AuditoriaCorregedoria auditoriaCapturada = captor.getValue();
        assertEquals(TipoAcaoAuditoria.JULGAR_PAD, auditoriaCapturada.getTipoAcao());
        assertEquals("EM_JULGAMENTO", auditoriaCapturada.getStatusAnterior());
        assertEquals(StatusPAD.ABSOLVIDO.name(), auditoriaCapturada.getStatusNovo());
    }

    @Test
    @DisplayName("Deve registrar auditoria de aplicacao de penalidade")
    void deveRegistrarAplicacaoPenalidade() {
        // Arrange
        when(auditoriaRepository.save(any(AuditoriaCorregedoria.class))).thenReturn(auditoria);

        // Act
        auditoriaService.registrarAplicacaoPenalidade(penalidade, usuario);

        // Assert
        ArgumentCaptor<AuditoriaCorregedoria> captor = ArgumentCaptor.forClass(AuditoriaCorregedoria.class);
        verify(auditoriaRepository, times(1)).save(captor.capture());

        AuditoriaCorregedoria auditoriaCapturada = captor.getValue();
        assertEquals(TipoEntidadeAuditoria.PENALIDADE, auditoriaCapturada.getTipoEntidade());
        assertEquals(TipoAcaoAuditoria.APLICAR_PENALIDADE, auditoriaCapturada.getTipoAcao());
        assertEquals(gcm, auditoriaCapturada.getGcmRelacionado());
    }

    @Test
    @DisplayName("Deve registrar auditoria de cumprimento de penalidade")
    void deveRegistrarCumprimentoPenalidade() {
        // Arrange
        penalidade.setObservacoesCumprimento("Cumprida sem intercorrencias");
        when(auditoriaRepository.save(any(AuditoriaCorregedoria.class))).thenReturn(auditoria);

        // Act
        auditoriaService.registrarCumprimentoPenalidade(penalidade, usuario);

        // Assert
        ArgumentCaptor<AuditoriaCorregedoria> captor = ArgumentCaptor.forClass(AuditoriaCorregedoria.class);
        verify(auditoriaRepository, times(1)).save(captor.capture());

        AuditoriaCorregedoria auditoriaCapturada = captor.getValue();
        assertEquals(TipoAcaoAuditoria.MARCAR_CUMPRIDA, auditoriaCapturada.getTipoAcao());
        assertEquals("Cumprida sem intercorrencias", auditoriaCapturada.getDetalhes());
    }

    @Test
    @DisplayName("Deve registrar auditoria sem usuario (sistema)")
    void deveRegistrarSemUsuario() {
        // Arrange
        when(auditoriaRepository.save(any(AuditoriaCorregedoria.class))).thenReturn(auditoria);

        // Act
        auditoriaService.registrarCriacaoDenuncia(denuncia, null);

        // Assert
        ArgumentCaptor<AuditoriaCorregedoria> captor = ArgumentCaptor.forClass(AuditoriaCorregedoria.class);
        verify(auditoriaRepository, times(1)).save(captor.capture());

        AuditoriaCorregedoria auditoriaCapturada = captor.getValue();
        assertNull(auditoriaCapturada.getUsuario());
        assertNull(auditoriaCapturada.getUsuarioNome());
    }

    // ========== TESTES DE CONSULTA ==========

    @Test
    @DisplayName("Deve listar auditorias por entidade")
    void deveListarPorEntidade() {
        // Arrange
        List<AuditoriaCorregedoria> auditorias = Arrays.asList(auditoria);
        when(auditoriaRepository.findByEntidade(TipoEntidadeAuditoria.DENUNCIA, 1L))
                .thenReturn(auditorias);

        // Act
        List<AuditoriaCorregedoria> resultado = auditoriaService.listarPorEntidade(
                TipoEntidadeAuditoria.DENUNCIA, 1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(TipoEntidadeAuditoria.DENUNCIA, resultado.get(0).getTipoEntidade());
        verify(auditoriaRepository, times(1)).findByEntidade(TipoEntidadeAuditoria.DENUNCIA, 1L);
    }

    @Test
    @DisplayName("Deve listar ultimas acoes")
    void deveListarUltimasAcoes() {
        // Arrange
        List<AuditoriaCorregedoria> auditorias = Arrays.asList(auditoria);
        when(auditoriaRepository.findUltimasAcoes(any(PageRequest.class))).thenReturn(auditorias);

        // Act
        List<AuditoriaCorregedoria> resultado = auditoriaService.listarUltimasAcoes(10);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(auditoriaRepository, times(1)).findUltimasAcoes(any(PageRequest.class));
    }

    @Test
    @DisplayName("Deve listar ultimas acoes criticas")
    void deveListarUltimasAcoesCriticas() {
        // Arrange
        auditoria.setTipoAcao(TipoAcaoAuditoria.JULGAR_PAD);
        List<AuditoriaCorregedoria> auditorias = Arrays.asList(auditoria);
        when(auditoriaRepository.findUltimasAcoesCriticas(any(PageRequest.class))).thenReturn(auditorias);

        // Act
        List<AuditoriaCorregedoria> resultado = auditoriaService.listarUltimasAcoesCriticas(5);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).getTipoAcao().isCritica());
    }

    @Test
    @DisplayName("Deve listar com filtros")
    void deveListarComFiltros() {
        // Arrange
        Page<AuditoriaCorregedoria> page = new PageImpl<>(Arrays.asList(auditoria));
        when(auditoriaRepository.findComFiltros(
                any(), any(), any(), any(), any(), any(PageRequest.class)))
                .thenReturn(page);

        // Act
        Page<AuditoriaCorregedoria> resultado = auditoriaService.listarComFiltros(
                TipoEntidadeAuditoria.DENUNCIA,
                TipoAcaoAuditoria.REGISTRAR_DENUNCIA,
                1L,
                LocalDateTime.now().minusDays(7),
                LocalDateTime.now(),
                0, 20);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
    }

    @Test
    @DisplayName("Deve listar por GCM relacionado")
    void deveListarPorGcm() {
        // Arrange
        auditoria.setGcmRelacionado(gcm);
        List<AuditoriaCorregedoria> auditorias = Arrays.asList(auditoria);
        when(auditoriaRepository.findByGcmRelacionado(1L)).thenReturn(auditorias);

        // Act
        List<AuditoriaCorregedoria> resultado = auditoriaService.listarPorGcm(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(gcm, resultado.get(0).getGcmRelacionado());
    }

    // ========== TESTES DE ESTATISTICAS ==========

    @Test
    @DisplayName("Deve contar total de registros")
    void deveContarTotal() {
        // Arrange
        when(auditoriaRepository.count()).thenReturn(100L);

        // Act
        long total = auditoriaService.contarTotal();

        // Assert
        assertEquals(100L, total);
    }

    @Test
    @DisplayName("Deve contar registros de hoje")
    void deveContarHoje() {
        // Arrange
        when(auditoriaRepository.countByDataHoraAfter(any(LocalDateTime.class))).thenReturn(15L);

        // Act
        long total = auditoriaService.contarHoje();

        // Assert
        assertEquals(15L, total);
    }

    // ========== TESTES DE TIPOS DE ACAO ==========

    @Test
    @DisplayName("Deve identificar acoes criticas corretamente")
    void deveIdentificarAcoesCriticas() {
        assertTrue(TipoAcaoAuditoria.EXCLUIR.isCritica());
        assertTrue(TipoAcaoAuditoria.JULGAR_PAD.isCritica());
        assertTrue(TipoAcaoAuditoria.APLICAR_PENALIDADE.isCritica());
        assertTrue(TipoAcaoAuditoria.ARQUIVAR_DENUNCIA.isCritica());
        assertTrue(TipoAcaoAuditoria.INDICIAR.isCritica());

        assertFalse(TipoAcaoAuditoria.CRIAR.isCritica());
        assertFalse(TipoAcaoAuditoria.ATUALIZAR.isCritica());
        assertFalse(TipoAcaoAuditoria.VISUALIZAR.isCritica());
    }

    @Test
    @DisplayName("Deve ter descricao, cor e icone para todos os tipos de acao")
    void deveTerPropriedadesParaTipoAcao() {
        for (TipoAcaoAuditoria tipo : TipoAcaoAuditoria.values()) {
            assertNotNull(tipo.getDescricao(), "Descricao nula para " + tipo);
            assertNotNull(tipo.getCor(), "Cor nula para " + tipo);
            assertNotNull(tipo.getIcone(), "Icone nulo para " + tipo);
            assertFalse(tipo.getDescricao().isEmpty(), "Descricao vazia para " + tipo);
        }
    }

    @Test
    @DisplayName("Deve ter descricao para todos os tipos de entidade")
    void deveTerDescricaoParaTipoEntidade() {
        for (TipoEntidadeAuditoria tipo : TipoEntidadeAuditoria.values()) {
            assertNotNull(tipo.getDescricao(), "Descricao nula para " + tipo);
            assertFalse(tipo.getDescricao().isEmpty(), "Descricao vazia para " + tipo);
        }
    }
}
