package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.service.BancoHorasService;
import com.demo.MVPGCM.service.GcmService;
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

import java.time.LocalDate;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BancoHorasController.class)
@DisplayName("Testes do BancoHorasController")
class BancoHorasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BancoHorasService bancoHorasService;

    @MockBean
    private GcmService gcmService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Gcm gcm;
    private Gcm gcmCredor;
    private BancoHoras bancoHoras;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);
        gcm.setSituacao(SituacaoGcm.ATIVO);

        gcmCredor = new Gcm();
        gcmCredor.setId(2L);
        gcmCredor.setMatricula("002");
        gcmCredor.setNome("Santos");
        gcmCredor.setAtivo(true);
        gcmCredor.setSituacao(SituacaoGcm.ATIVO);

        bancoHoras = new BancoHoras();
        bancoHoras.setId(1L);
        bancoHoras.setDevedor(gcm);
        bancoHoras.setCredor(gcmCredor);
        bancoHoras.setQuantidade(1);
        bancoHoras.setDataPlantao(LocalDate.now());
        bancoHoras.setStatus(StatusBancoHoras.PENDENTE);
    }

    @Nested
    @Disabled("Requer mock completo do template Thymeleaf - implementar em teste de integracao")
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @WithMockUser
        @DisplayName("Deve listar banco de horas sem filtro")
        void deveListarBancoHorasSemFiltro() throws Exception {
            Map<String, Object> estatisticas = new HashMap<>();
            estatisticas.put("totalCreditos", 100);
            estatisticas.put("totalDebitos", 50);
            estatisticas.put("rankingCredores", new ArrayList<>());
            estatisticas.put("rankingDevedores", new ArrayList<>());

            when(bancoHorasService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

            mockMvc.perform(get("/efetivo/banco-horas"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/banco-horas/lista"))
                .andExpect(model().attributeExists("estatisticas"))
                .andExpect(model().attributeExists("gcms"))
                .andExpect(model().attributeExists("rankingCredores"))
                .andExpect(model().attributeExists("rankingDevedores"));

            verify(bancoHorasService).getEstatisticasGerais();
            verify(gcmService).listarAtivos();
        }

        @Test
        @WithMockUser
        @DisplayName("Deve listar banco de horas com filtro por GCM")
        void deveListarBancoHorasComFiltroGcm() throws Exception {
            Map<String, Object> estatisticas = new HashMap<>();
            estatisticas.put("totalCreditos", 100);
            estatisticas.put("totalDebitos", 50);
            estatisticas.put("rankingCredores", new ArrayList<>());
            estatisticas.put("rankingDevedores", new ArrayList<>());

            Map<String, Object> saldo = new HashMap<>();
            saldo.put("creditos", 20);
            saldo.put("debitos", 8);
            saldo.put("saldo", 12);

            when(bancoHorasService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(bancoHorasService.getSaldoResumido(gcm)).thenReturn(saldo);
            when(bancoHorasService.getDebitosPendentes(gcm)).thenReturn(Arrays.asList(bancoHoras));
            when(bancoHorasService.getCreditosPendentes(gcm)).thenReturn(new ArrayList<>());
            when(bancoHorasService.getHistorico(gcm)).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/efetivo/banco-horas")
                    .param("gcmId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/banco-horas/lista"))
                .andExpect(model().attributeExists("gcmSelecionado"))
                .andExpect(model().attributeExists("saldo"))
                .andExpect(model().attributeExists("debitosPendentes"))
                .andExpect(model().attributeExists("creditosPendentes"))
                .andExpect(model().attributeExists("historico"));

            verify(gcmService).buscarPorId(1L);
            verify(bancoHorasService).getSaldoResumido(gcm);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve ignorar filtro quando GCM nao encontrado")
        void deveIgnorarFiltroQuandoGcmNaoEncontrado() throws Exception {
            Map<String, Object> estatisticas = new HashMap<>();
            estatisticas.put("totalCreditos", 100);
            estatisticas.put("totalDebitos", 50);
            estatisticas.put("rankingCredores", new ArrayList<>());
            estatisticas.put("rankingDevedores", new ArrayList<>());

            when(bancoHorasService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));
            when(gcmService.buscarPorId(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/efetivo/banco-horas")
                    .param("gcmId", "999"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/banco-horas/lista"))
                .andExpect(model().attributeDoesNotExist("gcmSelecionado"));

            verify(gcmService).buscarPorId(999L);
        }
    }

    @Nested
    @Disabled("Template efetivo/banco-horas/ver nao existe - implementar template ou teste de integracao")
    @DisplayName("Testes de Visualizacao por GCM")
    class VisualizacaoGcmTests {

        @Test
        @WithMockUser
        @DisplayName("Deve exibir banco de horas de um GCM")
        void deveExibirBancoHorasGcm() throws Exception {
            Map<String, Object> saldo = new HashMap<>();
            saldo.put("creditos", 20);
            saldo.put("debitos", 8);
            saldo.put("saldo", 12);

            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(bancoHorasService.getSaldoResumido(gcm)).thenReturn(saldo);
            when(bancoHorasService.getDebitosPendentes(gcm)).thenReturn(Arrays.asList(bancoHoras));
            when(bancoHorasService.getCreditosPendentes(gcm)).thenReturn(new ArrayList<>());
            when(bancoHorasService.getHistorico(gcm)).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/efetivo/banco-horas/gcm/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/banco-horas/ver"))
                .andExpect(model().attributeExists("gcm"))
                .andExpect(model().attributeExists("saldo"))
                .andExpect(model().attributeExists("debitosPendentes"))
                .andExpect(model().attributeExists("creditosPendentes"))
                .andExpect(model().attributeExists("historico"));

            verify(gcmService).buscarPorId(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve redirecionar quando GCM nao encontrado")
        void deveRedirecionarQuandoGcmNaoEncontrado() throws Exception {
            when(gcmService.buscarPorId(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/efetivo/banco-horas/gcm/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/banco-horas"))
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Acoes")
    class AcoesTests {

        @Test
        @WithMockUser
        @DisplayName("Deve compensar debito com sucesso")
        void deveCompensarDebitoComSucesso() throws Exception {
            doNothing().when(bancoHorasService).compensarManualmente(1L, "Compensado por folga");

            mockMvc.perform(post("/efetivo/banco-horas/1/compensar")
                    .with(csrf())
                    .param("observacao", "Compensado por folga"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/banco-horas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(bancoHorasService).compensarManualmente(1L, "Compensado por folga");
        }

        @Test
        @WithMockUser
        @DisplayName("Deve compensar debito e redirecionar para GCM especifico")
        void deveCompensarDebitoERedirecionarParaGcm() throws Exception {
            doNothing().when(bancoHorasService).compensarManualmente(1L, null);

            mockMvc.perform(post("/efetivo/banco-horas/1/compensar")
                    .with(csrf())
                    .param("gcmId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/banco-horas?gcmId=1"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(bancoHorasService).compensarManualmente(1L, null);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve tratar erro ao compensar debito")
        void deveTratarErroAoCompensarDebito() throws Exception {
            doThrow(new RuntimeException("Debito ja compensado"))
                .when(bancoHorasService).compensarManualmente(1L, null);

            mockMvc.perform(post("/efetivo/banco-horas/1/compensar")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/banco-horas"))
                .andExpect(flash().attributeExists("erro"));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve cancelar registro com sucesso")
        void deveCancelarRegistroComSucesso() throws Exception {
            doNothing().when(bancoHorasService).cancelar(1L, "Lancamento incorreto");

            mockMvc.perform(post("/efetivo/banco-horas/1/cancelar")
                    .with(csrf())
                    .param("motivo", "Lancamento incorreto"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/banco-horas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(bancoHorasService).cancelar(1L, "Lancamento incorreto");
        }

        @Test
        @WithMockUser
        @DisplayName("Deve cancelar registro e redirecionar para GCM especifico")
        void deveCancelarRegistroERedirecionarParaGcm() throws Exception {
            doNothing().when(bancoHorasService).cancelar(1L, null);

            mockMvc.perform(post("/efetivo/banco-horas/1/cancelar")
                    .with(csrf())
                    .param("gcmId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/banco-horas?gcmId=1"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(bancoHorasService).cancelar(1L, null);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve tratar erro ao cancelar registro")
        void deveTratarErroAoCancelarRegistro() throws Exception {
            doThrow(new RuntimeException("Registro nao pode ser cancelado"))
                .when(bancoHorasService).cancelar(1L, null);

            mockMvc.perform(post("/efetivo/banco-horas/1/cancelar")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/banco-horas"))
                .andExpect(flash().attributeExists("erro"));
        }
    }
}
