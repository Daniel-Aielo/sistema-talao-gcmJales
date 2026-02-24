package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.GrupoNatureza;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.repository.GrupoNaturezaRepository;
import com.demo.MVPGCM.repository.NaturezaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do NaturezaService")
class NaturezaServiceTest {

    @Mock
    private NaturezaRepository naturezaRepository;

    @Mock
    private GrupoNaturezaRepository grupoNaturezaRepository;

    @InjectMocks
    private NaturezaService naturezaService;

    private GrupoNatureza grupoA;
    private GrupoNatureza grupoB;
    private Natureza natureza1;
    private Natureza natureza2;
    private Natureza natureza3;

    @BeforeEach
    void setUp() {
        grupoA = new GrupoNatureza();
        grupoA.setId(1L);
        grupoA.setCodigo("A");
        grupoA.setNome("Contra a Pessoa e a Vida");
        grupoA.setCorTexto("#B91C1C");
        grupoA.setCorFundo("#FEF2F2");
        grupoA.setAtivo(true);

        grupoB = new GrupoNatureza();
        grupoB.setId(2L);
        grupoB.setCodigo("B");
        grupoB.setNome("Contra o Patrimonio");
        grupoB.setCorTexto("#C2410C");
        grupoB.setCorFundo("#FFF7ED");
        grupoB.setAtivo(true);

        natureza1 = new Natureza();
        natureza1.setId(1L);
        natureza1.setCodigo("A01");
        natureza1.setDescricao("Homicidio Culposo");
        natureza1.setGrupo(grupoA);
        natureza1.setAtivo(true);

        natureza2 = new Natureza();
        natureza2.setId(2L);
        natureza2.setCodigo("A05");
        natureza2.setDescricao("Agressao");
        natureza2.setGrupo(grupoA);
        natureza2.setAtivo(true);

        natureza3 = new Natureza();
        natureza3.setId(3L);
        natureza3.setCodigo("B01");
        natureza3.setDescricao("Furto");
        natureza3.setGrupo(grupoB);
        natureza3.setAtivo(true);
    }

    // ==================== TESTES DE LISTAGEM ====================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todas as naturezas")
        void deveListarTodas() {
            List<Natureza> naturezas = Arrays.asList(natureza1, natureza2, natureza3);
            when(naturezaRepository.findAllComGrupo()).thenReturn(naturezas);

            List<Natureza> resultado = naturezaService.listarTodas();

            assertNotNull(resultado);
            assertEquals(3, resultado.size());
            verify(naturezaRepository).findAllComGrupo();
        }

        @Test
        @DisplayName("Deve listar apenas naturezas ativas")
        void deveListarAtivas() {
            List<Natureza> ativas = Arrays.asList(natureza1, natureza2);
            when(naturezaRepository.findAllAtivasComGrupo()).thenReturn(ativas);

            List<Natureza> resultado = naturezaService.listarAtivas();

            assertEquals(2, resultado.size());
            verify(naturezaRepository).findAllAtivasComGrupo();
        }

        @Test
        @DisplayName("Deve listar naturezas por grupo")
        void deveListarPorGrupo() {
            List<Natureza> naturezasGrupoA = Arrays.asList(natureza1, natureza2);
            when(naturezaRepository.findByGrupoIdAndAtivoTrueOrderByCodigo(1L))
                .thenReturn(naturezasGrupoA);

            List<Natureza> resultado = naturezaService.listarPorGrupo(1L);

            assertEquals(2, resultado.size());
            assertTrue(resultado.stream().allMatch(n -> n.getGrupo().getId().equals(1L)));
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando nao houver naturezas")
        void deveRetornarListaVazia() {
            when(naturezaRepository.findAllComGrupo()).thenReturn(Collections.emptyList());

            List<Natureza> resultado = naturezaService.listarTodas();

            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE AGRUPAMENTO ====================

    @Nested
    @DisplayName("Testes de Agrupamento")
    class AgrupamentoTests {

        @Test
        @DisplayName("Deve listar naturezas agrupadas por grupo")
        void deveListarAgrupadasPorGrupo() {
            List<Natureza> naturezas = Arrays.asList(natureza1, natureza2, natureza3);
            List<GrupoNatureza> grupos = Arrays.asList(grupoA, grupoB);

            when(naturezaRepository.findAllAtivasComGrupo()).thenReturn(naturezas);
            when(grupoNaturezaRepository.findByAtivoTrueOrderByCodigo()).thenReturn(grupos);

            Map<GrupoNatureza, List<Natureza>> resultado = naturezaService.listarAgrupadasPorGrupo();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            assertEquals(2, resultado.get(grupoA).size());
            assertEquals(1, resultado.get(grupoB).size());
        }

        @Test
        @DisplayName("Deve ignorar grupos sem naturezas")
        void deveIgnorarGruposSemNaturezas() {
            GrupoNatureza grupoVazio = new GrupoNatureza();
            grupoVazio.setId(3L);
            grupoVazio.setCodigo("C");
            grupoVazio.setAtivo(true);

            List<Natureza> naturezas = Arrays.asList(natureza1);
            List<GrupoNatureza> grupos = Arrays.asList(grupoA, grupoVazio);

            when(naturezaRepository.findAllAtivasComGrupo()).thenReturn(naturezas);
            when(grupoNaturezaRepository.findByAtivoTrueOrderByCodigo()).thenReturn(grupos);

            Map<GrupoNatureza, List<Natureza>> resultado = naturezaService.listarAgrupadasPorGrupo();

            assertEquals(1, resultado.size());
            assertFalse(resultado.containsKey(grupoVazio));
        }

        @Test
        @DisplayName("Deve retornar mapa vazio quando nao houver naturezas")
        void deveRetornarMapaVazio() {
            when(naturezaRepository.findAllAtivasComGrupo()).thenReturn(Collections.emptyList());
            when(grupoNaturezaRepository.findByAtivoTrueOrderByCodigo())
                .thenReturn(Arrays.asList(grupoA, grupoB));

            Map<GrupoNatureza, List<Natureza>> resultado = naturezaService.listarAgrupadasPorGrupo();

            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE BUSCA ====================

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar natureza por ID")
        void deveBuscarPorId() {
            when(naturezaRepository.findById(1L)).thenReturn(Optional.of(natureza1));

            Optional<Natureza> resultado = naturezaService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("A01", resultado.get().getCodigo());
        }

        @Test
        @DisplayName("Deve retornar vazio quando natureza nao encontrada por ID")
        void deveRetornarVazioQuandoNaoEncontradaPorId() {
            when(naturezaRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<Natureza> resultado = naturezaService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve buscar natureza por codigo")
        void deveBuscarPorCodigo() {
            when(naturezaRepository.findByCodigo("A05")).thenReturn(Optional.of(natureza2));

            Optional<Natureza> resultado = naturezaService.buscarPorCodigo("A05");

            assertTrue(resultado.isPresent());
            assertEquals("Agressao", resultado.get().getDescricao());
        }

        @Test
        @DisplayName("Deve retornar vazio quando codigo nao encontrado")
        void deveRetornarVazioQuandoCodigoNaoEncontrado() {
            when(naturezaRepository.findByCodigo("Z99")).thenReturn(Optional.empty());

            Optional<Natureza> resultado = naturezaService.buscarPorCodigo("Z99");

            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE CRUD ====================

    @Nested
    @DisplayName("Testes de CRUD")
    class CrudTests {

        @Test
        @DisplayName("Deve salvar natureza")
        void deveSalvarNatureza() {
            when(naturezaRepository.save(any(Natureza.class))).thenReturn(natureza1);

            Natureza resultado = naturezaService.salvar(natureza1);

            assertNotNull(resultado);
            assertEquals("A01", resultado.getCodigo());
            verify(naturezaRepository).save(natureza1);
        }

        @Test
        @DisplayName("Deve desativar natureza")
        void deveDesativarNatureza() {
            when(naturezaRepository.findById(1L)).thenReturn(Optional.of(natureza1));
            when(naturezaRepository.save(any(Natureza.class))).thenReturn(natureza1);

            naturezaService.desativar(1L);

            assertFalse(natureza1.getAtivo());
            verify(naturezaRepository).save(natureza1);
        }

        @Test
        @DisplayName("Deve ativar natureza")
        void deveAtivarNatureza() {
            natureza1.setAtivo(false);
            when(naturezaRepository.findById(1L)).thenReturn(Optional.of(natureza1));
            when(naturezaRepository.save(any(Natureza.class))).thenReturn(natureza1);

            naturezaService.ativar(1L);

            assertTrue(natureza1.getAtivo());
            verify(naturezaRepository).save(natureza1);
        }

        @Test
        @DisplayName("Nao deve fazer nada ao desativar natureza inexistente")
        void naoDeveFazerNadaAoDesativarInexistente() {
            when(naturezaRepository.findById(999L)).thenReturn(Optional.empty());

            naturezaService.desativar(999L);

            verify(naturezaRepository, never()).save(any());
        }
    }

    // ==================== TESTES DE VALIDACAO ====================

    @Nested
    @DisplayName("Testes de Validacao")
    class ValidacaoTests {

        @Test
        @DisplayName("Deve retornar true se codigo existe")
        void deveRetornarTrueSeCodigoExiste() {
            when(naturezaRepository.existsByCodigo("A01")).thenReturn(true);

            assertTrue(naturezaService.existeCodigo("A01"));
        }

        @Test
        @DisplayName("Deve retornar false se codigo nao existe")
        void deveRetornarFalseSeCodigoNaoExiste() {
            when(naturezaRepository.existsByCodigo("Z99")).thenReturn(false);

            assertFalse(naturezaService.existeCodigo("Z99"));
        }
    }

    // ==================== TESTES DE CONTAGEM ====================

    @Nested
    @DisplayName("Testes de Contagem")
    class ContagemTests {

        @Test
        @DisplayName("Deve contar naturezas por grupo")
        void deveContarPorGrupo() {
            when(naturezaRepository.countByGrupoId(1L)).thenReturn(34L);

            long contagem = naturezaService.contarPorGrupo(1L);

            assertEquals(34L, contagem);
        }

        @Test
        @DisplayName("Deve contar naturezas ativas por grupo")
        void deveContarAtivasPorGrupo() {
            when(naturezaRepository.countAtivasByGrupoId(1L)).thenReturn(32L);

            long contagem = naturezaService.contarAtivasPorGrupo(1L);

            assertEquals(32L, contagem);
        }

        @Test
        @DisplayName("Deve retornar zero quando grupo nao tem naturezas")
        void deveRetornarZeroQuandoSemNaturezas() {
            when(naturezaRepository.countByGrupoId(999L)).thenReturn(0L);

            long contagem = naturezaService.contarPorGrupo(999L);

            assertEquals(0L, contagem);
        }
    }

    // ==================== TESTES DE ESTATISTICAS ====================

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve retornar estatisticas")
        void deveRetornarEstatisticas() {
            when(naturezaRepository.count()).thenReturn(180L);
            when(naturezaRepository.findByAtivoTrue())
                .thenReturn(Arrays.asList(natureza1, natureza2, natureza3));
            when(grupoNaturezaRepository.count()).thenReturn(16L);

            Map<String, Object> stats = naturezaService.getEstatisticas();

            assertNotNull(stats);
            assertEquals(180L, stats.get("total"));
            assertEquals(3, stats.get("ativas"));
            assertEquals(16L, stats.get("grupos"));
        }

        @Test
        @DisplayName("Deve retornar zero quando nao houver dados")
        void deveRetornarZeroQuandoSemDados() {
            when(naturezaRepository.count()).thenReturn(0L);
            when(naturezaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
            when(grupoNaturezaRepository.count()).thenReturn(0L);

            Map<String, Object> stats = naturezaService.getEstatisticas();

            assertEquals(0L, stats.get("total"));
            assertEquals(0, stats.get("ativas"));
            assertEquals(0L, stats.get("grupos"));
        }
    }
}
