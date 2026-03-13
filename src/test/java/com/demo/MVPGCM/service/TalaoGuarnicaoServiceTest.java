package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.talao.service.TalaoGuarnicaoService;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.TalaoGuarnicao;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoGuarnicaoRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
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
@DisplayName("Testes do TalaoGuarnicaoService")
class TalaoGuarnicaoServiceTest {

    @Mock
    private TalaoGuarnicaoRepository guarnicaoRepository;

    @Mock
    private TalaoRepository talaoRepository;

    @Mock
    private GcmRepository gcmRepository;

    @InjectMocks
    private TalaoGuarnicaoService guarnicaoService;

    private Talao talao;
    private Gcm gcm1;
    private Gcm gcm2;
    private TalaoGuarnicao guarnicao1;
    private TalaoGuarnicao guarnicao2;

    @BeforeEach
    void setUp() {
        talao = new Talao();
        talao.setId(1L);
        talao.setNumero("23/02/2026-001");
        talao.setStatus(StatusTalao.ABERTO);

        gcm1 = new Gcm();
        gcm1.setId(1L);
        gcm1.setMatricula("001");
        gcm1.setNome("Joao Silva");
        gcm1.setPosto(PostoGcm.GCM);
        gcm1.setAtivo(true);

        gcm2 = new Gcm();
        gcm2.setId(2L);
        gcm2.setMatricula("002");
        gcm2.setNome("Maria Santos");
        gcm2.setPosto(PostoGcm.INSPETOR);
        gcm2.setAtivo(true);

        guarnicao1 = new TalaoGuarnicao();
        guarnicao1.setId(1L);
        guarnicao1.setTalao(talao);
        guarnicao1.setGcm(gcm1);
        guarnicao1.setFuncao("CONDUTOR");

        guarnicao2 = new TalaoGuarnicao();
        guarnicao2.setId(2L);
        guarnicao2.setTalao(talao);
        guarnicao2.setGcm(gcm2);
        guarnicao2.setFuncao("PATRULHEIRO");
    }

    // ==================== TESTES DE LISTAGEM ====================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar guarnicao por talao")
        void deveListarPorTalao() {
            List<TalaoGuarnicao> guarnicoes = Arrays.asList(guarnicao1, guarnicao2);
            when(guarnicaoRepository.findByTalaoIdOrderByFuncaoAsc(1L))
                .thenReturn(guarnicoes);

            List<TalaoGuarnicao> resultado = guarnicaoService.listarPorTalao(1L);

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(guarnicaoRepository).findByTalaoIdOrderByFuncaoAsc(1L);
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando talao nao tem guarnicao")
        void deveRetornarListaVazia() {
            when(guarnicaoRepository.findByTalaoIdOrderByFuncaoAsc(1L))
                .thenReturn(Collections.emptyList());

            List<TalaoGuarnicao> resultado = guarnicaoService.listarPorTalao(1L);

            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE ADICAO ====================

    @Nested
    @DisplayName("Testes de Adicao")
    class AdicaoTests {

        @Test
        @DisplayName("Deve adicionar GCM a guarnicao")
        void deveAdicionarGcm() {
            when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm1));
            when(guarnicaoRepository.existsByTalaoIdAndGcmId(1L, 1L)).thenReturn(false);
            when(guarnicaoRepository.save(any(TalaoGuarnicao.class)))
                .thenAnswer(inv -> {
                    TalaoGuarnicao g = inv.getArgument(0);
                    g.setId(1L);
                    return g;
                });

            TalaoGuarnicao resultado = guarnicaoService.adicionar(1L, 1L, "CONDUTOR");

            assertNotNull(resultado);
            assertEquals(talao, resultado.getTalao());
            assertEquals(gcm1, resultado.getGcm());
            assertEquals("CONDUTOR", resultado.getFuncao());
            verify(guarnicaoRepository).save(any(TalaoGuarnicao.class));
        }

        @Test
        @DisplayName("Deve lancar excecao quando talao nao encontrado")
        void deveLancarExcecaoQuandoTalaoNaoEncontrado() {
            when(talaoRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                guarnicaoService.adicionar(999L, 1L, "CONDUTOR")
            );

            assertEquals("Talao nao encontrado", exception.getMessage());
        }

        @Test
        @DisplayName("Deve lancar excecao quando GCM nao encontrado")
        void deveLancarExcecaoQuandoGcmNaoEncontrado() {
            when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
            when(gcmRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                guarnicaoService.adicionar(1L, 999L, "CONDUTOR")
            );

            assertEquals("GCM nao encontrado", exception.getMessage());
        }

        @Test
        @DisplayName("Deve lancar excecao quando GCM ja esta na guarnicao")
        void deveLancarExcecaoQuandoGcmJaNaGuarnicao() {
            when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm1));
            when(guarnicaoRepository.existsByTalaoIdAndGcmId(1L, 1L)).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                guarnicaoService.adicionar(1L, 1L, "CONDUTOR")
            );

            assertEquals("GCM ja esta na guarnicao deste talao", exception.getMessage());
            verify(guarnicaoRepository, never()).save(any());
        }
    }

    // ==================== TESTES DE REMOCAO ====================

    @Nested
    @DisplayName("Testes de Remocao")
    class RemocaoTests {

        @Test
        @DisplayName("Deve remover GCM da guarnicao")
        void deveRemoverGcm() {
            doNothing().when(guarnicaoRepository).deleteById(1L);

            guarnicaoService.remover(1L);

            verify(guarnicaoRepository).deleteById(1L);
        }
    }

    // ==================== TESTES DE CONTAGEM ====================

    @Nested
    @DisplayName("Testes de Contagem")
    class ContagemTests {

        @Test
        @DisplayName("Deve contar guarnicao por talao")
        void deveContarPorTalao() {
            when(guarnicaoRepository.countByTalaoId(1L)).thenReturn(3L);

            long contagem = guarnicaoService.contarPorTalao(1L);

            assertEquals(3L, contagem);
        }

        @Test
        @DisplayName("Deve retornar zero quando talao nao tem guarnicao")
        void deveRetornarZeroQuandoSemGuarnicao() {
            when(guarnicaoRepository.countByTalaoId(1L)).thenReturn(0L);

            long contagem = guarnicaoService.contarPorTalao(1L);

            assertEquals(0L, contagem);
        }
    }
}
