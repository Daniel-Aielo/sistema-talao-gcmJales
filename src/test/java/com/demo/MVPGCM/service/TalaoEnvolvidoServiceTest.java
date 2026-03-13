package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.talao.service.TalaoEnvolvidoService;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.TalaoEnvolvido;
import com.demo.MVPGCM.modules.talao.model.TipoEnvolvido;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.talao.repository.TalaoEnvolvidoRepository;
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
@DisplayName("Testes do TalaoEnvolvidoService")
class TalaoEnvolvidoServiceTest {

    @Mock
    private TalaoEnvolvidoRepository envolvidoRepository;

    @Mock
    private TalaoRepository talaoRepository;

    @InjectMocks
    private TalaoEnvolvidoService envolvidoService;

    private Talao talao;
    private TalaoEnvolvido envolvido1;
    private TalaoEnvolvido envolvido2;

    @BeforeEach
    void setUp() {
        talao = new Talao();
        talao.setId(1L);
        talao.setNumero("23/02/2026-001");
        talao.setStatus(StatusTalao.ABERTO);

        envolvido1 = new TalaoEnvolvido();
        envolvido1.setId(1L);
        envolvido1.setTalao(talao);
        envolvido1.setTipo(TipoEnvolvido.VITIMA);
        envolvido1.setNome("Jose da Silva");
        envolvido1.setRg("12.345.678-9");
        envolvido1.setCpf("123.456.789-00");
        envolvido1.setTelefone("(17) 99999-9999");
        envolvido1.setEndereco("Rua das Flores, 123");

        envolvido2 = new TalaoEnvolvido();
        envolvido2.setId(2L);
        envolvido2.setTalao(talao);
        envolvido2.setTipo(TipoEnvolvido.AUTOR);
        envolvido2.setNome("Maria Santos");
        envolvido2.setRg("98.765.432-1");
        envolvido2.setCpf("987.654.321-00");
    }

    // ==================== TESTES DE LISTAGEM ====================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar envolvidos por talao")
        void deveListarPorTalao() {
            List<TalaoEnvolvido> envolvidos = Arrays.asList(envolvido1, envolvido2);
            when(envolvidoRepository.findByTalaoIdOrderByTipoAscNomeAsc(1L))
                .thenReturn(envolvidos);

            List<TalaoEnvolvido> resultado = envolvidoService.listarPorTalao(1L);

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(envolvidoRepository).findByTalaoIdOrderByTipoAscNomeAsc(1L);
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando talao nao tem envolvidos")
        void deveRetornarListaVazia() {
            when(envolvidoRepository.findByTalaoIdOrderByTipoAscNomeAsc(1L))
                .thenReturn(Collections.emptyList());

            List<TalaoEnvolvido> resultado = envolvidoService.listarPorTalao(1L);

            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE BUSCA ====================

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar envolvido por ID")
        void deveBuscarPorId() {
            when(envolvidoRepository.findById(1L)).thenReturn(Optional.of(envolvido1));

            Optional<TalaoEnvolvido> resultado = envolvidoService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("Jose da Silva", resultado.get().getNome());
        }

        @Test
        @DisplayName("Deve retornar vazio quando envolvido nao encontrado")
        void deveRetornarVazioQuandoNaoEncontrado() {
            when(envolvidoRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<TalaoEnvolvido> resultado = envolvidoService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE SALVAMENTO ====================

    @Nested
    @DisplayName("Testes de Salvamento")
    class SalvamentoTests {

        @Test
        @DisplayName("Deve salvar novo envolvido")
        void deveSalvarEnvolvido() {
            when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
            when(envolvidoRepository.save(any(TalaoEnvolvido.class)))
                .thenAnswer(inv -> {
                    TalaoEnvolvido e = inv.getArgument(0);
                    e.setId(3L);
                    return e;
                });

            TalaoEnvolvido resultado = envolvidoService.salvar(
                1L,
                TipoEnvolvido.TESTEMUNHA,
                "Pedro Oliveira",
                "11.111.111-1",
                "111.111.111-11",
                "(17) 98888-8888",
                "Rua Nova, 456",
                "Presenciou o fato"
            );

            assertNotNull(resultado);
            assertEquals(talao, resultado.getTalao());
            assertEquals(TipoEnvolvido.TESTEMUNHA, resultado.getTipo());
            assertEquals("Pedro Oliveira", resultado.getNome());
            assertEquals("Presenciou o fato", resultado.getObservacao());
            verify(envolvidoRepository).save(any(TalaoEnvolvido.class));
        }

        @Test
        @DisplayName("Deve lancar excecao quando talao nao encontrado")
        void deveLancarExcecaoQuandoTalaoNaoEncontrado() {
            when(talaoRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                envolvidoService.salvar(
                    999L, TipoEnvolvido.VITIMA, "Nome", null, null, null, null, null
                )
            );

            assertEquals("Talao nao encontrado", exception.getMessage());
        }
    }

    // ==================== TESTES DE ATUALIZACAO ====================

    @Nested
    @DisplayName("Testes de Atualizacao")
    class AtualizacaoTests {

        @Test
        @DisplayName("Deve atualizar envolvido existente")
        void deveAtualizarEnvolvido() {
            when(envolvidoRepository.findById(1L)).thenReturn(Optional.of(envolvido1));
            when(envolvidoRepository.save(any(TalaoEnvolvido.class)))
                .thenAnswer(inv -> inv.getArgument(0));

            TalaoEnvolvido resultado = envolvidoService.atualizar(
                1L,
                TipoEnvolvido.TESTEMUNHA, // tipo alterado
                "Jose da Silva Junior",    // nome alterado
                "12.345.678-9",
                "123.456.789-00",
                "(17) 99999-9999",
                "Rua Nova, 789",           // endereco alterado
                "Observacao adicional"
            );

            assertNotNull(resultado);
            assertEquals(TipoEnvolvido.TESTEMUNHA, resultado.getTipo());
            assertEquals("Jose da Silva Junior", resultado.getNome());
            assertEquals("Rua Nova, 789", resultado.getEndereco());
            assertEquals("Observacao adicional", resultado.getObservacao());
        }

        @Test
        @DisplayName("Deve lancar excecao quando envolvido nao encontrado")
        void deveLancarExcecaoQuandoEnvolvidoNaoEncontrado() {
            when(envolvidoRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                envolvidoService.atualizar(
                    999L, TipoEnvolvido.VITIMA, "Nome", null, null, null, null, null
                )
            );

            assertEquals("Envolvido nao encontrado", exception.getMessage());
        }
    }

    // ==================== TESTES DE EXCLUSAO ====================

    @Nested
    @DisplayName("Testes de Exclusao")
    class ExclusaoTests {

        @Test
        @DisplayName("Deve excluir envolvido")
        void deveExcluirEnvolvido() {
            doNothing().when(envolvidoRepository).deleteById(1L);

            envolvidoService.excluir(1L);

            verify(envolvidoRepository).deleteById(1L);
        }
    }

    // ==================== TESTES DE CONTAGEM ====================

    @Nested
    @DisplayName("Testes de Contagem")
    class ContagemTests {

        @Test
        @DisplayName("Deve contar envolvidos por talao")
        void deveContarPorTalao() {
            when(envolvidoRepository.countByTalaoId(1L)).thenReturn(5L);

            long contagem = envolvidoService.contarPorTalao(1L);

            assertEquals(5L, contagem);
        }

        @Test
        @DisplayName("Deve retornar zero quando talao nao tem envolvidos")
        void deveRetornarZeroQuandoSemEnvolvidos() {
            when(envolvidoRepository.countByTalaoId(1L)).thenReturn(0L);

            long contagem = envolvidoService.contarPorTalao(1L);

            assertEquals(0L, contagem);
        }
    }

    // ==================== TESTES DE HISTORICO (REINCIDENCIA) ====================

    @Nested
    @DisplayName("Testes de Historico")
    class HistoricoTests {

        @Test
        @DisplayName("Deve buscar historico por CPF")
        void deveBuscarHistoricoPorCpf() {
            TalaoEnvolvido historicoAnterior = new TalaoEnvolvido();
            historicoAnterior.setId(10L);
            historicoAnterior.setNome("Jose da Silva");
            historicoAnterior.setCpf("12345678900");

            when(envolvidoRepository.findByCpfIgnoreCaseAndTalaoIdNot("12345678900", 1L))
                .thenReturn(Arrays.asList(historicoAnterior));

            List<TalaoEnvolvido> resultado = envolvidoService.buscarHistorico(
                "123.456.789-00", null, 1L
            );

            assertEquals(1, resultado.size());
            assertEquals("Jose da Silva", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("Deve buscar historico por RG quando CPF nao encontrado")
        void deveBuscarHistoricoPorRgQuandoCpfNaoEncontrado() {
            TalaoEnvolvido historicoAnterior = new TalaoEnvolvido();
            historicoAnterior.setId(10L);
            historicoAnterior.setNome("Maria Santos");
            historicoAnterior.setRg("987654321");

            when(envolvidoRepository.findByCpfIgnoreCaseAndTalaoIdNot(anyString(), eq(1L)))
                .thenReturn(Collections.emptyList());
            when(envolvidoRepository.findByRgIgnoreCaseAndTalaoIdNot("987654321", 1L))
                .thenReturn(Arrays.asList(historicoAnterior));

            List<TalaoEnvolvido> resultado = envolvidoService.buscarHistorico(
                "000.000.000-00", "98.765.432-1", 1L
            );

            assertEquals(1, resultado.size());
            assertEquals("Maria Santos", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando documentos nulos")
        void deveRetornarListaVaziaQuandoDocumentosNulos() {
            List<TalaoEnvolvido> resultado = envolvidoService.buscarHistorico(
                null, null, 1L
            );

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando documentos vazios")
        void deveRetornarListaVaziaQuandoDocumentosVazios() {
            List<TalaoEnvolvido> resultado = envolvidoService.buscarHistorico(
                "", "", 1L
            );

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve limpar formatacao do CPF antes de buscar")
        void deveLimparFormatacaoCpf() {
            when(envolvidoRepository.findByCpfIgnoreCaseAndTalaoIdNot("12345678900", 1L))
                .thenReturn(Collections.emptyList());

            envolvidoService.buscarHistorico("123.456.789-00", null, 1L);

            // Verifica que foi chamado com CPF limpo (sem pontos e tracos)
            verify(envolvidoRepository).findByCpfIgnoreCaseAndTalaoIdNot("12345678900", 1L);
        }

        @Test
        @DisplayName("Deve ignorar CPF muito curto")
        void deveIgnorarCpfMuitoCurto() {
            List<TalaoEnvolvido> resultado = envolvidoService.buscarHistorico(
                "123", "98.765.432-1", 1L
            );

            // Nao deve buscar por CPF curto demais
            verify(envolvidoRepository, never()).findByCpfIgnoreCaseAndTalaoIdNot(anyString(), anyLong());
        }

        @Test
        @DisplayName("Deve ignorar RG muito curto")
        void deveIgnorarRgMuitoCurto() {
            when(envolvidoRepository.findByCpfIgnoreCaseAndTalaoIdNot(anyString(), eq(1L)))
                .thenReturn(Collections.emptyList());

            List<TalaoEnvolvido> resultado = envolvidoService.buscarHistorico(
                "123.456.789-00", "12", 1L
            );

            // Nao deve buscar por RG curto demais
            verify(envolvidoRepository, never()).findByRgIgnoreCaseAndTalaoIdNot(anyString(), anyLong());
        }
    }
}
