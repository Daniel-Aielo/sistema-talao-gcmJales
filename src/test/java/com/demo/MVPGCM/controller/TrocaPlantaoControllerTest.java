package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.efetivo.controller.TrocaPlantaoController;
import com.demo.MVPGCM.modules.efetivo.service.BancoHorasService;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.TipoEscalaItem;
import com.demo.MVPGCM.modules.efetivo.service.TrocaPlantaoService;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.StatusTroca;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaItemRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TrocaPlantaoRepository;
import com.demo.MVPGCM.service.*;
// LoginRateLimitingService e importado junto com os outros services pelo asterisco
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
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

@WebMvcTest(TrocaPlantaoController.class)
@DisplayName("Testes do TrocaPlantaoController")
class TrocaPlantaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrocaPlantaoService trocaService;

    @MockBean
    private EscalaService escalaService;

    @MockBean
    private GcmService gcmService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private EscalaItemRepository escalaItemRepository;

    @MockBean
    private TrocaPlantaoRepository trocaPlantaoRepository;

    @MockBean
    private BancoHorasService bancoHorasService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private TrocaPlantao troca;
    private Gcm solicitante;
    private Gcm substituto;
    private Escala escala;
    private Turno turno;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        turno = new Turno();
        turno.setId(1L);
        turno.setNome("Alfa");

        solicitante = new Gcm();
        solicitante.setId(1L);
        solicitante.setMatricula("001");
        solicitante.setNome("Solicitante Silva");
        solicitante.setAtivo(true);

        substituto = new Gcm();
        substituto.setId(2L);
        substituto.setMatricula("002");
        substituto.setNome("Substituto Santos");
        substituto.setAtivo(true);

        escala = new Escala();
        escala.setId(1L);
        escala.setMes(3);
        escala.setAno(2024);
        escala.setTurno(turno);
        escala.setStatus(StatusEscala.PUBLICADA);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Operador");
        usuario.setLogin("operador");
        usuario.setPerfil(Perfil.INSPETOR);

        troca = new TrocaPlantao();
        troca.setId(1L);
        troca.setEscala(escala);
        troca.setSolicitante(solicitante);
        troca.setSubstituto(substituto);
        troca.setData(LocalDate.of(2024, 3, 15));
        troca.setStatus(StatusTroca.PENDENTE);
        troca.setDataSolicitacao(LocalDateTime.now());
    }

    @Nested
    @Disabled("Requer mock completo do template Thymeleaf - implementar em teste de integracao")
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @WithMockUser
        @DisplayName("Deve listar trocas sem filtro")
        void deveListarTrocasSemFiltro() throws Exception {
            Page<TrocaPlantao> pagina = new PageImpl<>(Arrays.asList(troca));
            Map<String, Object> estatisticas = new HashMap<>();
            estatisticas.put("total", 10L);
            estatisticas.put("pendentes", 3L);

            when(trocaService.getEstatisticas()).thenReturn(estatisticas);
            when(trocaService.getAnosDisponiveis()).thenReturn(Arrays.asList(2024, 2023));
            when(trocaService.getMeses()).thenReturn(Map.of(1, "Janeiro", 2, "Fevereiro", 3, "Marco"));
            when(trocaService.listarRecentesPaginado(0)).thenReturn(pagina);

            mockMvc.perform(get("/efetivo/trocas"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/trocas/lista"))
                .andExpect(model().attributeExists("trocas"))
                .andExpect(model().attributeExists("estatisticas"))
                .andExpect(model().attributeExists("anos"))
                .andExpect(model().attributeExists("meses"));

            verify(trocaService).listarRecentesPaginado(0);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve listar trocas pendentes")
        void deveListarTrocasPendentes() throws Exception {
            Page<TrocaPlantao> pagina = new PageImpl<>(Arrays.asList(troca));

            when(trocaService.getEstatisticas()).thenReturn(new HashMap<>());
            when(trocaService.getAnosDisponiveis()).thenReturn(Arrays.asList(2024));
            when(trocaService.getMeses()).thenReturn(new HashMap<>());
            when(trocaService.listarPorStatusPaginado(StatusTroca.PENDENTE, 0)).thenReturn(pagina);

            mockMvc.perform(get("/efetivo/trocas")
                    .param("filtro", "pendentes"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("filtroAtivo", "pendentes"));

            verify(trocaService).listarPorStatusPaginado(StatusTroca.PENDENTE, 0);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve listar trocas aguardando aprovacao")
        void deveListarTrocasAguardandoAprovacao() throws Exception {
            Page<TrocaPlantao> pagina = new PageImpl<>(Arrays.asList(troca));

            when(trocaService.getEstatisticas()).thenReturn(new HashMap<>());
            when(trocaService.getAnosDisponiveis()).thenReturn(Arrays.asList(2024));
            when(trocaService.getMeses()).thenReturn(new HashMap<>());
            when(trocaService.listarAguardandoAprovacaoPaginado(0)).thenReturn(pagina);

            mockMvc.perform(get("/efetivo/trocas")
                    .param("filtro", "aprovacao"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("filtroAtivo", "aprovacao"));

            verify(trocaService).listarAguardandoAprovacaoPaginado(0);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve buscar trocas por texto")
        void deveBuscarTrocasPorTexto() throws Exception {
            Page<TrocaPlantao> pagina = new PageImpl<>(Arrays.asList(troca));

            when(trocaService.getEstatisticas()).thenReturn(new HashMap<>());
            when(trocaService.getAnosDisponiveis()).thenReturn(Arrays.asList(2024));
            when(trocaService.getMeses()).thenReturn(new HashMap<>());
            when(trocaService.buscar("Silva", 0)).thenReturn(pagina);

            mockMvc.perform(get("/efetivo/trocas")
                    .param("busca", "Silva"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("filtroAtivo", "busca"));

            verify(trocaService).buscar("Silva", 0);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve listar trocas por periodo")
        void deveListarTrocasPorPeriodo() throws Exception {
            Page<TrocaPlantao> pagina = new PageImpl<>(Arrays.asList(troca));

            when(trocaService.getEstatisticas()).thenReturn(new HashMap<>());
            when(trocaService.getAnosDisponiveis()).thenReturn(Arrays.asList(2024));
            when(trocaService.getMeses()).thenReturn(new HashMap<>());
            when(trocaService.listarPorPeriodo(3, 2024, 0)).thenReturn(pagina);

            mockMvc.perform(get("/efetivo/trocas")
                    .param("mes", "3")
                    .param("ano", "2024"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("filtroAtivo", "periodo"));

            verify(trocaService).listarPorPeriodo(3, 2024, 0);
        }
    }

    @Nested
    @Disabled("Requer mock completo do template Thymeleaf - implementar em teste de integracao")
    @DisplayName("Testes de Formulario")
    class FormularioTests {

        @Test
        @WithMockUser
        @DisplayName("Deve exibir formulario de nova troca")
        void deveExibirFormularioNovaTroca() throws Exception {
            when(escalaService.listarPorStatus(StatusEscala.PUBLICADA)).thenReturn(Arrays.asList(escala));
            when(gcmService.listarDisponiveis()).thenReturn(Arrays.asList(solicitante, substituto));

            mockMvc.perform(get("/efetivo/trocas/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/trocas/form"))
                .andExpect(model().attributeExists("escalas"))
                .andExpect(model().attributeExists("gcms"));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve exibir formulario com escala pre-selecionada")
        void deveExibirFormularioComEscalaSelecionada() throws Exception {
            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(escalaService.getDiasMes(1L)).thenReturn(Arrays.asList(LocalDate.of(2024, 3, 1)));
            when(escalaService.listarPorStatus(StatusEscala.PUBLICADA)).thenReturn(Arrays.asList(escala));
            when(gcmService.listarDisponiveis()).thenReturn(Arrays.asList(solicitante, substituto));

            mockMvc.perform(get("/efetivo/trocas/nova")
                    .param("escalaId", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("escala"))
                .andExpect(model().attributeExists("diasMes"));
        }
    }

    @Nested
    @Disabled("Requer mock completo do template Thymeleaf - implementar em teste de integracao")
    @DisplayName("Testes de Visualizacao")
    class VisualizacaoTests {

        @Test
        @WithMockUser
        @DisplayName("Deve exibir detalhes da troca")
        void deveExibirDetalhesTroca() throws Exception {
            when(trocaService.buscarPorId(1L)).thenReturn(Optional.of(troca));
            when(bancoHorasService.getSaldoResumido(solicitante)).thenReturn(Map.of("saldo", 10));
            when(bancoHorasService.getSaldoResumido(substituto)).thenReturn(Map.of("saldo", 5));

            mockMvc.perform(get("/efetivo/trocas/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/trocas/ver"))
                .andExpect(model().attributeExists("troca"))
                .andExpect(model().attributeExists("saldoSolicitante"))
                .andExpect(model().attributeExists("saldoSubstituto"));

            verify(trocaService).buscarPorId(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve redirecionar quando troca nao encontrada")
        void deveRedirecionarQuandoTrocaNaoEncontrada() throws Exception {
            when(trocaService.buscarPorId(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/efetivo/trocas/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Solicitacao")
    class SolicitacaoTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve criar solicitacao de troca")
        void deveCriarSolicitacaoTroca() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(trocaService.solicitar(eq(1L), eq(1L), eq(2L), any(LocalDate.class), any(), eq("Motivo"), eq(usuario)))
                .thenReturn(troca);

            mockMvc.perform(post("/efetivo/trocas/solicitar")
                    .with(csrf())
                    .param("escalaId", "1")
                    .param("solicitanteId", "1")
                    .param("substitutoId", "2")
                    .param("datas", "2024-03-15")
                    .param("motivo", "Motivo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(trocaService).solicitar(eq(1L), eq(1L), eq(2L), any(LocalDate.class), any(), eq("Motivo"), eq(usuario));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve criar solicitacao com multiplas datas")
        void deveCriarSolicitacaoMultiplasDatas() throws Exception {
            // getTotalDias() retorna o tamanho da lista de itens
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(trocaService.solicitarMultiplasDatas(eq(1L), eq(1L), eq(2L), anyList(), eq("Motivo"), eq(usuario)))
                .thenReturn(troca);

            mockMvc.perform(post("/efetivo/trocas/solicitar")
                    .with(csrf())
                    .param("escalaId", "1")
                    .param("solicitanteId", "1")
                    .param("substitutoId", "2")
                    .param("datas", "2024-03-15", "2024-03-16")
                    .param("motivo", "Motivo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(trocaService).solicitarMultiplasDatas(eq(1L), eq(1L), eq(2L), anyList(), eq("Motivo"), eq(usuario));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve tratar erro ao criar solicitacao")
        void deveTratarErroAoCriarSolicitacao() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(trocaService.solicitar(anyLong(), anyLong(), anyLong(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("GCM ja tem troca nesta data"));

            mockMvc.perform(post("/efetivo/trocas/solicitar")
                    .with(csrf())
                    .param("escalaId", "1")
                    .param("solicitanteId", "1")
                    .param("substitutoId", "2")
                    .param("datas", "2024-03-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas/nova?escalaId=1"))
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Acoes do Substituto")
    class AcoesSubstitutoTests {

        @Test
        @WithMockUser
        @DisplayName("Deve aceitar troca")
        void deveAceitarTroca() throws Exception {
            when(trocaService.aceitar(1L, "Posso fazer a troca")).thenReturn(troca);

            mockMvc.perform(post("/efetivo/trocas/1/aceitar")
                    .with(csrf())
                    .param("observacao", "Posso fazer a troca"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(trocaService).aceitar(1L, "Posso fazer a troca");
        }

        @Test
        @WithMockUser
        @DisplayName("Deve recusar troca")
        void deveRecusarTroca() throws Exception {
            when(trocaService.recusarSubstituto(1L, "Nao posso neste dia")).thenReturn(troca);

            mockMvc.perform(post("/efetivo/trocas/1/recusar")
                    .with(csrf())
                    .param("observacao", "Nao posso neste dia"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(trocaService).recusarSubstituto(1L, "Nao posso neste dia");
        }
    }

    @Nested
    @DisplayName("Testes de Acoes do Supervisor")
    class AcoesSupervisorTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve aprovar troca")
        void deveAprovarTroca() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(trocaService.aprovar(1L, usuario, "Aprovado")).thenReturn(troca);

            mockMvc.perform(post("/efetivo/trocas/1/aprovar")
                    .with(csrf())
                    .param("observacao", "Aprovado"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(trocaService).aprovar(1L, usuario, "Aprovado");
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve rejeitar troca")
        void deveRejeitarTroca() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(trocaService.rejeitar(1L, usuario, "Motivo da rejeicao")).thenReturn(troca);

            mockMvc.perform(post("/efetivo/trocas/1/rejeitar")
                    .with(csrf())
                    .param("observacao", "Motivo da rejeicao"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(trocaService).rejeitar(1L, usuario, "Motivo da rejeicao");
        }
    }

    @Nested
    @DisplayName("Testes de Cancelamento")
    class CancelamentoTests {

        @Test
        @WithMockUser
        @DisplayName("Deve cancelar troca")
        void deveCancelarTroca() throws Exception {
            when(trocaService.cancelar(1L)).thenReturn(troca);

            mockMvc.perform(post("/efetivo/trocas/1/cancelar")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(trocaService).cancelar(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve tratar erro ao cancelar troca")
        void deveTratarErroAoCancelarTroca() throws Exception {
            doThrow(new RuntimeException("Troca ja aprovada"))
                .when(trocaService).cancelar(1L);

            mockMvc.perform(post("/efetivo/trocas/1/cancelar")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/trocas"))
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de API")
    class ApiTests {

        @Test
        @WithMockUser
        @DisplayName("Deve retornar dias de servico do GCM")
        void deveRetornarDiasServico() throws Exception {
            EscalaItem item = new EscalaItem();
            item.setData(LocalDate.of(2024, 3, 15));
            item.setTipo(TipoEscalaItem.SERVICO);

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndTipo(escala, solicitante, TipoEscalaItem.SERVICO))
                .thenReturn(Arrays.asList(item));
            when(trocaPlantaoRepository.existsTrocaAtivaParaGcmNaData(solicitante, LocalDate.of(2024, 3, 15)))
                .thenReturn(false);

            mockMvc.perform(get("/efetivo/trocas/dias-servico")
                    .param("escalaId", "1")
                    .param("gcmId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].data").value("2024-03-15"))
                .andExpect(jsonPath("$[0].jaTemTroca").value(false));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar lista vazia quando escala ou GCM nao encontrado")
        void deveRetornarListaVaziaQuandoNaoEncontrado() throws Exception {
            when(escalaService.buscarPorId(1L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/efetivo/trocas/dias-servico")
                    .param("escalaId", "1")
                    .param("gcmId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar saldo do banco de horas")
        void deveRetornarSaldoBancoHoras() throws Exception {
            Map<String, Object> saldo = new HashMap<>();
            saldo.put("creditos", 10);
            saldo.put("debitos", 5);
            saldo.put("saldo", 5);

            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(trocaService.getSaldoBancoHoras(solicitante)).thenReturn(saldo);

            mockMvc.perform(get("/efetivo/trocas/saldo-banco-horas")
                    .param("gcmId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creditos").value(10))
                .andExpect(jsonPath("$.debitos").value(5))
                .andExpect(jsonPath("$.saldo").value(5));
        }
    }
}
