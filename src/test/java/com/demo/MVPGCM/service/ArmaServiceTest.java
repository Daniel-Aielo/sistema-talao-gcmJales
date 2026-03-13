package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.repository.CautelaArmaRepository;
import com.demo.MVPGCM.modules.armamento.repository.ArmaRepository;
import com.demo.MVPGCM.modules.armamento.repository.ManutencaoArmaRepository;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import com.demo.MVPGCM.modules.armamento.service.ArmaService;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.armamento.model.Arma;

import com.demo.MVPGCM.modules.armamento.dto.ArmaCriacaoDTO;
import com.demo.MVPGCM.modules.armamento.dto.ArmaDetalheDTO;
import com.demo.MVPGCM.modules.armamento.dto.ArmaResumoDTO;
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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ArmaService")
class ArmaServiceTest {

    @Mock
    private ArmaRepository armaRepository;

    @Mock
    private CautelaArmaRepository cautelaRepository;

    @Mock
    private ManutencaoArmaRepository manutencaoRepository;

    @InjectMocks
    private ArmaService armaService;

    private Arma arma;

    @BeforeEach
    void setUp() {
        arma = new Arma();
        arma.setId(1L);
        arma.setNumeroSerie("BR123456");
        arma.setNumeroPatrimonio("PAT-001");
        arma.setModelo("Taurus PT92");
        arma.setFabricante("Taurus");
        arma.setCalibre(CalibreArma.CALIBRE_9MM);
        arma.setStatus(StatusArma.OPERACIONAL);
        arma.setAtivo(true);
        arma.setValidadeRegistro(LocalDate.now().plusYears(1));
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
            List<Arma> armas = Arrays.asList(arma);
            when(armaRepository.findAll()).thenReturn(armas);

            // Act
            List<ArmaResumoDTO> resultado = armaService.listarTodas();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(arma.getNumeroSerie(), resultado.get(0).getNumeroSerie());
            assertEquals(arma.getModelo(), resultado.get(0).getModelo());
            verify(armaRepository).findAll();
        }

        @Test
        @DisplayName("listarAtivas - Deve retornar lista de DTOs ordenada")
        void listarAtivas_DeveRetornarListaDTOOrdenada() {
            // Arrange
            List<Arma> armasAtivas = Arrays.asList(arma);
            when(armaRepository.findByAtivoTrueOrderByModeloAsc()).thenReturn(armasAtivas);

            // Act
            List<ArmaResumoDTO> resultado = armaService.listarAtivas();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("Taurus PT92", resultado.get(0).getModelo());
            verify(armaRepository).findByAtivoTrueOrderByModeloAsc();
        }

        @Test
        @DisplayName("listarDisponiveis - Deve retornar armas operacionais como DTOs")
        void listarDisponiveis_DeveRetornarArmasOperacionais() {
            // Arrange
            List<Arma> armasDisponiveis = Arrays.asList(arma);
            when(armaRepository.findDisponiveisParaCautela()).thenReturn(armasDisponiveis);

            // Act
            List<ArmaResumoDTO> resultado = armaService.listarDisponiveis();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("Operacional", resultado.get(0).getStatusDescricao());
            verify(armaRepository).findDisponiveisParaCautela();
        }

        @Test
        @DisplayName("listarPorStatus - Deve retornar DTOs filtrados por status")
        void listarPorStatus_DeveRetornarDTOsFiltrados() {
            // Arrange
            List<Arma> armasOperacionais = Arrays.asList(arma);
            when(armaRepository.findByStatusAndAtivoTrue(StatusArma.OPERACIONAL)).thenReturn(armasOperacionais);

            // Act
            List<ArmaResumoDTO> resultado = armaService.listarPorStatus(StatusArma.OPERACIONAL);

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("success", resultado.get(0).getStatusBadge());
            verify(armaRepository).findByStatusAndAtivoTrue(StatusArma.OPERACIONAL);
        }

        @Test
        @DisplayName("listarPorCalibre - Deve retornar DTOs filtrados por calibre")
        void listarPorCalibre_DeveRetornarDTOsFiltrados() {
            // Arrange
            List<Arma> armas9mm = Arrays.asList(arma);
            when(armaRepository.findByCalibreAndAtivoTrue(CalibreArma.CALIBRE_9MM)).thenReturn(armas9mm);

            // Act
            List<ArmaResumoDTO> resultado = armaService.listarPorCalibre(CalibreArma.CALIBRE_9MM);

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("9mm", resultado.get(0).getCalibreDescricao());
            verify(armaRepository).findByCalibreAndAtivoTrue(CalibreArma.CALIBRE_9MM);
        }

        @Test
        @DisplayName("listarComRegistroVencendo - Deve retornar DTOs de armas com registro proximo do vencimento")
        void listarComRegistroVencendo_DeveRetornarDTOs() {
            // Arrange
            arma.setValidadeRegistro(LocalDate.now().plusDays(30));
            List<Arma> armasVencendo = Arrays.asList(arma);
            when(armaRepository.findComRegistroVencendo(any(LocalDate.class))).thenReturn(armasVencendo);

            // Act
            List<ArmaResumoDTO> resultado = armaService.listarComRegistroVencendo();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertTrue(resultado.get(0).isRegistroProximoVencer());
            verify(armaRepository).findComRegistroVencendo(any(LocalDate.class));
        }

        @Test
        @DisplayName("listarTodas - Deve retornar lista vazia quando nao ha armas")
        void listarTodas_DeveRetornarListaVazia() {
            // Arrange
            when(armaRepository.findAll()).thenReturn(Collections.emptyList());

            // Act
            List<ArmaResumoDTO> resultado = armaService.listarTodas();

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
        @DisplayName("buscarPorId - Deve retornar Optional com arma")
        void buscarPorId_DeveRetornarOptionalComArma() {
            // Arrange
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));

            // Act
            Optional<Arma> resultado = armaService.buscarPorId(1L);

            // Assert
            assertTrue(resultado.isPresent());
            assertEquals(arma.getId(), resultado.get().getId());
            verify(armaRepository).findById(1L);
        }

        @Test
        @DisplayName("buscarPorId - Deve retornar Optional vazio quando nao existe")
        void buscarPorId_DeveRetornarOptionalVazio() {
            // Arrange
            when(armaRepository.findById(999L)).thenReturn(Optional.empty());

            // Act
            Optional<Arma> resultado = armaService.buscarPorId(999L);

            // Assert
            assertTrue(resultado.isEmpty());
            verify(armaRepository).findById(999L);
        }

        @Test
        @DisplayName("buscarPorIdOuErro - Deve retornar arma quando existe")
        void buscarPorIdOuErro_DeveRetornarArma() {
            // Arrange
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));

            // Act
            Arma resultado = armaService.buscarPorIdOuErro(1L);

            // Assert
            assertNotNull(resultado);
            assertEquals(arma.getId(), resultado.getId());
            assertEquals(arma.getNumeroSerie(), resultado.getNumeroSerie());
        }

        @Test
        @DisplayName("buscarPorIdOuErro - Deve lancar ResourceNotFoundException quando nao existe")
        void buscarPorIdOuErro_DeveLancarExcecao() {
            // Arrange
            when(armaRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> armaService.buscarPorIdOuErro(999L)
            );

            assertTrue(exception.getMessage().contains("Arma"));
            assertTrue(exception.getMessage().contains("999"));
        }

        @Test
        @DisplayName("buscarDetalhePorId - Deve retornar DTO com detalhes e estatisticas")
        void buscarDetalhePorId_DeveRetornarDTOComDetalhes() {
            // Arrange
            when(armaRepository.findByIdComRelacionamentos(1L)).thenReturn(Optional.of(arma));
            when(cautelaRepository.countAtivasByArmaId(1L)).thenReturn(2L);
            when(manutencaoRepository.countPendentesByArmaId(1L)).thenReturn(1L);

            // Act
            ArmaDetalheDTO resultado = armaService.buscarDetalhePorId(1L);

            // Assert
            assertNotNull(resultado);
            assertEquals(arma.getId(), resultado.getId());
            assertEquals(arma.getNumeroSerie(), resultado.getNumeroSerie());
            assertEquals(2, resultado.getCautelasAtivas());
            assertEquals(1, resultado.getManutencoesEmAndamento());
        }

        @Test
        @DisplayName("buscarDetalhePorId - Deve lancar ResourceNotFoundException quando nao existe")
        void buscarDetalhePorId_DeveLancarExcecao() {
            // Arrange
            when(armaRepository.findByIdComRelacionamentos(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(
                ResourceNotFoundException.class,
                () -> armaService.buscarDetalhePorId(999L)
            );
        }

        @Test
        @DisplayName("buscarPorNumeroSerie - Deve retornar Optional com arma")
        void buscarPorNumeroSerie_DeveRetornarArma() {
            // Arrange
            when(armaRepository.findByNumeroSerie("BR123456")).thenReturn(Optional.of(arma));

            // Act
            Optional<Arma> resultado = armaService.buscarPorNumeroSerie("BR123456");

            // Assert
            assertTrue(resultado.isPresent());
            assertEquals("BR123456", resultado.get().getNumeroSerie());
        }

        @Test
        @DisplayName("buscarPorNumeroPatrimonio - Deve retornar Optional com arma")
        void buscarPorNumeroPatrimonio_DeveRetornarArma() {
            // Arrange
            when(armaRepository.findByNumeroPatrimonio("PAT-001")).thenReturn(Optional.of(arma));

            // Act
            Optional<Arma> resultado = armaService.buscarPorNumeroPatrimonio("PAT-001");

            // Assert
            assertTrue(resultado.isPresent());
            assertEquals("PAT-001", resultado.get().getNumeroPatrimonio());
        }
    }

    // ==========================================
    // TESTES DE CRIACAO/ATUALIZACAO
    // ==========================================

    @Nested
    @DisplayName("Testes de Criacao e Atualizacao")
    class CriacaoAtualizacaoTests {

        @Test
        @DisplayName("salvar(Arma) - Deve salvar arma corretamente")
        void salvarArma_DeveSalvarCorretamente() {
            // Arrange
            when(armaRepository.existsByNumeroSerieAndIdNot(arma.getNumeroSerie(), arma.getId())).thenReturn(false);
            when(armaRepository.existsByNumeroPatrimonioAndIdNot(arma.getNumeroPatrimonio(), arma.getId())).thenReturn(false);
            when(armaRepository.save(any(Arma.class))).thenReturn(arma);

            // Act
            Arma resultado = armaService.salvar(arma);

            // Assert
            assertNotNull(resultado);
            assertEquals(arma.getNumeroSerie(), resultado.getNumeroSerie());
            verify(armaRepository).save(arma);
        }

        @Test
        @DisplayName("salvar(Arma) - Deve lancar excecao para numero de serie duplicado")
        void salvarArma_DeveLancarExcecaoNumeroSerieDuplicado() {
            // Arrange
            when(armaRepository.existsByNumeroSerieAndIdNot(arma.getNumeroSerie(), arma.getId())).thenReturn(true);

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> armaService.salvar(arma)
            );

            assertTrue(exception.getMessage().contains("numero de serie"));
            verify(armaRepository, never()).save(any());
        }

        @Test
        @DisplayName("salvar(Arma) - Deve lancar excecao para numero de patrimonio duplicado")
        void salvarArma_DeveLancarExcecaoPatrimonioDuplicado() {
            // Arrange
            when(armaRepository.existsByNumeroSerieAndIdNot(arma.getNumeroSerie(), arma.getId())).thenReturn(false);
            when(armaRepository.existsByNumeroPatrimonioAndIdNot(arma.getNumeroPatrimonio(), arma.getId())).thenReturn(true);

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> armaService.salvar(arma)
            );

            assertTrue(exception.getMessage().contains("numero de patrimonio"));
            verify(armaRepository, never()).save(any());
        }

        @Test
        @DisplayName("salvar(DTO) - Deve criar nova arma a partir de DTO")
        void salvarDTO_DeveCriarNovaArma() {
            // Arrange
            ArmaCriacaoDTO dto = new ArmaCriacaoDTO();
            dto.setNumeroSerie("NEW123");
            dto.setNumeroPatrimonio("PAT-NEW");
            dto.setModelo("Glock 17");
            dto.setFabricante("Glock");
            dto.setCalibre(CalibreArma.CALIBRE_9MM);
            dto.setStatus(StatusArma.OPERACIONAL);

            when(armaRepository.existsByNumeroSerieAndIdNot("NEW123", null)).thenReturn(false);
            when(armaRepository.existsByNumeroPatrimonioAndIdNot("PAT-NEW", null)).thenReturn(false);
            when(armaRepository.save(any(Arma.class))).thenAnswer(invocation -> {
                Arma saved = invocation.getArgument(0);
                saved.setId(2L);
                return saved;
            });

            // Act
            Arma resultado = armaService.salvar(dto);

            // Assert
            assertNotNull(resultado);
            assertEquals("NEW123", resultado.getNumeroSerie());
            assertEquals("Glock 17", resultado.getModelo());
            verify(armaRepository).save(any(Arma.class));
        }

        @Test
        @DisplayName("salvar(DTO) - Deve atualizar arma existente")
        void salvarDTO_DeveAtualizarArmaExistente() {
            // Arrange
            ArmaCriacaoDTO dto = new ArmaCriacaoDTO();
            dto.setId(1L);
            dto.setNumeroSerie("BR123456");
            dto.setNumeroPatrimonio("PAT-001");
            dto.setModelo("Taurus PT92 Atualizado");
            dto.setFabricante("Taurus");
            dto.setCalibre(CalibreArma.CALIBRE_9MM);
            dto.setStatus(StatusArma.OPERACIONAL);

            when(armaRepository.existsByNumeroSerieAndIdNot("BR123456", 1L)).thenReturn(false);
            when(armaRepository.existsByNumeroPatrimonioAndIdNot("PAT-001", 1L)).thenReturn(false);
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));
            when(armaRepository.save(any(Arma.class))).thenReturn(arma);

            // Act
            Arma resultado = armaService.salvar(dto);

            // Assert
            assertNotNull(resultado);
            verify(armaRepository).findById(1L);
            verify(armaRepository).save(any(Arma.class));
        }

        @Test
        @DisplayName("salvar(DTO) - Deve lancar excecao para numero de serie duplicado")
        void salvarDTO_DeveLancarExcecaoNumeroSerieDuplicado() {
            // Arrange
            ArmaCriacaoDTO dto = new ArmaCriacaoDTO();
            dto.setNumeroSerie("DUPLICADO");
            dto.setModelo("Teste");

            when(armaRepository.existsByNumeroSerieAndIdNot("DUPLICADO", null)).thenReturn(true);

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> armaService.salvar(dto)
            );

            assertTrue(exception.getMessage().contains("numero de serie"));
        }
    }

    // ==========================================
    // TESTES DE ATIVACAO/DESATIVACAO
    // ==========================================

    @Nested
    @DisplayName("Testes de Ativacao/Desativacao")
    class AtivacaoDesativacaoTests {

        @Test
        @DisplayName("desativar - Deve desativar arma nao cautelada")
        void desativar_DeveDesativarArma() {
            // Arrange
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));
            when(armaRepository.save(any(Arma.class))).thenReturn(arma);

            // Act
            armaService.desativar(1L);

            // Assert
            verify(armaRepository).findById(1L);
            verify(armaRepository).save(arma);
            assertFalse(arma.getAtivo());
        }

        @Test
        @DisplayName("desativar - Deve lancar excecao para arma cautelada")
        void desativar_DeveLancarExcecaoParaArmaCautelada() {
            // Arrange
            arma.setStatus(StatusArma.CAUTELADA);
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> armaService.desativar(1L)
            );

            assertTrue(exception.getMessage().contains("cautelada"));
            verify(armaRepository, never()).save(any());
        }

        @Test
        @DisplayName("desativar - Deve lancar ResourceNotFoundException para arma inexistente")
        void desativar_DeveLancarExcecaoParaArmaInexistente() {
            // Arrange
            when(armaRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(
                ResourceNotFoundException.class,
                () -> armaService.desativar(999L)
            );
        }

        @Test
        @DisplayName("ativar - Deve ativar arma desativada")
        void ativar_DeveAtivarArma() {
            // Arrange
            arma.setAtivo(false);
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));
            when(armaRepository.save(any(Arma.class))).thenReturn(arma);

            // Act
            armaService.ativar(1L);

            // Assert
            verify(armaRepository).findById(1L);
            verify(armaRepository).save(arma);
            assertTrue(arma.getAtivo());
        }
    }

    // ==========================================
    // TESTES DE ALTERACAO DE STATUS
    // ==========================================

    @Nested
    @DisplayName("Testes de Alteracao de Status")
    class AlteracaoStatusTests {

        @Test
        @DisplayName("alterarStatus - Deve alterar status da arma")
        void alterarStatus_DeveAlterarStatus() {
            // Arrange
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));
            when(armaRepository.save(any(Arma.class))).thenReturn(arma);

            // Act
            armaService.alterarStatus(1L, StatusArma.MANUTENCAO);

            // Assert
            verify(armaRepository).findById(1L);
            verify(armaRepository).save(arma);
            assertEquals(StatusArma.MANUTENCAO, arma.getStatus());
        }

        @Test
        @DisplayName("alterarStatus - Deve lancar excecao ao tentar remover status CAUTELADA manualmente")
        void alterarStatus_DeveLancarExcecaoParaCautelada() {
            // Arrange
            arma.setStatus(StatusArma.CAUTELADA);
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));

            // Act & Assert
            BusinessException exception = assertThrows(
                BusinessException.class,
                () -> armaService.alterarStatus(1L, StatusArma.OPERACIONAL)
            );

            assertTrue(exception.getMessage().contains("cautelada"));
            verify(armaRepository, never()).save(any());
        }

        @Test
        @DisplayName("alterarStatus - Deve permitir manter status CAUTELADA")
        void alterarStatus_DevePermitirManterCautelada() {
            // Arrange
            arma.setStatus(StatusArma.CAUTELADA);
            when(armaRepository.findById(1L)).thenReturn(Optional.of(arma));
            when(armaRepository.save(any(Arma.class))).thenReturn(arma);

            // Act
            armaService.alterarStatus(1L, StatusArma.CAUTELADA);

            // Assert
            verify(armaRepository).save(arma);
            assertEquals(StatusArma.CAUTELADA, arma.getStatus());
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
            when(armaRepository.countByAtivoTrue()).thenReturn(10L);
            when(armaRepository.countByStatusAndAtivoTrue(StatusArma.OPERACIONAL)).thenReturn(8L);
            when(armaRepository.countByStatusAndAtivoTrue(StatusArma.MANUTENCAO)).thenReturn(1L);
            when(armaRepository.countByStatusAndAtivoTrue(StatusArma.CAUTELADA)).thenReturn(1L);
            when(armaRepository.countByStatusAndAtivoTrue(StatusArma.BAIXADA)).thenReturn(0L);
            when(armaRepository.countByStatusAndAtivoTrue(StatusArma.EXTRAVIADA)).thenReturn(0L);

            // Act
            Map<String, Object> stats = armaService.getEstatisticas();

            // Assert
            assertNotNull(stats);
            assertEquals(10L, stats.get("totalAtivas"));
            assertEquals(8L, stats.get("operacionais"));
            assertEquals(1L, stats.get("emManutencao"));
            assertEquals(1L, stats.get("cauteladas"));
            assertEquals(0L, stats.get("baixadas"));
            assertEquals(0L, stats.get("extraviadas"));
        }

        @Test
        @DisplayName("getAlertas - Deve retornar mapa com alertas de registro")
        void getAlertas_DeveRetornarMapaComAlertas() {
            // Arrange
            Arma armaVencida = new Arma();
            armaVencida.setId(2L);
            armaVencida.setValidadeRegistro(LocalDate.now().minusDays(10));

            Arma armaProximoVencer = new Arma();
            armaProximoVencer.setId(3L);
            armaProximoVencer.setValidadeRegistro(LocalDate.now().plusDays(30));

            List<Arma> armasComAlerta = Arrays.asList(armaVencida, armaProximoVencer);
            when(armaRepository.findComRegistroVencendo(any(LocalDate.class))).thenReturn(armasComAlerta);

            // Act
            Map<String, Object> alertas = armaService.getAlertas();

            // Assert
            assertNotNull(alertas);
            assertTrue(alertas.containsKey("registroVencido"));
            assertTrue(alertas.containsKey("registroProximoVencer"));
            assertTrue(alertas.containsKey("total"));
            assertEquals(2, alertas.get("total"));
        }

        @Test
        @DisplayName("getEstatisticasPorCalibre - Deve retornar mapa com contagem por calibre")
        void getEstatisticasPorCalibre_DeveRetornarMapa() {
            // Arrange
            List<Object[]> countByCalibre = Arrays.asList(
                new Object[]{CalibreArma.CALIBRE_9MM, 5L},
                new Object[]{CalibreArma.CALIBRE_380, 3L}
            );
            when(armaRepository.countByCalibreAtivo()).thenReturn(countByCalibre);

            // Act
            Map<String, Long> resultado = armaService.getEstatisticasPorCalibre();

            // Assert
            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            assertEquals(5L, resultado.get("9mm"));
            assertEquals(3L, resultado.get(".380 ACP"));
        }

        @Test
        @DisplayName("getEstatisticasPorStatus - Deve retornar mapa com contagem por status")
        void getEstatisticasPorStatus_DeveRetornarMapa() {
            // Arrange
            List<Object[]> countByStatus = Arrays.asList(
                new Object[]{StatusArma.OPERACIONAL, 8L},
                new Object[]{StatusArma.CAUTELADA, 2L}
            );
            when(armaRepository.countByStatusAtivo()).thenReturn(countByStatus);

            // Act
            Map<String, Long> resultado = armaService.getEstatisticasPorStatus();

            // Assert
            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            assertEquals(8L, resultado.get("Operacional"));
            assertEquals(2L, resultado.get("Cautelada"));
        }
    }

    // ==========================================
    // TESTES DE ENUMS DISPONIVEIS
    // ==========================================

    @Nested
    @DisplayName("Testes de Enums Disponiveis")
    class EnumsDisponiveisTests {

        @Test
        @DisplayName("getStatusDisponiveis - Deve retornar todos os status")
        void getStatusDisponiveis_DeveRetornarTodos() {
            // Act
            StatusArma[] status = armaService.getStatusDisponiveis();

            // Assert
            assertNotNull(status);
            assertEquals(StatusArma.values().length, status.length);
        }

        @Test
        @DisplayName("getCalibresDisponiveis - Deve retornar todos os calibres")
        void getCalibresDisponiveis_DeveRetornarTodos() {
            // Act
            CalibreArma[] calibres = armaService.getCalibresDisponiveis();

            // Assert
            assertNotNull(calibres);
            assertEquals(CalibreArma.values().length, calibres.length);
        }
    }

    // ==========================================
    // TESTES DE METODOS PARA COMPATIBILIDADE
    // ==========================================

    @Nested
    @DisplayName("Testes de Metodos de Compatibilidade")
    class CompatibilidadeTests {

        @Test
        @DisplayName("listarArmasAtivas - Deve retornar entidades")
        void listarArmasAtivas_DeveRetornarEntidades() {
            // Arrange
            List<Arma> armasAtivas = Arrays.asList(arma);
            when(armaRepository.findByAtivoTrueOrderByModeloAsc()).thenReturn(armasAtivas);

            // Act
            List<Arma> resultado = armaService.listarArmasAtivas();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(arma, resultado.get(0));
        }

        @Test
        @DisplayName("listarArmasDisponiveis - Deve retornar entidades")
        void listarArmasDisponiveis_DeveRetornarEntidades() {
            // Arrange
            List<Arma> armasDisponiveis = Arrays.asList(arma);
            when(armaRepository.findDisponiveisParaCautela()).thenReturn(armasDisponiveis);

            // Act
            List<Arma> resultado = armaService.listarArmasDisponiveis();

            // Assert
            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(arma, resultado.get(0));
        }
    }
}
