package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.ConvocacaoGcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.ConvocacaoRepository;
import com.demo.MVPGCM.modules.efetivo.service.BancoHorasService;
import com.demo.MVPGCM.modules.efetivo.service.ConvocacaoService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes para ConvocacaoService.
 * Mudanca 2: Escala Extra (Convocacao/Reforco)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ConvocacaoService")
class ConvocacaoServiceTest {

    @Mock
    private ConvocacaoRepository convocacaoRepository;

    @Mock
    private ConvocacaoGcmRepository convocacaoGcmRepository;

    @Mock
    private GcmService gcmService;

    @Mock
    private BancoHorasService bancoHorasService;

    @InjectMocks
    private ConvocacaoService convocacaoService;

    private Usuario usuario;
    private Gcm gcm1;
    private Gcm gcm2;
    private Convocacao convocacao;
    private ConvocacaoGcm convocacaoGcm;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Admin");

        gcm1 = new Gcm();
        gcm1.setId(1L);
        gcm1.setNome("Silva");
        gcm1.setMatricula("001");

        gcm2 = new Gcm();
        gcm2.setId(2L);
        gcm2.setNome("Santos");
        gcm2.setMatricula("002");

        convocacao = new Convocacao();
        convocacao.setId(1L);
        convocacao.setNome("Operacao Carnaval");
        convocacao.setTipo(TipoConvocacao.EVENTO);
        convocacao.setStatus(StatusConvocacao.PLANEJADA);
        convocacao.setDataInicio(LocalDate.now().plusDays(7));
        convocacao.setDataFim(LocalDate.now().plusDays(10));
        convocacao.setCreditosPorParticipacao(8);
        convocacao.setCriadoPor(usuario);

        convocacaoGcm = new ConvocacaoGcm(convocacao, gcm1);
        convocacaoGcm.setId(1L);
    }

    // ========== TESTES DE CRIACAO ==========

    @Nested
    @DisplayName("Criar Convocacao")
    class CriarConvocacaoTests {

        @Test
        @DisplayName("Deve criar convocacao com sucesso")
        void deveCriarConvocacao() {
            when(convocacaoRepository.save(any(Convocacao.class))).thenAnswer(inv -> {
                Convocacao c = inv.getArgument(0);
                c.setId(1L);
                return c;
            });

            Convocacao resultado = convocacaoService.criar(
                "Operacao Carnaval",
                "Descricao da operacao",
                TipoConvocacao.EVENTO,
                LocalDate.now().plusDays(7),
                LocalDate.now().plusDays(10),
                "Praca Central",
                20,
                12,
                usuario
            );

            assertNotNull(resultado);
            assertEquals("Operacao Carnaval", resultado.getNome());
            assertEquals(TipoConvocacao.EVENTO, resultado.getTipo());
            assertEquals(StatusConvocacao.PLANEJADA, resultado.getStatus());
            assertEquals(12, resultado.getCreditosPorParticipacao());
            assertEquals(usuario, resultado.getCriadoPor());
        }

        @Test
        @DisplayName("Deve usar creditos padrao (8) se nao informado")
        void deveUsarCreditosPadrao() {
            when(convocacaoRepository.save(any(Convocacao.class))).thenAnswer(inv -> inv.getArgument(0));

            Convocacao resultado = convocacaoService.criar(
                "Operacao Teste",
                null,
                TipoConvocacao.REFORCO,
                LocalDate.now().plusDays(7),
                LocalDate.now().plusDays(7),
                null,
                null,
                null,
                usuario
            );

            assertEquals(8, resultado.getCreditosPorParticipacao());
        }

        @Test
        @DisplayName("Deve rejeitar data fim anterior a data inicio")
        void deveRejeitarDataFimAnterior() {
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                convocacaoService.criar(
                    "Operacao Invalida",
                    null,
                    TipoConvocacao.EVENTO,
                    LocalDate.now().plusDays(10),
                    LocalDate.now().plusDays(5),
                    null,
                    null,
                    null,
                    usuario
                )
            );

            assertTrue(exception.getMessage().contains("Data fim"));
        }
    }

    // ========== TESTES DE GERENCIAMENTO DE GCMS ==========

    @Nested
    @DisplayName("Gerenciar GCMs")
    class GerenciarGcmsTests {

        @Test
        @DisplayName("Deve adicionar GCM a convocacao")
        void deveAdicionarGcm() {
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm1));
            when(convocacaoGcmRepository.existsByConvocacaoAndGcm(convocacao, gcm1)).thenReturn(false);
            when(convocacaoGcmRepository.save(any(ConvocacaoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            ConvocacaoGcm resultado = convocacaoService.adicionarGcm(1L, 1L);

            assertNotNull(resultado);
            assertEquals(convocacao, resultado.getConvocacao());
            assertEquals(gcm1, resultado.getGcm());
            assertEquals(StatusConvocacaoGcm.PENDENTE, resultado.getStatus());
        }

        @Test
        @DisplayName("Deve rejeitar adicionar GCM se convocacao nao esta em planejamento")
        void deveRejeitarAdicionarGcmSeNaoPlanejada() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                convocacaoService.adicionarGcm(1L, 1L)
            );

            assertTrue(exception.getMessage().contains("planejamento"));
        }

        @Test
        @DisplayName("Deve rejeitar adicionar GCM ja convocado")
        void deveRejeitarGcmDuplicado() {
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm1));
            when(convocacaoGcmRepository.existsByConvocacaoAndGcm(convocacao, gcm1)).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                convocacaoService.adicionarGcm(1L, 1L)
            );

            assertTrue(exception.getMessage().contains("ja esta convocado"));
        }

        @Test
        @DisplayName("Deve remover GCM da convocacao")
        void deveRemoverGcm() {
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm1));
            when(convocacaoGcmRepository.findByConvocacaoAndGcm(convocacao, gcm1))
                .thenReturn(Optional.of(convocacaoGcm));

            assertDoesNotThrow(() -> convocacaoService.removerGcm(1L, 1L));
            verify(convocacaoGcmRepository).delete(convocacaoGcm);
        }
    }

    // ========== TESTES DE TRANSICAO DE STATUS ==========

    @Nested
    @DisplayName("Transicoes de Status")
    class TransicaoStatusTests {

        @Test
        @DisplayName("Deve publicar convocacao")
        void devePublicarConvocacao() {
            convocacao.setGcmsConvocados(Arrays.asList(convocacaoGcm));
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(convocacaoRepository.save(any(Convocacao.class))).thenAnswer(inv -> inv.getArgument(0));

            Convocacao resultado = convocacaoService.publicar(1L, usuario);

            assertEquals(StatusConvocacao.PUBLICADA, resultado.getStatus());
            assertEquals(usuario, resultado.getPublicadoPor());
            assertNotNull(resultado.getDataPublicacao());
        }

        @Test
        @DisplayName("Deve rejeitar publicar convocacao sem GCMs")
        void deveRejeitarPublicarSemGcms() {
            convocacao.setGcmsConvocados(new ArrayList<>());
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                convocacaoService.publicar(1L, usuario)
            );

            assertTrue(exception.getMessage().contains("GCM"));
        }

        @Test
        @DisplayName("Deve iniciar convocacao publicada")
        void deveIniciarConvocacao() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            convocacao.setGcmsConvocados(Arrays.asList(convocacaoGcm));
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(convocacaoRepository.save(any(Convocacao.class))).thenAnswer(inv -> inv.getArgument(0));

            Convocacao resultado = convocacaoService.iniciar(1L);

            assertEquals(StatusConvocacao.EM_ANDAMENTO, resultado.getStatus());
        }

        @Test
        @DisplayName("Deve concluir convocacao e registrar creditos")
        void deveConcluirConvocacao() {
            convocacao.setStatus(StatusConvocacao.EM_ANDAMENTO);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.PRESENTE);
            convocacao.setGcmsConvocados(Arrays.asList(convocacaoGcm));

            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(convocacaoGcmRepository.save(any(ConvocacaoGcm.class))).thenAnswer(inv -> inv.getArgument(0));
            when(convocacaoRepository.save(any(Convocacao.class))).thenAnswer(inv -> inv.getArgument(0));

            Convocacao resultado = convocacaoService.concluir(1L);

            assertEquals(StatusConvocacao.CONCLUIDA, resultado.getStatus());
            verify(bancoHorasService).registrarCreditoConvocacao(eq(gcm1), eq(convocacao), anyInt());
        }

        @Test
        @DisplayName("Nao deve registrar creditos para GCMs ausentes")
        void naoDeveRegistrarCreditosParaAusentes() {
            convocacao.setStatus(StatusConvocacao.EM_ANDAMENTO);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.AUSENTE);
            convocacao.setGcmsConvocados(Arrays.asList(convocacaoGcm));

            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(convocacaoRepository.save(any(Convocacao.class))).thenAnswer(inv -> inv.getArgument(0));

            convocacaoService.concluir(1L);

            verify(bancoHorasService, never()).registrarCreditoConvocacao(any(), any(), anyInt());
        }

        @Test
        @DisplayName("Deve cancelar convocacao")
        void deveCancelarConvocacao() {
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(convocacaoRepository.save(any(Convocacao.class))).thenAnswer(inv -> inv.getArgument(0));

            Convocacao resultado = convocacaoService.cancelar(1L);

            assertEquals(StatusConvocacao.CANCELADA, resultado.getStatus());
        }
    }

    // ========== TESTES DE RESPOSTA DO GCM ==========

    @Nested
    @DisplayName("Resposta do GCM")
    class RespostaGcmTests {

        @Test
        @DisplayName("GCM deve poder aceitar convocacao")
        void deveAceitarConvocacao() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.PENDENTE);

            when(convocacaoGcmRepository.findById(1L)).thenReturn(Optional.of(convocacaoGcm));
            when(convocacaoGcmRepository.save(any(ConvocacaoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            ConvocacaoGcm resultado = convocacaoService.aceitar(1L, "Confirmado");

            assertEquals(StatusConvocacaoGcm.ACEITA, resultado.getStatus());
            assertNotNull(resultado.getDataResposta());
            assertEquals("Confirmado", resultado.getObservacao());
        }

        @Test
        @DisplayName("GCM deve poder recusar convocacao com justificativa")
        void deveRecusarConvocacao() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.PENDENTE);

            when(convocacaoGcmRepository.findById(1L)).thenReturn(Optional.of(convocacaoGcm));
            when(convocacaoGcmRepository.save(any(ConvocacaoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            ConvocacaoGcm resultado = convocacaoService.recusar(1L, "Compromisso familiar");

            assertEquals(StatusConvocacaoGcm.RECUSADA, resultado.getStatus());
            assertNotNull(resultado.getDataResposta());
            assertEquals("Compromisso familiar", resultado.getJustificativaRecusa());
        }

        @Test
        @DisplayName("Deve exigir justificativa para recusa")
        void deveExigirJustificativaParaRecusa() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.PENDENTE);

            when(convocacaoGcmRepository.findById(1L)).thenReturn(Optional.of(convocacaoGcm));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                convocacaoService.recusar(1L, "")
            );

            assertTrue(exception.getMessage().contains("obrigatoria"));
        }

        @Test
        @DisplayName("Nao deve permitir responder se ja respondeu")
        void naoDevePermitirRespostasDuplicadas() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.ACEITA);

            when(convocacaoGcmRepository.findById(1L)).thenReturn(Optional.of(convocacaoGcm));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                convocacaoService.aceitar(1L, "Tentando aceitar novamente")
            );

            assertTrue(exception.getMessage().contains("nao pode responder"));
        }
    }

    // ========== TESTES DE REGISTRO DE PRESENCA ==========

    @Nested
    @DisplayName("Registro de Presenca")
    class RegistroPresencaTests {

        @Test
        @DisplayName("Deve registrar presenca do GCM")
        void deveRegistrarPresenca() {
            convocacao.setStatus(StatusConvocacao.EM_ANDAMENTO);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.ACEITA);

            when(convocacaoGcmRepository.findById(1L)).thenReturn(Optional.of(convocacaoGcm));
            when(convocacaoGcmRepository.save(any(ConvocacaoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            ConvocacaoGcm resultado = convocacaoService.registrarPresenca(1L);

            assertEquals(StatusConvocacaoGcm.PRESENTE, resultado.getStatus());
            assertNotNull(resultado.getDataPresenca());
        }

        @Test
        @DisplayName("Deve registrar ausencia do GCM")
        void deveRegistrarAusencia() {
            convocacao.setStatus(StatusConvocacao.EM_ANDAMENTO);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.ACEITA);

            when(convocacaoGcmRepository.findById(1L)).thenReturn(Optional.of(convocacaoGcm));
            when(convocacaoGcmRepository.save(any(ConvocacaoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            ConvocacaoGcm resultado = convocacaoService.registrarAusencia(1L, "Nao compareceu");

            assertEquals(StatusConvocacaoGcm.AUSENTE, resultado.getStatus());
            assertEquals("Nao compareceu", resultado.getObservacao());
        }

        @Test
        @DisplayName("Nao deve registrar presenca se convocacao nao esta em andamento")
        void naoDeveRegistrarPresencaSeNaoEmAndamento() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.ACEITA);

            when(convocacaoGcmRepository.findById(1L)).thenReturn(Optional.of(convocacaoGcm));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                convocacaoService.registrarPresenca(1L)
            );

            assertTrue(exception.getMessage().contains("registrar presenca"));
        }
    }

    // ========== TESTES DE LISTAGEM E ESTATISTICAS ==========

    @Nested
    @DisplayName("Listagem e Estatisticas")
    class ListagemEstatisticasTests {

        @Test
        @DisplayName("Deve listar convocacoes com filtros")
        void deveListarComFiltros() {
            Page<Convocacao> pagina = new PageImpl<>(Arrays.asList(convocacao));
            when(convocacaoRepository.findComFiltros(any(), any(), any(), any(Pageable.class)))
                .thenReturn(pagina);

            Page<Convocacao> resultado = convocacaoService.listarComFiltros(
                StatusConvocacao.PLANEJADA,
                TipoConvocacao.EVENTO,
                "Carnaval",
                0
            );

            assertEquals(1, resultado.getTotalElements());
        }

        @Test
        @DisplayName("Deve retornar estatisticas corretas")
        void deveRetornarEstatisticas() {
            when(convocacaoRepository.countByStatus(StatusConvocacao.PLANEJADA)).thenReturn(5L);
            when(convocacaoRepository.countByStatus(StatusConvocacao.PUBLICADA)).thenReturn(3L);
            when(convocacaoRepository.countByStatus(StatusConvocacao.EM_ANDAMENTO)).thenReturn(2L);
            when(convocacaoRepository.countByStatus(StatusConvocacao.CONCLUIDA)).thenReturn(10L);
            when(convocacaoRepository.countAtivas()).thenReturn(5L);

            Map<String, Object> resultado = convocacaoService.getEstatisticas();

            assertEquals(5L, resultado.get("planejadas"));
            assertEquals(3L, resultado.get("publicadas"));
            assertEquals(2L, resultado.get("emAndamento"));
            assertEquals(10L, resultado.get("concluidas"));
            assertEquals(5L, resultado.get("ativas"));
        }

        @Test
        @DisplayName("Deve listar GCMs convocados")
        void deveListarGcmsConvocados() {
            when(convocacaoRepository.findById(1L)).thenReturn(Optional.of(convocacao));
            when(convocacaoGcmRepository.findByConvocacaoOrderByGcm_Nome(convocacao))
                .thenReturn(Arrays.asList(convocacaoGcm));

            List<ConvocacaoGcm> resultado = convocacaoService.listarGcmsConvocados(1L);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar convocacoes ativas")
        void deveListarAtivas() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            when(convocacaoRepository.findAtivas()).thenReturn(Arrays.asList(convocacao));

            List<Convocacao> resultado = convocacaoService.listarAtivas();

            assertEquals(1, resultado.size());
            assertEquals(StatusConvocacao.PUBLICADA, resultado.get(0).getStatus());
        }

        @Test
        @DisplayName("Deve listar convocacoes proximas")
        void deveListarProximas() {
            when(convocacaoRepository.findProximas(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(convocacao));

            List<Convocacao> resultado = convocacaoService.listarProximas();

            assertEquals(1, resultado.size());
        }
    }

    // ========== TESTES DOS MODELOS ==========

    @Nested
    @DisplayName("Modelo Convocacao")
    class ModeloConvocacaoTests {

        @Test
        @DisplayName("podePublicar deve retornar true se PLANEJADA e com GCMs")
        void podePublicarSeValidaCondicoes() {
            convocacao.setStatus(StatusConvocacao.PLANEJADA);
            convocacao.setGcmsConvocados(Arrays.asList(convocacaoGcm));

            assertTrue(convocacao.isPodePublicar());
        }

        @Test
        @DisplayName("podePublicar deve retornar false se sem GCMs")
        void naoPodePublicarSemGcms() {
            convocacao.setStatus(StatusConvocacao.PLANEJADA);
            convocacao.setGcmsConvocados(new ArrayList<>());

            assertFalse(convocacao.isPodePublicar());
        }

        @Test
        @DisplayName("podeIniciar deve retornar true se PUBLICADA")
        void podeIniciarSePublicada() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);

            assertTrue(convocacao.isPodeIniciar());
        }

        @Test
        @DisplayName("podeConcluir deve retornar true se EM_ANDAMENTO")
        void podeConcluirSeEmAndamento() {
            convocacao.setStatus(StatusConvocacao.EM_ANDAMENTO);

            assertTrue(convocacao.isPodeConcluir());
        }

        @Test
        @DisplayName("podeCancelar deve retornar false se CONCLUIDA")
        void naoPodeCancelarSeConcluida() {
            convocacao.setStatus(StatusConvocacao.CONCLUIDA);

            assertFalse(convocacao.isPodeCancelar());
        }
    }

    @Nested
    @DisplayName("Modelo ConvocacaoGcm")
    class ModeloConvocacaoGcmTests {

        @Test
        @DisplayName("podeResponder deve retornar true se PENDENTE e convocacao PUBLICADA")
        void podeResponderSeCondicoesValidas() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.PENDENTE);

            assertTrue(convocacaoGcm.isPodeResponder());
        }

        @Test
        @DisplayName("podeResponder deve retornar false se ja respondeu")
        void naoPodeResponderSeJaRespondeu() {
            convocacao.setStatus(StatusConvocacao.PUBLICADA);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.ACEITA);

            assertFalse(convocacaoGcm.isPodeResponder());
        }

        @Test
        @DisplayName("podeRegistrarPresenca deve retornar true se ACEITA e EM_ANDAMENTO")
        void podeRegistrarPresencaSeCondicoesValidas() {
            convocacao.setStatus(StatusConvocacao.EM_ANDAMENTO);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.ACEITA);

            assertTrue(convocacaoGcm.isPodeRegistrarPresenca());
        }

        @Test
        @DisplayName("podeRegistrarPresenca deve retornar false se ja registrou presenca")
        void naoPodeRegistrarPresencaSeJaRegistrou() {
            convocacao.setStatus(StatusConvocacao.EM_ANDAMENTO);
            convocacaoGcm.setStatus(StatusConvocacaoGcm.PRESENTE);

            assertFalse(convocacaoGcm.isPodeRegistrarPresenca());
        }
    }
}
