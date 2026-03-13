package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.frota.controller.ViaturaController;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.model.ViaturaEquipamento;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.service.LoginRateLimitingService;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.modules.frota.service.ViaturaEquipamentoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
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

@WebMvcTest(ViaturaController.class)
@DisplayName("Testes do ViaturaController")
class ViaturaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ViaturaService viaturaService;

    @MockBean
    private AbastecimentoService abastecimentoService;

    @MockBean
    private ManutencaoService manutencaoService;

    @MockBean
    private ViaturaEquipamentoService equipamentoService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Viatura viatura;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");
        viatura.setModelo("Hilux");
        viatura.setAnoFabricacao(2023);
        viatura.setStatus(StatusViatura.OPERACIONAL);
        viatura.setAtivo(true);
        viatura.setKmAtual(50000);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        private Map<String, Object> estatisticas;

        @BeforeEach
        void setUpListagem() {
            estatisticas = new HashMap<>();
            estatisticas.put("totalAtivas", 10L);
            estatisticas.put("totalInativas", 1L);
            estatisticas.put("operacionais", 8L);
            estatisticas.put("emManutencao", 2L);
            estatisticas.put("aguardandoPeca", 0L);
            estatisticas.put("reserva", 0L);
            estatisticas.put("baixadas", 1L);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf - implementar em teste de integracao")
        @DisplayName("Deve listar todas as viaturas")
        void deveListarTodasViaturas() throws Exception {
            when(viaturaService.listarTodas()).thenReturn(Arrays.asList(viatura));
            when(viaturaService.getStatusDisponiveis()).thenReturn(StatusViatura.values());
            when(viaturaService.getKmRodadosMes()).thenReturn(new HashMap<>());
            when(viaturaService.getManutencoesPorViatura()).thenReturn(new HashMap<>());
            when(viaturaService.getAbastecimentosPorViaturaMes()).thenReturn(new HashMap<>());
            when(viaturaService.getAlertas()).thenReturn(new HashMap<>());
            when(viaturaService.getEstatisticas()).thenReturn(estatisticas);
            when(viaturaService.listarComAlertas()).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/cadastros/viaturas"))
                .andExpect(status().isOk())
                .andExpect(view().name("cadastros/viaturas/lista"))
                .andExpect(model().attributeExists("viaturas"))
                .andExpect(model().attributeExists("statusDisponiveis"))
                .andExpect(model().attributeExists("estatisticas"));

            verify(viaturaService).listarTodas();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf - implementar em teste de integracao")
        @DisplayName("Deve listar viaturas com filtro de status")
        void deveListarViaturasComFiltroStatus() throws Exception {
            when(viaturaService.listarComFiltros(eq(StatusViatura.OPERACIONAL), isNull(), isNull()))
                .thenReturn(Arrays.asList(viatura));
            when(viaturaService.getStatusDisponiveis()).thenReturn(StatusViatura.values());
            when(viaturaService.getKmRodadosMes()).thenReturn(new HashMap<>());
            when(viaturaService.getManutencoesPorViatura()).thenReturn(new HashMap<>());
            when(viaturaService.getAbastecimentosPorViaturaMes()).thenReturn(new HashMap<>());
            when(viaturaService.getAlertas()).thenReturn(new HashMap<>());
            when(viaturaService.getEstatisticas()).thenReturn(estatisticas);
            when(viaturaService.listarComAlertas()).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/cadastros/viaturas")
                    .param("status", "OPERACIONAL"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("statusSelecionado", StatusViatura.OPERACIONAL));

            verify(viaturaService).listarComFiltros(StatusViatura.OPERACIONAL, null, null);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf - implementar em teste de integracao")
        @DisplayName("Deve listar viaturas com busca por texto")
        void deveListarViaturasComBusca() throws Exception {
            when(viaturaService.listarComFiltros(isNull(), isNull(), eq("GCM")))
                .thenReturn(Arrays.asList(viatura));
            when(viaturaService.getStatusDisponiveis()).thenReturn(StatusViatura.values());
            when(viaturaService.getKmRodadosMes()).thenReturn(new HashMap<>());
            when(viaturaService.getManutencoesPorViatura()).thenReturn(new HashMap<>());
            when(viaturaService.getAbastecimentosPorViaturaMes()).thenReturn(new HashMap<>());
            when(viaturaService.getAlertas()).thenReturn(new HashMap<>());
            when(viaturaService.getEstatisticas()).thenReturn(estatisticas);
            when(viaturaService.listarComAlertas()).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/cadastros/viaturas")
                    .param("busca", "GCM"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("buscaAtual", "GCM"));

            verify(viaturaService).listarComFiltros(null, null, "GCM");
        }
    }

    @Nested
    @DisplayName("Testes de Formulario")
    class FormularioTests {

        @Test
        @WithMockUser
        @DisplayName("Deve exibir formulario de nova viatura")
        void deveExibirFormularioNovo() throws Exception {
            when(viaturaService.getStatusDisponiveis()).thenReturn(StatusViatura.values());

            mockMvc.perform(get("/cadastros/viaturas/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("cadastros/viaturas/form"))
                .andExpect(model().attributeExists("viatura"))
                .andExpect(model().attributeExists("statusDisponiveis"));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve exibir formulario de edicao")
        void deveExibirFormularioEdicao() throws Exception {
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(viaturaService.getStatusDisponiveis()).thenReturn(StatusViatura.values());

            mockMvc.perform(get("/cadastros/viaturas/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("cadastros/viaturas/form"))
                .andExpect(model().attributeExists("viatura"));

            verify(viaturaService).buscarPorId(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Visualizacao")
    class VisualizacaoTests {

        @Test
        @WithMockUser
        @DisplayName("Deve exibir detalhes da viatura")
        void deveExibirDetalhesViatura() throws Exception {
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(abastecimentoService.listarPorViatura(1L)).thenReturn(new ArrayList<>());
            when(manutencaoService.listarPorViatura(1L)).thenReturn(new ArrayList<>());
            when(equipamentoService.listarPorViatura(1L)).thenReturn(new ArrayList<>());
            when(abastecimentoService.calcularConsumoMedio(1L)).thenReturn(new BigDecimal("8.5"));
            when(viaturaService.getKmRodadosMes()).thenReturn(Map.of(1L, 1500L));

            mockMvc.perform(get("/cadastros/viaturas/ver/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("cadastros/viaturas/ver"))
                .andExpect(model().attributeExists("viatura"))
                .andExpect(model().attributeExists("abastecimentos"))
                .andExpect(model().attributeExists("manutencoes"))
                .andExpect(model().attributeExists("equipamentos"))
                .andExpect(model().attributeExists("consumoMedio"));

            verify(viaturaService).buscarPorId(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Salvamento")
    class SalvamentoTests {

        @Test
        @WithMockUser
        @DisplayName("Deve salvar nova viatura")
        void deveSalvarNovaViatura() throws Exception {
            when(viaturaService.salvar(any(Viatura.class))).thenReturn(viatura);

            mockMvc.perform(post("/cadastros/viaturas/salvar")
                    .with(csrf())
                    .param("prefixo", "GCM-01")
                    .param("placa", "ABC-1234")
                    .param("modelo", "Hilux")
                    .param("ano", "2023")
                    .param("kmAtual", "50000")
                    .param("status", "OPERACIONAL"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cadastros/viaturas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(viaturaService).salvar(any(Viatura.class));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve salvar viatura com datas opcionais")
        void deveSalvarViaturaComDatas() throws Exception {
            when(viaturaService.salvar(any(Viatura.class))).thenReturn(viatura);

            mockMvc.perform(post("/cadastros/viaturas/salvar")
                    .with(csrf())
                    .param("prefixo", "GCM-01")
                    .param("placa", "ABC-1234")
                    .param("modelo", "Hilux")
                    .param("status", "OPERACIONAL")
                    .param("dataAquisicao", "2023-01-15")
                    .param("vencimentoLicenciamento", "2024-12-31")
                    .param("vencimentoSeguro", "2024-06-30"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cadastros/viaturas"));

            verify(viaturaService).salvar(any(Viatura.class));
        }
    }

    @Nested
    @DisplayName("Testes de Acoes")
    class AcoesTests {

        @Test
        @WithMockUser
        @DisplayName("Deve alterar status da viatura")
        void deveAlterarStatus() throws Exception {
            doNothing().when(viaturaService).alterarStatus(1L, StatusViatura.EM_MANUTENCAO);

            mockMvc.perform(get("/cadastros/viaturas/status/1")
                    .param("status", "EM_MANUTENCAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cadastros/viaturas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(viaturaService).alterarStatus(1L, StatusViatura.EM_MANUTENCAO);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve desativar viatura")
        void deveDesativarViatura() throws Exception {
            doNothing().when(viaturaService).desativar(1L);

            mockMvc.perform(post("/cadastros/viaturas/desativar/1")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cadastros/viaturas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(viaturaService).desativar(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve ativar viatura")
        void deveAtivarViatura() throws Exception {
            doNothing().when(viaturaService).ativar(1L);

            mockMvc.perform(post("/cadastros/viaturas/ativar/1")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cadastros/viaturas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(viaturaService).ativar(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve atualizar KM da viatura")
        void deveAtualizarKm() throws Exception {
            doNothing().when(viaturaService).atualizarKm(1L, 55000);

            mockMvc.perform(post("/cadastros/viaturas/atualizar-km/1")
                    .with(csrf())
                    .param("km", "55000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cadastros/viaturas/ver/1"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(viaturaService).atualizarKm(1L, 55000);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve registrar troca de oleo")
        void deveRegistrarTrocaOleo() throws Exception {
            doNothing().when(viaturaService).registrarTrocaOleo(1L, 50000, 5000);

            mockMvc.perform(post("/cadastros/viaturas/troca-oleo/1")
                    .with(csrf())
                    .param("kmAtual", "50000")
                    .param("intervaloKm", "5000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cadastros/viaturas/ver/1"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(viaturaService).registrarTrocaOleo(1L, 50000, 5000);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve registrar revisao")
        void deveRegistrarRevisao() throws Exception {
            doNothing().when(viaturaService).registrarRevisao(eq(1L), eq(50000), any(), any());

            mockMvc.perform(post("/cadastros/viaturas/revisao/1")
                    .with(csrf())
                    .param("kmAtual", "50000")
                    .param("proximaData", "2024-12-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cadastros/viaturas/ver/1"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(viaturaService).registrarRevisao(eq(1L), eq(50000), any(), any());
        }
    }

    @Nested
    @DisplayName("Testes de Alertas")
    class AlertasTests {

        @Test
        @WithMockUser
        @DisplayName("Deve exibir pagina de alertas")
        void deveExibirPaginaAlertas() throws Exception {
            when(viaturaService.listarComLicenciamentoVencendo()).thenReturn(new ArrayList<>());
            when(viaturaService.listarComSeguroVencendo()).thenReturn(new ArrayList<>());
            when(viaturaService.listarPrecisandoTrocaOleo()).thenReturn(new ArrayList<>());
            when(viaturaService.listarPrecisandoRevisao()).thenReturn(new ArrayList<>());
            when(viaturaService.listarComRevisaoProxima()).thenReturn(new ArrayList<>());
            when(equipamentoService.listarComProblemas()).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/cadastros/viaturas/alertas"))
                .andExpect(status().isOk())
                .andExpect(view().name("cadastros/viaturas/alertas"))
                .andExpect(model().attributeExists("licenciamentoVencendo"))
                .andExpect(model().attributeExists("seguroVencendo"))
                .andExpect(model().attributeExists("precisandoTrocaOleo"))
                .andExpect(model().attributeExists("precisandoRevisao"));
        }
    }
}
