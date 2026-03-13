package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.talao.service.TalaoEnvolvidoService;
import com.demo.MVPGCM.modules.talao.service.TalaoGuarnicaoService;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.efetivo.service.TrocaPlantaoService;
import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaChecklistService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.talao.service.TalaoAnexoService;
import com.demo.MVPGCM.modules.efetivo.service.TurnoService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaItemRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository;
import com.demo.MVPGCM.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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

@WebMvcTest(MobileController.class)
@DisplayName("Testes do MobileController")
class MobileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TalaoService talaoService;

    @MockBean
    private NaturezaService naturezaService;

    @MockBean
    private ViaturaService viaturaService;

    @MockBean
    private GcmService gcmService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private EscalaService escalaService;

    @MockBean
    private TurnoService turnoService;

    @MockBean
    private ViaturaChecklistService checklistService;

    @MockBean
    private AbastecimentoService abastecimentoService;

    @MockBean
    private GrupoNaturezaService grupoNaturezaService;

    @MockBean
    private TalaoGuarnicaoService guarnicaoService;

    @MockBean
    private TalaoEnvolvidoService envolvidoService;

    @MockBean
    private TalaoAnexoService anexoService;

    @MockBean
    private NotificacaoService notificacaoService;

    @MockBean
    private TrocaPlantaoService trocaPlantaoService;

    @MockBean
    private EscalaItemRepository escalaItemRepository;

    @MockBean
    private EscalaRepository escalaRepository;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Usuario usuario;
    private Gcm gcm;
    private Talao talao;
    private Natureza natureza;
    private Viatura viatura;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Operador");
        usuario.setLogin("operador");
        usuario.setPerfil(Perfil.AGENTE);
        usuario.setGcm(gcm);

        natureza = new Natureza();
        natureza.setId(1L);
        natureza.setDescricao("Patrulhamento");
        natureza.setAtivo(true);

        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setKmAtual(50000);

        talao = new Talao();
        talao.setId(1L);
        talao.setNumero("27/02/2024-001");
        talao.setNatureza(natureza);
        talao.setViatura(viatura);
        talao.setLocal("Praca Central");
        talao.setOperador(usuario);
        talao.setStatus(StatusTalao.ABERTO);
        talao.setDataHoraAbertura(LocalDateTime.now());
    }

    @Nested
    @DisplayName("Testes de Home")
    class HomeTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir home mobile")
        void deveExibirHomeMobile() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(talaoService.listarAbertosDoOperador(1L)).thenReturn(Arrays.asList(talao));
            when(talaoService.contarPorOperadorNoMes(1L)).thenReturn(15L);
            when(escalaService.getProximosServicosDoGcm(1L, 3)).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/mobile"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/index"))
                .andExpect(model().attributeExists("usuario"))
                .andExpect(model().attributeExists("gcm"))
                .andExpect(model().attributeExists("taloesAbertos"))
                .andExpect(model().attributeExists("totalAbertos"))
                .andExpect(model().attributeExists("totalTaloesMes"));

            verify(talaoService).listarAbertosDoOperador(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Talao Mobile")
    class TalaoMobileTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve listar taloes do operador")
        void deveListarTaloesDoOperador() throws Exception {
            Page<Talao> pagina = new PageImpl<>(Arrays.asList(talao));

            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(talaoService.listarAbertosDoOperador(1L)).thenReturn(Arrays.asList(talao));
            when(talaoService.buscarPorOperadorEPeriodo(eq(1L), any(LocalDate.class), any(LocalDate.class), any()))
                .thenReturn(pagina);

            mockMvc.perform(get("/mobile/talao"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/talao/lista"))
                .andExpect(model().attributeExists("taloesAbertos"))
                .andExpect(model().attributeExists("taloesRecentes"));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir formulario de novo talao")
        void deveExibirFormularioNovoTalao() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(grupoNaturezaService.listarAtivos()).thenReturn(new ArrayList<>());
            when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
            when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

            mockMvc.perform(get("/mobile/talao/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/talao/novo"))
                .andExpect(model().attributeExists("grupos"))
                .andExpect(model().attributeExists("naturezas"))
                .andExpect(model().attributeExists("viaturas"))
                .andExpect(model().attributeExists("gcms"));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve criar novo talao")
        void deveCriarNovoTalao() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(naturezaService.buscarPorId(1L)).thenReturn(Optional.of(natureza));
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(talaoService.abrir(any(Talao.class))).thenReturn(talao);

            mockMvc.perform(post("/mobile/talao/novo")
                    .with(csrf())
                    .param("naturezaId", "1")
                    .param("local", "Praca Central")
                    .param("viaturaId", "1")
                    .param("gcmSolicitanteId", "1")
                    .param("kmInicial", "50000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mobile/talao/1"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(talaoService).abrir(any(Talao.class));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir talao para atendimento")
        void deveExibirTalaoParaAtendimento() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));
            when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
            when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
            when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));
            when(guarnicaoService.listarPorTalao(1L)).thenReturn(new ArrayList<>());
            when(envolvidoService.listarPorTalao(1L)).thenReturn(new ArrayList<>());
            when(anexoService.listarPorTalao(1L)).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/mobile/talao/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/talao/atendimento"))
                .andExpect(model().attributeExists("talao"))
                .andExpect(model().attributeExists("guarnicao"))
                .andExpect(model().attributeExists("envolvidos"));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve fechar talao")
        void deveFecharTalao() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));
            when(talaoService.salvar(any(Talao.class))).thenReturn(talao);
            when(talaoService.fechar(eq(1L), any(), any())).thenReturn(talao);

            mockMvc.perform(post("/mobile/talao/1/fechar")
                    .with(csrf())
                    .param("narrativa", "Atendimento concluido")
                    .param("kmFinal", "50050"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mobile/talao"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(talaoService).fechar(1L, 50050, null);
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve negar acesso a talao de outro operador")
        void deveNegarAcessoATalaoDeOutroOperador() throws Exception {
            Usuario outroUsuario = new Usuario();
            outroUsuario.setId(2L);
            outroUsuario.setPerfil(Perfil.AGENTE);
            talao.setOperador(outroUsuario);

            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));

            mockMvc.perform(get("/mobile/talao/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mobile/talao"))
                .andExpect(flash().attributeExists("erro"));
        }
    }

    @Nested
    @DisplayName("Testes de Escala Mobile")
    class EscalaMobileTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir escala do agente")
        void deveExibirEscalaDoAgente() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(escalaService.getServicosDoGcmNoMes(eq(1L), anyInt(), anyInt())).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/mobile/escala"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/escala/minha"))
                .andExpect(model().attributeExists("gcm"))
                .andExpect(model().attributeExists("meusServicos"));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir mensagem quando usuario sem GCM")
        void deveExibirMensagemQuandoSemGcm() throws Exception {
            usuario.setGcm(null);
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));

            mockMvc.perform(get("/mobile/escala"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/escala/minha"))
                .andExpect(model().attribute("semVinculo", true));
        }
    }

    @Nested
    @DisplayName("Testes de Historico Mobile")
    class HistoricoMobileTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir historico de taloes")
        void deveExibirHistoricoTaloes() throws Exception {
            Page<Talao> pagina = new PageImpl<>(Arrays.asList(talao));

            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(talaoService.buscarPorOperadorEPeriodo(eq(1L), any(LocalDate.class), any(LocalDate.class), any()))
                .thenReturn(pagina);

            mockMvc.perform(get("/mobile/historico"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/historico/lista"))
                .andExpect(model().attributeExists("taloes"))
                .andExpect(model().attributeExists("dataInicio"))
                .andExpect(model().attributeExists("dataFim"));
        }
    }

    @Nested
    @DisplayName("Testes de Perfil Mobile")
    class PerfilMobileTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir perfil do usuario")
        void deveExibirPerfilUsuario() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(talaoService.contarPorOperadorNoMes(1L)).thenReturn(15L);

            mockMvc.perform(get("/mobile/perfil"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/perfil/index"))
                .andExpect(model().attributeExists("usuario"))
                .andExpect(model().attributeExists("gcm"))
                .andExpect(model().attributeExists("totalTaloesMes"));
        }
    }

    @Nested
    @DisplayName("Testes de Checklist Mobile")
    class ChecklistMobileTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve listar checklists do usuario")
        void deveListarChecklists() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(checklistService.listarPorResponsavel(1L)).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/mobile/checklist"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/checklist/lista"))
                .andExpect(model().attributeExists("checklists"));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir formulario de novo checklist")
        void deveExibirFormularioNovoChecklist() throws Exception {
            when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));

            mockMvc.perform(get("/mobile/checklist/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/checklist/novo"))
                .andExpect(model().attributeExists("viaturas"));
        }
    }

    @Nested
    @DisplayName("Testes de Abastecimento Mobile")
    class AbastecimentoMobileTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve listar abastecimentos do usuario")
        void deveListarAbastecimentos() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(abastecimentoService.listarPorResponsavel(1L)).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/mobile/abastecimento"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/abastecimento/lista"))
                .andExpect(model().attributeExists("abastecimentos"));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir formulario de novo abastecimento")
        void deveExibirFormularioNovoAbastecimento() throws Exception {
            when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));

            mockMvc.perform(get("/mobile/abastecimento/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/abastecimento/novo"))
                .andExpect(model().attributeExists("viaturas"))
                .andExpect(model().attributeExists("tiposCombustivel"));
        }
    }

    @Nested
    @DisplayName("Testes de Notificacoes Mobile")
    class NotificacoesMobileTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve listar notificacoes do usuario")
        void deveListarNotificacoes() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(notificacaoService.listarPorUsuario(usuario)).thenReturn(new ArrayList<>());
            when(notificacaoService.contarNaoLidas(usuario)).thenReturn(3L);

            mockMvc.perform(get("/mobile/notificacoes"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/notificacoes/lista"))
                .andExpect(model().attributeExists("notificacoes"))
                .andExpect(model().attributeExists("naoLidas"));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve retornar contagem de notificacoes nao lidas")
        void deveRetornarContagemNaoLidas() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(notificacaoService.contarNaoLidas(usuario)).thenReturn(5L);

            mockMvc.perform(get("/mobile/notificacoes/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve marcar notificacao como lida")
        void deveMarcarNotificacaoComoLida() throws Exception {
            doNothing().when(notificacaoService).marcarComoLida(1L);

            mockMvc.perform(post("/mobile/notificacoes/1/ler")
                    .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

            verify(notificacaoService).marcarComoLida(1L);
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve marcar todas notificacoes como lidas")
        void deveMarcarTodasComoLidas() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(notificacaoService.marcarTodasComoLidas(usuario)).thenReturn(5);

            mockMvc.perform(post("/mobile/notificacoes/ler-todas")
                    .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.marcadas").value(5));
        }
    }

    @Nested
    @DisplayName("Testes de Trocas Mobile")
    class TrocasMobileTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve listar trocas do agente")
        void deveListarTrocasDoAgente() throws Exception {
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(trocaPlantaoService.listarSolicitacoesPorGcm(gcm)).thenReturn(new ArrayList<>());
            when(trocaPlantaoService.listarPendentesParaGcm(gcm)).thenReturn(new ArrayList<>());

            mockMvc.perform(get("/mobile/trocas"))
                .andExpect(status().isOk())
                .andExpect(view().name("mobile/trocas/lista"))
                .andExpect(model().attributeExists("minhasSolicitacoes"))
                .andExpect(model().attributeExists("paraResponder"));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve exibir mensagem quando usuario sem GCM")
        void deveExibirMensagemSemVinculoTrocas() throws Exception {
            usuario.setGcm(null);
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));

            mockMvc.perform(get("/mobile/trocas"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("semVinculo", true));
        }
    }
}
