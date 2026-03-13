package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.ManutencaoArma;
import com.demo.MVPGCM.modules.armamento.repository.ArmaRepository;
import com.demo.MVPGCM.modules.armamento.repository.ManutencaoArmaRepository;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.service.ManutencaoArmaService;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ManutencaoArmaService")
class ManutencaoArmaServiceTest {

    @Mock
    private ManutencaoArmaRepository manutencaoRepository;

    @Mock
    private ArmaRepository armaRepository;

    @InjectMocks
    private ManutencaoArmaService manutencaoService;

    private Arma arma;
    private ManutencaoArma manutencao;

    @BeforeEach
    void setUp() {
        arma = new Arma();
        arma.setId(1L);
        arma.setNumeroSerie("BR123456");
        arma.setModelo("Taurus PT92");
        arma.setCalibre(CalibreArma.CALIBRE_9MM);
        arma.setStatus(StatusArma.OPERACIONAL);
        arma.setAtivo(true);

        manutencao = new ManutencaoArma();
        manutencao.setId(1L);
        manutencao.setArma(arma);
        manutencao.setTipo("Preventiva");
        manutencao.setDescricao("Limpeza geral");
        manutencao.setDataEntrada(LocalDate.now());
        manutencao.setDataPrevisao(LocalDate.now().plusDays(7));
        manutencao.setConcluida(false);
    }

    // === TESTES DE LISTAGEM ===

    @Test
    @DisplayName("Deve listar todas as manutencoes recentes")
    void deveListarTodasManutencoes() {
        // Arrange
        List<ManutencaoArma> manutencoes = Arrays.asList(manutencao);
        when(manutencaoRepository.findTop20ByOrderByDataEntradaDesc()).thenReturn(manutencoes);

        // Act
        List<ManutencaoArma> resultado = manutencaoService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(manutencaoRepository).findTop20ByOrderByDataEntradaDesc();
    }

    @Test
    @DisplayName("Deve listar manutencoes por arma")
    void deveListarManutencoesPorArma() {
        // Arrange
        List<ManutencaoArma> manutencoes = Arrays.asList(manutencao);
        when(manutencaoRepository.findByArmaIdOrderByDataEntradaDesc(1L)).thenReturn(manutencoes);

        // Act
        List<ManutencaoArma> resultado = manutencaoService.listarPorArma(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(arma.getId(), resultado.get(0).getArma().getId());
        verify(manutencaoRepository).findByArmaIdOrderByDataEntradaDesc(1L);
    }

    @Test
    @DisplayName("Deve listar manutencoes pendentes")
    void deveListarManutencoesPendentes() {
        // Arrange
        List<ManutencaoArma> manutencoes = Arrays.asList(manutencao);
        when(manutencaoRepository.findByConcluidaFalseOrderByDataEntradaAsc()).thenReturn(manutencoes);

        // Act
        List<ManutencaoArma> resultado = manutencaoService.listarPendentes();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertFalse(resultado.get(0).getConcluida());
        verify(manutencaoRepository).findByConcluidaFalseOrderByDataEntradaAsc();
    }

    @Test
    @DisplayName("Deve listar manutencoes atrasadas")
    void deveListarManutencoesAtrasadas() {
        // Arrange
        manutencao.setDataPrevisao(LocalDate.now().minusDays(5));
        List<ManutencaoArma> manutencoes = Arrays.asList(manutencao);
        when(manutencaoRepository.findAtrasadas(any(LocalDate.class))).thenReturn(manutencoes);

        // Act
        List<ManutencaoArma> resultado = manutencaoService.listarAtrasadas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(manutencaoRepository).findAtrasadas(any(LocalDate.class));
    }

    @Test
    @DisplayName("Deve listar manutencoes concluidas")
    void deveListarManutencoesConcluidas() {
        // Arrange
        manutencao.setConcluida(true);
        manutencao.setDataSaida(LocalDate.now());
        List<ManutencaoArma> manutencoes = Arrays.asList(manutencao);
        when(manutencaoRepository.findByConcluidaTrueOrderByDataSaidaDesc()).thenReturn(manutencoes);

        // Act
        List<ManutencaoArma> resultado = manutencaoService.listarConcluidas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).getConcluida());
        verify(manutencaoRepository).findByConcluidaTrueOrderByDataSaidaDesc();
    }

    // === TESTES DE BUSCA ===

    @Test
    @DisplayName("Deve buscar manutencao por ID")
    void deveBuscarManutencaoPorId() {
        // Arrange
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));

        // Act
        Optional<ManutencaoArma> resultado = manutencaoService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(manutencao.getId(), resultado.get().getId());
        verify(manutencaoRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve retornar vazio quando manutencao nao existe")
    void deveRetornarVazioQuandoManutencaoNaoExiste() {
        // Arrange
        when(manutencaoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<ManutencaoArma> resultado = manutencaoService.buscarPorId(999L);

        // Assert
        assertTrue(resultado.isEmpty());
        verify(manutencaoRepository).findById(999L);
    }

    // === TESTES DE SALVAR ===

    @Test
    @DisplayName("Deve salvar nova manutencao e atualizar status da arma")
    void deveSalvarNovaManutencaoEAtualizarStatusArma() {
        // Arrange
        ManutencaoArma novaManutencao = new ManutencaoArma();
        novaManutencao.setArma(arma);
        novaManutencao.setTipo("Corretiva");
        novaManutencao.setConcluida(false);

        when(armaRepository.save(any(Arma.class))).thenReturn(arma);
        when(manutencaoRepository.save(any(ManutencaoArma.class))).thenAnswer(i -> {
            ManutencaoArma m = i.getArgument(0);
            m.setId(2L);
            return m;
        });

        // Act
        ManutencaoArma resultado = manutencaoService.salvar(novaManutencao, true);

        // Assert
        assertNotNull(resultado);
        assertEquals(StatusArma.MANUTENCAO, arma.getStatus());
        verify(armaRepository).save(arma);
        verify(manutencaoRepository).save(novaManutencao);
    }

    @Test
    @DisplayName("Deve salvar nova manutencao sem atualizar status da arma")
    void deveSalvarNovaManutencaoSemAtualizarStatusArma() {
        // Arrange
        ManutencaoArma novaManutencao = new ManutencaoArma();
        novaManutencao.setArma(arma);
        novaManutencao.setTipo("Preventiva");
        novaManutencao.setConcluida(false);

        when(manutencaoRepository.save(any(ManutencaoArma.class))).thenAnswer(i -> {
            ManutencaoArma m = i.getArgument(0);
            m.setId(2L);
            return m;
        });

        // Act
        ManutencaoArma resultado = manutencaoService.salvar(novaManutencao, false);

        // Assert
        assertNotNull(resultado);
        assertEquals(StatusArma.OPERACIONAL, arma.getStatus()); // nao mudou
        verify(armaRepository, never()).save(any(Arma.class));
        verify(manutencaoRepository).save(novaManutencao);
    }

    @Test
    @DisplayName("Deve salvar manutencao existente sem alterar status")
    void deveSalvarManutencaoExistenteSemAlterarStatus() {
        // Arrange
        manutencao.setId(1L); // ja existe

        when(manutencaoRepository.save(any(ManutencaoArma.class))).thenReturn(manutencao);

        // Act
        ManutencaoArma resultado = manutencaoService.salvar(manutencao, true);

        // Assert
        assertNotNull(resultado);
        verify(armaRepository, never()).save(any(Arma.class));
        verify(manutencaoRepository).save(manutencao);
    }

    // === TESTES DE CONCLUIR ===

    @Test
    @DisplayName("Deve concluir manutencao com servico realizado e custo")
    void deveConcluirManutencaoComServicoECusto() {
        // Arrange
        arma.setStatus(StatusArma.MANUTENCAO);
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));
        when(armaRepository.save(any(Arma.class))).thenReturn(arma);
        when(manutencaoRepository.save(any(ManutencaoArma.class))).thenReturn(manutencao);

        // Act
        ManutencaoArma resultado = manutencaoService.concluir(1L, "Limpeza completa realizada", new BigDecimal("150.00"));

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.getConcluida());
        assertNotNull(resultado.getDataSaida());
        assertEquals("Limpeza completa realizada", resultado.getServicoRealizado());
        assertEquals(new BigDecimal("150.00"), resultado.getCusto());
        assertEquals(StatusArma.OPERACIONAL, arma.getStatus());
        verify(manutencaoRepository).findById(1L);
        verify(armaRepository).save(arma);
        verify(manutencaoRepository).save(manutencao);
    }

    @Test
    @DisplayName("Deve concluir manutencao sem custo")
    void deveConcluirManutencaoSemCusto() {
        // Arrange
        arma.setStatus(StatusArma.MANUTENCAO);
        manutencao.setCusto(new BigDecimal("100.00")); // custo anterior
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));
        when(armaRepository.save(any(Arma.class))).thenReturn(arma);
        when(manutencaoRepository.save(any(ManutencaoArma.class))).thenReturn(manutencao);

        // Act
        ManutencaoArma resultado = manutencaoService.concluir(1L, "Servico realizado", null);

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.getConcluida());
        assertEquals(new BigDecimal("100.00"), resultado.getCusto()); // mantem o anterior
    }

    @Test
    @DisplayName("Deve lancar excecao ao concluir manutencao inexistente")
    void deveLancarExcecaoAoConcluirManutencaoInexistente() {
        // Arrange
        when(manutencaoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            manutencaoService.concluir(999L, "Servico", null);
        });
        assertTrue(ex.getMessage().contains("nao encontrada"));
    }

    // === TESTES DE REABRIR ===

    @Test
    @DisplayName("Deve reabrir manutencao concluida")
    void deveReabrirManutencaoConcluida() {
        // Arrange
        manutencao.setConcluida(true);
        manutencao.setDataSaida(LocalDate.now());
        arma.setStatus(StatusArma.OPERACIONAL);

        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));
        when(armaRepository.save(any(Arma.class))).thenReturn(arma);
        when(manutencaoRepository.save(any(ManutencaoArma.class))).thenReturn(manutencao);

        // Act
        manutencaoService.reabrir(1L);

        // Assert
        assertFalse(manutencao.getConcluida());
        assertNull(manutencao.getDataSaida());
        assertEquals(StatusArma.MANUTENCAO, arma.getStatus());
        verify(manutencaoRepository).findById(1L);
        verify(armaRepository).save(arma);
        verify(manutencaoRepository).save(manutencao);
    }

    @Test
    @DisplayName("Deve lancar excecao ao reabrir manutencao inexistente")
    void deveLancarExcecaoAoReabrirManutencaoInexistente() {
        // Arrange
        when(manutencaoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            manutencaoService.reabrir(999L);
        });
    }

    // === TESTES DE EXCLUIR ===

    @Test
    @DisplayName("Deve excluir manutencao pendente e retornar arma para operacional")
    void deveExcluirManutencaoPendenteERetornarArmaOperacional() {
        // Arrange
        arma.setStatus(StatusArma.MANUTENCAO);
        manutencao.setConcluida(false);

        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));
        when(manutencaoRepository.findByArmaIdOrderByDataEntradaDesc(1L)).thenReturn(Arrays.asList(manutencao));
        when(armaRepository.save(any(Arma.class))).thenReturn(arma);
        doNothing().when(manutencaoRepository).delete(manutencao);

        // Act
        manutencaoService.excluir(1L);

        // Assert
        assertEquals(StatusArma.OPERACIONAL, arma.getStatus());
        verify(manutencaoRepository).findById(1L);
        verify(armaRepository).save(arma);
        verify(manutencaoRepository).delete(manutencao);
    }

    @Test
    @DisplayName("Deve excluir manutencao sem alterar status quando ha outras pendentes")
    void deveExcluirManutencaoSemAlterarStatusQuandoHaOutrasPendentes() {
        // Arrange
        arma.setStatus(StatusArma.MANUTENCAO);
        manutencao.setConcluida(false);

        ManutencaoArma outraManutencao = new ManutencaoArma();
        outraManutencao.setId(2L);
        outraManutencao.setArma(arma);
        outraManutencao.setConcluida(false);

        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));
        when(manutencaoRepository.findByArmaIdOrderByDataEntradaDesc(1L))
            .thenReturn(Arrays.asList(manutencao, outraManutencao));
        doNothing().when(manutencaoRepository).delete(manutencao);

        // Act
        manutencaoService.excluir(1L);

        // Assert
        assertEquals(StatusArma.MANUTENCAO, arma.getStatus()); // nao mudou
        verify(armaRepository, never()).save(any(Arma.class));
        verify(manutencaoRepository).delete(manutencao);
    }

    @Test
    @DisplayName("Deve excluir manutencao concluida sem alterar status")
    void deveExcluirManutencaoConcluidaSemAlterarStatus() {
        // Arrange
        arma.setStatus(StatusArma.OPERACIONAL);
        manutencao.setConcluida(true);

        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));
        doNothing().when(manutencaoRepository).delete(manutencao);

        // Act
        manutencaoService.excluir(1L);

        // Assert
        assertEquals(StatusArma.OPERACIONAL, arma.getStatus());
        verify(armaRepository, never()).save(any(Arma.class));
        verify(manutencaoRepository).delete(manutencao);
    }

    @Test
    @DisplayName("Deve lancar excecao ao excluir manutencao inexistente")
    void deveLancarExcecaoAoExcluirManutencaoInexistente() {
        // Arrange
        when(manutencaoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            manutencaoService.excluir(999L);
        });
    }

    // === TESTES DE ESTATISTICAS ===

    @Test
    @DisplayName("Deve retornar estatisticas de manutencoes")
    void deveRetornarEstatisticas() {
        // Arrange
        when(manutencaoRepository.countByConcluidaFalse()).thenReturn(5L);
        when(manutencaoRepository.countByConcluidaTrue()).thenReturn(20L);
        when(manutencaoRepository.findAtrasadas(any(LocalDate.class))).thenReturn(Arrays.asList(manutencao));
        when(manutencaoRepository.findAll()).thenReturn(Arrays.asList(manutencao));
        when(manutencaoRepository.countByTipo()).thenReturn(Arrays.asList(
            new Object[]{"Preventiva", 10L},
            new Object[]{"Corretiva", 15L}
        ));

        // Act
        Map<String, Object> stats = manutencaoService.getEstatisticas();

        // Assert
        assertNotNull(stats);
        assertEquals(5L, stats.get("pendentes"));
        assertEquals(5L, stats.get("emAndamento"));
        assertEquals(20L, stats.get("concluidas"));
        assertEquals(1, stats.get("atrasadas"));
        assertTrue(stats.containsKey("esteMes"));
        assertTrue(stats.containsKey("porTipo"));
    }
}
