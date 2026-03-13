package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;

import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.frota.model.TipoCombustivel;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.repository.AbastecimentoRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do AbastecimentoService")
class AbastecimentoServiceTest {

    @Mock
    private AbastecimentoRepository abastecimentoRepository;

    @Mock
    private ViaturaRepository viaturaRepository;

    @InjectMocks
    private AbastecimentoService abastecimentoService;

    private Abastecimento abastecimento;
    private Abastecimento abastecimento2;
    private Viatura viatura;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");
        viatura.setKmAtual(50000);
        viatura.setAtivo(true);

        abastecimento = new Abastecimento();
        abastecimento.setId(1L);
        abastecimento.setViatura(viatura);
        abastecimento.setDataHora(LocalDateTime.now());
        abastecimento.setKmAtual(50500);
        abastecimento.setLitros(new BigDecimal("45.50"));
        abastecimento.setValorTotal(new BigDecimal("272.75"));
        abastecimento.setPrecoLitro(new BigDecimal("5.995"));
        abastecimento.setTipoCombustivel(TipoCombustivel.GASOLINA);
        abastecimento.setPosto("Posto Shell Centro");

        abastecimento2 = new Abastecimento();
        abastecimento2.setId(2L);
        abastecimento2.setViatura(viatura);
        abastecimento2.setDataHora(LocalDateTime.now().minusDays(7));
        abastecimento2.setKmAtual(50000);
        abastecimento2.setLitros(new BigDecimal("40.00"));
        abastecimento2.setValorTotal(new BigDecimal("240.00"));
        abastecimento2.setPrecoLitro(new BigDecimal("6.00"));
        abastecimento2.setTipoCombustivel(TipoCombustivel.GASOLINA);
    }

    // ==================== TESTES DE LISTAGEM ====================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todos os abastecimentos ordenados por data")
        void deveListarTodosOrdenados() {
            List<Abastecimento> abastecimentos = Arrays.asList(abastecimento, abastecimento2);
            when(abastecimentoRepository.findAllByOrderByDataHoraDesc())
                .thenReturn(abastecimentos);

            List<Abastecimento> resultado = abastecimentoService.listarTodos();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(abastecimentoRepository).findAllByOrderByDataHoraDesc();
        }

        @Test
        @DisplayName("Deve listar abastecimentos por viatura")
        void deveListarPorViatura() {
            List<Abastecimento> abastecimentos = Arrays.asList(abastecimento, abastecimento2);
            when(abastecimentoRepository.findByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(abastecimentos);

            List<Abastecimento> resultado = abastecimentoService.listarPorViatura(1L);

            assertEquals(2, resultado.size());
            verify(abastecimentoRepository).findByViaturaIdOrderByDataHoraDesc(1L);
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando nao houver abastecimentos")
        void deveRetornarListaVazia() {
            when(abastecimentoRepository.findAllByOrderByDataHoraDesc())
                .thenReturn(Collections.emptyList());

            List<Abastecimento> resultado = abastecimentoService.listarTodos();

            assertNotNull(resultado);
            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE BUSCA ====================

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar abastecimento por ID")
        void deveBuscarPorId() {
            when(abastecimentoRepository.findById(1L)).thenReturn(Optional.of(abastecimento));

            Optional<Abastecimento> resultado = abastecimentoService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(1L, resultado.get().getId());
            assertEquals(new BigDecimal("45.50"), resultado.get().getLitros());
        }

        @Test
        @DisplayName("Deve retornar vazio quando abastecimento nao encontrado")
        void deveRetornarVazioQuandoNaoEncontrado() {
            when(abastecimentoRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<Abastecimento> resultado = abastecimentoService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve buscar ultimo abastecimento da viatura")
        void deveBuscarUltimoAbastecimento() {
            when(abastecimentoRepository.findFirstByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Optional.of(abastecimento));

            Optional<Abastecimento> resultado = abastecimentoService.buscarUltimo(1L);

            assertTrue(resultado.isPresent());
            assertEquals(50500, resultado.get().getKmAtual());
        }

        @Test
        @DisplayName("Deve buscar KM anterior")
        void deveBuscarKmAnterior() {
            when(abastecimentoRepository.findAnterior(1L, 1L))
                .thenReturn(Arrays.asList(abastecimento2));

            Integer kmAnterior = abastecimentoService.buscarKmAnterior(1L, 1L);

            assertEquals(50000, kmAnterior);
        }

        @Test
        @DisplayName("Deve retornar null quando nao houver abastecimento anterior")
        void deveRetornarNullQuandoNaoHouverAnterior() {
            when(abastecimentoRepository.findAnterior(1L, 1L))
                .thenReturn(Collections.emptyList());

            Integer kmAnterior = abastecimentoService.buscarKmAnterior(1L, 1L);

            assertNull(kmAnterior);
        }
    }

    // ==================== TESTES DE CRUD ====================

    @Nested
    @DisplayName("Testes de CRUD")
    class CrudTests {

        @Test
        @DisplayName("Deve salvar abastecimento e atualizar KM da viatura")
        void deveSalvarAbastecimentoEAtualizarKm() {
            when(abastecimentoRepository.save(any(Abastecimento.class)))
                .thenReturn(abastecimento);
            when(viaturaRepository.save(any(Viatura.class)))
                .thenReturn(viatura);

            Abastecimento resultado = abastecimentoService.salvar(abastecimento);

            assertNotNull(resultado);
            assertEquals(50500, viatura.getKmAtual());
            verify(viaturaRepository).save(viatura);
        }

        @Test
        @DisplayName("Deve calcular preco por litro se nao informado")
        void deveCalcularPrecoLitro() {
            Abastecimento novoAbastecimento = new Abastecimento();
            novoAbastecimento.setViatura(viatura);
            novoAbastecimento.setKmAtual(51000);
            novoAbastecimento.setLitros(new BigDecimal("50.00"));
            novoAbastecimento.setValorTotal(new BigDecimal("300.00"));
            novoAbastecimento.setPrecoLitro(null);

            when(abastecimentoRepository.save(any(Abastecimento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

            Abastecimento resultado = abastecimentoService.salvar(novoAbastecimento);

            assertNotNull(resultado.getPrecoLitro());
            assertEquals(new BigDecimal("6.000"), resultado.getPrecoLitro());
        }

        @Test
        @DisplayName("Nao deve atualizar KM quando menor que atual")
        void naoDeveAtualizarKmQuandoMenor() {
            Abastecimento abastecimentoKmMenor = new Abastecimento();
            abastecimentoKmMenor.setViatura(viatura);
            abastecimentoKmMenor.setKmAtual(49000); // Menor que atual (50000)
            abastecimentoKmMenor.setLitros(new BigDecimal("30.00"));
            abastecimentoKmMenor.setValorTotal(new BigDecimal("180.00"));

            when(abastecimentoRepository.save(any(Abastecimento.class)))
                .thenReturn(abastecimentoKmMenor);

            abastecimentoService.salvar(abastecimentoKmMenor);

            verify(viaturaRepository, never()).save(any());
            assertEquals(50000, viatura.getKmAtual());
        }

        @Test
        @DisplayName("Deve excluir abastecimento")
        void deveExcluirAbastecimento() {
            doNothing().when(abastecimentoRepository).deleteById(1L);

            abastecimentoService.excluir(1L);

            verify(abastecimentoRepository).deleteById(1L);
        }
    }

    // ==================== TESTES DE CONSUMO MEDIO ====================

    @Nested
    @DisplayName("Testes de Consumo Medio")
    class ConsumoMedioTests {

        @Test
        @DisplayName("Deve calcular consumo medio corretamente")
        void deveCalcularConsumoMedio() {
            // abastecimento: 50500 km, 45.50 litros
            // abastecimento2: 50000 km, 40.00 litros
            // KM rodados: 500, Litros: 45.50 -> Consumo: 500/45.50 = 10.99 km/l
            List<Abastecimento> abastecimentos = Arrays.asList(abastecimento, abastecimento2);
            when(abastecimentoRepository.findByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(abastecimentos);

            BigDecimal consumo = abastecimentoService.calcularConsumoMedio(1L);

            assertNotNull(consumo);
            assertEquals(new BigDecimal("10.99"), consumo);
        }

        @Test
        @DisplayName("Deve retornar null quando menos de 2 abastecimentos")
        void deveRetornarNullQuandoMenosDe2Abastecimentos() {
            when(abastecimentoRepository.findByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Arrays.asList(abastecimento));

            BigDecimal consumo = abastecimentoService.calcularConsumoMedio(1L);

            assertNull(consumo);
        }

        @Test
        @DisplayName("Deve retornar null quando nao houver abastecimentos")
        void deveRetornarNullQuandoSemAbastecimentos() {
            when(abastecimentoRepository.findByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Collections.emptyList());

            BigDecimal consumo = abastecimentoService.calcularConsumoMedio(1L);

            assertNull(consumo);
        }
    }

    // ==================== TESTES DE ESTATISTICAS ====================

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve retornar gasto por viatura no mes")
        void deveRetornarGastoPorViaturaMes() {
            Object[] resultado1 = {1L, new BigDecimal("500.00")};
            Object[] resultado2 = {2L, new BigDecimal("300.00")};
            List<Object[]> resultados = new ArrayList<>();
            resultados.add(resultado1);
            resultados.add(resultado2);
            when(abastecimentoRepository.sumValorByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(resultados);

            Map<Long, BigDecimal> gastos = abastecimentoService.getGastoPorViaturaMes();

            assertEquals(2, gastos.size());
            assertEquals(new BigDecimal("500.00"), gastos.get(1L));
            assertEquals(new BigDecimal("300.00"), gastos.get(2L));
        }

        @Test
        @DisplayName("Deve retornar litros por viatura no mes")
        void deveRetornarLitrosPorViaturaMes() {
            Object[] resultado1 = {1L, new BigDecimal("100.00")};
            List<Object[]> resultados = new ArrayList<>();
            resultados.add(resultado1);
            when(abastecimentoRepository.sumLitrosByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(resultados);

            Map<Long, BigDecimal> litros = abastecimentoService.getLitrosPorViaturaMes();

            assertEquals(new BigDecimal("100.00"), litros.get(1L));
        }

        @Test
        @DisplayName("Deve retornar total gasto no mes")
        void deveRetornarTotalGastoMes() {
            when(abastecimentoRepository.sumValorTotalAfter(any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("5000.00"));

            BigDecimal total = abastecimentoService.getTotalGastoMes();

            assertEquals(new BigDecimal("5000.00"), total);
        }

        @Test
        @DisplayName("Deve retornar total de litros no mes")
        void deveRetornarTotalLitrosMes() {
            when(abastecimentoRepository.sumLitrosAfter(any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("1000.00"));

            BigDecimal total = abastecimentoService.getTotalLitrosMes();

            assertEquals(new BigDecimal("1000.00"), total);
        }

        @Test
        @DisplayName("Deve contar abastecimentos por viatura")
        void deveContarPorViatura() {
            when(abastecimentoRepository.countByViaturaId(1L)).thenReturn(15L);

            long contagem = abastecimentoService.contarPorViatura(1L);

            assertEquals(15L, contagem);
        }

        @Test
        @DisplayName("Deve retornar estatisticas do mes")
        void deveRetornarEstatisticasMes() {
            when(abastecimentoRepository.sumValorTotalAfter(any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("5000.00"));
            when(abastecimentoRepository.sumLitrosAfter(any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("1000.00"));
            when(abastecimentoRepository.sumValorByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.sumLitrosByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

            Map<String, Object> stats = abastecimentoService.getEstatisticasMes();

            assertNotNull(stats);
            assertEquals(new BigDecimal("5000.00"), stats.get("totalGasto"));
            assertEquals(new BigDecimal("1000.00"), stats.get("totalLitros"));
        }
    }

    // ==================== TESTES DE BUSCA POR DATA ====================

    @Nested
    @DisplayName("Testes de Busca por Data")
    class BuscaPorDataTests {

        @Test
        @DisplayName("Deve buscar abastecimentos por data")
        void deveBuscarPorData() {
            LocalDate hoje = LocalDate.now();
            when(abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(abastecimento));

            List<Abastecimento> resultado = abastecimentoService.buscarPorData(hoje);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve contar abastecimentos por data")
        void deveContarPorData() {
            LocalDate hoje = LocalDate.now();
            when(abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(abastecimento, abastecimento2));

            long contagem = abastecimentoService.contarPorData(hoje);

            assertEquals(2, contagem);
        }

        @Test
        @DisplayName("Deve retornar total gasto por data")
        void deveRetornarTotalGastoPorData() {
            LocalDate hoje = LocalDate.now();
            when(abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(abastecimento, abastecimento2));

            BigDecimal total = abastecimentoService.getTotalGastoPorData(hoje);

            // 272.75 + 240.00 = 512.75
            assertEquals(new BigDecimal("512.75"), total);
        }

        @Test
        @DisplayName("Deve retornar total de litros por data")
        void deveRetornarTotalLitrosPorData() {
            LocalDate hoje = LocalDate.now();
            when(abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(abastecimento, abastecimento2));

            BigDecimal total = abastecimentoService.getTotalLitrosPorData(hoje);

            // 45.50 + 40.00 = 85.50
            assertEquals(new BigDecimal("85.50"), total);
        }

        @Test
        @DisplayName("Deve retornar estatisticas do dia")
        void deveRetornarEstatisticasDia() {
            LocalDate hoje = LocalDate.now();
            when(abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(abastecimento));

            Map<String, Object> stats = abastecimentoService.getEstatisticasDia(hoje);

            assertNotNull(stats);
            assertEquals(1, stats.get("total"));
            assertEquals(new BigDecimal("272.75"), stats.get("totalGasto"));
            assertEquals(new BigDecimal("45.50"), stats.get("totalLitros"));
        }

        @Test
        @DisplayName("Deve retornar zero quando nao houver abastecimentos no dia")
        void deveRetornarZeroQuandoSemAbastecimentos() {
            LocalDate hoje = LocalDate.now();
            when(abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

            Map<String, Object> stats = abastecimentoService.getEstatisticasDia(hoje);

            assertEquals(0, stats.get("total"));
            assertEquals(BigDecimal.ZERO, stats.get("totalGasto"));
            assertEquals(BigDecimal.ZERO, stats.get("totalLitros"));
        }
    }

    // ==================== TESTES DE CASOS LIMITE ====================

    @Nested
    @DisplayName("Testes de Casos Limite")
    class CasosLimiteTests {

        @Test
        @DisplayName("Deve tratar valor total nulo no calculo de gasto diario")
        void deveTratarValorTotalNulo() {
            LocalDate hoje = LocalDate.now();
            Abastecimento abastSemValor = new Abastecimento();
            abastSemValor.setViatura(viatura);
            abastSemValor.setLitros(new BigDecimal("50.00"));
            abastSemValor.setValorTotal(null);

            when(abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(abastecimento, abastSemValor));

            BigDecimal total = abastecimentoService.getTotalGastoPorData(hoje);

            // Apenas o abastecimento com valor deve ser contado
            assertEquals(new BigDecimal("272.75"), total);
        }

        @Test
        @DisplayName("Deve tratar litros nulo no calculo de litros diarios")
        void deveTratarLitrosNulo() {
            LocalDate hoje = LocalDate.now();
            Abastecimento abastSemLitros = new Abastecimento();
            abastSemLitros.setViatura(viatura);
            abastSemLitros.setValorTotal(new BigDecimal("200.00"));
            abastSemLitros.setLitros(null);

            when(abastecimentoRepository.findByDataHoraBetweenOrderByDataHoraDesc(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(abastecimento, abastSemLitros));

            BigDecimal total = abastecimentoService.getTotalLitrosPorData(hoje);

            // Apenas o abastecimento com litros deve ser contado
            assertEquals(new BigDecimal("45.50"), total);
        }

        @Test
        @DisplayName("Nao deve calcular preco quando litros eh zero")
        void naoDeveCalcularPrecoQuandoLitrosZero() {
            Abastecimento abastLitrosZero = new Abastecimento();
            abastLitrosZero.setViatura(viatura);
            abastLitrosZero.setKmAtual(51000);
            abastLitrosZero.setLitros(BigDecimal.ZERO);
            abastLitrosZero.setValorTotal(new BigDecimal("300.00"));
            abastLitrosZero.setPrecoLitro(null);

            when(abastecimentoRepository.save(any(Abastecimento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

            Abastecimento resultado = abastecimentoService.salvar(abastLitrosZero);

            // Preco nao deve ser calculado quando litros = 0
            assertNull(resultado.getPrecoLitro());
        }
    }
}
