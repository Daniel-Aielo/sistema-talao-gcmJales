package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.corregedoria.model.StatusSindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.StatusPAD;
import com.demo.MVPGCM.modules.corregedoria.model.TipoPenalidade;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Penalidade;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.modules.corregedoria.repository.PenalidadeRepository;
import com.demo.MVPGCM.modules.corregedoria.service.PenalidadeService;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.repository.PADRepository;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do PenalidadeService")
class PenalidadeServiceTest {

    @Mock
    private PenalidadeRepository penalidadeRepository;

    @Mock
    private SindicanciaRepository sindicanciaRepository;

    @Mock
    private PADRepository padRepository;

    @Mock
    private GcmRepository gcmRepository;

    @Mock
    private AuditoriaCorregedoriaService auditoriaService;

    @InjectMocks
    private PenalidadeService penalidadeService;

    private Penalidade penalidade;
    private Gcm gcm;
    private Sindicancia sindicancia;
    private PAD pad;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);
        gcm.setSituacao(SituacaoGcm.ATIVO);

        sindicancia = new Sindicancia();
        sindicancia.setId(1L);
        sindicancia.setNumero("SIN-2026-001");
        sindicancia.setGcmSindicado(gcm);
        sindicancia.setStatus(StatusSindicancia.EM_ANDAMENTO);

        pad = new PAD();
        pad.setId(1L);
        pad.setNumero("PAD-2026-001");
        pad.setGcmAcusado(gcm);
        pad.setStatus(StatusPAD.EM_JULGAMENTO);

        penalidade = new Penalidade();
        penalidade.setId(1L);
        penalidade.setGcm(gcm);
        penalidade.setTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);
        penalidade.setDataAplicacao(LocalDate.now());
        penalidade.setFundamentacao("Fundamentacao da penalidade com mais de vinte caracteres para validacao");
        penalidade.setCumprida(false);
        penalidade.setHouveRecurso(false);
    }

    // ========== TESTES DE LISTAGEM ==========

    @Test
    @DisplayName("Deve listar todas as penalidades")
    void deveListarTodas() {
        // Arrange
        List<Penalidade> penalidades = Arrays.asList(penalidade);
        when(penalidadeRepository.findAllWithRelations()).thenReturn(penalidades);

        // Act
        List<Penalidade> resultado = penalidadeService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(TipoPenalidade.ADVERTENCIA_ESCRITA, resultado.get(0).getTipo());
        verify(penalidadeRepository, times(1)).findAllWithRelations();
    }

    @Test
    @DisplayName("Deve listar penalidades por tipo")
    void deveListarPorTipo() {
        // Arrange
        List<Penalidade> penalidades = Arrays.asList(penalidade);
        when(penalidadeRepository.findByTipoOrderByDataAplicacaoDesc(TipoPenalidade.ADVERTENCIA_ESCRITA))
            .thenReturn(penalidades);

        // Act
        List<Penalidade> resultado = penalidadeService.listarPorTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(TipoPenalidade.ADVERTENCIA_ESCRITA, resultado.get(0).getTipo());
    }

    // ========== TESTES DE BUSCA ==========

    @Test
    @DisplayName("Deve buscar penalidade por ID")
    void deveBuscarPorId() {
        // Arrange
        when(penalidadeRepository.findByIdWithRelations(1L)).thenReturn(Optional.of(penalidade));

        // Act
        Optional<Penalidade> resultado = penalidadeService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(TipoPenalidade.ADVERTENCIA_ESCRITA, resultado.get().getTipo());
    }

    @Test
    @DisplayName("Deve retornar vazio quando penalidade nao encontrada")
    void deveRetornarVazioQuandoNaoEncontrada() {
        // Arrange
        when(penalidadeRepository.findByIdWithRelations(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Penalidade> resultado = penalidadeService.buscarPorId(999L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Deve buscar penalidades por GCM")
    void deveBuscarPorGcm() {
        // Arrange
        List<Penalidade> penalidades = Arrays.asList(penalidade);
        when(penalidadeRepository.findByGcmWithRelations(1L)).thenReturn(penalidades);

        // Act
        List<Penalidade> resultado = penalidadeService.buscarPorGcm(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getGcm().getId());
    }

    // ========== TESTES DE OPERACOES ==========

    @Test
    @DisplayName("Deve aplicar nova penalidade")
    void deveAplicarPenalidade() {
        // Arrange
        when(penalidadeRepository.save(any(Penalidade.class))).thenAnswer(inv -> {
            Penalidade p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        Penalidade novaPenalidade = new Penalidade();
        novaPenalidade.setGcm(gcm);
        novaPenalidade.setTipo(TipoPenalidade.ADVERTENCIA_VERBAL);
        novaPenalidade.setFundamentacao("Fundamentacao da penalidade com mais de vinte caracteres");

        // Act
        Penalidade resultado = penalidadeService.aplicar(novaPenalidade);

        // Assert
        assertNotNull(resultado);
        assertNotNull(resultado.getDataAplicacao());
        assertFalse(resultado.isCumprida());
        verify(penalidadeRepository, times(1)).save(novaPenalidade);
    }

    @Test
    @DisplayName("Deve lancar excecao ao aplicar penalidade sem GCM")
    void deveLancarExcecaoAoAplicarSemGcm() {
        // Arrange
        Penalidade novaPenalidade = new Penalidade();
        novaPenalidade.setTipo(TipoPenalidade.ADVERTENCIA_VERBAL);
        novaPenalidade.setFundamentacao("Fundamentacao");

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            penalidadeService.aplicar(novaPenalidade)
        );
    }

    @Test
    @DisplayName("Deve lancar excecao ao aplicar penalidade sem tipo")
    void deveLancarExcecaoAoAplicarSemTipo() {
        // Arrange
        Penalidade novaPenalidade = new Penalidade();
        novaPenalidade.setGcm(gcm);
        novaPenalidade.setFundamentacao("Fundamentacao");

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            penalidadeService.aplicar(novaPenalidade)
        );
    }

    @Test
    @DisplayName("Deve aplicar suspensao com calculo de datas")
    void deveAplicarSuspensaoComCalculoDatas() {
        // Arrange
        when(penalidadeRepository.save(any(Penalidade.class))).thenAnswer(inv -> {
            Penalidade p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        Penalidade suspensao = new Penalidade();
        suspensao.setGcm(gcm);
        suspensao.setTipo(TipoPenalidade.SUSPENSAO);
        suspensao.setDiasSuspensao(30);
        suspensao.setDataInicioSuspensao(LocalDate.now());
        suspensao.setFundamentacao("Fundamentacao da suspensao com mais de vinte caracteres");

        // Act
        Penalidade resultado = penalidadeService.aplicar(suspensao);

        // Assert
        assertNotNull(resultado);
        assertNotNull(resultado.getDataFimSuspensao());
        assertEquals(LocalDate.now().plusDays(29), resultado.getDataFimSuspensao());
    }

    @Test
    @DisplayName("Deve lancar excecao ao aplicar suspensao sem dias")
    void deveLancarExcecaoAoAplicarSuspensaoSemDias() {
        // Arrange
        Penalidade suspensao = new Penalidade();
        suspensao.setGcm(gcm);
        suspensao.setTipo(TipoPenalidade.SUSPENSAO);
        suspensao.setFundamentacao("Fundamentacao da suspensao");

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            penalidadeService.aplicar(suspensao)
        );
    }

    @Test
    @DisplayName("Deve aplicar demissao e atualizar situacao do GCM")
    void deveAplicarDemissaoEAtualizarGcm() {
        // Arrange
        when(penalidadeRepository.save(any(Penalidade.class))).thenAnswer(inv -> {
            Penalidade p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(gcmRepository.save(any(Gcm.class))).thenReturn(gcm);

        Penalidade demissao = new Penalidade();
        demissao.setGcm(gcm);
        demissao.setTipo(TipoPenalidade.DEMISSAO);
        demissao.setFundamentacao("Fundamentacao da demissao com mais de vinte caracteres");

        // Act
        Penalidade resultado = penalidadeService.aplicar(demissao);

        // Assert
        assertNotNull(resultado);
        assertEquals(SituacaoGcm.DEMITIDO, gcm.getSituacao());
        verify(gcmRepository, times(1)).save(gcm);
    }

    @Test
    @DisplayName("Deve aplicar penalidade de sindicancia")
    void deveAplicarDeSindicancia() {
        // Arrange
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));
        when(penalidadeRepository.save(any(Penalidade.class))).thenAnswer(inv -> {
            Penalidade p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(sindicanciaRepository.save(any(Sindicancia.class))).thenReturn(sindicancia);

        // Act
        Penalidade resultado = penalidadeService.aplicarDeSindicancia(
            1L,
            TipoPenalidade.ADVERTENCIA_ESCRITA,
            "Fundamentacao da penalidade com mais de vinte caracteres",
            null
        );

        // Assert
        assertNotNull(resultado);
        assertEquals(sindicancia, resultado.getSindicancia());
        assertEquals(gcm, resultado.getGcm());
        verify(sindicanciaRepository, times(1)).save(any(Sindicancia.class));
    }

    @Test
    @DisplayName("Deve aplicar penalidade de PAD")
    void deveAplicarDePAD() {
        // Arrange
        pad.setSindicancia(sindicancia);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(penalidadeRepository.save(any(Penalidade.class))).thenAnswer(inv -> {
            Penalidade p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        Penalidade resultado = penalidadeService.aplicarDePAD(
            1L,
            TipoPenalidade.SUSPENSAO,
            "Fundamentacao da suspensao com mais de vinte caracteres",
            15
        );

        // Assert
        assertNotNull(resultado);
        assertEquals(pad, resultado.getPad());
        assertEquals(gcm, resultado.getGcm());
        verify(padRepository, times(1)).save(any(PAD.class));
    }

    @Test
    @DisplayName("Deve atualizar penalidade existente")
    void deveAtualizarPenalidade() {
        // Arrange
        when(penalidadeRepository.findById(1L)).thenReturn(Optional.of(penalidade));
        when(penalidadeRepository.save(any(Penalidade.class))).thenReturn(penalidade);

        Penalidade penalidadeAtualizada = new Penalidade();
        penalidadeAtualizada.setId(1L);
        penalidadeAtualizada.setFundamentacao("Nova fundamentacao");
        penalidadeAtualizada.setNumeroPortaria("PORT-001/2026");
        penalidadeAtualizada.setDataPortaria(LocalDate.now());

        // Act
        Penalidade resultado = penalidadeService.atualizar(penalidadeAtualizada);

        // Assert
        assertNotNull(resultado);
        verify(penalidadeRepository, times(1)).save(any(Penalidade.class));
    }

    @Test
    @DisplayName("Deve definir datas de suspensao")
    void deveDefinirDatasSuspensao() {
        // Arrange
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        penalidade.setDiasSuspensao(10);
        when(penalidadeRepository.findById(1L)).thenReturn(Optional.of(penalidade));
        when(penalidadeRepository.save(any(Penalidade.class))).thenReturn(penalidade);
        when(gcmRepository.save(any(Gcm.class))).thenReturn(gcm);

        // Act
        Penalidade resultado = penalidadeService.definirDatasSuspensao(1L, LocalDate.now());

        // Assert
        assertNotNull(resultado.getDataInicioSuspensao());
        assertNotNull(resultado.getDataFimSuspensao());
        assertEquals(LocalDate.now(), resultado.getDataInicioSuspensao());
        assertEquals(LocalDate.now().plusDays(9), resultado.getDataFimSuspensao());
    }

    @Test
    @DisplayName("Deve lancar excecao ao definir datas em penalidade que nao e suspensao")
    void deveLancarExcecaoAoDefinirDatasNaoSuspensao() {
        // Arrange
        penalidade.setTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);
        when(penalidadeRepository.findById(1L)).thenReturn(Optional.of(penalidade));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            penalidadeService.definirDatasSuspensao(1L, LocalDate.now())
        );
    }

    @Test
    @DisplayName("Deve marcar penalidade como cumprida")
    void deveMarcarComoCumprida() {
        // Arrange
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        gcm.setSituacao(SituacaoGcm.SUSPENSO);
        when(penalidadeRepository.findById(1L)).thenReturn(Optional.of(penalidade));
        when(penalidadeRepository.save(any(Penalidade.class))).thenReturn(penalidade);
        when(gcmRepository.save(any(Gcm.class))).thenReturn(gcm);

        // Act
        Penalidade resultado = penalidadeService.marcarComoCumprida(1L, "Suspensao cumprida");

        // Assert
        assertTrue(resultado.isCumprida());
        assertNotNull(resultado.getDataCumprimento());
        assertEquals("Suspensao cumprida", resultado.getObservacoesCumprimento());
        assertEquals(SituacaoGcm.ATIVO, gcm.getSituacao());
    }

    @Test
    @DisplayName("Deve registrar recurso")
    void deveRegistrarRecurso() {
        // Arrange
        when(penalidadeRepository.findById(1L)).thenReturn(Optional.of(penalidade));
        when(penalidadeRepository.save(any(Penalidade.class))).thenReturn(penalidade);

        // Act
        Penalidade resultado = penalidadeService.registrarRecurso(1L, "Recurso improvido", false);

        // Assert
        assertTrue(resultado.isHouveRecurso());
        assertNotNull(resultado.getDataRecurso());
        assertEquals("Recurso improvido", resultado.getResultadoRecurso());
        assertFalse(resultado.isRecursoProvido());
    }

    @Test
    @DisplayName("Deve registrar recurso provido e reverter penalidade")
    void deveRegistrarRecursoProvido() {
        // Arrange
        gcm.setSituacao(SituacaoGcm.SUSPENSO);
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        when(penalidadeRepository.findById(1L)).thenReturn(Optional.of(penalidade));
        when(penalidadeRepository.save(any(Penalidade.class))).thenReturn(penalidade);
        when(gcmRepository.save(any(Gcm.class))).thenReturn(gcm);

        // Act
        Penalidade resultado = penalidadeService.registrarRecurso(1L, "Recurso provido", true);

        // Assert
        assertTrue(resultado.isRecursoProvido());
        assertTrue(resultado.isCumprida());
        assertEquals(SituacaoGcm.ATIVO, gcm.getSituacao());
    }

    @Test
    @DisplayName("Deve excluir penalidade")
    void deveExcluirPenalidade() {
        // Arrange
        when(penalidadeRepository.findById(1L)).thenReturn(Optional.of(penalidade));
        doNothing().when(penalidadeRepository).delete(penalidade);

        // Act
        penalidadeService.excluir(1L);

        // Assert
        verify(penalidadeRepository, times(1)).delete(penalidade);
    }

    @Test
    @DisplayName("Deve lancar excecao ao excluir penalidade ja cumprida")
    void deveLancarExcecaoAoExcluirJaCumprida() {
        // Arrange
        penalidade.setCumprida(true);
        when(penalidadeRepository.findById(1L)).thenReturn(Optional.of(penalidade));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            penalidadeService.excluir(1L)
        );
    }

    // ========== TESTES DE ESTATISTICAS ==========

    @Test
    @DisplayName("Deve contar penalidades por tipo")
    void deveContarPorTipo() {
        // Arrange
        when(penalidadeRepository.countByTipo(TipoPenalidade.ADVERTENCIA_ESCRITA)).thenReturn(5L);

        // Act
        long resultado = penalidadeService.contarPorTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);

        // Assert
        assertEquals(5L, resultado);
    }

    @Test
    @DisplayName("Deve contar penalidades por GCM")
    void deveContarPorGcm() {
        // Arrange
        when(penalidadeRepository.countByGcmId(1L)).thenReturn(3L);

        // Act
        long resultado = penalidadeService.contarPorGcm(1L);

        // Assert
        assertEquals(3L, resultado);
    }

    @Test
    @DisplayName("Deve contar penalidades graves por GCM")
    void deveContarGravesPorGcm() {
        // Arrange
        when(penalidadeRepository.countGravesByGcmId(1L)).thenReturn(1L);

        // Act
        long resultado = penalidadeService.contarGravesPorGcm(1L);

        // Assert
        assertEquals(1L, resultado);
    }

    @Test
    @DisplayName("Deve contar total de penalidades")
    void deveContarTotal() {
        // Arrange
        when(penalidadeRepository.count()).thenReturn(10L);

        // Act
        long resultado = penalidadeService.contarTotal();

        // Assert
        assertEquals(10L, resultado);
    }

    @Test
    @DisplayName("Deve contar penalidades pendentes de cumprimento")
    void deveContarPendentesCumprimento() {
        // Arrange
        when(penalidadeRepository.countPendentesCumprimento()).thenReturn(2L);

        // Act
        long resultado = penalidadeService.contarPendentesCumprimento();

        // Assert
        assertEquals(2L, resultado);
    }

    // ========== TESTES DE ALERTAS ==========

    @Test
    @DisplayName("Deve listar suspensoes em curso")
    void deveListarSuspensoesEmCurso() {
        // Arrange
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        penalidade.setDataInicioSuspensao(LocalDate.now().minusDays(5));
        penalidade.setDataFimSuspensao(LocalDate.now().plusDays(5));
        List<Penalidade> suspensoes = Arrays.asList(penalidade);

        when(penalidadeRepository.findSuspensoesEmCurso(any(LocalDate.class)))
            .thenReturn(suspensoes);

        // Act
        List<Penalidade> resultado = penalidadeService.listarSuspensoesEmCurso();

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar suspensoes pendentes")
    void deveListarSuspensoesPendentes() {
        // Arrange
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        List<Penalidade> pendentes = Arrays.asList(penalidade);

        when(penalidadeRepository.findSuspensoesPendentes()).thenReturn(pendentes);

        // Act
        List<Penalidade> resultado = penalidadeService.listarSuspensoesPendentes();

        // Assert
        assertEquals(1, resultado.size());
    }

    // ========== TESTES DE VERIFICACOES ==========

    @Test
    @DisplayName("Deve verificar se GCM tem penalidades graves")
    void deveVerificarGcmTemPenalidadesGraves() {
        // Arrange
        when(penalidadeRepository.countGravesByGcmId(1L)).thenReturn(1L);

        // Act
        boolean resultado = penalidadeService.gcmTemPenalidadesGraves(1L);

        // Assert
        assertTrue(resultado);
    }

    @Test
    @DisplayName("Deve verificar se GCM esta suspenso")
    void deveVerificarGcmEstaSuspenso() {
        // Arrange
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        penalidade.setDataInicioSuspensao(LocalDate.now().minusDays(5));
        penalidade.setDataFimSuspensao(LocalDate.now().plusDays(5));
        List<Penalidade> suspensoes = Arrays.asList(penalidade);

        when(penalidadeRepository.findSuspensoesEmCurso(any(LocalDate.class)))
            .thenReturn(suspensoes);

        // Act
        boolean resultado = penalidadeService.gcmEstaSuspenso(1L);

        // Assert
        assertTrue(resultado);
    }

    // ========== TESTES DO MODELO ==========

    @Test
    @DisplayName("Deve verificar se penalidade e suspensao")
    void deveVerificarSeSuspensao() {
        // Assert
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        assertTrue(penalidade.isSuspensao());

        penalidade.setTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);
        assertFalse(penalidade.isSuspensao());
    }

    @Test
    @DisplayName("Deve verificar se penalidade e demissao")
    void deveVerificarSeDemissao() {
        // Assert
        penalidade.setTipo(TipoPenalidade.DEMISSAO);
        assertTrue(penalidade.isDemissao());

        penalidade.setTipo(TipoPenalidade.CASSACAO_APOSENTADORIA);
        assertTrue(penalidade.isDemissao());

        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        assertFalse(penalidade.isDemissao());
    }

    @Test
    @DisplayName("Deve verificar se penalidade e grave")
    void deveVerificarSeGrave() {
        // Assert
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        assertTrue(penalidade.isGrave());

        penalidade.setTipo(TipoPenalidade.DEMISSAO);
        assertTrue(penalidade.isGrave());

        penalidade.setTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);
        assertFalse(penalidade.isGrave());
    }

    @Test
    @DisplayName("Deve retornar origem corretamente")
    void deveRetornarOrigem() {
        // Origem de sindicancia
        penalidade.setSindicancia(sindicancia);
        assertEquals("Sindicancia SIN-2026-001", penalidade.getOrigem());

        // Origem de PAD
        penalidade.setSindicancia(null);
        penalidade.setPad(pad);
        assertEquals("PAD PAD-2026-001", penalidade.getOrigem());

        // Aplicacao direta
        penalidade.setPad(null);
        assertEquals("Aplicacao direta", penalidade.getOrigem());
    }

    @Test
    @DisplayName("Deve verificar se esta em curso")
    void deveVerificarSeEmCurso() {
        // Em curso
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        penalidade.setDataInicioSuspensao(LocalDate.now().minusDays(5));
        penalidade.setDataFimSuspensao(LocalDate.now().plusDays(5));
        assertTrue(penalidade.isEmCurso());

        // Ja terminou
        penalidade.setDataFimSuspensao(LocalDate.now().minusDays(1));
        assertFalse(penalidade.isEmCurso());

        // Ainda nao comecou
        penalidade.setDataInicioSuspensao(LocalDate.now().plusDays(1));
        penalidade.setDataFimSuspensao(LocalDate.now().plusDays(10));
        assertFalse(penalidade.isEmCurso());
    }

    @Test
    @DisplayName("Deve retornar descricao completa para suspensao")
    void deveRetornarDescricaoCompletaSuspensao() {
        // Arrange
        penalidade.setTipo(TipoPenalidade.SUSPENSAO);
        penalidade.setDiasSuspensao(15);

        // Assert
        assertEquals("Suspensao (15 dias)", penalidade.getDescricaoCompleta());
    }

    @Test
    @DisplayName("Deve retornar descricao simples para outras penalidades")
    void deveRetornarDescricaoSimples() {
        // Arrange
        penalidade.setTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);

        // Assert
        assertEquals("Advertencia Escrita", penalidade.getDescricaoCompleta());
    }

    @Test
    @DisplayName("Deve verificar se tipo e grave")
    void deveVerificarTipoGrave() {
        // Assert
        assertTrue(TipoPenalidade.SUSPENSAO.isGrave());
        assertTrue(TipoPenalidade.DEMISSAO.isGrave());
        assertTrue(TipoPenalidade.CASSACAO_APOSENTADORIA.isGrave());

        assertFalse(TipoPenalidade.ADVERTENCIA_VERBAL.isGrave());
        assertFalse(TipoPenalidade.ADVERTENCIA_ESCRITA.isGrave());
        assertFalse(TipoPenalidade.REPREENSAO.isGrave());
    }
}
