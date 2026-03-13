package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.armamento.controller.ArmamentoController;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.StatusCautela;
import com.demo.MVPGCM.modules.armamento.model.ManutencaoArma;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;

import com.demo.MVPGCM.modules.armamento.dto.ArmaDetalheDTO;
import com.demo.MVPGCM.modules.armamento.dto.ArmaResumoDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaResumoDTO;
import com.demo.MVPGCM.modules.armamento.service.ArmaService;
import com.demo.MVPGCM.modules.armamento.service.CautelaArmaService;
import com.demo.MVPGCM.modules.armamento.service.ManutencaoArmaService;
import com.demo.MVPGCM.modules.armamento.service.MunicaoService;
import com.demo.MVPGCM.service.LoginRateLimitingService;
import com.demo.MVPGCM.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ArmamentoController.class)
@DisplayName("Testes do ArmamentoController")
class ArmamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ArmaService armaService;

    @MockBean
    private MunicaoService municaoService;

    @MockBean
    private CautelaArmaService cautelaService;

    @MockBean
    private ManutencaoArmaService manutencaoService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Arma arma;
    private ManutencaoArma manutencao;
    private ArmaResumoDTO armaDTO;
    private CautelaResumoDTO cautelaDTO;

    @BeforeEach
    void setUp() {
        arma = new Arma();
        arma.setId(1L);
        arma.setNumeroSerie("ABC123456");
        arma.setModelo("Glock 19");
        arma.setFabricante("Glock");
        arma.setCalibre(CalibreArma.CALIBRE_9MM);
        arma.setStatus(StatusArma.OPERACIONAL);
        arma.setAtivo(true);
        arma.setNumeroRegistro("2024.001");
        arma.setDataAquisicao(LocalDate.now().minusYears(1));

        manutencao = new ManutencaoArma();
        manutencao.setId(1L);
        manutencao.setArma(arma);
        manutencao.setTipo("Limpeza");
        manutencao.setDescricao("Limpeza preventiva");
        manutencao.setDataEntrada(LocalDate.now());
        manutencao.setConcluida(false);

        // DTOs
        armaDTO = ArmaResumoDTO.builder()
            .id(1L)
            .modelo("Glock 19")
            .fabricante("Glock")
            .numeroSerie("ABC123456")
            .calibre(CalibreArma.CALIBRE_9MM)
            .status(StatusArma.OPERACIONAL)
            .ativo(true)
            .build();

        cautelaDTO = CautelaResumoDTO.builder()
            .id(1L)
            .armaId(1L)
            .armaModelo("Glock 19")
            .status(StatusCautela.ATIVA)
            .ativa(true)
            .build();
    }

    @Nested
    @DisplayName("Testes do Dashboard")
    class DashboardTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir dashboard de armamento")
        void deveExibirDashboard() throws Exception {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalArmas", 50L);
            stats.put("armasOperacionais", 45L);
            stats.put("armasEmManutencao", 3L);
            stats.put("cautelasAtivas", 10L);

            Map<String, Object> estatisticasMunicao = new HashMap<>();
            estatisticasMunicao.put("saldoTotal", 5000);

            when(armaService.getEstatisticasGestaoArmamento()).thenReturn(stats);
            when(municaoService.getEstatisticas()).thenReturn(estatisticasMunicao);
            when(cautelaService.listarAtivas()).thenReturn(new ArrayList<>());
            when(cautelaService.listarAtrasadas()).thenReturn(new ArrayList<>());
            when(manutencaoService.listarPendentes()).thenReturn(new ArrayList<>());
            when(armaService.getAlertas()).thenReturn(new HashMap<>());
            when(municaoService.getAlertas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/dashboard"))
                .andExpect(model().attributeExists("stats"))
                .andExpect(model().attributeExists("estatisticasMunicao"))
                .andExpect(model().attributeExists("cautelasAtivas"));

            verify(armaService).getEstatisticasGestaoArmamento();
            verify(municaoService).getEstatisticas();
        }
    }

    @Nested
    @DisplayName("Testes de Listagem de Armas")
    class ListagemArmasTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar todas as armas ativas")
        void deveListarArmasAtivas() throws Exception {
            when(armaService.listarAtivas()).thenReturn(Arrays.asList(armaDTO));
            when(armaService.getStatusDisponiveis()).thenReturn(StatusArma.values());
            when(armaService.getCalibresDisponiveis()).thenReturn(CalibreArma.values());
            when(armaService.getEstatisticas()).thenReturn(new HashMap<>());
            when(armaService.getAlertas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/armas"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/armas/lista"))
                .andExpect(model().attributeExists("armas"))
                .andExpect(model().attributeExists("statusDisponiveis"))
                .andExpect(model().attributeExists("calibresDisponiveis"));

            verify(armaService).listarAtivas();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar armas com filtro de status")
        void deveListarArmasComFiltroStatus() throws Exception {
            when(armaService.listarComFiltros(eq(StatusArma.OPERACIONAL), isNull(), isNull(), isNull()))
                .thenReturn(Arrays.asList(armaDTO));
            when(armaService.getStatusDisponiveis()).thenReturn(StatusArma.values());
            when(armaService.getCalibresDisponiveis()).thenReturn(CalibreArma.values());
            when(armaService.getEstatisticas()).thenReturn(new HashMap<>());
            when(armaService.getAlertas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/armas")
                    .param("status", "OPERACIONAL"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("statusSelecionado", StatusArma.OPERACIONAL));

            verify(armaService).listarComFiltros(StatusArma.OPERACIONAL, null, null, null);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar armas com filtro de calibre")
        void deveListarArmasComFiltroCalibre() throws Exception {
            when(armaService.listarComFiltros(isNull(), eq(CalibreArma.CALIBRE_9MM), isNull(), isNull()))
                .thenReturn(Arrays.asList(armaDTO));
            when(armaService.getStatusDisponiveis()).thenReturn(StatusArma.values());
            when(armaService.getCalibresDisponiveis()).thenReturn(CalibreArma.values());
            when(armaService.getEstatisticas()).thenReturn(new HashMap<>());
            when(armaService.getAlertas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/armas")
                    .param("calibre", "CALIBRE_9MM"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("calibreSelecionado", CalibreArma.CALIBRE_9MM));

            verify(armaService).listarComFiltros(null, CalibreArma.CALIBRE_9MM, null, null);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar armas com busca por texto")
        void deveListarArmasComBusca() throws Exception {
            when(armaService.listarComFiltros(isNull(), isNull(), isNull(), eq("Glock")))
                .thenReturn(Arrays.asList(armaDTO));
            when(armaService.getStatusDisponiveis()).thenReturn(StatusArma.values());
            when(armaService.getCalibresDisponiveis()).thenReturn(CalibreArma.values());
            when(armaService.getEstatisticas()).thenReturn(new HashMap<>());
            when(armaService.getAlertas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/armas")
                    .param("busca", "Glock"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("buscaAtual", "Glock"));

            verify(armaService).listarComFiltros(null, null, null, "Glock");
        }
    }

    @Nested
    @DisplayName("Testes de Formulario de Armas")
    class FormularioArmasTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir formulario de nova arma")
        void deveExibirFormularioNovaArma() throws Exception {
            when(armaService.getStatusDisponiveis()).thenReturn(StatusArma.values());
            when(armaService.getCalibresDisponiveis()).thenReturn(CalibreArma.values());

            mockMvc.perform(get("/armamento/armas/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/armas/form"))
                .andExpect(model().attributeExists("arma"))
                .andExpect(model().attributeExists("statusDisponiveis"))
                .andExpect(model().attributeExists("calibresDisponiveis"));
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir formulario de edicao de arma")
        void deveExibirFormularioEdicaoArma() throws Exception {
            when(armaService.buscarPorIdOuErro(1L)).thenReturn(arma);
            when(armaService.getStatusDisponiveis()).thenReturn(StatusArma.values());
            when(armaService.getCalibresDisponiveis()).thenReturn(CalibreArma.values());

            mockMvc.perform(get("/armamento/armas/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/armas/form"))
                .andExpect(model().attributeExists("arma"));

            verify(armaService).buscarPorIdOuErro(1L);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir detalhes da arma")
        void deveExibirDetalhesArma() throws Exception {
            ArmaDetalheDTO dto = new ArmaDetalheDTO();
            dto.setId(1L);
            dto.setNumeroSerie("ABC123456");

            when(armaService.buscarDetalhePorId(1L)).thenReturn(dto);
            when(cautelaService.listarPorArma(1L)).thenReturn(new ArrayList<>());
            when(manutencaoService.listarPorArma(1L)).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/armamento/armas/ver/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/armas/ver"))
                .andExpect(model().attributeExists("arma"))
                .andExpect(model().attributeExists("cautelas"))
                .andExpect(model().attributeExists("manutencoes"));

            verify(armaService).buscarDetalhePorId(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Salvamento de Armas")
    class SalvamentoArmasTests {

        @Test
        @WithMockUser
        @DisplayName("Deve salvar nova arma")
        void deveSalvarNovaArma() throws Exception {
            when(armaService.salvar(any(Arma.class))).thenReturn(arma);

            mockMvc.perform(post("/armamento/armas/salvar")
                    .with(csrf())
                    .param("numeroSerie", "ABC123456")
                    .param("modelo", "Glock 19")
                    .param("marca", "Glock")
                    .param("calibre", "CALIBRE_9MM")
                    .param("status", "OPERACIONAL")
                    .param("ativo", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/armas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(armaService).salvar(any(Arma.class));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve salvar arma com datas")
        void deveSalvarArmaComDatas() throws Exception {
            when(armaService.salvar(any(Arma.class))).thenReturn(arma);

            mockMvc.perform(post("/armamento/armas/salvar")
                    .with(csrf())
                    .param("numeroSerie", "ABC123456")
                    .param("modelo", "Glock 19")
                    .param("calibre", "CALIBRE_9MM")
                    .param("status", "OPERACIONAL")
                    .param("dataAquisicao", "2023-01-15")
                    .param("dataRegistro", "2023-02-01")
                    .param("validadeRegistro", "2028-02-01"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/armas"));

            verify(armaService).salvar(any(Arma.class));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve tratar erro ao salvar arma")
        void deveTratarErroAoSalvarArma() throws Exception {
            when(armaService.salvar(any(Arma.class))).thenThrow(new RuntimeException("Erro de validacao"));

            mockMvc.perform(post("/armamento/armas/salvar")
                    .with(csrf())
                    .param("numeroSerie", "ABC123456")
                    .param("modelo", "Glock 19")
                    .param("calibre", "CALIBRE_9MM")
                    .param("status", "OPERACIONAL"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Acoes com Armas")
    class AcoesArmasTests {

        @Test
        @WithMockUser
        @DisplayName("Deve alterar status da arma")
        void deveAlterarStatusArma() throws Exception {
            doNothing().when(armaService).alterarStatus(1L, StatusArma.MANUTENCAO);

            mockMvc.perform(post("/armamento/armas/status/1")
                    .with(csrf())
                    .param("status", "MANUTENCAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/armas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(armaService).alterarStatus(1L, StatusArma.MANUTENCAO);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve desativar arma")
        void deveDesativarArma() throws Exception {
            doNothing().when(armaService).desativar(1L);

            mockMvc.perform(post("/armamento/armas/desativar/1")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/armas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(armaService).desativar(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve ativar arma")
        void deveAtivarArma() throws Exception {
            doNothing().when(armaService).ativar(1L);

            mockMvc.perform(post("/armamento/armas/ativar/1")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/armas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(armaService).ativar(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar foto da arma")
        void deveRetornarFotoArma() throws Exception {
            Arma armaComFoto = new Arma();
            armaComFoto.setId(1L);
            armaComFoto.setFoto(new byte[]{1, 2, 3});
            armaComFoto.setFotoTipo("image/jpeg");

            when(armaService.buscarPorId(1L)).thenReturn(Optional.of(armaComFoto));

            mockMvc.perform(get("/armamento/armas/foto/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"));

            verify(armaService).buscarPorId(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 404 para foto nao encontrada")
        void deveRetornar404ParaFotoNaoEncontrada() throws Exception {
            when(armaService.buscarPorId(1L)).thenReturn(Optional.of(arma)); // arma sem foto

            mockMvc.perform(get("/armamento/armas/foto/1"))
                .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Testes de Manutencoes")
    class ManutencoesTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar manutencoes de uma arma")
        void deveListarManutencoesArma() throws Exception {
            when(armaService.buscarPorIdOuErro(1L)).thenReturn(arma);
            when(manutencaoService.listarPorArma(1L)).thenReturn(Arrays.asList(manutencao));

            mockMvc.perform(get("/armamento/armas/1/manutencoes"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/armas/manutencoes"))
                .andExpect(model().attributeExists("arma"))
                .andExpect(model().attributeExists("manutencoes"));

            verify(manutencaoService).listarPorArma(1L);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir formulario de nova manutencao")
        void deveExibirFormularioNovaManutencao() throws Exception {
            when(armaService.buscarPorIdOuErro(1L)).thenReturn(arma);

            mockMvc.perform(get("/armamento/armas/1/manutencoes/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/armas/manutencao-form"))
                .andExpect(model().attributeExists("arma"))
                .andExpect(model().attributeExists("manutencao"));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve salvar manutencao")
        void deveSalvarManutencao() throws Exception {
            when(armaService.buscarPorIdOuErro(1L)).thenReturn(arma);
            when(manutencaoService.salvar(any(ManutencaoArma.class), eq(true))).thenReturn(manutencao);

            mockMvc.perform(post("/armamento/armas/1/manutencoes/salvar")
                    .with(csrf())
                    .param("tipo", "Limpeza")
                    .param("descricao", "Limpeza preventiva")
                    .param("dataEntrada", "2024-01-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/armas/1/manutencoes"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(manutencaoService).salvar(any(ManutencaoArma.class), eq(true));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve concluir manutencao")
        void deveConcluirManutencao() throws Exception {
            manutencao.setArma(arma);
            when(manutencaoService.concluir(eq(1L), anyString(), any(BigDecimal.class))).thenReturn(manutencao);

            mockMvc.perform(post("/armamento/manutencoes/1/concluir")
                    .with(csrf())
                    .param("servicoRealizado", "Limpeza realizada")
                    .param("custoFinal", "50.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("mensagem"));

            verify(manutencaoService).concluir(eq(1L), anyString(), any(BigDecimal.class));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve excluir manutencao")
        void deveExcluirManutencao() throws Exception {
            manutencao.setArma(arma);
            when(manutencaoService.buscarPorId(1L)).thenReturn(Optional.of(manutencao));
            doNothing().when(manutencaoService).excluir(1L);

            mockMvc.perform(post("/armamento/manutencoes/1/excluir")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("mensagem"));

            verify(manutencaoService).excluir(1L);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar todas as manutencoes")
        void deveListarTodasManutencoes() throws Exception {
            when(manutencaoService.listarTodas()).thenReturn(Arrays.asList(manutencao));
            when(manutencaoService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/manutencoes"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/manutencoes/lista"))
                .andExpect(model().attributeExists("manutencoes"))
                .andExpect(model().attributeExists("estatisticas"));

            verify(manutencaoService).listarTodas();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar manutencoes em andamento")
        void deveListarManutencoesEmAndamento() throws Exception {
            when(manutencaoService.listarPendentes()).thenReturn(Arrays.asList(manutencao));
            when(manutencaoService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/manutencoes")
                    .param("status", "EM_ANDAMENTO"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("manutencoes"));

            verify(manutencaoService).listarPendentes();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar manutencoes concluidas")
        void deveListarManutencoesConcluidas() throws Exception {
            when(manutencaoService.listarConcluidas()).thenReturn(Arrays.asList(manutencao));
            when(manutencaoService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/manutencoes")
                    .param("status", "CONCLUIDA"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("manutencoes"));

            verify(manutencaoService).listarConcluidas();
        }
    }

    @Nested
    @DisplayName("Testes de Alertas")
    class AlertasTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir pagina de alertas")
        void deveExibirPaginaAlertas() throws Exception {
            when(armaService.getAlertas()).thenReturn(new HashMap<>());
            when(municaoService.getAlertas()).thenReturn(new HashMap<>());
            when(cautelaService.listarAtrasadas()).thenReturn(new ArrayList<>());
            when(manutencaoService.listarAtrasadas()).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/armamento/alertas"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/alertas"))
                .andExpect(model().attributeExists("alertasArmas"))
                .andExpect(model().attributeExists("alertasMunicao"))
                .andExpect(model().attributeExists("cautelasAtrasadas"))
                .andExpect(model().attributeExists("manutencoesAtrasadas"));
        }
    }

    @Nested
    @DisplayName("Testes de Endpoints HTMX")
    class HtmxTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve retornar KPI de cautelas")
        void deveRetornarKpiCautelas() throws Exception {
            Map<String, Object> stats = new HashMap<>();
            stats.put("cautelasAtivas", 5L);
            when(armaService.getEstatisticasGestaoArmamento()).thenReturn(stats);

            mockMvc.perform(get("/armamento/api/kpi/cautelas"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/fragments/kpi-cautelas"))
                .andExpect(model().attributeExists("stats"));

            verify(armaService).getEstatisticasGestaoArmamento();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve retornar KPI de operacionais")
        void deveRetornarKpiOperacionais() throws Exception {
            Map<String, Object> stats = new HashMap<>();
            stats.put("armasOperacionais", 45L);
            when(armaService.getEstatisticasGestaoArmamento()).thenReturn(stats);

            mockMvc.perform(get("/armamento/api/kpi/operacionais"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/fragments/kpi-operacionais"))
                .andExpect(model().attributeExists("stats"));

            verify(armaService).getEstatisticasGestaoArmamento();
        }
    }
}
