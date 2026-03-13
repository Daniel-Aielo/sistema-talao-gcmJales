package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;

import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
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
@DisplayName("Testes do ManutencaoService")
class ManutencaoServiceTest {

    @Mock
    private ManutencaoRepository manutencaoRepository;

    @Mock
    private ViaturaRepository viaturaRepository;

    @InjectMocks
    private ManutencaoService manutencaoService;

    private Viatura viatura;
    private Manutencao manutencao;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("J01");
        viatura.setPlaca("ABC-1234");

        manutencao = new Manutencao();
        manutencao.setId(1L);
        manutencao.setViatura(viatura);
        manutencao.setTipo("Troca de Óleo");
        manutencao.setCategoria("PREVENTIVA");
        manutencao.setPrioridade("MEDIA");
        manutencao.setData(LocalDate.now());
        manutencao.setCusto(new BigDecimal("150.00"));
        manutencao.setConcluida(false);
    }

    @Test
    @DisplayName("Deve listar todas as manutenções ordenadas por data")
    void deveListarTodasManutencoes() {
        // Arrange
        List<Manutencao> manutencoes = Arrays.asList(manutencao);
        when(manutencaoRepository.findAllByOrderByDataDesc()).thenReturn(manutencoes);

        // Act
        List<Manutencao> resultado = manutencaoService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Troca de Óleo", resultado.get(0).getTipo());
        verify(manutencaoRepository, times(1)).findAllByOrderByDataDesc();
    }

    @Test
    @DisplayName("Deve buscar manutenção por ID")
    void deveBuscarPorId() {
        // Arrange
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));

        // Act
        Optional<Manutencao> resultado = manutencaoService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("Troca de Óleo", resultado.get().getTipo());
    }

    @Test
    @DisplayName("Deve retornar vazio quando manutenção não encontrada")
    void deveRetornarVazioQuandoNaoEncontrada() {
        // Arrange
        when(manutencaoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Manutencao> resultado = manutencaoService.buscarPorId(999L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Deve salvar manutenção com sucesso")
    void deveSalvarManutencao() {
        // Arrange
        when(manutencaoRepository.save(any(Manutencao.class))).thenReturn(manutencao);

        // Act
        Manutencao resultado = manutencaoService.salvar(manutencao);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(manutencaoRepository, times(1)).save(manutencao);
    }

    @Test
    @DisplayName("Deve calcular garantia ao salvar manutenção com garantiaMeses")
    void deveCalcularGarantiaAoSalvar() {
        // Arrange
        manutencao.setGarantiaMeses(6);
        manutencao.setData(LocalDate.of(2026, 1, 15));
        when(manutencaoRepository.save(any(Manutencao.class))).thenReturn(manutencao);

        // Act
        Manutencao resultado = manutencaoService.salvar(manutencao);

        // Assert
        assertNotNull(resultado.getGarantiaAte());
        assertEquals(LocalDate.of(2026, 7, 15), resultado.getGarantiaAte());
    }

    @Test
    @DisplayName("Deve marcar manutenção como concluída")
    void deveMarcarComoConcluida() {
        // Arrange
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));
        when(manutencaoRepository.save(any(Manutencao.class))).thenReturn(manutencao);

        // Act
        manutencaoService.marcarConcluida(1L);

        // Assert
        assertTrue(manutencao.getConcluida());
        verify(manutencaoRepository, times(1)).save(manutencao);
    }

    @Test
    @DisplayName("Deve reabrir manutenção concluída")
    void deveReabrirManutencao() {
        // Arrange
        manutencao.setConcluida(true);
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencao));
        when(manutencaoRepository.save(any(Manutencao.class))).thenReturn(manutencao);

        // Act
        manutencaoService.reabrirManutencao(1L);

        // Assert
        assertFalse(manutencao.getConcluida());
        verify(manutencaoRepository, times(1)).save(manutencao);
    }

    @Test
    @DisplayName("Deve listar manutenções pendentes")
    void deveListarPendentes() {
        // Arrange
        List<Manutencao> pendentes = Arrays.asList(manutencao);
        when(manutencaoRepository.findByConcluidaFalseOrderByDataAsc()).thenReturn(pendentes);

        // Act
        List<Manutencao> resultado = manutencaoService.listarPendentes();

        // Assert
        assertEquals(1, resultado.size());
        assertFalse(resultado.get(0).getConcluida());
    }

    @Test
    @DisplayName("Deve listar manutenções por viatura")
    void deveListarPorViatura() {
        // Arrange
        List<Manutencao> manutencoes = Arrays.asList(manutencao);
        when(manutencaoRepository.findByViaturaIdOrderByDataDesc(1L)).thenReturn(manutencoes);

        // Act
        List<Manutencao> resultado = manutencaoService.listarPorViatura(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("J01", resultado.get(0).getViatura().getPrefixo());
    }

    @Test
    @DisplayName("Deve excluir manutenção")
    void deveExcluirManutencao() {
        // Arrange
        doNothing().when(manutencaoRepository).deleteById(1L);

        // Act
        manutencaoService.excluir(1L);

        // Assert
        verify(manutencaoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Deve calcular custo total de lista de manutenções")
    void deveCalcularCustoTotal() {
        // Arrange
        Manutencao m1 = new Manutencao();
        m1.setCusto(new BigDecimal("100.00"));

        Manutencao m2 = new Manutencao();
        m2.setCusto(new BigDecimal("250.50"));

        Manutencao m3 = new Manutencao();
        m3.setCusto(null); // Sem custo

        List<Manutencao> manutencoes = Arrays.asList(m1, m2, m3);

        // Act
        BigDecimal total = manutencaoService.calcularCustoTotal(manutencoes);

        // Assert
        assertEquals(new BigDecimal("350.50"), total);
    }

    @Test
    @DisplayName("Deve retornar lista de tipos padrão")
    void deveRetornarTiposPadrao() {
        // Act
        List<String> tipos = manutencaoService.getTiposPadrao();

        // Assert
        assertNotNull(tipos);
        assertFalse(tipos.isEmpty());
        assertTrue(tipos.contains("Troca de Óleo"));
        assertTrue(tipos.contains("Revisão Geral"));
        assertTrue(tipos.contains("Freios"));
    }

    @Test
    @DisplayName("Deve retornar lista de categorias")
    void deveRetornarCategorias() {
        // Act
        List<String> categorias = manutencaoService.getCategorias();

        // Assert
        assertEquals(2, categorias.size());
        assertTrue(categorias.contains("PREVENTIVA"));
        assertTrue(categorias.contains("CORRETIVA"));
    }

    @Test
    @DisplayName("Deve retornar lista de prioridades")
    void deveRetornarPrioridades() {
        // Act
        List<String> prioridades = manutencaoService.getPrioridades();

        // Assert
        assertEquals(4, prioridades.size());
        assertTrue(prioridades.contains("BAIXA"));
        assertTrue(prioridades.contains("MEDIA"));
        assertTrue(prioridades.contains("ALTA"));
        assertTrue(prioridades.contains("URGENTE"));
    }

    @Test
    @DisplayName("Deve contar manutenções por viatura")
    void deveContarPorViatura() {
        // Arrange
        when(manutencaoRepository.countByViaturaId(1L)).thenReturn(5L);

        // Act
        long count = manutencaoService.contarPorViatura(1L);

        // Assert
        assertEquals(5L, count);
    }

    @Test
    @DisplayName("Deve listar manutenções atrasadas")
    void deveListarAtrasadas() {
        // Arrange
        manutencao.setDataPrevisao(LocalDate.now().minusDays(5));
        List<Manutencao> atrasadas = Arrays.asList(manutencao);
        when(manutencaoRepository.findAtrasadas(any(LocalDate.class))).thenReturn(atrasadas);

        // Act
        List<Manutencao> resultado = manutencaoService.listarAtrasadas();

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar manutenções próximas a vencer")
    void deveListarProximasVencer() {
        // Arrange
        manutencao.setDataPrevisao(LocalDate.now().plusDays(3));
        List<Manutencao> proximas = Arrays.asList(manutencao);
        when(manutencaoRepository.findProximasVencer(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(proximas);

        // Act
        List<Manutencao> resultado = manutencaoService.listarProximasVencer(7);

        // Assert
        assertEquals(1, resultado.size());
    }
}
