package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.armamento.repository.LoteMunicaoRepository;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.StatusCautela;
import com.demo.MVPGCM.modules.armamento.repository.CautelaArmaRepository;
import com.demo.MVPGCM.modules.armamento.repository.ArmaRepository;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import com.demo.MVPGCM.modules.armamento.service.CautelaArmaService;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.armamento.service.MunicaoService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;

import com.demo.MVPGCM.modules.armamento.dto.CautelaCriacaoDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaDetalheDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaDevolucaoDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaResumoDTO;
import com.demo.MVPGCM.exception.BusinessException;
import com.demo.MVPGCM.exception.ResourceNotFoundException;
import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do CautelaArmaService")
class CautelaArmaServiceTest {

    @Mock
    private CautelaArmaRepository cautelaRepository;

    @Mock
    private ArmaRepository armaRepository;

    @Mock
    private GcmRepository gcmRepository;

    @Mock
    private LoteMunicaoRepository loteRepository;

    @Mock
    private MunicaoService municaoService;

    @InjectMocks
    private CautelaArmaService cautelaService;

    private CautelaArma cautela;
    private Arma arma;
    private Gcm gcm;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        arma = new Arma();
        arma.setId(1L);
        arma.setNumeroSerie("BR123456");
        arma.setModelo("Taurus PT92");
        arma.setFabricante("Taurus");
        arma.setCalibre(CalibreArma.CALIBRE_9MM);
        arma.setStatus(StatusArma.OPERACIONAL);
        arma.setAtivo(true);

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setPosto(PostoGcm.GCM);
        gcm.setAtivo(true);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Operador Teste");
        usuario.setLogin("operador");

        cautela = new CautelaArma();
        cautela.setId(1L);
        cautela.setArma(arma);
        cautela.setGcm(gcm);
        cautela.setStatus(StatusCautela.ATIVA);
        cautela.setDataSaida(LocalDateTime.now());
        cautela.setEntreguePor(usuario);
        cautela.setCodigoConfirmacao("ABC12345");
    }

    // ==========================================
    // TESTES DE LISTAGEM (retornam DTOs)
    // ==========================================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("listarTodas - Deve retornar lista de DTOs")
        void listarTodas_DeveRetornarListaDTO() {
            // Arrange
            List<CautelaArma> cautelas = Arrays.asList(cautela);
            when(cautelaRepository.findTop50ByOrderByDataSaidaDesc()).thenReturn(cautelas);

            // Act
            List<CautelaResumoDTO> resultado = cautelaService.listarTodas();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(arma.getModelo(), resultado.get(0).getArmaModelo());
            verify(cautelaRepository).findTop50ByOrderByDataSaidaDesc();
        }

        @Test
        @DisplayName("listarAtivas - Deve retornar lista de DTOs")
        void listarAtivas_DeveRetornarListaDTO() {
            // Arrange
            List<CautelaArma> cautelasAtivas = Arrays.asList(cautela);
            when(cautelaRepository.findAtivas()).thenReturn(cautelasAtivas);

            // Act
            List<CautelaResumoDTO> resultado = cautelaService.listarAtivas();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertTrue(resultado.get(0).isAtiva());
            verify(cautelaRepository).findAtivas();
        }

        @Test
        @DisplayName("listarPorGcm - Deve retornar lista de DTOs filtrada por GCM")
        void listarPorGcm_DeveRetornarListaDTO() {
            // Arrange
            List<CautelaArma> cautelasGcm = Arrays.asList(cautela);
            when(cautelaRepository.findByGcmIdOrderByDataSaidaDesc(1L)).thenReturn(cautelasGcm);

            // Act
            List<CautelaResumoDTO> resultado = cautelaService.listarPorGcm(1L);

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(gcm.getId(), resultado.get(0).getGcmId());
            verify(cautelaRepository).findByGcmIdOrderByDataSaidaDesc(1L);
        }

        @Test
        @DisplayName("listarPorArma - Deve retornar lista de DTOs filtrada por arma")
        void listarPorArma_DeveRetornarListaDTO() {
            // Arrange
            List<CautelaArma> cautelasArma = Arrays.asList(cautela);
            when(cautelaRepository.findByArmaIdOrderByDataSaidaDesc(1L)).thenReturn(cautelasArma);

            // Act
            List<CautelaResumoDTO> resultado = cautelaService.listarPorArma(1L);

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(arma.getId(), resultado.get(0).getArmaId());
            verify(cautelaRepository).findByArmaIdOrderByDataSaidaDesc(1L);
        }

        @Test
        @DisplayName("listarAtrasadas - Deve retornar lista de DTOs com cautelas atrasadas")
        void listarAtrasadas_DeveRetornarListaDTO() {
            // Arrange
            cautela.setDataPrevistaDevolucao(LocalDateTime.now().minusDays(1));
            List<CautelaArma> cautelasAtrasadas = Arrays.asList(cautela);
            when(cautelaRepository.findAtrasadas(any(LocalDateTime.class))).thenReturn(cautelasAtrasadas);

            // Act
            List<CautelaResumoDTO> resultado = cautelaService.listarAtrasadas();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(cautelaRepository).findAtrasadas(any(LocalDateTime.class));
        }

        @Test
        @DisplayName("listarComFiltros - Deve retornar lista de DTOs com filtros aplicados")
        void listarComFiltros_DeveRetornarListaDTO() {
            // Arrange
            List<CautelaArma> cautelas = Arrays.asList(cautela);
            when(cautelaRepository.findComFiltros(StatusCautela.ATIVA, 1L, 1L)).thenReturn(cautelas);

            // Act
            List<CautelaResumoDTO> resultado = cautelaService.listarComFiltros(StatusCautela.ATIVA, 1L, 1L);

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(cautelaRepository).findComFiltros(StatusCautela.ATIVA, 1L, 1L);
        }

        @Test
        @DisplayName("listarPorPeriodo - Deve retornar lista de DTOs no periodo")
        void listarPorPeriodo_DeveRetornarListaDTO() {
            // Arrange
            LocalDateTime inicio = LocalDateTime.now().minusDays(7);
            LocalDateTime fim = LocalDateTime.now();
            List<CautelaArma> cautelas = Arrays.asList(cautela);
            when(cautelaRepository.findByPeriodo(inicio, fim)).thenReturn(cautelas);

            // Act
            List<CautelaResumoDTO> resultado = cautelaService.listarPorPeriodo(inicio, fim);

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(cautelaRepository).findByPeriodo(inicio, fim);
        }

        @Test
        @DisplayName("listarTodas - Deve retornar lista vazia quando nao ha cautelas")
        void listarTodas_DeveRetornarListaVazia() {
            // Arrange
            when(cautelaRepository.findTop50ByOrderByDataSaidaDesc()).thenReturn(Collections.emptyList());

            // Act
            List<CautelaResumoDTO> resultado = cautelaService.listarTodas();

            // Assert
            assertNotNull(resultado);
            assertTrue(resultado.isEmpty());
        }
    }

    // ==========================================
    // TESTES DE BUSCA
    // ==========================================

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("buscarPorId - Deve retornar Optional com cautela")
        void buscarPorId_DeveRetornarOptionalComCautela() {
            // Arrange
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act
            Optional<CautelaArma> resultado = cautelaService.buscarPorId(1L);

            // Assert
            assertTrue(resultado.isPresent());
            assertEquals(cautela.getId(), resultado.get().getId());
            verify(cautelaRepository).findById(1L);
        }

        @Test
        @DisplayName("buscarPorId - Deve retornar Optional vazio quando nao existe")
        void buscarPorId_DeveRetornarOptionalVazio() {
            // Arrange
            when(cautelaRepository.findById(999L)).thenReturn(Optional.empty());

            // Act
            Optional<CautelaArma> resultado = cautelaService.buscarPorId(999L);

            // Assert
            assertTrue(resultado.isEmpty());
            verify(cautelaRepository).findById(999L);
        }

        @Test
        @DisplayName("buscarPorIdOuErro - Deve retornar cautela quando existe")
        void buscarPorIdOuErro_DeveRetornarCautela() {
            // Arrange
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act
            CautelaArma resultado = cautelaService.buscarPorIdOuErro(1L);

            // Assert
            assertNotNull(resultado);
            assertEquals(cautela.getId(), resultado.getId());
        }

        @Test
        @DisplayName("buscarPorIdOuErro - Deve lancar ResourceNotFoundException quando nao existe")
        void buscarPorIdOuErro_DeveLancarExcecao() {
            // Arrange
            when(cautelaRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> cautelaService.buscarPorIdOuErro(999L)
            );

            assertTrue(exception.getMessage().contains("Cautela"));
            assertTrue(exception.getMessage().contains("999"));
        }

        @Test
        @DisplayName("buscarDetalhePorId - Deve retornar DTO com detalhes")
        void buscarDetalhePorId_DeveRetornarDTO() {
            // Arrange
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act
            CautelaDetalheDTO resultado = cautelaService.buscarDetalhePorId(1L);

            // Assert
            assertNotNull(resultado);
            assertEquals(cautela.getId(), resultado.getId());
            assertEquals(arma.getModelo(), resultado.getArmaModelo());
            assertEquals(gcm.getNomeCompleto(), resultado.getGcmNome());
        }

        @Test
        @DisplayName("buscarCautelaAtivaArma - Deve retornar Optional com cautela ativa")
        void buscarCautelaAtivaArma_DeveRetornarOptional() {
            // Arrange
            when(cautelaRepository.findAtivaByArmaId(1L)).thenReturn(Optional.of(cautela));

            // Act
            Optional<CautelaArma> resultado = cautelaService.buscarCautelaAtivaArma(1L);

            // Assert
            assertTrue(resultado.isPresent());
            assertEquals(StatusCautela.ATIVA, resultado.get().getStatus());
        }

        @Test
        @DisplayName("buscarCautelaAtivaArmaDTO - Deve retornar Optional com DTO")
        void buscarCautelaAtivaArmaDTO_DeveRetornarOptionalDTO() {
            // Arrange
            when(cautelaRepository.findAtivaByArmaId(1L)).thenReturn(Optional.of(cautela));

            // Act
            Optional<CautelaResumoDTO> resultado = cautelaService.buscarCautelaAtivaArmaDTO(1L);

            // Assert
            assertTrue(resultado.isPresent());
            assertTrue(resultado.get().isAtiva());
        }
    }

    // ==========================================
    // TESTES DE REGISTRO DE CAUTELA
    // ==========================================

    @Nested
    @DisplayName("Testes de Registro de Cautela")
    class RegistroCautelaTests {

        @Test
        @DisplayName("registrarCautela (DTO) - Deve registrar nova cautela")
        void registrarCautelaDTO_DeveRegistrarCautela() {
            // Arrange
            CautelaCriacaoDTO dto = new CautelaCriacaoDTO();
            dto.setArmaId(1L);
            dto.setGcmId(1L);
            dto.setDataSaida(LocalDateTime.now());
            dto.setMotivo("Servico");

            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));
            when(cautelaRepository.findAtivaByArmaId(1L)).thenReturn(Optional.empty());
            when(cautelaRepository.save(any(CautelaArma.class))).thenAnswer(invocation -> {
                CautelaArma saved = invocation.getArgument(0);
                saved.setId(2L);
                return saved;
            });

            // Act
            CautelaArma resultado = cautelaService.registrarCautela(dto, usuario);

            // Assert
            assertNotNull(resultado);
            assertEquals(StatusCautela.ATIVA, resultado.getStatus());
            verify(armaRepository).save(arma);
            assertEquals(StatusArma.CAUTELADA, arma.getStatus());
        }

        @Test
        @DisplayName("registrarCautela (DTO) - Deve lancar excecao para arma indisponivel")
        void registrarCautelaDTO_DeveLancarExcecaoArmaIndisponivel() {
            // Arrange
            arma.setStatus(StatusArma.MANUTENCAO);
            CautelaCriacaoDTO dto = new CautelaCriacaoDTO();
            dto.setArmaId(1L);
            dto.setGcmId(1L);

            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> cautelaService.registrarCautela(dto, usuario)
            );

            assertTrue(exception.getMessage().contains("nao esta disponivel"));
        }

        @Test
        @DisplayName("registrarCautela (DTO) - Deve lancar excecao se ja existe cautela ativa")
        void registrarCautelaDTO_DeveLancarExcecaoCautelaExistente() {
            // Arrange
            CautelaCriacaoDTO dto = new CautelaCriacaoDTO();
            dto.setArmaId(1L);
            dto.setGcmId(1L);

            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));
            when(cautelaRepository.findAtivaByArmaId(1L)).thenReturn(Optional.of(cautela));

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> cautelaService.registrarCautela(dto, usuario)
            );

            assertTrue(exception.getMessage().contains("Ja existe uma cautela ativa"));
        }

        @Test
        @DisplayName("registrarCautela (legado) - Deve registrar cautela")
        void registrarCautelaLegado_DeveRegistrarCautela() {
            // Arrange
            CautelaArma novaCautela = new CautelaArma();
            novaCautela.setArma(arma);
            novaCautela.setGcm(gcm);

            when(cautelaRepository.findAtivaByArmaId(1L)).thenReturn(Optional.empty());
            when(cautelaRepository.save(any(CautelaArma.class))).thenReturn(novaCautela);

            // Act
            CautelaArma resultado = cautelaService.registrarCautela(novaCautela, null, null, usuario);

            // Assert
            assertNotNull(resultado);
            assertEquals(StatusCautela.ATIVA, resultado.getStatus());
            verify(armaRepository).save(arma);
        }
    }

    // ==========================================
    // TESTES DE DEVOLUCAO
    // ==========================================

    @Nested
    @DisplayName("Testes de Devolucao")
    class DevolucaoTests {

        @Test
        @DisplayName("registrarDevolucao (DTO) - Deve registrar devolucao")
        void registrarDevolucaoDTO_DeveRegistrarDevolucao() {
            // Arrange
            CautelaDevolucaoDTO dto = new CautelaDevolucaoDTO();
            dto.setCautelaId(1L);
            dto.setObservacoesDevolucao("Devolucao normal");

            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));
            when(cautelaRepository.save(any(CautelaArma.class))).thenReturn(cautela);

            // Act
            CautelaArma resultado = cautelaService.registrarDevolucao(dto, usuario);

            // Assert
            assertNotNull(resultado);
            assertEquals(StatusCautela.DEVOLVIDA, resultado.getStatus());
            assertNotNull(resultado.getDataDevolucao());
            verify(armaRepository).save(arma);
            assertEquals(StatusArma.OPERACIONAL, arma.getStatus());
        }

        @Test
        @DisplayName("registrarDevolucao (DTO) - Deve lancar excecao se cautela ja encerrada")
        void registrarDevolucaoDTO_DeveLancarExcecaoCautelaEncerrada() {
            // Arrange
            cautela.setStatus(StatusCautela.DEVOLVIDA);
            CautelaDevolucaoDTO dto = new CautelaDevolucaoDTO();
            dto.setCautelaId(1L);

            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> cautelaService.registrarDevolucao(dto, usuario)
            );

            assertTrue(exception.getMessage().contains("ja foi encerrada"));
        }

        @Test
        @DisplayName("registrarDevolucao (legado) - Deve registrar devolucao")
        void registrarDevolucaoLegado_DeveRegistrarDevolucao() {
            // Arrange
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));
            when(cautelaRepository.save(any(CautelaArma.class))).thenReturn(cautela);

            // Act
            CautelaArma resultado = cautelaService.registrarDevolucao(1L, null, "Devolucao", usuario);

            // Assert
            assertNotNull(resultado);
            assertEquals(StatusCautela.DEVOLVIDA, resultado.getStatus());
        }
    }

    // ==========================================
    // TESTES DE CONFIRMACAO E CANCELAMENTO
    // ==========================================

    @Nested
    @DisplayName("Testes de Confirmacao e Cancelamento")
    class ConfirmacaoCancelamentoTests {

        @Test
        @DisplayName("confirmarCautelaGcm - Deve confirmar com codigo valido")
        void confirmarCautelaGcm_DeveConfirmar() {
            // Arrange
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act
            cautelaService.confirmarCautelaGcm(1L, "ABC12345");

            // Assert
            assertTrue(cautela.getConfirmadoGcm());
            assertNotNull(cautela.getDataConfirmacaoGcm());
            verify(cautelaRepository).save(cautela);
        }

        @Test
        @DisplayName("confirmarCautelaGcm - Deve lancar excecao para codigo invalido")
        void confirmarCautelaGcm_DeveLancarExcecaoCodigoInvalido() {
            // Arrange
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> cautelaService.confirmarCautelaGcm(1L, "CODIGO_ERRADO")
            );

            assertTrue(exception.getMessage().contains("invalido"));
        }

        @Test
        @DisplayName("cancelarCautela - Deve cancelar cautela ativa")
        void cancelarCautela_DeveCancelar() {
            // Arrange
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act
            cautelaService.cancelarCautela(1L, "Motivo do cancelamento");

            // Assert
            assertEquals(StatusCautela.CANCELADA, cautela.getStatus());
            assertEquals(StatusArma.OPERACIONAL, arma.getStatus());
            verify(cautelaRepository).save(cautela);
            verify(armaRepository).save(arma);
        }

        @Test
        @DisplayName("cancelarCautela - Deve lancar excecao se cautela ja encerrada")
        void cancelarCautela_DeveLancarExcecaoCautelaEncerrada() {
            // Arrange
            cautela.setStatus(StatusCautela.DEVOLVIDA);
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> cautelaService.cancelarCautela(1L, "Motivo")
            );

            assertTrue(exception.getMessage().contains("ja foi encerrada"));
        }
    }

    // ==========================================
    // TESTES DE ESTATISTICAS
    // ==========================================

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("getEstatisticas - Deve retornar mapa com estatisticas")
        void getEstatisticas_DeveRetornarMapa() {
            // Arrange
            when(cautelaRepository.countByStatus(StatusCautela.ATIVA)).thenReturn(5L);
            when(cautelaRepository.countByStatus(StatusCautela.DEVOLVIDA)).thenReturn(20L);
            when(cautelaRepository.countCautelasAfter(any(LocalDateTime.class))).thenReturn(10L);
            when(cautelaRepository.findAtrasadas(any(LocalDateTime.class))).thenReturn(Arrays.asList(cautela, cautela));

            // Act
            Map<String, Object> stats = cautelaService.getEstatisticas();

            // Assert
            assertNotNull(stats);
            assertEquals(5L, stats.get("ativas"));
            assertEquals(20L, stats.get("devolvidas"));
            assertEquals(10L, stats.get("cautelasMes"));
            assertEquals(2L, stats.get("atrasadas"));
        }

        @Test
        @DisplayName("contarAtivas - Deve retornar contagem")
        void contarAtivas_DeveRetornarContagem() {
            // Arrange
            when(cautelaRepository.countByStatus(StatusCautela.ATIVA)).thenReturn(5L);

            // Act
            long resultado = cautelaService.contarAtivas();

            // Assert
            assertEquals(5L, resultado);
        }

        @Test
        @DisplayName("contarAtrasadas - Deve retornar contagem")
        void contarAtrasadas_DeveRetornarContagem() {
            // Arrange
            when(cautelaRepository.findAtrasadas(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(cautela, cautela, cautela));

            // Act
            long resultado = cautelaService.contarAtrasadas();

            // Assert
            assertEquals(3L, resultado);
        }
    }

    // ==========================================
    // TESTES DE METODOS AUXILIARES
    // ==========================================

    @Nested
    @DisplayName("Testes de Metodos Auxiliares")
    class MetodosAuxiliaresTests {

        @Test
        @DisplayName("prepararDevolucao - Deve retornar DTO preenchido")
        void prepararDevolucao_DeveRetornarDTO() {
            // Arrange
            cautela.setMunicaoQuantidade(15);
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act
            CautelaDevolucaoDTO resultado = cautelaService.prepararDevolucao(1L);

            // Assert
            assertNotNull(resultado);
            assertEquals(1L, resultado.getCautelaId());
            assertEquals(15, resultado.getMunicaoEntregue());
            assertEquals(arma.getIdentificacao(), resultado.getArmaIdentificacao());
        }

        @Test
        @DisplayName("prepararDevolucao - Deve lancar excecao se cautela nao esta ativa")
        void prepararDevolucao_DeveLancarExcecao() {
            // Arrange
            cautela.setStatus(StatusCautela.DEVOLVIDA);
            when(cautelaRepository.findById(1L)).thenReturn(Optional.of(cautela));

            // Act & Assert
            assertThrows(
                BusinessException.class,
                () -> cautelaService.prepararDevolucao(1L)
            );
        }

        @Test
        @DisplayName("prepararNovaCautela - Deve retornar DTO vazio")
        void prepararNovaCautela_DeveRetornarDTO() {
            // Act
            CautelaCriacaoDTO resultado = cautelaService.prepararNovaCautela();

            // Assert
            assertNotNull(resultado);
            assertNotNull(resultado.getDataSaida());
        }

        @Test
        @DisplayName("getStatusDisponiveis - Deve retornar todos os status")
        void getStatusDisponiveis_DeveRetornarTodos() {
            // Act
            StatusCautela[] status = cautelaService.getStatusDisponiveis();

            // Assert
            assertNotNull(status);
            assertEquals(StatusCautela.values().length, status.length);
        }

        @Test
        @DisplayName("listarCautelasAtivas (compatibilidade) - Deve retornar entidades")
        void listarCautelasAtivas_DeveRetornarEntidades() {
            // Arrange
            List<CautelaArma> cautelasAtivas = Arrays.asList(cautela);
            when(cautelaRepository.findAtivas()).thenReturn(cautelasAtivas);

            // Act
            List<CautelaArma> resultado = cautelaService.listarCautelasAtivas();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(cautela, resultado.get(0));
        }
    }
}
