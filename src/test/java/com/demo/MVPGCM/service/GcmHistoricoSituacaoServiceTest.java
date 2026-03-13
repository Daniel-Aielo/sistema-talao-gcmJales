package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.service.GcmHistoricoSituacaoService;
import com.demo.MVPGCM.modules.efetivo.repository.GcmHistoricoSituacaoRepository;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.GcmHistoricoSituacao;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.efetivo.repository.GcmHistoricoSituacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do GcmHistoricoSituacaoService")
class GcmHistoricoSituacaoServiceTest {

    @Mock
    private GcmHistoricoSituacaoRepository historicoRepository;

    @InjectMocks
    private GcmHistoricoSituacaoService historicoService;

    private Gcm gcm;
    private GcmHistoricoSituacao historico;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Joao Silva");
        gcm.setAtivo(true);
        gcm.setSituacao(SituacaoGcm.ATIVO);

        historico = new GcmHistoricoSituacao(gcm, SituacaoGcm.ATIVO, SituacaoGcm.FERIAS, "Ferias programadas");
        historico.setId(1L);
    }

    @Nested
    @DisplayName("Testes de Registro")
    class RegistroTests {

        @Test
        @DisplayName("Deve registrar mudanca de situacao")
        void deveRegistrarMudanca() {
            when(historicoRepository.save(any(GcmHistoricoSituacao.class)))
                .thenAnswer(inv -> {
                    GcmHistoricoSituacao h = inv.getArgument(0);
                    h.setId(2L);
                    return h;
                });

            GcmHistoricoSituacao resultado = historicoService.registrarMudanca(
                gcm, SituacaoGcm.ATIVO, SituacaoGcm.LICENCA_MEDICA, "Licenca medica"
            );

            assertNotNull(resultado);
            assertEquals(gcm, resultado.getGcm());
            assertEquals(SituacaoGcm.ATIVO, resultado.getSituacaoAnterior());
            assertEquals(SituacaoGcm.LICENCA_MEDICA, resultado.getSituacaoNova());
            verify(historicoRepository).save(any(GcmHistoricoSituacao.class));
        }

        @Test
        @DisplayName("Deve registrar mudanca com observacao")
        void deveRegistrarMudancaComObservacao() {
            when(historicoRepository.save(any(GcmHistoricoSituacao.class)))
                .thenAnswer(inv -> inv.getArgument(0));

            GcmHistoricoSituacao resultado = historicoService.registrarMudanca(
                gcm, SituacaoGcm.ATIVO, SituacaoGcm.FERIAS, "Ferias", "30 dias a partir de hoje"
            );

            assertNotNull(resultado);
            assertEquals("30 dias a partir de hoje", resultado.getObservacao());
        }
    }

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar historico por GCM")
        void deveBuscarHistoricoPorGcm() {
            when(historicoRepository.findByGcmIdOrderByDataAlteracaoDesc(1L))
                .thenReturn(Arrays.asList(historico));

            List<GcmHistoricoSituacao> resultado = historicoService.buscarHistoricoPorGcm(1L);

            assertEquals(1, resultado.size());
            assertEquals(gcm, resultado.get(0).getGcm());
        }

        @Test
        @DisplayName("Deve buscar historico paginado")
        void deveBuscarHistoricoPaginado() {
            Page<GcmHistoricoSituacao> pagina = new PageImpl<>(Arrays.asList(historico));
            when(historicoRepository.findByGcmOrderByDataAlteracaoDesc(eq(gcm), any(Pageable.class)))
                .thenReturn(pagina);

            Page<GcmHistoricoSituacao> resultado = historicoService.buscarHistoricoPaginado(gcm, 0);

            assertEquals(1, resultado.getTotalElements());
        }

        @Test
        @DisplayName("Deve buscar ultimas alteracoes")
        void deveBuscarUltimasAlteracoes() {
            when(historicoRepository.findUltimasAlteracoes(eq(1L), any(Pageable.class)))
                .thenReturn(Arrays.asList(historico));

            List<GcmHistoricoSituacao> resultado = historicoService.buscarUltimasAlteracoes(1L, 5);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve buscar por periodo")
        void deveBuscarPorPeriodo() {
            LocalDateTime inicio = LocalDateTime.now().minusDays(30);
            LocalDateTime fim = LocalDateTime.now();

            when(historicoRepository.findByGcmIdAndPeriodo(1L, inicio, fim))
                .thenReturn(Arrays.asList(historico));

            List<GcmHistoricoSituacao> resultado = historicoService.buscarPorPeriodo(1L, inicio, fim);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve buscar historico recente")
        void deveBuscarHistoricoRecente() {
            when(historicoRepository.findHistoricoRecente(any(Pageable.class)))
                .thenReturn(Arrays.asList(historico));

            List<GcmHistoricoSituacao> resultado = historicoService.buscarHistoricoRecente(10);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve buscar por usuario")
        void deveBuscarPorUsuario() {
            when(historicoRepository.findByAlteradoPorOrderByDataAlteracaoDesc("admin"))
                .thenReturn(Arrays.asList(historico));

            List<GcmHistoricoSituacao> resultado = historicoService.buscarPorUsuario("admin");

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve buscar por situacao")
        void deveBuscarPorSituacao() {
            when(historicoRepository.findBySituacaoNovaOrderByDataAlteracaoDesc(SituacaoGcm.FERIAS))
                .thenReturn(Arrays.asList(historico));

            List<GcmHistoricoSituacao> resultado = historicoService.buscarPorSituacao(SituacaoGcm.FERIAS);

            assertEquals(1, resultado.size());
        }
    }

    @Nested
    @DisplayName("Testes de Contagem")
    class ContagemTests {

        @Test
        @DisplayName("Deve contar alteracoes de um GCM")
        void deveContarAlteracoes() {
            when(historicoRepository.countByGcmId(1L)).thenReturn(5L);

            long resultado = historicoService.contarAlteracoes(1L);

            assertEquals(5L, resultado);
        }

        @Test
        @DisplayName("Deve retornar zero quando GCM sem alteracoes")
        void deveRetornarZeroQuandoSemAlteracoes() {
            when(historicoRepository.countByGcmId(999L)).thenReturn(0L);

            long resultado = historicoService.contarAlteracoes(999L);

            assertEquals(0L, resultado);
        }
    }
}
