package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.service.ViaturaChecklistService;
import com.demo.MVPGCM.modules.frota.model.ViaturaChecklist;
import com.demo.MVPGCM.modules.frota.model.TipoChecklist;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.frota.repository.ViaturaChecklistRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ViaturaChecklistService")
class ViaturaChecklistServiceTest {

    @Mock
    private ViaturaChecklistRepository checklistRepository;

    @Mock
    private ViaturaRepository viaturaRepository;

    @InjectMocks
    private ViaturaChecklistService checklistService;

    private Viatura viatura;
    private Usuario responsavel;
    private ViaturaChecklist checklistSaida;
    private ViaturaChecklist checklistRetorno;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");
        viatura.setKmAtual(50000);

        responsavel = new Usuario();
        responsavel.setId(1L);
        responsavel.setNome("Silva");
        responsavel.setLogin("silva");

        checklistSaida = new ViaturaChecklist();
        checklistSaida.setId(1L);
        checklistSaida.setViatura(viatura);
        checklistSaida.setResponsavel(responsavel);
        checklistSaida.setTipo(TipoChecklist.SAIDA);
        checklistSaida.setKmRegistrado(50100);
        checklistSaida.setDataHora(LocalDateTime.now());

        checklistRetorno = new ViaturaChecklist();
        checklistRetorno.setId(2L);
        checklistRetorno.setViatura(viatura);
        checklistRetorno.setResponsavel(responsavel);
        checklistRetorno.setTipo(TipoChecklist.RETORNO);
        checklistRetorno.setKmRegistrado(50200);
        checklistRetorno.setDataHora(LocalDateTime.now().plusHours(8));
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todos os checklists")
        void deveListarTodos() {
            when(checklistRepository.findAllByOrderByDataHoraDesc())
                .thenReturn(Arrays.asList(checklistRetorno, checklistSaida));

            List<ViaturaChecklist> resultado = checklistService.listarTodos();

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("Deve listar checklists por viatura")
        void deveListarPorViatura() {
            when(checklistRepository.findByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Arrays.asList(checklistRetorno, checklistSaida));

            List<ViaturaChecklist> resultado = checklistService.listarPorViatura(1L);

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("Deve listar checklists por responsavel")
        void deveListarPorResponsavel() {
            when(checklistRepository.findByResponsavelIdOrderByDataHoraDesc(1L))
                .thenReturn(Arrays.asList(checklistSaida));

            List<ViaturaChecklist> resultado = checklistService.listarPorResponsavel(1L);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar checklists de hoje")
        void deveListarHoje() {
            when(checklistRepository.findByDataHoraBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(checklistSaida, checklistRetorno));

            List<ViaturaChecklist> resultado = checklistService.listarHoje();

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("Deve listar checklists com problemas")
        void deveListarComProblemas() {
            checklistSaida.setPneus(StatusItem.PROBLEMA);
            when(checklistRepository.findComProblemas())
                .thenReturn(Arrays.asList(checklistSaida));

            List<ViaturaChecklist> resultado = checklistService.listarComProblemas();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar checklists por periodo")
        void deveListarPorPeriodo() {
            LocalDate inicio = LocalDate.now().minusDays(7);
            LocalDate fim = LocalDate.now();

            when(checklistRepository.findByPeriodo(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(checklistSaida, checklistRetorno));

            List<ViaturaChecklist> resultado = checklistService.listarPorPeriodo(inicio, fim);

            assertEquals(2, resultado.size());
        }
    }

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar checklist por ID")
        void deveBuscarPorId() {
            when(checklistRepository.findById(1L)).thenReturn(Optional.of(checklistSaida));

            Optional<ViaturaChecklist> resultado = checklistService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(TipoChecklist.SAIDA, resultado.get().getTipo());
        }

        @Test
        @DisplayName("Deve buscar ultimo checklist por viatura")
        void deveBuscarUltimoPorViatura() {
            when(checklistRepository.findFirstByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Optional.of(checklistRetorno));

            Optional<ViaturaChecklist> resultado = checklistService.buscarUltimoPorViatura(1L);

            assertTrue(resultado.isPresent());
            assertEquals(TipoChecklist.RETORNO, resultado.get().getTipo());
        }

        @Test
        @DisplayName("Deve buscar ultima saida por viatura")
        void deveBuscarUltimaSaida() {
            when(checklistRepository.findFirstByViaturaIdAndTipoOrderByDataHoraDesc(1L, TipoChecklist.SAIDA))
                .thenReturn(Optional.of(checklistSaida));

            Optional<ViaturaChecklist> resultado = checklistService.buscarUltimaSaida(1L);

            assertTrue(resultado.isPresent());
            assertEquals(TipoChecklist.SAIDA, resultado.get().getTipo());
        }
    }

    @Nested
    @DisplayName("Testes de Salvamento")
    class SalvamentoTests {

        @Test
        @DisplayName("Deve salvar checklist e atualizar KM da viatura")
        void deveSalvarEAtualizarKm() {
            checklistSaida.setKmRegistrado(51000);
            when(checklistRepository.save(any(ViaturaChecklist.class))).thenReturn(checklistSaida);
            when(viaturaRepository.save(any(Viatura.class))).thenReturn(viatura);

            ViaturaChecklist resultado = checklistService.salvar(checklistSaida);

            assertNotNull(resultado);
            assertEquals(51000, viatura.getKmAtual());
            verify(viaturaRepository).save(viatura);
        }

        @Test
        @DisplayName("Nao deve atualizar KM se menor que atual")
        void naoDeveAtualizarKmSeMenor() {
            checklistSaida.setKmRegistrado(49000); // menor que o atual (50000)
            when(checklistRepository.save(any(ViaturaChecklist.class))).thenReturn(checklistSaida);

            checklistService.salvar(checklistSaida);

            verify(viaturaRepository, never()).save(any(Viatura.class));
        }

        @Test
        @DisplayName("Deve excluir checklist")
        void deveExcluirChecklist() {
            doNothing().when(checklistRepository).deleteById(1L);

            checklistService.excluir(1L);

            verify(checklistRepository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve retornar estatisticas de hoje")
        void deveRetornarEstatisticasHoje() {
            when(checklistRepository.countByDataHoraBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(10L);
            when(checklistRepository.countProblemasByDataHoraBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(2L);
            when(checklistRepository.findByDataHoraBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(checklistSaida, checklistRetorno));

            Map<String, Object> resultado = checklistService.getEstatisticasHoje();

            assertEquals(10L, resultado.get("total"));
            assertEquals(2L, resultado.get("problemas"));
            assertEquals(1L, resultado.get("saidas"));
            assertEquals(1L, resultado.get("retornos"));
        }
    }

    @Nested
    @DisplayName("Testes de Saida Pendente")
    class SaidaPendenteTests {

        @Test
        @DisplayName("Deve verificar se tem saida pendente")
        void deveVerificarSaidaPendente() {
            when(checklistRepository.findFirstByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Optional.of(checklistSaida));

            assertTrue(checklistService.temSaidaPendente(1L));
        }

        @Test
        @DisplayName("Deve retornar false quando ultimo e retorno")
        void deveRetornarFalseQuandoUltimoERetorno() {
            when(checklistRepository.findFirstByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Optional.of(checklistRetorno));

            assertFalse(checklistService.temSaidaPendente(1L));
        }

        @Test
        @DisplayName("Deve sugerir RETORNO quando tem saida pendente")
        void deveSugerirRetorno() {
            when(checklistRepository.findFirstByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Optional.of(checklistSaida));

            assertEquals(TipoChecklist.RETORNO, checklistService.sugerirTipo(1L));
        }

        @Test
        @DisplayName("Deve sugerir SAIDA quando nao tem pendente")
        void deveSugerirSaida() {
            when(checklistRepository.findFirstByViaturaIdOrderByDataHoraDesc(1L))
                .thenReturn(Optional.of(checklistRetorno));

            assertEquals(TipoChecklist.SAIDA, checklistService.sugerirTipo(1L));
        }
    }
}
