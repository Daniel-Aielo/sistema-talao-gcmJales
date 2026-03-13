package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.armamento.controller.CautelaArmaController;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.StatusCautela;
import com.demo.MVPGCM.modules.armamento.model.StatusArma;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.armamento.model.CautelaArma;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.armamento.model.Municao;

import com.demo.MVPGCM.modules.armamento.dto.ArmaResumoDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaDetalheDTO;
import com.demo.MVPGCM.modules.armamento.dto.CautelaResumoDTO;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.armamento.service.ArmaService;
import com.demo.MVPGCM.modules.armamento.service.CautelaArmaService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.armamento.service.MunicaoService;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.service.LoginRateLimitingService;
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

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CautelaArmaController.class)
@DisplayName("Testes do CautelaArmaController")
class CautelaArmaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CautelaArmaService cautelaService;

    @MockBean
    private ArmaService armaService;

    @MockBean
    private MunicaoService municaoService;

    @MockBean
    private GcmService gcmService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Arma arma;
    private Gcm gcm;
    private Usuario usuario;
    private CautelaArma cautela;
    private ArmaResumoDTO armaDTO;
    private CautelaResumoDTO cautelaDTO;

    @BeforeEach
    void setUp() {
        arma = new Arma();
        arma.setId(1L);
        arma.setNumeroSerie("ABC123456");
        arma.setModelo("Glock 19");
        arma.setCalibre(CalibreArma.CALIBRE_9MM);
        arma.setStatus(StatusArma.OPERACIONAL);

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setNome("Joao Silva");
        gcm.setMatricula("12345");

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("admin");
        usuario.setNome("Administrador");

        cautela = new CautelaArma();
        cautela.setId(1L);
        cautela.setArma(arma);
        cautela.setGcm(gcm);
        cautela.setDataSaida(LocalDateTime.now());
        cautela.setStatus(StatusCautela.ATIVA);
        cautela.setCodigoConfirmacao("ABC123");
        cautela.setMotivo("Patrulhamento");

        // DTOs
        armaDTO = ArmaResumoDTO.builder()
            .id(1L)
            .modelo("Glock 19")
            .numeroSerie("ABC123456")
            .calibre(CalibreArma.CALIBRE_9MM)
            .status(StatusArma.OPERACIONAL)
            .disponivelCautela(true)
            .build();

        cautelaDTO = CautelaResumoDTO.builder()
            .id(1L)
            .armaId(1L)
            .armaModelo("Glock 19")
            .armaNumeroSerie("ABC123456")
            .gcmId(1L)
            .gcmNome("Joao Silva")
            .status(StatusCautela.ATIVA)
            .codigoConfirmacao("ABC123")
            .ativa(true)
            .build();
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar todas as cautelas")
        void deveListarTodasCautelas() throws Exception {
            when(cautelaService.listarTodas()).thenReturn(Arrays.asList(cautelaDTO));
            when(cautelaService.getStatusDisponiveis()).thenReturn(StatusCautela.values());
            when(cautelaService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/cautelas"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/lista"))
                .andExpect(model().attributeExists("cautelas"))
                .andExpect(model().attributeExists("statusDisponiveis"))
                .andExpect(model().attributeExists("estatisticas"));

            verify(cautelaService).listarTodas();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar cautelas com filtro de status")
        void deveListarCautelasComFiltro() throws Exception {
            when(cautelaService.listarComFiltros(eq(StatusCautela.ATIVA), isNull(), isNull()))
                .thenReturn(Arrays.asList(cautelaDTO));
            when(cautelaService.getStatusDisponiveis()).thenReturn(StatusCautela.values());
            when(cautelaService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/cautelas")
                    .param("status", "ATIVA"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("statusSelecionado", StatusCautela.ATIVA));

            verify(cautelaService).listarComFiltros(StatusCautela.ATIVA, null, null);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar cautelas ativas")
        void deveListarCautelasAtivas() throws Exception {
            when(cautelaService.listarAtivas()).thenReturn(Arrays.asList(cautelaDTO));
            when(cautelaService.listarAtrasadas()).thenReturn(new ArrayList<>());
            when(cautelaService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/cautelas/ativas"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/ativas"))
                .andExpect(model().attributeExists("cautelas"))
                .andExpect(model().attributeExists("cautelasAtrasadas"));

            verify(cautelaService).listarAtivas();
        }
    }

    @Nested
    @DisplayName("Testes de Formulario")
    class FormularioTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir formulario de nova cautela")
        void deveExibirFormularioNovaCautela() throws Exception {
            when(armaService.listarDisponiveis()).thenReturn(Arrays.asList(armaDTO));
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));
            when(municaoService.listarLotes()).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/armamento/cautelas/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/form"))
                .andExpect(model().attributeExists("armasDisponiveis"))
                .andExpect(model().attributeExists("gcms"))
                .andExpect(model().attributeExists("lotesMunicao"));

            verify(armaService).listarDisponiveis();
            verify(gcmService).listarAtivos();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir detalhes da cautela")
        void deveExibirDetalhesCautela() throws Exception {
            CautelaDetalheDTO dto = new CautelaDetalheDTO();
            dto.setId(1L);
            dto.setArmaNumeroSerie("ABC123456");
            dto.setGcmNome("Joao Silva");

            when(cautelaService.buscarDetalhePorId(1L)).thenReturn(dto);

            mockMvc.perform(get("/armamento/cautelas/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/ver"))
                .andExpect(model().attributeExists("cautela"));

            verify(cautelaService).buscarDetalhePorId(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Registro de Cautela")
    class RegistroTests {

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve registrar nova cautela")
        void deveRegistrarNovaCautela() throws Exception {
            when(armaService.buscarPorIdOuErro(1L)).thenReturn(arma);
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(usuario));
            when(cautelaService.registrarCautela(any(CautelaArma.class), anyInt(), anyLong(), any(Usuario.class))).thenReturn(cautela);

            mockMvc.perform(post("/armamento/cautelas/registrar")
                    .with(csrf())
                    .param("armaId", "1")
                    .param("gcmId", "1")
                    .param("motivo", "Patrulhamento")
                    .param("qtdMunicao", "15")
                    .param("loteMunicaoId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/cautelas/ativas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(cautelaService).registrarCautela(any(CautelaArma.class), eq(15), eq(1L), eq(usuario));
        }

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve registrar cautela sem municao")
        void deveRegistrarCautelaSemMunicao() throws Exception {
            when(armaService.buscarPorIdOuErro(1L)).thenReturn(arma);
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(usuario));
            when(cautelaService.registrarCautela(any(CautelaArma.class), isNull(), isNull(), any(Usuario.class))).thenReturn(cautela);

            mockMvc.perform(post("/armamento/cautelas/registrar")
                    .with(csrf())
                    .param("armaId", "1")
                    .param("gcmId", "1")
                    .param("motivo", "Patrulhamento"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/cautelas/ativas"));

            verify(cautelaService).registrarCautela(any(CautelaArma.class), isNull(), isNull(), eq(usuario));
        }

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve tratar erro ao registrar cautela")
        void deveTratarErroAoRegistrarCautela() throws Exception {
            when(armaService.buscarPorIdOuErro(1L)).thenThrow(new RuntimeException("Arma nao encontrada"));

            mockMvc.perform(post("/armamento/cautelas/registrar")
                    .with(csrf())
                    .param("armaId", "1")
                    .param("gcmId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Devolucao")
    class DevolucaoTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir formulario de devolucao")
        void deveExibirFormularioDevolucao() throws Exception {
            when(cautelaService.buscarPorIdOuErro(1L)).thenReturn(cautela);

            mockMvc.perform(get("/armamento/cautelas/devolucao/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/devolucao"))
                .andExpect(model().attributeExists("cautela"));

            verify(cautelaService).buscarPorIdOuErro(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve redirecionar se cautela nao esta ativa")
        void deveRedirecionarSeCautelaNaoAtiva() throws Exception {
            cautela.setStatus(StatusCautela.DEVOLVIDA);
            when(cautelaService.buscarPorIdOuErro(1L)).thenReturn(cautela);

            mockMvc.perform(get("/armamento/cautelas/devolucao/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/cautelas"));
        }

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve registrar devolucao")
        void deveRegistrarDevolucao() throws Exception {
            when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(usuario));
            when(cautelaService.registrarDevolucao(eq(1L), eq(10), anyString(), eq(usuario))).thenReturn(cautela);

            mockMvc.perform(post("/armamento/cautelas/devolucao/1")
                    .with(csrf())
                    .param("municaoDevolvida", "10")
                    .param("observacoes", "Devolucao normal"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/cautelas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(cautelaService).registrarDevolucao(eq(1L), eq(10), eq("Devolucao normal"), eq(usuario));
        }

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve tratar erro ao registrar devolucao")
        void deveTratarErroAoRegistrarDevolucao() throws Exception {
            when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(usuario));
            when(cautelaService.registrarDevolucao(anyLong(), anyInt(), anyString(), any(Usuario.class)))
                .thenThrow(new RuntimeException("Erro na devolucao"));

            mockMvc.perform(post("/armamento/cautelas/devolucao/1")
                    .with(csrf())
                    .param("municaoDevolvida", "10")
                    .param("observacoes", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Confirmacao e Cancelamento")
    class ConfirmacaoCancelamentoTests {

        @Test
        @WithMockUser
        @DisplayName("Deve confirmar cautela")
        void deveConfirmarCautela() throws Exception {
            doNothing().when(cautelaService).confirmarCautelaGcm(1L, "ABC123");

            mockMvc.perform(post("/armamento/cautelas/confirmar/1")
                    .with(csrf())
                    .param("codigoConfirmacao", "ABC123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.mensagem").value("Cautela confirmada!"));

            verify(cautelaService).confirmarCautelaGcm(1L, "ABC123");
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar erro ao confirmar com codigo invalido")
        void deveRetornarErroAoConfirmarComCodigoInvalido() throws Exception {
            doThrow(new RuntimeException("Codigo invalido")).when(cautelaService).confirmarCautelaGcm(1L, "WRONG");

            mockMvc.perform(post("/armamento/cautelas/confirmar/1")
                    .with(csrf())
                    .param("codigoConfirmacao", "WRONG"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.sucesso").value(false))
                .andExpect(jsonPath("$.mensagem").value("Codigo invalido"));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve cancelar cautela")
        void deveCancelarCautela() throws Exception {
            doNothing().when(cautelaService).cancelarCautela(1L, "Motivo do cancelamento");

            mockMvc.perform(post("/armamento/cautelas/cancelar/1")
                    .with(csrf())
                    .param("motivo", "Motivo do cancelamento"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/cautelas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(cautelaService).cancelarCautela(1L, "Motivo do cancelamento");
        }

        @Test
        @WithMockUser
        @DisplayName("Deve tratar erro ao cancelar cautela")
        void deveTratarErroAoCancelarCautela() throws Exception {
            doThrow(new RuntimeException("Erro ao cancelar")).when(cautelaService).cancelarCautela(anyLong(), anyString());

            mockMvc.perform(post("/armamento/cautelas/cancelar/1")
                    .with(csrf())
                    .param("motivo", "Motivo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Historico")
    class HistoricoTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir historico geral")
        void deveExibirHistoricoGeral() throws Exception {
            when(cautelaService.listarTodas()).thenReturn(Arrays.asList(cautelaDTO));
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

            mockMvc.perform(get("/armamento/cautelas/historico"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/historico"))
                .andExpect(model().attributeExists("cautelas"))
                .andExpect(model().attributeExists("gcms"));

            verify(cautelaService).listarTodas();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir historico por periodo")
        void deveExibirHistoricoPorPeriodo() throws Exception {
            when(cautelaService.listarPorPeriodo(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(cautelaDTO));
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

            mockMvc.perform(get("/armamento/cautelas/historico")
                    .param("dataInicio", "2024-01-01")
                    .param("dataFim", "2024-12-31"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("cautelas"));

            verify(cautelaService).listarPorPeriodo(any(LocalDateTime.class), any(LocalDateTime.class));
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir historico por GCM")
        void deveExibirHistoricoPorGcm() throws Exception {
            when(cautelaService.listarPorGcm(1L)).thenReturn(Arrays.asList(cautelaDTO));
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

            mockMvc.perform(get("/armamento/cautelas/historico")
                    .param("gcmId", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("gcmSelecionado", 1L));

            verify(cautelaService).listarPorGcm(1L);
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir historico especifico de um GCM")
        void deveExibirHistoricoEspecificoGcm() throws Exception {
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(cautelaService.listarPorGcm(1L)).thenReturn(Arrays.asList(cautelaDTO));
            when(cautelaService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/cautelas/gcm/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/gcm-historico"))
                .andExpect(model().attributeExists("gcm"))
                .andExpect(model().attributeExists("cautelas"))
                .andExpect(model().attributeExists("estatisticas"));

            verify(gcmService).buscarPorId(1L);
            verify(cautelaService).listarPorGcm(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Endpoints HTMX")
    class HtmxTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve retornar modal de nova cautela")
        void deveRetornarModalNovaCautela() throws Exception {
            when(armaService.listarDisponiveis()).thenReturn(Arrays.asList(armaDTO));
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));
            when(municaoService.listarLotes()).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/armamento/cautelas/nova/modal"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/fragments/modal-nova"))
                .andExpect(model().attributeExists("armasDisponiveis"))
                .andExpect(model().attributeExists("gcms"));
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve retornar lista parcial de cautelas ativas")
        void deveRetornarListaParcialCautelasAtivas() throws Exception {
            when(cautelaService.listarAtivas()).thenReturn(Arrays.asList(cautelaDTO));

            mockMvc.perform(get("/armamento/cautelas/ativas/partial"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/cautelas/fragments/ativas-partial"))
                .andExpect(model().attributeExists("cautelasAtivas"));

            verify(cautelaService).listarAtivas();
        }
    }
}
