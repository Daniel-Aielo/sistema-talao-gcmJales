package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.GrupoNatureza;
import com.demo.MVPGCM.repository.GrupoNaturezaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do GrupoNaturezaService")
class GrupoNaturezaServiceTest {

    @Mock
    private GrupoNaturezaRepository grupoNaturezaRepository;

    @InjectMocks
    private GrupoNaturezaService grupoNaturezaService;

    private GrupoNatureza grupo1;
    private GrupoNatureza grupo2;

    @BeforeEach
    void setUp() {
        grupo1 = new GrupoNatureza();
        grupo1.setId(1L);
        grupo1.setCodigo("G01");
        grupo1.setNome("Seguranca Publica");
        grupo1.setAtivo(true);

        grupo2 = new GrupoNatureza();
        grupo2.setId(2L);
        grupo2.setCodigo("G02");
        grupo2.setNome("Transito");
        grupo2.setAtivo(true);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todos os grupos")
        void deveListarTodos() {
            when(grupoNaturezaRepository.findAllByOrderByCodigo())
                .thenReturn(Arrays.asList(grupo1, grupo2));

            List<GrupoNatureza> resultado = grupoNaturezaService.listarTodos();

            assertEquals(2, resultado.size());
            verify(grupoNaturezaRepository).findAllByOrderByCodigo();
        }

        @Test
        @DisplayName("Deve listar apenas grupos ativos")
        void deveListarAtivos() {
            when(grupoNaturezaRepository.findByAtivoTrueOrderByCodigo())
                .thenReturn(Arrays.asList(grupo1));

            List<GrupoNatureza> resultado = grupoNaturezaService.listarAtivos();

            assertEquals(1, resultado.size());
            assertTrue(resultado.get(0).getAtivo());
        }

        @Test
        @DisplayName("Deve listar grupos com naturezas")
        void deveListarComNaturezas() {
            when(grupoNaturezaRepository.findAllWithNaturezas())
                .thenReturn(Arrays.asList(grupo1));

            List<GrupoNatureza> resultado = grupoNaturezaService.listarComNaturezas();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando nao houver grupos")
        void deveRetornarListaVazia() {
            when(grupoNaturezaRepository.findAllByOrderByCodigo())
                .thenReturn(Collections.emptyList());

            List<GrupoNatureza> resultado = grupoNaturezaService.listarTodos();

            assertTrue(resultado.isEmpty());
        }
    }

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar grupo por ID")
        void deveBuscarPorId() {
            when(grupoNaturezaRepository.findById(1L)).thenReturn(Optional.of(grupo1));

            Optional<GrupoNatureza> resultado = grupoNaturezaService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("G01", resultado.get().getCodigo());
        }

        @Test
        @DisplayName("Deve retornar vazio quando grupo nao encontrado")
        void deveRetornarVazioQuandoNaoEncontrado() {
            when(grupoNaturezaRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<GrupoNatureza> resultado = grupoNaturezaService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve buscar grupo por codigo")
        void deveBuscarPorCodigo() {
            when(grupoNaturezaRepository.findByCodigo("G01")).thenReturn(Optional.of(grupo1));

            Optional<GrupoNatureza> resultado = grupoNaturezaService.buscarPorCodigo("G01");

            assertTrue(resultado.isPresent());
            assertEquals("Seguranca Publica", resultado.get().getNome());
        }
    }

    @Nested
    @DisplayName("Testes de CRUD")
    class CrudTests {

        @Test
        @DisplayName("Deve salvar novo grupo")
        void deveSalvarGrupo() {
            when(grupoNaturezaRepository.save(any(GrupoNatureza.class)))
                .thenAnswer(inv -> {
                    GrupoNatureza g = inv.getArgument(0);
                    g.setId(3L);
                    return g;
                });

            GrupoNatureza novoGrupo = new GrupoNatureza();
            novoGrupo.setCodigo("G03");
            novoGrupo.setNome("Meio Ambiente");

            GrupoNatureza resultado = grupoNaturezaService.salvar(novoGrupo);

            assertNotNull(resultado.getId());
            verify(grupoNaturezaRepository).save(novoGrupo);
        }

        @Test
        @DisplayName("Deve desativar grupo")
        void deveDesativarGrupo() {
            when(grupoNaturezaRepository.findById(1L)).thenReturn(Optional.of(grupo1));
            when(grupoNaturezaRepository.save(any(GrupoNatureza.class))).thenReturn(grupo1);

            grupoNaturezaService.desativar(1L);

            assertFalse(grupo1.getAtivo());
            verify(grupoNaturezaRepository).save(grupo1);
        }

        @Test
        @DisplayName("Deve ativar grupo")
        void deveAtivarGrupo() {
            grupo1.setAtivo(false);
            when(grupoNaturezaRepository.findById(1L)).thenReturn(Optional.of(grupo1));
            when(grupoNaturezaRepository.save(any(GrupoNatureza.class))).thenReturn(grupo1);

            grupoNaturezaService.ativar(1L);

            assertTrue(grupo1.getAtivo());
            verify(grupoNaturezaRepository).save(grupo1);
        }

        @Test
        @DisplayName("Nao deve fazer nada ao desativar grupo inexistente")
        void naoDeveFazerNadaAoDesativarInexistente() {
            when(grupoNaturezaRepository.findById(999L)).thenReturn(Optional.empty());

            grupoNaturezaService.desativar(999L);

            verify(grupoNaturezaRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Testes de Validacao")
    class ValidacaoTests {

        @Test
        @DisplayName("Deve verificar se codigo existe")
        void deveVerificarCodigoExiste() {
            when(grupoNaturezaRepository.existsByCodigo("G01")).thenReturn(true);

            assertTrue(grupoNaturezaService.existeCodigo("G01"));
        }

        @Test
        @DisplayName("Deve verificar se codigo nao existe")
        void deveVerificarCodigoNaoExiste() {
            when(grupoNaturezaRepository.existsByCodigo("G99")).thenReturn(false);

            assertFalse(grupoNaturezaService.existeCodigo("G99"));
        }
    }
}
