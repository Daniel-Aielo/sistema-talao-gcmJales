package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.armamento.model.MovimentacaoMunicao;
import com.demo.MVPGCM.modules.armamento.controller.MunicaoController;
import com.demo.MVPGCM.modules.armamento.model.CalibreArma;
import com.demo.MVPGCM.modules.armamento.model.LoteMunicao;
import com.demo.MVPGCM.modules.armamento.model.Municao;
import com.demo.MVPGCM.modules.armamento.model.TipoMovimentacaoMunicao;
import com.demo.MVPGCM.model.Usuario;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MunicaoController.class)
@DisplayName("Testes do MunicaoController")
class MunicaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MunicaoService municaoService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Municao municao;
    private LoteMunicao lote;
    private MovimentacaoMunicao movimentacao;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        municao = new Municao();
        municao.setId(1L);
        municao.setCalibre(CalibreArma.CALIBRE_9MM);
        municao.setDescricao("Municao 9mm CBC");
        municao.setQuantidadeMinima(100);
        municao.setAtivo(true);

        lote = new LoteMunicao();
        lote.setId(1L);
        lote.setMunicao(municao);
        lote.setNumeroLote("LOT-2024-001");
        lote.setFabricante("CBC");
        lote.setQuantidadeInicial(500);
        lote.setSaldoAtual(450);
        lote.setDataValidade(LocalDate.now().plusYears(2));
        lote.setDataEntrada(LocalDate.now().minusMonths(1));
        lote.setAtivo(true);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("admin");
        usuario.setNome("Administrador");

        movimentacao = new MovimentacaoMunicao();
        movimentacao.setId(1L);
        movimentacao.setLote(lote);
        movimentacao.setTipo(TipoMovimentacaoMunicao.ENTRADA_COMPRA);
        movimentacao.setQuantidade(500);
        movimentacao.setSaldoAnterior(0);
        movimentacao.setSaldoPosterior(500);
        movimentacao.setDataMovimentacao(LocalDateTime.now());
    }

    @Nested
    @DisplayName("Testes de Listagem de Municoes")
    class ListagemMunicoesTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar todas as municoes")
        void deveListarTodasMunicoes() throws Exception {
            Map<CalibreArma, Integer> saldos = new LinkedHashMap<>();
            saldos.put(CalibreArma.CALIBRE_9MM, 1000);
            saldos.put(CalibreArma.CALIBRE_380, 500);

            when(municaoService.listarTodas()).thenReturn(Arrays.asList(municao));
            when(municaoService.getSaldoPorCalibres()).thenReturn(saldos);
            when(municaoService.getEstatisticas()).thenReturn(new HashMap<>());
            when(municaoService.getAlertas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/municoes"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/municoes/lista"))
                .andExpect(model().attributeExists("municoes"))
                .andExpect(model().attributeExists("saldoPorCalibre"))
                .andExpect(model().attributeExists("estatisticas"))
                .andExpect(model().attributeExists("alertas"));

            verify(municaoService).listarTodas();
            verify(municaoService).getSaldoPorCalibres();
        }
    }

    @Nested
    @DisplayName("Testes de Lotes")
    class LotesTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar todos os lotes")
        void deveListarTodosLotes() throws Exception {
            when(municaoService.listarLotes()).thenReturn(Arrays.asList(lote));
            when(municaoService.listarLotesVencendo(90)).thenReturn(new ArrayList<>());
            when(municaoService.listarLotesVencidos()).thenReturn(new ArrayList<>());
            when(municaoService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/municoes/lotes"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/municoes/lotes"))
                .andExpect(model().attributeExists("lotes"))
                .andExpect(model().attributeExists("lotesVencendo"))
                .andExpect(model().attributeExists("lotesVencidos"))
                .andExpect(model().attributeExists("estatisticas"));

            verify(municaoService).listarLotes();
        }

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir formulario de novo lote")
        void deveExibirFormularioNovoLote() throws Exception {
            when(municaoService.listarTodas()).thenReturn(Arrays.asList(municao));
            when(municaoService.getCalibresDisponiveis()).thenReturn(CalibreArma.values());

            mockMvc.perform(get("/armamento/municoes/lotes/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/municoes/lote-form"))
                .andExpect(model().attributeExists("lote"))
                .andExpect(model().attributeExists("municoes"))
                .andExpect(model().attributeExists("calibresDisponiveis"));

            verify(municaoService).listarTodas();
        }

        @Test
        @WithMockUser
        @DisplayName("Deve salvar novo lote")
        void deveSalvarNovoLote() throws Exception {
            when(municaoService.buscarPorId(1L)).thenReturn(Optional.of(municao));
            when(municaoService.cadastrarLote(any(LoteMunicao.class))).thenReturn(lote);

            mockMvc.perform(post("/armamento/municoes/lotes/salvar")
                    .with(csrf())
                    .param("municaoId", "1")
                    .param("numeroLote", "LOT-2024-001")
                    .param("fabricante", "CBC")
                    .param("dataValidade", "2026-12-31")
                    .param("quantidadeInicial", "500")
                    .param("dataEntrada", "2024-01-15")
                    .param("notaFiscal", "NF-12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/municoes/lotes"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(municaoService).cadastrarLote(any(LoteMunicao.class));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve tratar erro ao salvar lote com municao invalida")
        void deveTratarErroAoSalvarLoteComMunicaoInvalida() throws Exception {
            when(municaoService.buscarPorId(999L)).thenReturn(Optional.empty());

            mockMvc.perform(post("/armamento/municoes/lotes/salvar")
                    .with(csrf())
                    .param("municaoId", "999")
                    .param("numeroLote", "LOT-2024-001")
                    .param("dataValidade", "2026-12-31")
                    .param("quantidadeInicial", "500"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Movimentacoes")
    class MovimentacoesTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve listar movimentacoes")
        void deveListarMovimentacoes() throws Exception {
            when(municaoService.listarMovimentacoes()).thenReturn(Arrays.asList(movimentacao));
            when(municaoService.listarLotes()).thenReturn(Arrays.asList(lote));
            when(municaoService.getTiposMovimentacao()).thenReturn(TipoMovimentacaoMunicao.values());
            when(municaoService.getEstatisticas()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/armamento/municoes/movimentacao"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/municoes/movimentacao"))
                .andExpect(model().attributeExists("movimentacoes"))
                .andExpect(model().attributeExists("lotes"))
                .andExpect(model().attributeExists("tiposMovimentacao"))
                .andExpect(model().attributeExists("estatisticas"));

            verify(municaoService).listarMovimentacoes();
        }

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve registrar entrada de municao")
        void deveRegistrarEntradaMunicao() throws Exception {
            when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(usuario));
            when(municaoService.registrarEntrada(eq(1L), eq(100), eq(TipoMovimentacaoMunicao.ENTRADA_COMPRA),
                    anyString(), anyString(), eq(usuario))).thenReturn(movimentacao);

            mockMvc.perform(post("/armamento/municoes/movimentacao/entrada")
                    .with(csrf())
                    .param("loteId", "1")
                    .param("quantidade", "100")
                    .param("tipo", "ENTRADA_COMPRA")
                    .param("documento", "NF-12345")
                    .param("observacoes", "Aquisicao normal"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/municoes/movimentacao"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(municaoService).registrarEntrada(eq(1L), eq(100), eq(TipoMovimentacaoMunicao.ENTRADA_COMPRA),
                    anyString(), anyString(), eq(usuario));
        }

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve tratar erro ao registrar entrada sem usuario")
        void deveTratarErroAoRegistrarEntradaSemUsuario() throws Exception {
            when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.empty());

            mockMvc.perform(post("/armamento/municoes/movimentacao/entrada")
                    .with(csrf())
                    .param("loteId", "1")
                    .param("quantidade", "100")
                    .param("tipo", "ENTRADA_COMPRA"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erro"));
        }

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve registrar saida de municao")
        void deveRegistrarSaidaMunicao() throws Exception {
            MovimentacaoMunicao saida = new MovimentacaoMunicao();
            saida.setTipo(TipoMovimentacaoMunicao.SAIDA_TREINAMENTO);
            saida.setQuantidade(50);

            when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(usuario));
            when(municaoService.registrarSaida(eq(1L), eq(50), eq(TipoMovimentacaoMunicao.SAIDA_TREINAMENTO),
                    anyString(), anyString(), eq(usuario))).thenReturn(saida);

            mockMvc.perform(post("/armamento/municoes/movimentacao/saida")
                    .with(csrf())
                    .param("loteId", "1")
                    .param("quantidade", "50")
                    .param("tipo", "SAIDA_TREINAMENTO")
                    .param("destinatario", "Treinamento mensal")
                    .param("observacoes", "Treinamento de tiro"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/municoes/movimentacao"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(municaoService).registrarSaida(eq(1L), eq(50), eq(TipoMovimentacaoMunicao.SAIDA_TREINAMENTO),
                    anyString(), anyString(), eq(usuario));
        }

        @Test
        @WithMockUser(username = "admin")
        @DisplayName("Deve tratar erro ao registrar saida com saldo insuficiente")
        void deveTratarErroAoRegistrarSaidaComSaldoInsuficiente() throws Exception {
            when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(usuario));
            when(municaoService.registrarSaida(anyLong(), anyInt(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Saldo insuficiente no lote. Disponivel: 50"));

            mockMvc.perform(post("/armamento/municoes/movimentacao/saida")
                    .with(csrf())
                    .param("loteId", "1")
                    .param("quantidade", "1000")
                    .param("tipo", "SAIDA_TREINAMENTO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erro"));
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
            Map<String, Object> alertas = new HashMap<>();
            alertas.put("estoqueBaixo", 2);
            alertas.put("lotesVencidos", 1);
            alertas.put("lotesVencendo", 3);

            when(municaoService.getAlertas()).thenReturn(alertas);
            when(municaoService.listarComEstoqueBaixo()).thenReturn(Arrays.asList(municao));
            when(municaoService.listarLotesVencidos()).thenReturn(new ArrayList<>());
            when(municaoService.listarLotesVencendo(90)).thenReturn(Arrays.asList(lote));

            mockMvc.perform(get("/armamento/municoes/alertas"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/municoes/alertas"))
                .andExpect(model().attributeExists("alertas"))
                .andExpect(model().attributeExists("estoqueBaixo"))
                .andExpect(model().attributeExists("lotesVencidos"))
                .andExpect(model().attributeExists("lotesVencendo"));

            verify(municaoService).getAlertas();
            verify(municaoService).listarComEstoqueBaixo();
        }
    }

    @Nested
    @DisplayName("Testes de Cadastro de Municao")
    class CadastroMunicaoTests {

        @Test
        @WithMockUser
        @Disabled("Requer mock completo do template Thymeleaf")
        @DisplayName("Deve exibir pagina de cadastro")
        void deveExibirPaginaCadastro() throws Exception {
            when(municaoService.listarTodas()).thenReturn(Arrays.asList(municao));
            when(municaoService.getCalibresDisponiveis()).thenReturn(CalibreArma.values());

            mockMvc.perform(get("/armamento/municoes/cadastro"))
                .andExpect(status().isOk())
                .andExpect(view().name("armamento/municoes/cadastro"))
                .andExpect(model().attributeExists("municoes"))
                .andExpect(model().attributeExists("calibresDisponiveis"));

            verify(municaoService).listarTodas();
        }

        @Test
        @WithMockUser
        @DisplayName("Deve salvar nova municao")
        void deveSalvarNovaMunicao() throws Exception {
            when(municaoService.salvar(any(Municao.class))).thenReturn(municao);

            mockMvc.perform(post("/armamento/municoes/cadastro/salvar")
                    .with(csrf())
                    .param("calibre", "CALIBRE_9MM")
                    .param("calibreEspecifico", "9mm Parabellum")
                    .param("descricao", "Municao CBC 9mm")
                    .param("quantidadeMinima", "100"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/municoes/cadastro"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(municaoService).salvar(any(Municao.class));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve salvar municao com quantidade minima padrao")
        void deveSalvarMunicaoComQuantidadeMinimaPadrao() throws Exception {
            when(municaoService.salvar(any(Municao.class))).thenReturn(municao);

            mockMvc.perform(post("/armamento/municoes/cadastro/salvar")
                    .with(csrf())
                    .param("calibre", "CALIBRE_380"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/armamento/municoes/cadastro"));

            verify(municaoService).salvar(argThat(m -> m.getQuantidadeMinima() == 100));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve tratar erro ao salvar municao")
        void deveTratarErroAoSalvarMunicao() throws Exception {
            when(municaoService.salvar(any(Municao.class))).thenThrow(new RuntimeException("Erro de validacao"));

            mockMvc.perform(post("/armamento/municoes/cadastro/salvar")
                    .with(csrf())
                    .param("calibre", "CALIBRE_9MM"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("erro"));
        }
    }
}
