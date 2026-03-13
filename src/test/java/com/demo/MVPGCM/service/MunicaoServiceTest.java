package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.armamento.model.MovimentacaoMunicao;
import com.demo.MVPGCM.modules.armamento.repository.LoteMunicaoRepository;
import com.demo.MVPGCM.modules.armamento.repository.MunicaoRepository;
import com.demo.MVPGCM.modules.armamento.repository.MovimentacaoMunicaoRepository;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.LoteMunicao;
import com.demo.MVPGCM.modules.armamento.service.MunicaoService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.Municao;

import com.demo.MVPGCM.modules.armamento.model.TipoMovimentacaoMunicao;
import com.demo.MVPGCM.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do MunicaoService")
class MunicaoServiceTest {

    @Mock
    private MunicaoRepository municaoRepository;

    @Mock
    private LoteMunicaoRepository loteRepository;

    @Mock
    private MovimentacaoMunicaoRepository movimentacaoRepository;

    @InjectMocks
    private MunicaoService municaoService;

    private Municao municao;
    private LoteMunicao lote;
    private MovimentacaoMunicao movimentacao;
    private Usuario responsavel;

    @BeforeEach
    void setUp() {
        municao = new Municao();
        municao.setId(1L);
        municao.setCalibre(CalibreArma.CALIBRE_9MM);
        municao.setAtivo(true);
        municao.setQuantidadeMinima(100);

        lote = new LoteMunicao();
        lote.setId(1L);
        lote.setNumeroLote("LOTE-2024-001");
        lote.setMunicao(municao);
        lote.setQuantidadeInicial(500);
        lote.setSaldoAtual(500);
        lote.setDataValidade(LocalDate.now().plusYears(2));
        lote.setDataEntrada(LocalDate.now());
        lote.setAtivo(true);

        responsavel = new Usuario();
        responsavel.setId(1L);
        responsavel.setLogin("admin");

        movimentacao = new MovimentacaoMunicao();
        movimentacao.setId(1L);
        movimentacao.setLote(lote);
        movimentacao.setTipo(TipoMovimentacaoMunicao.ENTRADA_COMPRA);
        movimentacao.setQuantidade(100);
        movimentacao.setDataMovimentacao(LocalDateTime.now());
    }

    // === TESTES DE MUNICAO ===

    @Test
    @DisplayName("Deve listar todas as municoes ativas")
    void deveListarTodasMunicoes() {
        // Arrange
        List<Municao> municoes = Arrays.asList(municao);
        when(municaoRepository.findByAtivoTrueOrderByCalibreAsc()).thenReturn(municoes);

        // Act
        List<Municao> resultado = municaoService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(municaoRepository).findByAtivoTrueOrderByCalibreAsc();
    }

    @Test
    @DisplayName("Deve buscar municao por ID")
    void deveBuscarMunicaoPorId() {
        // Arrange
        when(municaoRepository.findById(1L)).thenReturn(Optional.of(municao));

        // Act
        Optional<Municao> resultado = municaoService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(municao.getId(), resultado.get().getId());
        verify(municaoRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve buscar municao por calibre")
    void deveBuscarMunicaoPorCalibre() {
        // Arrange
        when(municaoRepository.findByCalibreAndAtivoTrue(CalibreArma.CALIBRE_9MM)).thenReturn(Optional.of(municao));

        // Act
        Optional<Municao> resultado = municaoService.buscarPorCalibre(CalibreArma.CALIBRE_9MM);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(CalibreArma.CALIBRE_9MM, resultado.get().getCalibre());
        verify(municaoRepository).findByCalibreAndAtivoTrue(CalibreArma.CALIBRE_9MM);
    }

    @Test
    @DisplayName("Deve salvar municao corretamente")
    void deveSalvarMunicao() {
        // Arrange
        when(municaoRepository.save(any(Municao.class))).thenReturn(municao);

        // Act
        Municao resultado = municaoService.salvar(municao);

        // Assert
        assertNotNull(resultado);
        assertEquals(municao.getCalibre(), resultado.getCalibre());
        verify(municaoRepository).save(municao);
    }

    // === TESTES DE LOTES ===

    @Test
    @DisplayName("Deve listar todos os lotes ativos")
    void deveListarLotes() {
        // Arrange
        List<LoteMunicao> lotes = Arrays.asList(lote);
        when(loteRepository.findByAtivoTrueOrderByDataValidadeAsc()).thenReturn(lotes);

        // Act
        List<LoteMunicao> resultado = municaoService.listarLotes();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(loteRepository).findByAtivoTrueOrderByDataValidadeAsc();
    }

    @Test
    @DisplayName("Deve listar lotes por municao")
    void deveListarLotesPorMunicao() {
        // Arrange
        List<LoteMunicao> lotes = Arrays.asList(lote);
        when(loteRepository.findByMunicaoIdAndAtivoTrueOrderByDataValidadeAsc(1L)).thenReturn(lotes);

        // Act
        List<LoteMunicao> resultado = municaoService.listarLotesPorMunicao(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(loteRepository).findByMunicaoIdAndAtivoTrueOrderByDataValidadeAsc(1L);
    }

    @Test
    @DisplayName("Deve listar lotes disponiveis por calibre")
    void deveListarLotesDisponiveis() {
        // Arrange
        List<LoteMunicao> lotes = Arrays.asList(lote);
        when(loteRepository.findDisponiveisPorCalibre(eq(CalibreArma.CALIBRE_9MM), any(LocalDate.class))).thenReturn(lotes);

        // Act
        List<LoteMunicao> resultado = municaoService.listarLotesDisponiveis(CalibreArma.CALIBRE_9MM);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(loteRepository).findDisponiveisPorCalibre(eq(CalibreArma.CALIBRE_9MM), any(LocalDate.class));
    }

    @Test
    @DisplayName("Deve listar lotes vencendo")
    void deveListarLotesVencendo() {
        // Arrange
        lote.setDataValidade(LocalDate.now().plusDays(30));
        List<LoteMunicao> lotes = Arrays.asList(lote);
        when(loteRepository.findVencendoAte(any(LocalDate.class))).thenReturn(lotes);

        // Act
        List<LoteMunicao> resultado = municaoService.listarLotesVencendo(60);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(loteRepository).findVencendoAte(any(LocalDate.class));
    }

    @Test
    @DisplayName("Deve listar lotes vencidos")
    void deveListarLotesVencidos() {
        // Arrange
        lote.setDataValidade(LocalDate.now().minusDays(10));
        List<LoteMunicao> lotes = Arrays.asList(lote);
        when(loteRepository.findVencidos(any(LocalDate.class))).thenReturn(lotes);

        // Act
        List<LoteMunicao> resultado = municaoService.listarLotesVencidos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(loteRepository).findVencidos(any(LocalDate.class));
    }

    @Test
    @DisplayName("Deve buscar lote por ID")
    void deveBuscarLotePorId() {
        // Arrange
        when(loteRepository.findById(1L)).thenReturn(Optional.of(lote));

        // Act
        Optional<LoteMunicao> resultado = municaoService.buscarLotePorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(lote.getNumeroLote(), resultado.get().getNumeroLote());
        verify(loteRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve cadastrar lote com saldo inicial")
    void deveCadastrarLote() {
        // Arrange
        LoteMunicao novoLote = new LoteMunicao();
        novoLote.setMunicao(municao);
        novoLote.setNumeroLote("LOTE-NOVO");
        novoLote.setQuantidadeInicial(200);
        novoLote.setDataValidade(LocalDate.now().plusYears(1));

        when(loteRepository.save(any(LoteMunicao.class))).thenAnswer(i -> {
            LoteMunicao l = i.getArgument(0);
            l.setId(2L);
            return l;
        });

        // Act
        LoteMunicao resultado = municaoService.cadastrarLote(novoLote);

        // Assert
        assertNotNull(resultado);
        assertEquals(200, resultado.getSaldoAtual());
        assertNotNull(resultado.getDataEntrada());
        verify(loteRepository).save(novoLote);
    }

    // === TESTES DE MOVIMENTACOES ===

    @Test
    @DisplayName("Deve listar movimentacoes recentes")
    void deveListarMovimentacoes() {
        // Arrange
        List<MovimentacaoMunicao> movimentacoes = Arrays.asList(movimentacao);
        when(movimentacaoRepository.findTop50ByOrderByDataMovimentacaoDesc()).thenReturn(movimentacoes);

        // Act
        List<MovimentacaoMunicao> resultado = municaoService.listarMovimentacoes();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(movimentacaoRepository).findTop50ByOrderByDataMovimentacaoDesc();
    }

    @Test
    @DisplayName("Deve listar movimentacoes por periodo")
    void deveListarMovimentacoesPorPeriodo() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.now().minusDays(7);
        LocalDateTime fim = LocalDateTime.now();
        List<MovimentacaoMunicao> movimentacoes = Arrays.asList(movimentacao);
        when(movimentacaoRepository.findByPeriodo(inicio, fim)).thenReturn(movimentacoes);

        // Act
        List<MovimentacaoMunicao> resultado = municaoService.listarMovimentacoesPorPeriodo(inicio, fim);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(movimentacaoRepository).findByPeriodo(inicio, fim);
    }

    @Test
    @DisplayName("Deve listar movimentacoes por lote")
    void deveListarMovimentacoesPorLote() {
        // Arrange
        List<MovimentacaoMunicao> movimentacoes = Arrays.asList(movimentacao);
        when(movimentacaoRepository.findByLoteIdOrderByDataMovimentacaoDesc(1L)).thenReturn(movimentacoes);

        // Act
        List<MovimentacaoMunicao> resultado = municaoService.listarMovimentacoesPorLote(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(movimentacaoRepository).findByLoteIdOrderByDataMovimentacaoDesc(1L);
    }

    @Test
    @DisplayName("Deve registrar entrada de municao")
    void deveRegistrarEntrada() {
        // Arrange
        when(loteRepository.findById(1L)).thenReturn(Optional.of(lote));
        when(loteRepository.save(any(LoteMunicao.class))).thenReturn(lote);
        when(movimentacaoRepository.save(any(MovimentacaoMunicao.class))).thenAnswer(i -> {
            MovimentacaoMunicao m = i.getArgument(0);
            m.setId(2L);
            return m;
        });

        // Act
        MovimentacaoMunicao resultado = municaoService.registrarEntrada(
            1L, 100, TipoMovimentacaoMunicao.ENTRADA_COMPRA, "NF-123", "Obs", responsavel);

        // Assert
        assertNotNull(resultado);
        assertEquals(100, resultado.getQuantidade());
        assertEquals(600, resultado.getSaldoPosterior()); // 500 + 100
        verify(loteRepository).findById(1L);
        verify(loteRepository).save(lote);
        verify(movimentacaoRepository).save(any(MovimentacaoMunicao.class));
    }

    @Test
    @DisplayName("Deve lancar excecao para entrada com tipo invalido")
    void deveLancarExcecaoParaEntradaComTipoInvalido() {
        // Arrange
        when(loteRepository.findById(1L)).thenReturn(Optional.of(lote));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            municaoService.registrarEntrada(1L, 100, TipoMovimentacaoMunicao.SAIDA_CAUTELA, null, null, responsavel);
        });
    }

    @Test
    @DisplayName("Deve registrar saida de municao")
    void deveRegistrarSaida() {
        // Arrange
        when(loteRepository.findById(1L)).thenReturn(Optional.of(lote));
        when(loteRepository.save(any(LoteMunicao.class))).thenReturn(lote);
        when(movimentacaoRepository.save(any(MovimentacaoMunicao.class))).thenAnswer(i -> {
            MovimentacaoMunicao m = i.getArgument(0);
            m.setId(2L);
            return m;
        });

        // Act
        MovimentacaoMunicao resultado = municaoService.registrarSaida(
            1L, 50, TipoMovimentacaoMunicao.SAIDA_TREINAMENTO, "GCM", "Obs", responsavel);

        // Assert
        assertNotNull(resultado);
        assertEquals(50, resultado.getQuantidade());
        assertEquals(450, resultado.getSaldoPosterior()); // 500 - 50
        verify(loteRepository).findById(1L);
        verify(loteRepository).save(lote);
        verify(movimentacaoRepository).save(any(MovimentacaoMunicao.class));
    }

    @Test
    @DisplayName("Deve lancar excecao para saida com saldo insuficiente")
    void deveLancarExcecaoParaSaidaComSaldoInsuficiente() {
        // Arrange
        lote.setSaldoAtual(30);
        when(loteRepository.findById(1L)).thenReturn(Optional.of(lote));

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            municaoService.registrarSaida(1L, 50, TipoMovimentacaoMunicao.SAIDA_TREINAMENTO, "GCM", null, responsavel);
        });
        assertTrue(ex.getMessage().contains("Saldo insuficiente"));
    }

    @Test
    @DisplayName("Deve lancar excecao para lote nao encontrado")
    void deveLancarExcecaoParaLoteNaoEncontrado() {
        // Arrange
        when(loteRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            municaoService.registrarEntrada(999L, 100, TipoMovimentacaoMunicao.ENTRADA_COMPRA, null, null, responsavel);
        });
    }

    // === TESTES DE SALDO ===

    @Test
    @DisplayName("Deve retornar saldo por calibre")
    void deveRetornarSaldoPorCalibre() {
        // Arrange
        when(loteRepository.sumSaldoByCalibre(CalibreArma.CALIBRE_9MM)).thenReturn(500);

        // Act
        int saldo = municaoService.getSaldoPorCalibre(CalibreArma.CALIBRE_9MM);

        // Assert
        assertEquals(500, saldo);
        verify(loteRepository).sumSaldoByCalibre(CalibreArma.CALIBRE_9MM);
    }

    @Test
    @DisplayName("Deve retornar zero quando saldo e nulo")
    void deveRetornarZeroQuandoSaldoNulo() {
        // Arrange
        when(loteRepository.sumSaldoByCalibre(CalibreArma.CALIBRE_380)).thenReturn(null);

        // Act
        int saldo = municaoService.getSaldoPorCalibre(CalibreArma.CALIBRE_380);

        // Assert
        assertEquals(0, saldo);
    }

    @Test
    @DisplayName("Deve retornar saldo por todos os calibres")
    void deveRetornarSaldoPorTodosCalibres() {
        // Arrange
        Object[] resultado1 = {CalibreArma.CALIBRE_9MM, 500};
        Object[] resultado2 = {CalibreArma.CALIBRE_40, 300};
        List<Object[]> resultados = Arrays.asList(resultado1, resultado2);
        when(loteRepository.sumSaldoPorCalibre()).thenReturn(resultados);

        // Act
        Map<CalibreArma, Integer> saldos = municaoService.getSaldoPorCalibres();

        // Assert
        assertNotNull(saldos);
        assertEquals(2, saldos.size());
        assertEquals(500, saldos.get(CalibreArma.CALIBRE_9MM));
        assertEquals(300, saldos.get(CalibreArma.CALIBRE_40));
    }

    // === TESTES DE ALERTAS ===

    @Test
    @DisplayName("Deve retornar alertas de municao")
    void deveRetornarAlertas() {
        // Arrange
        when(municaoRepository.findAllParaVerificarEstoque()).thenReturn(Arrays.asList());
        when(loteRepository.findVencidos(any(LocalDate.class))).thenReturn(Arrays.asList());
        when(loteRepository.findVencendoAte(any(LocalDate.class))).thenReturn(Arrays.asList());

        // Act
        Map<String, Object> alertas = municaoService.getAlertas();

        // Assert
        assertNotNull(alertas);
        assertTrue(alertas.containsKey("estoqueBaixo"));
        assertTrue(alertas.containsKey("lotesVencidos"));
        assertTrue(alertas.containsKey("lotesVencendo"));
        assertTrue(alertas.containsKey("total"));
    }

    // === TESTES DE ESTATISTICAS ===

    @Test
    @DisplayName("Deve retornar estatisticas de municao")
    void deveRetornarEstatisticas() {
        // Arrange
        when(municaoRepository.countByAtivoTrue()).thenReturn(5L);
        when(loteRepository.countByAtivoTrue()).thenReturn(10L);
        when(loteRepository.countComSaldo()).thenReturn(8L);
        when(loteRepository.sumSaldoPorCalibre()).thenReturn(Arrays.asList());
        when(movimentacaoRepository.sumEntradasAfter(any(LocalDateTime.class))).thenReturn(100);
        when(movimentacaoRepository.sumSaidasAfter(any(LocalDateTime.class))).thenReturn(50);
        when(municaoRepository.findAllParaVerificarEstoque()).thenReturn(Arrays.asList());
        when(loteRepository.findVencidos(any(LocalDate.class))).thenReturn(Arrays.asList());
        when(loteRepository.findVencendoAte(any(LocalDate.class))).thenReturn(Arrays.asList());

        // Act
        Map<String, Object> stats = municaoService.getEstatisticas();

        // Assert
        assertNotNull(stats);
        assertEquals(5L, stats.get("totalCadastros"));
        assertEquals(10L, stats.get("totalLotes"));
        assertEquals(8L, stats.get("lotesComSaldo"));
        assertEquals(100, stats.get("entradasMes"));
        assertEquals(50, stats.get("saidasMes"));
    }

    // === TESTES DE ENUMS ===

    @Test
    @DisplayName("Deve retornar calibres disponiveis")
    void deveRetornarCalibresDisponiveis() {
        // Act
        CalibreArma[] calibres = municaoService.getCalibresDisponiveis();

        // Assert
        assertNotNull(calibres);
        assertTrue(calibres.length > 0);
        assertEquals(CalibreArma.values().length, calibres.length);
    }

    @Test
    @DisplayName("Deve retornar tipos de movimentacao")
    void deveRetornarTiposMovimentacao() {
        // Act
        TipoMovimentacaoMunicao[] tipos = municaoService.getTiposMovimentacao();

        // Assert
        assertNotNull(tipos);
        assertTrue(tipos.length > 0);
        assertEquals(TipoMovimentacaoMunicao.values().length, tipos.length);
    }
}
