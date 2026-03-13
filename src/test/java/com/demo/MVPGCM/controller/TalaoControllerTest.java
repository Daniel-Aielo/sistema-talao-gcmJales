package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.talao.service.TalaoTemplateService;
import com.demo.MVPGCM.modules.talao.service.TalaoEnvolvidoService;
import com.demo.MVPGCM.modules.talao.service.TalaoGuarnicaoService;
import com.demo.MVPGCM.modules.talao.service.TalaoVinculoService;
import com.demo.MVPGCM.modules.talao.controller.TalaoController;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.talao.service.TalaoAnexoService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.service.TurnoGcmService;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TalaoController.class)
@DisplayName("Testes do TalaoController")
class TalaoControllerTest {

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
    private TalaoAnexoService anexoService;

    @MockBean
    private TalaoTemplateService templateService;

    @MockBean
    private TalaoGuarnicaoService guarnicaoService;

    @MockBean
    private TalaoEnvolvidoService envolvidoService;

    @MockBean
    private TalaoVinculoService vinculoService;

    @MockBean
    private GrupoNaturezaService grupoNaturezaService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    @MockBean
    private TurnoGcmService turnoGcmService;

    private Talao talao;
    private Natureza natureza;
    private Viatura viatura;
    private Gcm gcm;
    private Usuario operador;

    @BeforeEach
    void setUp() {
        natureza = new Natureza();
        natureza.setId(1L);
        natureza.setDescricao("Patrulhamento Preventivo");
        natureza.setNome("Patrulhamento Preventivo");
        natureza.setAtivo(true);

        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");
        viatura.setModelo("Chevrolet Spin");
        viatura.setAtivo(true);

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);

        operador = new Usuario();
        operador.setId(1L);
        operador.setNome("Admin");
        operador.setLogin("admin");
        operador.setPerfil(Perfil.ADMIN);
        operador.setAtivo(true);

        talao = new Talao();
        talao.setId(1L);
        talao.setNumero("20/02/2026-001");
        talao.setNatureza(natureza);
        talao.setViatura(viatura);
        talao.setGcmSolicitante(gcm);
        talao.setOperador(operador);
        talao.setLocal("Rua Principal, Centro");
        talao.setKmInicial(10000);
        talao.setDataHoraAbertura(LocalDateTime.now());
        talao.setStatus(StatusTalao.ABERTO);

        // Mock padrao para IDOR protection - usuario admin tem acesso a tudo
        when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(operador));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve carregar model corretamente na listagem")
    void deveListarTaloes() throws Exception {
        // Arrange
        List<Talao> abertos = Arrays.asList(talao);
        Page<Talao> pagina = new PageImpl<>(Arrays.asList(talao));
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalMes", 10L);
        kpis.put("mediaTempoAtendimento", "30min");
        kpis.put("totalAbertos", 1L);
        kpis.put("naturezaMaisFrequente", "Patrulhamento");
        kpis.put("totalKmRodados", 150L);

        when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(operador));
        when(talaoService.listarAbertos()).thenReturn(abertos);
        when(talaoService.buscarComFiltrosPaginado(any(), any(), any(), any(), any(), any(), any(Pageable.class)))
            .thenReturn(pagina);
        when(talaoService.calcularKPIs()).thenReturn(kpis);
        when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(usuarioService.listarAtivos()).thenReturn(Arrays.asList(operador));
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

        // Act & Assert - verifica que o controller processa corretamente (sem renderizar template)
        verify(talaoService, never()).listarAbertos(); // antes da chamada
        mockMvc.perform(get("/talao"))
            .andExpect(status().isOk());
        // GlobalModelAttributes tambem chama buscarPorLogin, entao pode ser chamado mais de uma vez
        verify(usuarioService, atLeast(1)).buscarPorLogin("admin");
        verify(talaoService, times(1)).listarAbertos();
        verify(talaoService, times(1)).calcularKPIs();
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve exibir formulario de novo talao")
    void deveExibirFormularioNovo() throws Exception {
        // Arrange
        when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));
        when(templateService.listarAtivos()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/talao/novo"))
            .andExpect(status().isOk())
            .andExpect(view().name("talao/form"))
            .andExpect(model().attributeExists("talao"))
            .andExpect(model().attributeExists("naturezas"))
            .andExpect(model().attributeExists("viaturas"))
            .andExpect(model().attributeExists("gcms"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve salvar novo talao")
    void deveSalvarTalao() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(operador));
        when(naturezaService.buscarPorId(1L)).thenReturn(Optional.of(natureza));
        when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
        when(talaoService.abrir(any(Talao.class), any())).thenReturn(talao);

        // Act & Assert
        mockMvc.perform(post("/talao/salvar")
                .with(csrf())
                .param("naturezaId", "1")
                .param("viaturaId", "1")
                .param("gcmId", "1")
                .param("local", "Rua Principal, Centro")
                .param("kmInicial", "10000"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/talao"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(talaoService, times(1)).abrir(any(Talao.class), any());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve visualizar detalhes do talao")
    void deveVisualizarTalao() throws Exception {
        // Arrange
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));
        when(talaoService.listarHistorico(1L)).thenReturn(Collections.emptyList());
        when(anexoService.listarPorTalao(1L)).thenReturn(Collections.emptyList());
        when(guarnicaoService.listarPorTalao(1L)).thenReturn(Collections.emptyList());
        when(envolvidoService.listarPorTalao(1L)).thenReturn(Collections.emptyList());
        when(vinculoService.listarPorTalao(1L)).thenReturn(Collections.emptyList());
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

        // Act & Assert
        mockMvc.perform(get("/talao/1"))
            .andExpect(status().isOk())
            .andExpect(view().name("talao/atendimento"))
            .andExpect(model().attributeExists("talao"))
            .andExpect(model().attributeExists("historico"))
            .andExpect(model().attributeExists("anexos"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve exibir formulario de fechamento")
    void deveExibirFormularioFechamento() throws Exception {
        // Arrange
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));

        // Act & Assert
        mockMvc.perform(get("/talao/fechar/1"))
            .andExpect(status().isOk())
            .andExpect(view().name("talao/fechar"))
            .andExpect(model().attributeExists("talao"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve fechar talao com sucesso")
    void deveFecharTalao() throws Exception {
        // Arrange
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));
        talao.setStatus(StatusTalao.FECHADO);
        when(talaoService.fecharComValidacao(eq(1L), eq(10050), anyString(), any(), any())).thenReturn(talao);

        // Act & Assert
        mockMvc.perform(post("/talao/fechar/1")
                .with(csrf())
                .param("kmFinal", "10050")
                .param("observacoes", "Sem ocorrencias"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/talao"))
            .andExpect(flash().attributeExists("mensagem"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve redirecionar para fechar quando KM invalido")
    void deveRedirecionarQuandoKmInvalido() throws Exception {
        // Arrange
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));
        when(talaoService.fecharComValidacao(eq(1L), eq(9000), anyString(), any(), any()))
            .thenThrow(new RuntimeException("KM Final nao pode ser menor que KM Inicial"));

        // Act & Assert
        mockMvc.perform(post("/talao/fechar/1")
                .with(csrf())
                .param("kmFinal", "9000")
                .param("observacoes", "Obs"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/talao/fechar/1"))
            .andExpect(flash().attributeExists("erro"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve exibir formulario de edicao")
    void deveExibirFormularioEdicao() throws Exception {
        // Arrange
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));
        when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));
        when(anexoService.listarPorTalao(1L)).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/talao/editar/1"))
            .andExpect(status().isOk())
            .andExpect(view().name("talao/editar"))
            .andExpect(model().attributeExists("talao"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve redirecionar quando tentar editar talao fechado")
    void deveRedirecionarAoEditarTalaoFechado() throws Exception {
        // Arrange
        talao.setStatus(StatusTalao.FECHADO);
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));

        // Act & Assert
        mockMvc.perform(get("/talao/editar/1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/talao"))
            .andExpect(flash().attributeExists("erro"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve atualizar talao")
    void deveAtualizarTalao() throws Exception {
        // Arrange
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));
        when(talaoService.atualizar(anyLong(), anyLong(), anyLong(), anyLong(), anyInt(),
                anyString(), anyString(), anyString(), anyString(), any(Usuario.class)))
            .thenReturn(talao);

        // Act & Assert
        mockMvc.perform(post("/talao/atualizar/1")
                .with(csrf())
                .param("naturezaId", "1")
                .param("viaturaId", "1")
                .param("gcmId", "1")
                .param("kmInicial", "10000")
                .param("local", "Rua Atualizada"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/talao"))
            .andExpect(flash().attributeExists("mensagem"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve reabrir talao fechado")
    void deveReabrirTalao() throws Exception {
        // Arrange
        talao.setStatus(StatusTalao.FECHADO);
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));
        when(talaoService.reabrir(eq(1L), anyString(), any(Usuario.class))).thenReturn(talao);

        // Act & Assert
        mockMvc.perform(post("/talao/reabrir/1")
                .with(csrf())
                .param("justificativa", "Necessario adicionar informacoes"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/talao/1"))
            .andExpect(flash().attributeExists("mensagem"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve duplicar talao")
    void deveDuplicarTalao() throws Exception {
        // Arrange
        when(talaoService.buscarPorId(1L)).thenReturn(Optional.of(talao));

        // Act & Assert
        mockMvc.perform(get("/talao/duplicar/1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("/talao/novo?*"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve buscar por numero")
    void deveBuscarPorNumero() throws Exception {
        // Arrange
        List<Talao> abertos = Arrays.asList(talao);
        List<Talao> resultado = Arrays.asList(talao);
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalMes", 10L);
        kpis.put("totalAbertos", 1L);
        kpis.put("mediaTempoAtendimento", "30min");
        kpis.put("naturezaMaisFrequente", "Patrulhamento");
        kpis.put("totalKmRodados", 150L);

        when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(operador));
        when(talaoService.listarAbertos()).thenReturn(abertos);
        when(talaoService.calcularKPIs()).thenReturn(kpis);
        when(talaoService.buscarPorNumero("001")).thenReturn(resultado);
        when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(usuarioService.listarAtivos()).thenReturn(Arrays.asList(operador));
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

        // Act & Assert - verifica chamada do servico de busca
        mockMvc.perform(get("/talao").param("busca", "001"))
            .andExpect(status().isOk());
        verify(talaoService, times(1)).buscarPorNumero("001");
    }

    @Test
    @WithMockUser(username = "operador", roles = {"USER"})
    @DisplayName("Operador sem turno deve filtrar por seu ID ao buscar taloes")
    void operadorSemTurnoDeveVerApenasSeusTaloes() throws Exception {
        // Arrange
        Usuario operadorUser = new Usuario();
        operadorUser.setId(2L);
        operadorUser.setNome("Operador");
        operadorUser.setLogin("operador");
        operadorUser.setPerfil(Perfil.AGENTE);

        talao.setOperador(operadorUser);
        List<Talao> abertos = Arrays.asList(talao);
        Page<Talao> pagina = new PageImpl<>(Arrays.asList(talao));
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalMes", 5L);
        kpis.put("totalAbertos", 1L);
        kpis.put("mediaTempoAtendimento", "30min");
        kpis.put("naturezaMaisFrequente", "Patrulhamento");
        kpis.put("totalKmRodados", 150L);

        when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(operadorUser));
        // Sem GCM vinculado - fallback para proprio ID
        when(gcmService.buscarPorUsuarioId(2L)).thenReturn(Optional.empty());
        when(talaoService.listarAbertos()).thenReturn(abertos);
        when(talaoService.buscarComFiltrosPaginado(eq(2L), any(), any(), any(), any(), any(), any(Pageable.class)))
            .thenReturn(pagina);
        when(talaoService.calcularKPIs()).thenReturn(kpis);
        when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

        // Act & Assert - verifica que operador filtra por seu ID
        mockMvc.perform(get("/talao"))
            .andExpect(status().isOk());
        verify(talaoService, times(1)).buscarComFiltrosPaginado(eq(2L), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "agente", roles = {"USER"})
    @DisplayName("Agente com turno deve ver taloes do turno")
    void agenteComTurnoDeveVerTaloesDoTurno() throws Exception {
        // Arrange
        Usuario agenteUser = new Usuario();
        agenteUser.setId(3L);
        agenteUser.setNome("Agente Silva");
        agenteUser.setLogin("agente");
        agenteUser.setPerfil(Perfil.AGENTE);

        Gcm gcmAgente = new Gcm();
        gcmAgente.setId(10L);
        gcmAgente.setNome("Silva");
        gcmAgente.setMatricula("010");
        gcmAgente.setUsuario(agenteUser);

        talao.setOperador(agenteUser);
        List<Talao> abertos = Arrays.asList(talao);
        Page<Talao> pagina = new PageImpl<>(Arrays.asList(talao));
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalMes", 5L);
        kpis.put("totalAbertos", 1L);
        kpis.put("mediaTempoAtendimento", "30min");
        kpis.put("naturezaMaisFrequente", "Patrulhamento");
        kpis.put("totalKmRodados", 150L);

        when(usuarioService.buscarPorLogin("agente")).thenReturn(Optional.of(agenteUser));
        // GCM vinculado ao usuario
        when(gcmService.buscarPorUsuarioId(3L)).thenReturn(Optional.of(gcmAgente));
        // Turno visivel
        when(turnoGcmService.getTurnosVisiveis(eq(10L), any())).thenReturn(new java.util.HashSet<>(Arrays.asList(1L)));
        // Usuarios do turno
        when(turnoGcmService.getUsuariosDoTurno(1L)).thenReturn(Arrays.asList(3L, 4L, 5L));
        // Buscar por usuarios
        when(talaoService.buscarPorUsuariosPaginado(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(pagina);
        when(talaoService.listarAbertosPorUsuarios(any())).thenReturn(abertos);
        when(talaoService.calcularKPIs()).thenReturn(kpis);
        when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

        // Act & Assert - verifica que agente busca por usuarios do turno
        mockMvc.perform(get("/talao"))
            .andExpect(status().isOk());
        verify(talaoService, times(1)).buscarPorUsuariosPaginado(any(), any(), any(), any(), any(), any(), any());
        verify(talaoService, times(1)).listarAbertosPorUsuarios(any());
    }

    @Test
    @WithMockUser(username = "comandante", roles = {"COMANDANTE"})
    @DisplayName("Comandante deve ver todos os taloes")
    void comandanteDeveVerTodosTaloes() throws Exception {
        // Arrange
        Usuario comandanteUser = new Usuario();
        comandanteUser.setId(5L);
        comandanteUser.setNome("Comandante");
        comandanteUser.setLogin("comandante");
        comandanteUser.setPerfil(Perfil.COMANDANTE);

        List<Talao> abertos = Arrays.asList(talao);
        Page<Talao> pagina = new PageImpl<>(Arrays.asList(talao));
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalMes", 10L);
        kpis.put("totalAbertos", 1L);
        kpis.put("mediaTempoAtendimento", "30min");
        kpis.put("naturezaMaisFrequente", "Patrulhamento");
        kpis.put("totalKmRodados", 150L);

        when(usuarioService.buscarPorLogin("comandante")).thenReturn(Optional.of(comandanteUser));
        when(talaoService.listarAbertos()).thenReturn(abertos);
        when(talaoService.buscarComFiltrosPaginado(any(), any(), any(), any(), any(), any(), any(Pageable.class)))
            .thenReturn(pagina);
        when(talaoService.calcularKPIs()).thenReturn(kpis);
        when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(usuarioService.listarAtivos()).thenReturn(Arrays.asList(comandanteUser));
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

        // Act & Assert - comandante vee todos (usa listarAbertos sem filtro)
        mockMvc.perform(get("/talao"))
            .andExpect(status().isOk());
        verify(talaoService, times(1)).listarAbertos();
        // Nao deve chamar buscarPorUsuariosPaginado
        verify(talaoService, never()).buscarPorUsuariosPaginado(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @WithMockUser(username = "subcomandante", roles = {"SUBCOMANDANTE"})
    @DisplayName("Subcomandante deve ver todos os taloes")
    void subcomandanteDeveVerTodosTaloes() throws Exception {
        // Arrange
        Usuario subcomandanteUser = new Usuario();
        subcomandanteUser.setId(6L);
        subcomandanteUser.setNome("Subcomandante");
        subcomandanteUser.setLogin("subcomandante");
        subcomandanteUser.setPerfil(Perfil.SUBCOMANDANTE);

        List<Talao> abertos = Arrays.asList(talao);
        Page<Talao> pagina = new PageImpl<>(Arrays.asList(talao));
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalMes", 10L);
        kpis.put("totalAbertos", 1L);
        kpis.put("mediaTempoAtendimento", "30min");
        kpis.put("naturezaMaisFrequente", "Patrulhamento");
        kpis.put("totalKmRodados", 150L);

        when(usuarioService.buscarPorLogin("subcomandante")).thenReturn(Optional.of(subcomandanteUser));
        when(talaoService.listarAbertos()).thenReturn(abertos);
        when(talaoService.buscarComFiltrosPaginado(any(), any(), any(), any(), any(), any(), any(Pageable.class)))
            .thenReturn(pagina);
        when(talaoService.calcularKPIs()).thenReturn(kpis);
        when(naturezaService.listarAtivas()).thenReturn(Arrays.asList(natureza));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(usuarioService.listarAtivos()).thenReturn(Arrays.asList(subcomandanteUser));
        when(gcmService.listarAtivos()).thenReturn(Arrays.asList(gcm));

        // Act & Assert - subcomandante vee todos
        mockMvc.perform(get("/talao"))
            .andExpect(status().isOk());
        verify(talaoService, times(1)).listarAbertos();
        // Nao deve chamar buscarPorUsuariosPaginado
        verify(talaoService, never()).buscarPorUsuariosPaginado(any(), any(), any(), any(), any(), any(), any());
    }
}
