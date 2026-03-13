package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.service.GcmHistoricoSituacaoService;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do GcmService")
class GcmServiceTest {

    @Mock
    private GcmRepository gcmRepository;

    @Mock
    private GcmHistoricoSituacaoService historicoService;

    @InjectMocks
    private GcmService gcmService;

    private Gcm gcm;
    private Gcm gcm2;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Joao Silva");
        gcm.setPosto(PostoGcm.GCM);
        gcm.setSituacao(SituacaoGcm.ATIVO);
        gcm.setLotacao("Operacional");
        gcm.setAtivo(true);
        gcm.setDataAdmissao(LocalDate.of(2020, 1, 15));
        gcm.setDataNascimento(LocalDate.of(1990, 5, 20));
        gcm.setCpf("123.456.789-00");
        gcm.setTelefone("(17) 99999-9999");
        gcm.setEmail("joao.silva@gcm.gov.br");
        gcm.setCnhCategoria("AB");
        gcm.setCnhValidade(LocalDate.now().plusMonths(6));
        gcm.setPossuiPorteArma(true);
        gcm.setValidadePorte(LocalDate.now().plusMonths(12));
        gcm.setAptoServicoArmado(true);

        gcm2 = new Gcm();
        gcm2.setId(2L);
        gcm2.setMatricula("002");
        gcm2.setNome("Maria Santos");
        gcm2.setPosto(PostoGcm.INSPETOR);
        gcm2.setSituacao(SituacaoGcm.ATIVO);
        gcm2.setLotacao("Administrativo");
        gcm2.setAtivo(true);
    }

    // ==================== TESTES DE LISTAGEM ====================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todos os GCMs ordenados por nome")
        void deveListarTodosOrdenadosPorNome() {
            List<Gcm> gcms = Arrays.asList(gcm, gcm2);
            when(gcmRepository.findAllByOrderByNomeAsc()).thenReturn(gcms);

            List<Gcm> resultado = gcmService.listarTodos();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(gcmRepository).findAllByOrderByNomeAsc();
        }

        @Test
        @DisplayName("Deve listar apenas GCMs ativos")
        void deveListarApenasAtivos() {
            List<Gcm> gcmsAtivos = Arrays.asList(gcm, gcm2);
            when(gcmRepository.findByAtivoTrueOrderByNomeAsc()).thenReturn(gcmsAtivos);

            List<Gcm> resultado = gcmService.listarAtivos();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(gcmRepository).findByAtivoTrueOrderByNomeAsc();
        }

        @Test
        @DisplayName("Deve listar GCMs disponiveis (ativos e situacao ATIVO)")
        void deveListarDisponiveis() {
            List<Gcm> disponiveis = Arrays.asList(gcm);
            when(gcmRepository.findDisponiveis()).thenReturn(disponiveis);

            List<Gcm> resultado = gcmService.listarDisponiveis();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(gcmRepository).findDisponiveis();
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando nao houver GCMs")
        void deveRetornarListaVaziaQuandoNaoHouverGcms() {
            when(gcmRepository.findAllByOrderByNomeAsc()).thenReturn(Collections.emptyList());

            List<Gcm> resultado = gcmService.listarTodos();

            assertNotNull(resultado);
            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE BUSCA ====================

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar GCM por ID")
        void deveBuscarPorId() {
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));

            Optional<Gcm> resultado = gcmService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("001", resultado.get().getMatricula());
            assertEquals("Joao Silva", resultado.get().getNome());
        }

        @Test
        @DisplayName("Deve retornar vazio quando GCM nao encontrado por ID")
        void deveRetornarVazioQuandoNaoEncontradoPorId() {
            when(gcmRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<Gcm> resultado = gcmService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve buscar GCM por matricula")
        void deveBuscarPorMatricula() {
            when(gcmRepository.findByMatricula("001")).thenReturn(Optional.of(gcm));

            Optional<Gcm> resultado = gcmService.buscarPorMatricula("001");

            assertTrue(resultado.isPresent());
            assertEquals("Joao Silva", resultado.get().getNome());
        }

        @Test
        @DisplayName("Deve buscar GCM por CPF")
        void deveBuscarPorCpf() {
            when(gcmRepository.findByCpf("123.456.789-00")).thenReturn(Optional.of(gcm));

            Optional<Gcm> resultado = gcmService.buscarPorCpf("123.456.789-00");

            assertTrue(resultado.isPresent());
            assertEquals("001", resultado.get().getMatricula());
        }

        @Test
        @DisplayName("Deve buscar GCM por texto (nome ou matricula)")
        void deveBuscarPorTexto() {
            when(gcmRepository.buscarPorTexto("Silva")).thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = gcmService.buscarPorTexto("Silva");

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("Joao Silva", resultado.get(0).getNome());
        }
    }

    // ==================== TESTES DE FILTROS ====================

    @Nested
    @DisplayName("Testes de Filtros")
    class FiltrosTests {

        @Test
        @DisplayName("Deve listar GCMs por situacao")
        void deveListarPorSituacao() {
            when(gcmRepository.findBySituacaoAndAtivoTrue(SituacaoGcm.ATIVO))
                .thenReturn(Arrays.asList(gcm, gcm2));

            List<Gcm> resultado = gcmService.listarPorSituacao(SituacaoGcm.ATIVO);

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("Deve listar GCMs por posto")
        void deveListarPorPosto() {
            when(gcmRepository.findByPostoAndAtivoTrue(PostoGcm.GCM))
                .thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = gcmService.listarPorPosto(PostoGcm.GCM);

            assertEquals(1, resultado.size());
            assertEquals(PostoGcm.GCM, resultado.get(0).getPosto());
        }

        @Test
        @DisplayName("Deve listar GCMs por lotacao")
        void deveListarPorLotacao() {
            when(gcmRepository.findByLotacaoAndAtivoTrue("Operacional"))
                .thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = gcmService.listarPorLotacao("Operacional");

            assertEquals(1, resultado.size());
            assertEquals("Operacional", resultado.get(0).getLotacao());
        }

        @Test
        @DisplayName("Deve buscar com filtros combinados")
        void deveBuscarComFiltrosCombinados() {
            when(gcmRepository.buscarComFiltros(true, SituacaoGcm.ATIVO.name(), PostoGcm.GCM.name(), "Operacional", "Silva"))
                .thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = gcmService.buscarComFiltros(true, SituacaoGcm.ATIVO, PostoGcm.GCM, "Operacional", "Silva");

            assertEquals(1, resultado.size());
            assertEquals("Joao Silva", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("Deve listar lotacoes distintas")
        void deveListarLotacoesDistintas() {
            when(gcmRepository.findLotacoesDistintas())
                .thenReturn(Arrays.asList("Administrativo", "Operacional", "ROMU"));

            List<String> lotacoes = gcmService.listarLotacoes();

            assertEquals(3, lotacoes.size());
            assertTrue(lotacoes.contains("Operacional"));
        }
    }

    // ==================== TESTES DE CRUD ====================

    @Nested
    @DisplayName("Testes de CRUD")
    class CrudTests {

        @Test
        @DisplayName("Deve salvar novo GCM")
        void deveSalvarNovoGcm() {
            Gcm novoGcm = new Gcm();
            novoGcm.setMatricula("003");
            novoGcm.setNome("Pedro Oliveira");

            when(gcmRepository.save(any(Gcm.class))).thenAnswer(invocation -> {
                Gcm g = invocation.getArgument(0);
                g.setId(3L);
                return g;
            });

            Gcm resultado = gcmService.salvar(novoGcm);

            assertNotNull(resultado);
            assertEquals(3L, resultado.getId());
            assertEquals(SituacaoGcm.ATIVO, resultado.getSituacao());
            assertEquals(PostoGcm.GCM, resultado.getPosto());
            assertTrue(resultado.getAtivo());
            assertFalse(resultado.getPossuiPorteArma());
            assertFalse(resultado.getAptoServicoArmado());
        }

        @Test
        @DisplayName("Deve salvar GCM com foto")
        void deveSalvarGcmComFoto() throws Exception {
            MockMultipartFile foto = new MockMultipartFile(
                "foto", "foto.jpg", "image/jpeg", "foto-bytes".getBytes()
            );

            when(gcmRepository.save(any(Gcm.class))).thenReturn(gcm);

            Gcm resultado = gcmService.salvarComFoto(gcm, foto);

            assertNotNull(resultado);
            assertNotNull(gcm.getFoto());
            assertEquals("image/jpeg", gcm.getFotoTipo());
            verify(gcmRepository).save(gcm);
        }

        @Test
        @DisplayName("Deve desativar GCM")
        void deveDesativarGcm() {
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));
            when(gcmRepository.save(any(Gcm.class))).thenReturn(gcm);

            gcmService.desativar(1L);

            assertFalse(gcm.getAtivo());
            assertEquals(SituacaoGcm.DEMITIDO, gcm.getSituacao());
            verify(gcmRepository).save(gcm);
        }

        @Test
        @DisplayName("Deve ativar GCM")
        void deveAtivarGcm() {
            gcm.setAtivo(false);
            gcm.setSituacao(SituacaoGcm.DEMITIDO);
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));
            when(gcmRepository.save(any(Gcm.class))).thenReturn(gcm);

            gcmService.ativar(1L);

            assertTrue(gcm.getAtivo());
            assertEquals(SituacaoGcm.ATIVO, gcm.getSituacao());
            verify(gcmRepository).save(gcm);
        }

        @Test
        @DisplayName("Deve alterar situacao do GCM")
        void deveAlterarSituacao() {
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));
            when(gcmRepository.save(any(Gcm.class))).thenReturn(gcm);

            gcmService.alterarSituacao(1L, SituacaoGcm.FERIAS);

            assertEquals(SituacaoGcm.FERIAS, gcm.getSituacao());
            verify(gcmRepository).save(gcm);
        }

        @Test
        @DisplayName("Nao deve fazer nada ao desativar GCM inexistente")
        void naoDeveFazerNadaAoDesativarInexistente() {
            when(gcmRepository.findById(999L)).thenReturn(Optional.empty());

            gcmService.desativar(999L);

            verify(gcmRepository, never()).save(any());
        }
    }

    // ==================== TESTES DE VALIDACAO ====================

    @Nested
    @DisplayName("Testes de Validacao")
    class ValidacaoTests {

        @Test
        @DisplayName("Deve retornar true se matricula existe")
        void deveRetornarTrueSeMatriculaExiste() {
            when(gcmRepository.existsByMatricula("001")).thenReturn(true);

            assertTrue(gcmService.existeMatricula("001"));
        }

        @Test
        @DisplayName("Deve retornar false se matricula nao existe")
        void deveRetornarFalseSeMatriculaNaoExiste() {
            when(gcmRepository.existsByMatricula("999")).thenReturn(false);

            assertFalse(gcmService.existeMatricula("999"));
        }

        @Test
        @DisplayName("Deve validar matricula duplicada em outro GCM")
        void deveValidarMatriculaDuplicadaEmOutroGcm() {
            when(gcmRepository.findByMatricula("001")).thenReturn(Optional.of(gcm));

            // Matricula pertence a outro GCM (id diferente)
            assertTrue(gcmService.existeMatriculaOutroGcm("001", 2L));

            // Matricula pertence ao mesmo GCM
            assertFalse(gcmService.existeMatriculaOutroGcm("001", 1L));
        }

        @Test
        @DisplayName("Deve validar CPF duplicado em outro GCM")
        void deveValidarCpfDuplicadoEmOutroGcm() {
            when(gcmRepository.findByCpf("123.456.789-00")).thenReturn(Optional.of(gcm));

            // CPF pertence a outro GCM
            assertTrue(gcmService.existeCpfOutroGcm("123.456.789-00", 2L));

            // CPF pertence ao mesmo GCM
            assertFalse(gcmService.existeCpfOutroGcm("123.456.789-00", 1L));
        }

        @Test
        @DisplayName("Deve retornar false para CPF vazio ou nulo")
        void deveRetornarFalseParaCpfVazioOuNulo() {
            assertFalse(gcmService.existeCpfOutroGcm(null, 1L));
            assertFalse(gcmService.existeCpfOutroGcm("", 1L));
            assertFalse(gcmService.existeCpfOutroGcm("   ", 1L));
        }
    }

    // ==================== TESTES DE ALERTAS ====================

    @Nested
    @DisplayName("Testes de Alertas")
    class AlertasTests {

        @Test
        @DisplayName("Deve listar GCMs com porte vencendo")
        void deveListarComPorteVencendo() {
            gcm.setValidadePorte(LocalDate.now().plusDays(30));
            when(gcmRepository.findComPorteVencendo(any(LocalDate.class)))
                .thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = gcmService.listarComPorteVencendo();

            assertEquals(1, resultado.size());
            verify(gcmRepository).findComPorteVencendo(any(LocalDate.class));
        }

        @Test
        @DisplayName("Deve listar GCMs com CNH vencendo")
        void deveListarComCnhVencendo() {
            gcm.setCnhValidade(LocalDate.now().plusDays(15));
            when(gcmRepository.findComCnhVencendo(any(LocalDate.class)))
                .thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = gcmService.listarComCnhVencendo();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar GCMs com avaliacao psicologica vencendo")
        void deveListarComAvaliacaoVencendo() {
            gcm.setProximaAvaliacaoPsicologica(LocalDate.now().plusDays(20));
            when(gcmRepository.findComAvaliacaoPsicologicaVencendo(any(LocalDate.class)))
                .thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = gcmService.listarComAvaliacaoVencendo();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar GCMs com treinamento de tiro vencendo")
        void deveListarComTreinamentoTiroVencendo() {
            gcm.setProximoTreinamentoTiro(LocalDate.now().plusDays(10));
            when(gcmRepository.findComTreinamentoTiroVencendo(any(LocalDate.class)))
                .thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = gcmService.listarComTreinamentoTiroVencendo();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar todos GCMs com alertas")
        void deveListarTodosComAlertas() {
            // GCM com CNH vencida
            gcm.setCnhValidade(LocalDate.now().minusDays(10));
            // GCM2 sem alertas
            gcm2.setCnhValidade(LocalDate.now().plusYears(1));
            gcm2.setPossuiPorteArma(false);

            when(gcmRepository.findByAtivoTrueOrderByNomeAsc()).thenReturn(Arrays.asList(gcm, gcm2));

            List<Gcm> resultado = gcmService.listarComAlertas();

            assertEquals(1, resultado.size());
            assertEquals("001", resultado.get(0).getMatricula());
        }
    }

    // ==================== TESTES DE ESTATISTICAS ====================

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve contar GCMs ativos")
        void deveContarAtivos() {
            when(gcmRepository.countByAtivoTrue()).thenReturn(50L);

            long resultado = gcmService.contarAtivos();

            assertEquals(50L, resultado);
        }

        @Test
        @DisplayName("Deve contar GCMs por situacao")
        void deveContarPorSituacao() {
            when(gcmRepository.countBySituacaoAndAtivoTrue(SituacaoGcm.FERIAS)).thenReturn(5L);

            long resultado = gcmService.contarPorSituacao(SituacaoGcm.FERIAS);

            assertEquals(5L, resultado);
        }

        @Test
        @DisplayName("Deve contar GCMs disponiveis")
        void deveContarDisponiveis() {
            when(gcmRepository.countBySituacaoAndAtivoTrue(SituacaoGcm.ATIVO)).thenReturn(40L);

            long resultado = gcmService.contarDisponiveis();

            assertEquals(40L, resultado);
        }

        @Test
        @DisplayName("Deve contar GCMs armados")
        void deveContarArmados() {
            when(gcmRepository.countByPossuiPorteArmaAndAtivoTrue(true)).thenReturn(30L);

            long resultado = gcmService.contarArmados();

            assertEquals(30L, resultado);
        }

        @Test
        @DisplayName("Deve retornar estatisticas por situacao")
        void deveRetornarEstatisticasPorSituacao() {
            List<Object[]> dados = Arrays.asList(
                new Object[]{SituacaoGcm.ATIVO, 40L},
                new Object[]{SituacaoGcm.FERIAS, 5L},
                new Object[]{SituacaoGcm.LICENCA_MEDICA, 3L}
            );
            when(gcmRepository.countBySituacao()).thenReturn(dados);

            Map<String, Long> resultado = gcmService.estatisticasPorSituacao();

            assertEquals(3, resultado.size());
            assertEquals(40L, resultado.get("Ativo"));
            assertEquals(5L, resultado.get(SituacaoGcm.FERIAS.getDescricao())); // Usa descricao do enum
        }

        @Test
        @DisplayName("Deve retornar estatisticas por posto")
        void deveRetornarEstatisticasPorPosto() {
            List<Object[]> dados = Arrays.asList(
                new Object[]{PostoGcm.GCM, 35L},
                new Object[]{PostoGcm.INSPETOR, 10L},
                new Object[]{PostoGcm.COMANDANTE, 1L}
            );
            when(gcmRepository.countByPosto()).thenReturn(dados);

            Map<String, Long> resultado = gcmService.estatisticasPorPosto();

            assertEquals(3, resultado.size());
            assertEquals(35L, resultado.get("GCM"));
            assertEquals(10L, resultado.get("Inspetor"));
        }

        @Test
        @DisplayName("Deve retornar estatisticas por lotacao")
        void deveRetornarEstatisticasPorLotacao() {
            List<Object[]> dados = Arrays.asList(
                new Object[]{"Operacional", 30L},
                new Object[]{"Administrativo", 15L},
                new Object[]{"ROMU", 5L}
            );
            when(gcmRepository.countByLotacao()).thenReturn(dados);

            Map<String, Long> resultado = gcmService.estatisticasPorLotacao();

            assertEquals(3, resultado.size());
            assertEquals(30L, resultado.get("Operacional"));
        }

        @Test
        @DisplayName("Deve retornar estatisticas gerais")
        void deveRetornarEstatisticasGerais() {
            when(gcmRepository.countByAtivoTrue()).thenReturn(50L);
            when(gcmRepository.countBySituacaoAndAtivoTrue(SituacaoGcm.ATIVO)).thenReturn(40L);
            when(gcmRepository.countByPossuiPorteArmaAndAtivoTrue(true)).thenReturn(30L);
            when(gcmRepository.countBySituacaoAndAtivoTrue(SituacaoGcm.AFASTADO)).thenReturn(2L);
            when(gcmRepository.countBySituacaoAndAtivoTrue(SituacaoGcm.LICENCA_MEDICA)).thenReturn(3L);
            when(gcmRepository.countBySituacaoAndAtivoTrue(SituacaoGcm.FERIAS)).thenReturn(5L);
            when(gcmRepository.findByAtivoTrueOrderByNomeAsc()).thenReturn(Collections.emptyList());

            Map<String, Object> resultado = gcmService.getEstatisticasGerais();

            assertEquals(50L, resultado.get("totalAtivos"));
            assertEquals(40L, resultado.get("disponiveis"));
            assertEquals(30L, resultado.get("armados"));
            assertEquals(0, resultado.get("comAlertas"));
            assertEquals(10L, resultado.get("afastados")); // 2 + 3 + 5
        }
    }

    // ==================== TESTES DE LISTAS AUXILIARES ====================

    @Nested
    @DisplayName("Testes de Listas Auxiliares")
    class ListasAuxiliaresTests {

        @Test
        @DisplayName("Deve retornar todas as situacoes disponiveis")
        void deveRetornarSituacoesDisponiveis() {
            SituacaoGcm[] situacoes = gcmService.getSituacoesDisponiveis();

            assertEquals(SituacaoGcm.values().length, situacoes.length);
            assertTrue(Arrays.asList(situacoes).contains(SituacaoGcm.ATIVO));
            assertTrue(Arrays.asList(situacoes).contains(SituacaoGcm.FERIAS));
        }

        @Test
        @DisplayName("Deve retornar todos os postos disponiveis")
        void deveRetornarPostosDisponiveis() {
            PostoGcm[] postos = gcmService.getPostosDisponiveis();

            assertEquals(PostoGcm.values().length, postos.length);
            assertTrue(Arrays.asList(postos).contains(PostoGcm.GCM));
            assertTrue(Arrays.asList(postos).contains(PostoGcm.COMANDANTE));
        }

        @Test
        @DisplayName("Deve retornar categorias de CNH")
        void deveRetornarCategoriasCnh() {
            List<String> categorias = gcmService.getCnhCategorias();

            assertTrue(categorias.contains("A"));
            assertTrue(categorias.contains("B"));
            assertTrue(categorias.contains("AB"));
            assertTrue(categorias.contains("D"));
            assertTrue(categorias.contains("E"));
        }

        @Test
        @DisplayName("Deve retornar tipos sanguineos")
        void deveRetornarTiposSanguineos() {
            List<String> tipos = gcmService.getTiposSanguineos();

            assertTrue(tipos.contains("A+"));
            assertTrue(tipos.contains("A-"));
            assertTrue(tipos.contains("O+"));
            assertTrue(tipos.contains("AB-"));
        }
    }

    // ==================== TESTES DO MODELO GCM ====================

    @Nested
    @DisplayName("Testes do Modelo Gcm")
    class ModeloGcmTests {

        @Test
        @DisplayName("Deve calcular idade corretamente")
        void deveCalcularIdade() {
            gcm.setDataNascimento(LocalDate.now().minusYears(30));

            assertEquals(30, gcm.getIdade());
        }

        @Test
        @DisplayName("Deve retornar null para idade quando data nascimento nula")
        void deveRetornarNullParaIdadeQuandoDataNascimentoNula() {
            gcm.setDataNascimento(null);

            assertNull(gcm.getIdade());
        }

        @Test
        @DisplayName("Deve calcular tempo de servico corretamente")
        void deveCalcularTempoServico() {
            gcm.setDataAdmissao(LocalDate.now().minusYears(5));

            assertEquals(5, gcm.getTempoServico());
        }

        @Test
        @DisplayName("Deve formatar tempo de servico")
        void deveFormatarTempoServico() {
            gcm.setDataAdmissao(LocalDate.now().minusYears(3).minusMonths(6));

            String formatado = gcm.getTempoServicoFormatado();

            assertTrue(formatado.contains("ano"));
            assertTrue(formatado.contains("mes"));
        }

        @Test
        @DisplayName("Deve identificar porte vencido")
        void deveIdentificarPorteVencido() {
            gcm.setPossuiPorteArma(true);
            gcm.setValidadePorte(LocalDate.now().minusDays(1));

            assertTrue(gcm.isPorteVencido());
        }

        @Test
        @DisplayName("Deve identificar porte proximo de vencer (60 dias)")
        void deveIdentificarPorteProximoVencer() {
            gcm.setPossuiPorteArma(true);
            gcm.setValidadePorte(LocalDate.now().plusDays(30));

            assertTrue(gcm.isPorteProximoVencer());
            assertFalse(gcm.isPorteVencido());
        }

        @Test
        @DisplayName("Deve identificar CNH vencida")
        void deveIdentificarCnhVencida() {
            gcm.setCnhValidade(LocalDate.now().minusDays(1));

            assertTrue(gcm.isCnhVencida());
        }

        @Test
        @DisplayName("Deve identificar CNH proxima de vencer (30 dias)")
        void deveIdentificarCnhProximaVencer() {
            gcm.setCnhValidade(LocalDate.now().plusDays(20));

            assertTrue(gcm.isCnhProximaVencer());
            assertFalse(gcm.isCnhVencida());
        }

        @Test
        @DisplayName("Deve identificar avaliacao psicologica vencida")
        void deveIdentificarAvaliacaoVencida() {
            gcm.setProximaAvaliacaoPsicologica(LocalDate.now().minusDays(1));

            assertTrue(gcm.isAvaliacaoPsicologicaVencida());
        }

        @Test
        @DisplayName("Deve identificar treinamento de tiro vencido")
        void deveIdentificarTreinamentoTiroVencido() {
            gcm.setProximoTreinamentoTiro(LocalDate.now().minusDays(1));

            assertTrue(gcm.isTreinamentoTiroVencido());
        }

        @Test
        @DisplayName("Deve identificar que tem alerta")
        void deveIdentificarQueTemAlerta() {
            gcm.setCnhValidade(LocalDate.now().minusDays(1));

            assertTrue(gcm.temAlerta());
        }

        @Test
        @DisplayName("Deve contar alertas corretamente")
        void deveContarAlertasCorretamente() {
            gcm.setCnhValidade(LocalDate.now().minusDays(1)); // CNH vencida
            gcm.setPossuiPorteArma(true);
            gcm.setValidadePorte(LocalDate.now().plusDays(30)); // Porte vencendo
            gcm.setProximoTreinamentoTiro(LocalDate.now().minusDays(5)); // Tiro vencido

            assertEquals(3, gcm.contarAlertas());
        }

        @Test
        @DisplayName("Deve verificar se esta disponivel")
        void deveVerificarSeEstaDisponivel() {
            gcm.setAtivo(true);
            gcm.setSituacao(SituacaoGcm.ATIVO);

            assertTrue(gcm.isDisponivel());

            gcm.setSituacao(SituacaoGcm.FERIAS);
            assertFalse(gcm.isDisponivel());

            gcm.setSituacao(SituacaoGcm.ATIVO);
            gcm.setAtivo(false);
            assertFalse(gcm.isDisponivel());
        }

        @Test
        @DisplayName("Deve retornar nome completo com posto")
        void deveRetornarNomeCompletoComPosto() {
            gcm.setPosto(PostoGcm.INSPETOR);
            gcm.setNome("Joao Silva");

            assertEquals("Inspetor Joao Silva", gcm.getNomeCompleto());
        }

        @Test
        @DisplayName("Deve retornar matricula e nome")
        void deveRetornarMatriculaENome() {
            assertEquals("001 - Joao Silva", gcm.getMatriculaNome());
        }

        @Test
        @DisplayName("Deve verificar se tem foto")
        void deveVerificarSeTemFoto() {
            assertFalse(gcm.temFoto());

            gcm.setFoto(new byte[]{1, 2, 3});
            assertTrue(gcm.temFoto());

            gcm.setFoto(new byte[0]);
            assertFalse(gcm.temFoto());
        }
    }
}
