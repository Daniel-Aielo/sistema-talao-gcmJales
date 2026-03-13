package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.repository.AbastecimentoRepository;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ViaturaService")
class ViaturaServiceTest {

    @Mock
    private ViaturaRepository viaturaRepository;

    @Mock
    private TalaoRepository talaoRepository;

    @Mock
    private ManutencaoRepository manutencaoRepository;

    @Mock
    private AbastecimentoRepository abastecimentoRepository;

    @InjectMocks
    private ViaturaService viaturaService;

    private Viatura viatura;
    private Viatura viatura2;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");
        viatura.setModelo("Spin");
        viatura.setMarca("Chevrolet");
        viatura.setAnoFabricacao(2022);
        viatura.setStatus(StatusViatura.OPERACIONAL);
        viatura.setAtivo(true);
        viatura.setKmAtual(50000);
        viatura.setKmProximaTrocaOleo(55000);
        viatura.setKmProximaRevisao(60000);
        viatura.setVencimentoLicenciamento(LocalDate.now().plusMonths(6));
        viatura.setVencimentoSeguro(LocalDate.now().plusMonths(12));

        viatura2 = new Viatura();
        viatura2.setId(2L);
        viatura2.setPrefixo("GCM-02");
        viatura2.setPlaca("DEF-5678");
        viatura2.setModelo("Strada");
        viatura2.setMarca("Fiat");
        viatura2.setAnoFabricacao(2021);
        viatura2.setStatus(StatusViatura.EM_MANUTENCAO);
        viatura2.setAtivo(true);
        viatura2.setKmAtual(80000);
    }

    // ==================== TESTES DE LISTAGEM ====================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todas as viaturas")
        void deveListarTodas() {
            List<Viatura> viaturas = Arrays.asList(viatura, viatura2);
            when(viaturaRepository.findAll()).thenReturn(viaturas);

            List<Viatura> resultado = viaturaService.listarTodas();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(viaturaRepository).findAll();
        }

        @Test
        @DisplayName("Deve listar apenas viaturas ativas")
        void deveListarAtivas() {
            List<Viatura> ativas = Arrays.asList(viatura);
            when(viaturaRepository.findByAtivoTrueOrderByPrefixoAsc()).thenReturn(ativas);

            List<Viatura> resultado = viaturaService.listarAtivas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(viaturaRepository).findByAtivoTrueOrderByPrefixoAsc();
        }

        @Test
        @DisplayName("Deve listar viaturas operacionais")
        void deveListarOperacionais() {
            List<Viatura> operacionais = Arrays.asList(viatura);
            when(viaturaRepository.findByAtivoTrueAndStatus(StatusViatura.OPERACIONAL))
                .thenReturn(operacionais);

            List<Viatura> resultado = viaturaService.listarOperacionais();

            assertEquals(1, resultado.size());
            assertEquals(StatusViatura.OPERACIONAL, resultado.get(0).getStatus());
        }

        @Test
        @DisplayName("Deve listar viaturas por status")
        void deveListarPorStatus() {
            List<Viatura> emManutencao = Arrays.asList(viatura2);
            when(viaturaRepository.findByStatusAndAtivoTrue(StatusViatura.EM_MANUTENCAO))
                .thenReturn(emManutencao);

            List<Viatura> resultado = viaturaService.listarPorStatus(StatusViatura.EM_MANUTENCAO);

            assertEquals(1, resultado.size());
            assertEquals(StatusViatura.EM_MANUTENCAO, resultado.get(0).getStatus());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando nao houver viaturas")
        void deveRetornarListaVazia() {
            when(viaturaRepository.findAll()).thenReturn(Collections.emptyList());

            List<Viatura> resultado = viaturaService.listarTodas();

            assertNotNull(resultado);
            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE BUSCA ====================

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar viatura por ID")
        void deveBuscarPorId() {
            when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));

            Optional<Viatura> resultado = viaturaService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("GCM-01", resultado.get().getPrefixo());
        }

        @Test
        @DisplayName("Deve retornar vazio quando viatura nao encontrada")
        void deveRetornarVazioQuandoNaoEncontrada() {
            when(viaturaRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<Viatura> resultado = viaturaService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve listar com filtros")
        void deveListarComFiltros() {
            List<Viatura> filtradas = Arrays.asList(viatura);
            when(viaturaRepository.findComFiltros(StatusViatura.OPERACIONAL.name(), true, "GCM"))
                .thenReturn(filtradas);

            List<Viatura> resultado = viaturaService.listarComFiltros(
                StatusViatura.OPERACIONAL, true, "GCM"
            );

            assertEquals(1, resultado.size());
        }
    }

    // ==================== TESTES DE CRUD ====================

    @Nested
    @DisplayName("Testes de CRUD")
    class CrudTests {

        @Test
        @DisplayName("Deve salvar viatura")
        void deveSalvarViatura() {
            when(viaturaRepository.save(any(Viatura.class))).thenReturn(viatura);

            Viatura resultado = viaturaService.salvar(viatura);

            assertNotNull(resultado);
            assertEquals("GCM-01", resultado.getPrefixo());
            verify(viaturaRepository).save(viatura);
        }

        @Test
        @DisplayName("Deve desativar viatura")
        void deveDesativarViatura() {
            when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));
            when(viaturaRepository.save(any(Viatura.class))).thenReturn(viatura);

            viaturaService.desativar(1L);

            assertFalse(viatura.getAtivo());
            verify(viaturaRepository).save(viatura);
        }

        @Test
        @DisplayName("Deve ativar viatura")
        void deveAtivarViatura() {
            viatura.setAtivo(false);
            when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));
            when(viaturaRepository.save(any(Viatura.class))).thenReturn(viatura);

            viaturaService.ativar(1L);

            assertTrue(viatura.getAtivo());
            verify(viaturaRepository).save(viatura);
        }

        @Test
        @DisplayName("Deve alterar status da viatura")
        void deveAlterarStatus() {
            when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));
            when(viaturaRepository.save(any(Viatura.class))).thenReturn(viatura);

            viaturaService.alterarStatus(1L, StatusViatura.EM_MANUTENCAO);

            assertEquals(StatusViatura.EM_MANUTENCAO, viatura.getStatus());
            verify(viaturaRepository).save(viatura);
        }

        @Test
        @DisplayName("Nao deve fazer nada ao desativar viatura inexistente")
        void naoDeveFazerNadaAoDesativarInexistente() {
            when(viaturaRepository.findById(999L)).thenReturn(Optional.empty());

            viaturaService.desativar(999L);

            verify(viaturaRepository, never()).save(any());
        }
    }

    // ==================== TESTES DE KM ====================

    @Nested
    @DisplayName("Testes de KM")
    class KmTests {

        @Test
        @DisplayName("Deve atualizar KM quando maior que atual")
        void deveAtualizarKmQuandoMaior() {
            when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));
            when(viaturaRepository.save(any(Viatura.class))).thenReturn(viatura);

            viaturaService.atualizarKm(1L, 52000);

            assertEquals(52000, viatura.getKmAtual());
            verify(viaturaRepository).save(viatura);
        }

        @Test
        @DisplayName("Nao deve atualizar KM quando menor que atual")
        void naoDeveAtualizarKmQuandoMenor() {
            when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));

            viaturaService.atualizarKm(1L, 40000);

            assertEquals(50000, viatura.getKmAtual());
            verify(viaturaRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve registrar troca de oleo")
        void deveRegistrarTrocaOleo() {
            when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));
            when(viaturaRepository.save(any(Viatura.class))).thenReturn(viatura);

            viaturaService.registrarTrocaOleo(1L, 55000, 5000);

            assertEquals(55000, viatura.getKmAtual());
            assertEquals(60000, viatura.getKmProximaTrocaOleo());
            verify(viaturaRepository).save(viatura);
        }

        @Test
        @DisplayName("Deve registrar revisao")
        void deveRegistrarRevisao() {
            LocalDate proximaData = LocalDate.now().plusMonths(6);
            when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));
            when(viaturaRepository.save(any(Viatura.class))).thenReturn(viatura);

            viaturaService.registrarRevisao(1L, 60000, 10000, proximaData);

            assertEquals(60000, viatura.getKmAtual());
            assertEquals(70000, viatura.getKmProximaRevisao());
            assertEquals(proximaData, viatura.getDataProximaRevisao());
        }
    }

    // ==================== TESTES DE ALERTAS ====================

    @Nested
    @DisplayName("Testes de Alertas")
    class AlertasTests {

        @Test
        @DisplayName("Deve listar viaturas com licenciamento vencendo")
        void deveListarComLicenciamentoVencendo() {
            viatura.setVencimentoLicenciamento(LocalDate.now().plusDays(15));
            when(viaturaRepository.findComLicenciamentoVencendo(any(LocalDate.class)))
                .thenReturn(Arrays.asList(viatura));

            List<Viatura> resultado = viaturaService.listarComLicenciamentoVencendo();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar viaturas com seguro vencendo")
        void deveListarComSeguroVencendo() {
            viatura.setVencimentoSeguro(LocalDate.now().plusDays(20));
            when(viaturaRepository.findComSeguroVencendo(any(LocalDate.class)))
                .thenReturn(Arrays.asList(viatura));

            List<Viatura> resultado = viaturaService.listarComSeguroVencendo();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar viaturas precisando troca de oleo")
        void deveListarPrecisandoTrocaOleo() {
            viatura.setKmAtual(54500);
            viatura.setKmProximaTrocaOleo(55000);
            when(viaturaRepository.findPrecisandoTrocaOleo())
                .thenReturn(Arrays.asList(viatura));

            List<Viatura> resultado = viaturaService.listarPrecisandoTrocaOleo();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar viaturas precisando revisao")
        void deveListarPrecisandoRevisao() {
            when(viaturaRepository.findPrecisandoRevisao())
                .thenReturn(Arrays.asList(viatura));

            List<Viatura> resultado = viaturaService.listarPrecisandoRevisao();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar viaturas com revisao proxima")
        void deveListarComRevisaoProxima() {
            when(viaturaRepository.findComRevisaoProxima(any(LocalDate.class)))
                .thenReturn(Arrays.asList(viatura));

            List<Viatura> resultado = viaturaService.listarComRevisaoProxima();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar todas viaturas com alertas")
        void deveListarComAlertas() {
            when(viaturaRepository.findComAlertas(
                any(LocalDate.class), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(viatura));

            List<Viatura> resultado = viaturaService.listarComAlertas();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar mapa de alertas")
        void deveRetornarMapaAlertas() {
            when(viaturaRepository.findComLicenciamentoVencendo(any(LocalDate.class)))
                .thenReturn(Arrays.asList(viatura));
            when(viaturaRepository.findComSeguroVencendo(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findPrecisandoTrocaOleo())
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findPrecisandoRevisao())
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findComRevisaoProxima(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findComAlertas(
                any(LocalDate.class), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(viatura));

            Map<String, Object> alertas = viaturaService.getAlertas();

            assertNotNull(alertas);
            assertEquals(1, alertas.get("licenciamento"));
            assertEquals(0, alertas.get("seguro"));
            assertEquals(1, alertas.get("total"));
        }
    }

    // ==================== TESTES DE ESTATISTICAS ====================

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve retornar KM rodados no mes")
        void deveRetornarKmRodadosMes() {
            Object[] resultado1 = {1L, 500L};
            Object[] resultado2 = {2L, 300L};
            when(talaoRepository.sumKmByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(resultado1, resultado2));

            Map<Long, Long> kmRodados = viaturaService.getKmRodadosMes();

            assertEquals(2, kmRodados.size());
            assertEquals(500L, kmRodados.get(1L));
            assertEquals(300L, kmRodados.get(2L));
        }

        @Test
        @DisplayName("Deve retornar manutencoes por viatura")
        void deveRetornarManutencoesPorViatura() {
            when(viaturaRepository.findAll()).thenReturn(Arrays.asList(viatura, viatura2));
            when(manutencaoRepository.countByViaturaId(1L)).thenReturn(3L);
            when(manutencaoRepository.countByViaturaId(2L)).thenReturn(5L);

            Map<Long, Long> manutencoes = viaturaService.getManutencoesPorViatura();

            assertEquals(3L, manutencoes.get(1L));
            assertEquals(5L, manutencoes.get(2L));
        }

        @Test
        @DisplayName("Deve retornar abastecimentos por viatura no mes")
        void deveRetornarAbastecimentosPorViaturaMes() {
            Object[] resultado1 = {1L, new BigDecimal("500.00")};
            List<Object[]> resultados = new ArrayList<>();
            resultados.add(resultado1);
            when(abastecimentoRepository.sumValorByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(resultados);

            Map<Long, BigDecimal> abastecimentos = viaturaService.getAbastecimentosPorViaturaMes();

            assertEquals(new BigDecimal("500.00"), abastecimentos.get(1L));
        }

        @Test
        @DisplayName("Deve retornar estatisticas gerais")
        void deveRetornarEstatisticasGerais() {
            when(viaturaRepository.countByAtivoTrue()).thenReturn(10L);
            when(viaturaRepository.countByAtivoFalse()).thenReturn(2L);
            when(viaturaRepository.countByStatus(StatusViatura.OPERACIONAL)).thenReturn(7L);
            when(viaturaRepository.countByStatus(StatusViatura.EM_MANUTENCAO)).thenReturn(2L);
            when(viaturaRepository.countByStatus(StatusViatura.AGUARDANDO_PECA)).thenReturn(1L);
            when(viaturaRepository.countByStatus(StatusViatura.RESERVA)).thenReturn(0L);
            when(viaturaRepository.countByStatus(StatusViatura.BAIXADA)).thenReturn(0L);

            Map<String, Object> stats = viaturaService.getEstatisticas();

            assertEquals(10L, stats.get("totalAtivas"));
            assertEquals(2L, stats.get("totalInativas"));
            assertEquals(7L, stats.get("operacionais"));
            assertEquals(2L, stats.get("emManutencao"));
        }

        @Test
        @DisplayName("Deve retornar status disponiveis")
        void deveRetornarStatusDisponiveis() {
            StatusViatura[] status = viaturaService.getStatusDisponiveis();

            assertEquals(StatusViatura.values().length, status.length);
            assertTrue(Arrays.asList(status).contains(StatusViatura.OPERACIONAL));
            assertTrue(Arrays.asList(status).contains(StatusViatura.EM_MANUTENCAO));
        }
    }

    // ==================== TESTES DE GESTAO DE FROTA ====================

    @Nested
    @DisplayName("Testes de Gestao de Frota")
    class GestaoFrotaTests {

        @BeforeEach
        void setUpGestao() {
            // Setup comum para testes de gestao
            when(viaturaRepository.countByAtivoTrue()).thenReturn(10L);
            when(viaturaRepository.countByStatus(StatusViatura.OPERACIONAL)).thenReturn(8L);
            when(viaturaRepository.countByStatus(StatusViatura.EM_MANUTENCAO)).thenReturn(1L);
            when(viaturaRepository.countByStatus(StatusViatura.AGUARDANDO_PECA)).thenReturn(1L);
            when(viaturaRepository.countByStatus(StatusViatura.RESERVA)).thenReturn(0L);
            when(viaturaRepository.countByStatus(StatusViatura.BAIXADA)).thenReturn(0L);
        }

        @Test
        @DisplayName("Deve retornar estatisticas de gestao de frota")
        void deveRetornarEstatisticasGestaoFrota() {
            // Alertas
            when(viaturaRepository.findComLicenciamentoVencendo(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findComSeguroVencendo(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findPrecisandoTrocaOleo())
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findPrecisandoRevisao())
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findComRevisaoProxima(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findComAlertas(
                any(LocalDate.class), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

            // Abastecimento
            when(abastecimentoRepository.sumValorTotalAfter(any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("5000.00"));
            when(abastecimentoRepository.sumLitrosAfter(any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("1000.00"));
            when(abastecimentoRepository.sumLitrosByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.sumValorByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.custoMensalAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.litrosMensalAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

            // Manutencao
            when(manutencaoRepository.sumCustoAfter(any(LocalDate.class)))
                .thenReturn(new BigDecimal("2000.00"));
            when(manutencaoRepository.countByConcluidaFalse()).thenReturn(2L);
            when(manutencaoRepository.countByConcluidaTrue()).thenReturn(10L);
            when(manutencaoRepository.findAtrasadas(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.findProximasVencer(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.sumCustoByTipoAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.countByTipoAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.custoMensalAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.contagemMensalAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.findUltimasManutencoes(any(PageRequest.class)))
                .thenReturn(Collections.emptyList());

            // KM
            when(talaoRepository.sumKmByViaturaAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

            Map<String, Object> stats = viaturaService.getEstatisticasGestaoFrota();

            assertNotNull(stats);
            assertEquals(10L, stats.get("totalAtivas"));
            assertEquals(8L, stats.get("operacionais"));
            assertEquals(80L, stats.get("taxaDisponibilidade"));
            assertEquals(new BigDecimal("5000.00"), stats.get("totalGastoMes"));
            assertEquals(new BigDecimal("5.00"), stats.get("precoMedioLitro"));
        }

        @Test
        @DisplayName("Deve calcular taxa de disponibilidade corretamente")
        void deveCalcularTaxaDisponibilidade() {
            // Setup minimo para o teste
            when(viaturaRepository.findComLicenciamentoVencendo(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findComSeguroVencendo(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findPrecisandoTrocaOleo())
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findPrecisandoRevisao())
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findComRevisaoProxima(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(viaturaRepository.findComAlertas(any(), any(), any()))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.sumValorTotalAfter(any()))
                .thenReturn(BigDecimal.ZERO);
            when(abastecimentoRepository.sumLitrosAfter(any()))
                .thenReturn(BigDecimal.ZERO);
            when(abastecimentoRepository.sumLitrosByViaturaAfter(any()))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.sumValorByViaturaAfter(any()))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.custoMensalAfter(any()))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.litrosMensalAfter(any()))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.sumCustoAfter(any(LocalDate.class)))
                .thenReturn(BigDecimal.ZERO);
            when(manutencaoRepository.countByConcluidaFalse()).thenReturn(0L);
            when(manutencaoRepository.countByConcluidaTrue()).thenReturn(0L);
            when(manutencaoRepository.findAtrasadas(any())).thenReturn(Collections.emptyList());
            when(manutencaoRepository.findProximasVencer(any(), any()))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.sumCustoByTipoAfter(any()))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.countByTipoAfter(any()))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.custoMensalAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.contagemMensalAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.findUltimasManutencoes(any()))
                .thenReturn(Collections.emptyList());
            when(talaoRepository.sumKmByViaturaAfter(any()))
                .thenReturn(Collections.emptyList());

            Map<String, Object> stats = viaturaService.getEstatisticasGestaoFrota();

            // 8 operacionais de 10 ativas = 80%
            assertEquals(80L, stats.get("taxaDisponibilidade"));
        }
    }

    // ==================== TESTES DE EVOLUCAO DE CUSTOS ====================

    @Nested
    @DisplayName("Testes de Evolucao de Custos")
    class EvolucaoCustosTests {

        @Test
        @DisplayName("Deve retornar evolucao de custos")
        void deveRetornarEvolucaoCustos() {
            when(abastecimentoRepository.custoMensalAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.custoMensalAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.litrosMensalAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.contagemMensalAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

            Map<String, Object> evolucao = viaturaService.getEvolucaoCustos(6);

            assertNotNull(evolucao);
            assertNotNull(evolucao.get("meses"));
            assertNotNull(evolucao.get("abastecimento"));
            assertNotNull(evolucao.get("manutencao"));
            assertNotNull(evolucao.get("total"));
        }

        @Test
        @DisplayName("Deve calcular medias corretamente")
        void deveCalcularMediasCorretamente() {
            when(abastecimentoRepository.custoMensalAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.custoMensalAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
            when(abastecimentoRepository.litrosMensalAfter(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
            when(manutencaoRepository.contagemMensalAfter(any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

            Map<String, Object> evolucao = viaturaService.getEvolucaoCustos(6);

            assertNotNull(evolucao.get("mediaAbastecimento"));
            assertNotNull(evolucao.get("mediaManutencao"));
            assertNotNull(evolucao.get("mediaTotal"));
        }
    }

    // ==================== TESTES DE ULTIMAS MANUTENCOES ====================

    @Nested
    @DisplayName("Testes de Ultimas Manutencoes")
    class UltimasManutencoesTests {

        @Test
        @DisplayName("Deve retornar ultimas manutencoes")
        void deveRetornarUltimasManutencoes() {
            Manutencao manutencao = new Manutencao();
            manutencao.setId(1L);
            manutencao.setDescricao("Troca de oleo");

            when(manutencaoRepository.findUltimasManutencoes(any(PageRequest.class)))
                .thenReturn(Arrays.asList(manutencao));

            List<Manutencao> resultado = viaturaService.getUltimasManutencoes(10);

            assertEquals(1, resultado.size());
            assertEquals("Troca de oleo", resultado.get(0).getDescricao());
        }
    }
}
