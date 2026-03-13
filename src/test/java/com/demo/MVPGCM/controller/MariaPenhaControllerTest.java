package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.mariapenha.controller.MariaPenhaController;
import com.demo.MVPGCM.modules.mariapenha.model.VisitaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.OcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.MedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.mariapenha.model.AgressorMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.VinculoAgressor;
import com.demo.MVPGCM.modules.mariapenha.model.TipoMedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.StatusMedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoVisita;
import com.demo.MVPGCM.modules.mariapenha.model.TipoOcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.service.MariaPenhaService;
import com.demo.MVPGCM.repository.UsuarioRepository;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.service.LoginRateLimitingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MariaPenhaController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
@DisplayName("Testes do MariaPenhaController")
class MariaPenhaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MariaPenhaService mariaPenhaService;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private VitimaMariaPenha vitima;
    private AgressorMariaPenha agressor;
    private MedidaProtetiva medida;
    private VisitaMariaPenha visita;
    private OcorrenciaMariaPenha ocorrencia;
    private Gcm gcm;

    @BeforeEach
    void setUp() {
        // Setup vitima
        vitima = new VitimaMariaPenha();
        vitima.setId(1L);
        vitima.setNome("Maria Silva");
        vitima.setCpf("12345678901");
        vitima.setTelefone("17999999999");
        vitima.setEndereco("Rua das Flores, 123");
        vitima.setBairro("Centro");
        vitima.setAtiva(true);
        vitima.setLatitude(-20.7889);
        vitima.setLongitude(-49.3794);

        // Setup agressor
        agressor = new AgressorMariaPenha();
        agressor.setId(1L);
        agressor.setNome("Jose da Silva");
        agressor.setVitima(vitima);
        agressor.setVinculo(VinculoAgressor.EX_COMPANHEIRO);
        agressor.setHistoricoViolencia(true);
        agressor.setPreso(false);

        // Setup GCM
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setNome("GCM Teste");
        gcm.setMatricula("001");
        gcm.setAtivo(true);

        // Setup medida protetiva
        medida = new MedidaProtetiva();
        medida.setId(1L);
        medida.setVitima(vitima);
        medida.setAgressor(agressor);
        medida.setNumeroProcesso("1234567-00.2024.8.26.0000");
        medida.setTipo(TipoMedidaProtetiva.AFASTAMENTO_LAR);
        medida.setStatus(StatusMedidaProtetiva.VIGENTE);
        medida.setDataExpedicao(LocalDate.now().minusDays(30));
        medida.setDataValidade(LocalDate.now().plusDays(150));

        // Setup visita
        visita = new VisitaMariaPenha();
        visita.setId(1L);
        visita.setVitima(vitima);
        visita.setGcm(gcm);
        visita.setDataHora(LocalDateTime.now());
        visita.setSituacao(SituacaoVisita.VITIMA_BEM);
        visita.setObservacoes("Visita de rotina realizada");

        // Setup ocorrencia
        ocorrencia = new OcorrenciaMariaPenha();
        ocorrencia.setId(1L);
        ocorrencia.setVitima(vitima);
        ocorrencia.setGcm(gcm);
        ocorrencia.setDataHora(LocalDateTime.now());
        ocorrencia.setTipo(TipoOcorrenciaMariaPenha.DESCUMPRIMENTO_MEDIDA);
        ocorrencia.setDescricao("Agressor foi visto proximo a residencia");
    }

    // ============================================
    // DASHBOARD
    // ============================================

    @Test
    @DisplayName("Deve carregar dashboard com KPIs e alertas")
    void deveCarregarDashboard() throws Exception {
        // Arrange
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalVitimas", 50L);
        kpis.put("vitimasComMedida", 40L);
        kpis.put("medidasVigentes", 30L);
        kpis.put("medidasProximasVencer", 5L);
        kpis.put("visitasHoje", 10L);
        kpis.put("visitasMes", 100L);
        kpis.put("vitimasVisitadasMes", 45L);
        kpis.put("ocorrenciasHoje", 2L);
        kpis.put("ocorrenciasMes", 20L);
        kpis.put("descumprimentos", 3L);
        kpis.put("prisoes", 1L);
        kpis.put("alertasUrgentes", 2L);
        kpis.put("acompanhamentosPendentes", 5L);
        kpis.put("agressoresPerigosos", 10L);

        List<Map<String, Object>> alertas = new ArrayList<>();
        Map<String, Object> alerta = new HashMap<>();
        alerta.put("tipo", "URGENTE");
        alerta.put("cor", "danger");
        alerta.put("icone", "exclamation-triangle");
        alerta.put("titulo", "Visita Urgente");
        alerta.put("mensagem", "Vitima requer visita urgente");
        alerta.put("vitimaId", 1L);
        alertas.add(alerta);

        when(mariaPenhaService.getKPIs()).thenReturn(kpis);
        when(mariaPenhaService.getAlertas()).thenReturn(alertas);
        when(mariaPenhaService.listarVitimasPorPrioridade()).thenReturn(Arrays.asList(vitima));
        when(mariaPenhaService.listarVisitasHoje()).thenReturn(Arrays.asList(visita));
        when(mariaPenhaService.listarOcorrenciasGraves()).thenReturn(Arrays.asList(ocorrencia));

        // Act & Assert
        mockMvc.perform(get("/maria-penha"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/dashboard"))
                .andExpect(model().attributeExists("kpis"))
                .andExpect(model().attributeExists("alertas"))
                .andExpect(model().attributeExists("vitimasPrioridade"))
                .andExpect(model().attributeExists("visitasHoje"));

        verify(mariaPenhaService).getKPIs();
        verify(mariaPenhaService).getAlertas();
    }

    // ============================================
    // VITIMAS
    // ============================================

    @Test
    @DisplayName("Deve listar vitimas com paginacao")
    void deveListarVitimas() throws Exception {
        // Arrange
        Page<VitimaMariaPenha> pagina = new PageImpl<>(Arrays.asList(vitima), PageRequest.of(0, 30), 1);
        Map<String, Long> contadores = new HashMap<>();
        contadores.put("urgentes", 1L);
        contadores.put("atrasadas", 0L);
        contadores.put("emDia", 0L);
        contadores.put("pendentes", 0L);
        contadores.put("total", 1L);
        when(mariaPenhaService.getContadoresVitimasPorStatus()).thenReturn(contadores);
        when(mariaPenhaService.listarVitimasPorStatusFiltradoPaginado(any(), any(), any())).thenReturn(pagina);

        // Act & Assert
        mockMvc.perform(get("/maria-penha/vitimas"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/vitimas/lista"))
                .andExpect(model().attributeExists("vitimas"))
                .andExpect(model().attributeExists("total"));

        verify(mariaPenhaService).listarVitimasPorStatusFiltradoPaginado(any(), any(), any());
    }

    @Test
    @DisplayName("Deve listar vitimas com filtro por bairro")
    void deveListarVitimasComFiltro() throws Exception {
        // Arrange
        Page<VitimaMariaPenha> pagina = new PageImpl<>(Arrays.asList(vitima));
        Map<String, Long> contadores = new HashMap<>();
        contadores.put("urgentes", 1L);
        contadores.put("atrasadas", 0L);
        contadores.put("emDia", 0L);
        contadores.put("pendentes", 0L);
        contadores.put("total", 1L);
        when(mariaPenhaService.getContadoresVitimasPorStatus()).thenReturn(contadores);
        when(mariaPenhaService.listarVitimasPorStatusFiltradoPaginado(eq("URGENTE"), eq("Maria"), any())).thenReturn(pagina);

        // Act & Assert
        mockMvc.perform(get("/maria-penha/vitimas")
                        .param("situacao", "URGENTE")
                        .param("busca", "Maria"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("situacaoFiltro", "URGENTE"))
                .andExpect(model().attribute("busca", "Maria"));
    }

    @Test
    @DisplayName("Deve exibir formulario de nova vitima")
    void deveExibirFormularioNovaVitima() throws Exception {
        // Arrange
        when(mariaPenhaService.getBairros()).thenReturn(Arrays.asList("Centro"));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/vitimas/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/vitimas/form"))
                .andExpect(model().attributeExists("vitima"))
                .andExpect(model().attributeExists("bairros"));
    }

    @Test
    @DisplayName("Deve visualizar detalhes da vitima")
    void deveVisualizarVitima() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimaPorId(1L)).thenReturn(Optional.of(vitima));
        when(mariaPenhaService.listarAgressoresPorVitima(1L)).thenReturn(Arrays.asList(agressor));
        when(mariaPenhaService.listarMedidasPorVitima(1L)).thenReturn(Arrays.asList(medida));
        when(mariaPenhaService.listarVisitasPorVitima(1L)).thenReturn(Arrays.asList(visita));
        when(mariaPenhaService.listarOcorrenciasPorVitima(1L)).thenReturn(Arrays.asList(ocorrencia));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/vitimas/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/vitimas/ver"))
                .andExpect(model().attributeExists("vitima"))
                .andExpect(model().attributeExists("agressores"))
                .andExpect(model().attributeExists("medidas"))
                .andExpect(model().attributeExists("visitas"));
    }

    @Test
    @DisplayName("Deve redirecionar quando vitima nao encontrada")
    void deveRedirecionarQuandoVitimaNaoEncontrada() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimaPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/maria-penha/vitimas/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/vitimas"));
    }

    @Test
    @DisplayName("Deve salvar vitima com sucesso")
    void deveSalvarVitima() throws Exception {
        // Arrange
        when(mariaPenhaService.salvarVitima(any(VitimaMariaPenha.class))).thenReturn(vitima);

        // Act & Assert
        mockMvc.perform(post("/maria-penha/vitimas/salvar")
                        .with(csrf())
                        .param("nome", "Maria Silva")
                        .param("cpf", "12345678901")
                        .param("telefone", "17999999999")
                        .param("endereco", "Rua das Flores, 123")
                        .param("bairro", "Centro"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/vitimas"))
                .andExpect(flash().attributeExists("mensagem"));

        verify(mariaPenhaService).salvarVitima(any(VitimaMariaPenha.class));
    }

    @Test
    @DisplayName("Deve ativar vitima")
    void deveAtivarVitima() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/maria-penha/vitimas/1/ativar")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/vitimas/1"));

        verify(mariaPenhaService).ativarVitima(1L);
    }

    @Test
    @DisplayName("Deve desativar vitima")
    void deveDesativarVitima() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/maria-penha/vitimas/1/desativar")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/vitimas/1"));

        verify(mariaPenhaService).desativarVitima(1L);
    }

    @Test
    @DisplayName("Deve marcar vitima como urgente")
    void deveMarcarVitimaUrgente() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/maria-penha/vitimas/1/marcar-urgente")
                        .with(csrf())
                        .param("motivo", "Agressor foi visto proximo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/vitimas/1"));

        verify(mariaPenhaService).marcarVisitaUrgente(1L, "Agressor foi visto proximo");
    }

    // ============================================
    // MEDIDAS PROTETIVAS
    // ============================================

    @Test
    @DisplayName("Deve listar medidas protetivas")
    void deveListarMedidas() throws Exception {
        // Arrange
        Page<MedidaProtetiva> pagina = new PageImpl<>(Arrays.asList(medida));
        Map<String, Long> kpis = new HashMap<>();
        kpis.put("vigentes", 1L);
        kpis.put("proximasVencer", 0L);
        kpis.put("vencidas", 0L);
        kpis.put("total", 1L);
        when(mariaPenhaService.buscarMedidasComFiltros(any(), any(), any(), any(), any())).thenReturn(pagina);
        when(mariaPenhaService.getKPIsMedidasProtetivas()).thenReturn(kpis);
        when(mariaPenhaService.getStatusMedidaProtetiva()).thenReturn(Arrays.asList(StatusMedidaProtetiva.values()));
        when(mariaPenhaService.getTiposMedidaProtetiva()).thenReturn(Arrays.asList(TipoMedidaProtetiva.values()));
        when(mariaPenhaService.listarVitimasAtivas()).thenReturn(Arrays.asList(vitima));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/medidas"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/medidas/lista"))
                .andExpect(model().attributeExists("medidas"))
                .andExpect(model().attributeExists("statusList"))
                .andExpect(model().attributeExists("tiposList"));
    }

    @Test
    @DisplayName("Deve exibir formulario de nova medida")
    void deveExibirFormularioNovaMedida() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimaPorId(1L)).thenReturn(Optional.of(vitima));
        when(mariaPenhaService.getTiposMedidaProtetiva()).thenReturn(Arrays.asList(TipoMedidaProtetiva.values()));
        when(mariaPenhaService.getStatusMedidaProtetiva()).thenReturn(Arrays.asList(StatusMedidaProtetiva.values()));
        when(mariaPenhaService.listarAgressoresPorVitima(1L)).thenReturn(Arrays.asList(agressor));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/vitimas/1/medidas/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/medidas/form"))
                .andExpect(model().attributeExists("medida"))
                .andExpect(model().attributeExists("vitima"))
                .andExpect(model().attributeExists("tiposList"));
    }

    @Test
    @DisplayName("Deve salvar medida protetiva")
    void deveSalvarMedida() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimaPorId(1L)).thenReturn(Optional.of(vitima));
        when(mariaPenhaService.buscarAgressorPorId(1L)).thenReturn(Optional.of(agressor));
        when(mariaPenhaService.salvarMedida(any(MedidaProtetiva.class))).thenReturn(medida);

        // Act & Assert
        mockMvc.perform(post("/maria-penha/medidas/salvar")
                        .with(csrf())
                        .param("vitimaId", "1")
                        .param("agressorId", "1")
                        .param("numeroProcesso", "1234567-00.2024.8.26.0000")
                        .param("tipo", "AFASTAMENTO_LAR")
                        .param("status", "VIGENTE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/vitimas/1"));

        verify(mariaPenhaService).salvarMedida(any(MedidaProtetiva.class));
    }

    // ============================================
    // VISITAS
    // ============================================

    @Test
    @DisplayName("Deve listar visitas com filtros")
    void deveListarVisitas() throws Exception {
        // Arrange
        Page<VisitaMariaPenha> pagina = new PageImpl<>(Arrays.asList(visita));
        when(mariaPenhaService.buscarVisitasComFiltros(any(), any(), any(), any(), any(), any())).thenReturn(pagina);
        when(mariaPenhaService.getSituacoesVisita()).thenReturn(Arrays.asList(SituacaoVisita.values()));
        when(mariaPenhaService.listarVitimasAtivas()).thenReturn(Arrays.asList(vitima));
        when(mariaPenhaService.getGcmsAtivos()).thenReturn(Arrays.asList(gcm));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/visitas"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/visitas/lista"))
                .andExpect(model().attributeExists("visitas"))
                .andExpect(model().attributeExists("situacoesList"));
    }

    @Test
    @DisplayName("Deve exibir formulario de nova visita")
    void deveExibirFormularioNovaVisita() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimaPorId(1L)).thenReturn(Optional.of(vitima));
        when(mariaPenhaService.getSituacoesVisita()).thenReturn(Arrays.asList(SituacaoVisita.values()));
        when(mariaPenhaService.getGcmsAtivos()).thenReturn(Arrays.asList(gcm));
        when(mariaPenhaService.getViaturasAtivas()).thenReturn(new ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/maria-penha/vitimas/1/visitas/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/visitas/form"))
                .andExpect(model().attributeExists("visita"))
                .andExpect(model().attributeExists("vitima"));
    }

    @Test
    @DisplayName("Deve salvar visita com coordenadas GPS")
    void deveSalvarVisitaComGPS() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimaPorId(1L)).thenReturn(Optional.of(vitima));
        when(mariaPenhaService.getGcmsAtivos()).thenReturn(Arrays.asList(gcm));
        when(mariaPenhaService.getViaturasAtivas()).thenReturn(new ArrayList<>());
        when(mariaPenhaService.salvarVisita(any(VisitaMariaPenha.class))).thenReturn(visita);

        // Act & Assert
        mockMvc.perform(post("/maria-penha/visitas/salvar")
                        .with(csrf())
                        .param("vitimaId", "1")
                        .param("gcmId", "1")
                        .param("situacao", "VITIMA_BEM")
                        .param("observacoes", "Tudo em ordem")
                        .param("latitude", "-20.7889")
                        .param("longitude", "-49.3794"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/vitimas/1"));

        verify(mariaPenhaService).salvarVisita(any(VisitaMariaPenha.class));
    }

    @Test
    @DisplayName("Deve visualizar detalhes da visita")
    void deveVisualizarVisita() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVisitaPorId(1L)).thenReturn(Optional.of(visita));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/visitas/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/visitas/ver"))
                .andExpect(model().attributeExists("visita"));
    }

    // ============================================
    // OCORRENCIAS
    // ============================================

    @Test
    @DisplayName("Deve listar ocorrencias")
    void deveListarOcorrencias() throws Exception {
        // Arrange
        Page<OcorrenciaMariaPenha> pagina = new PageImpl<>(Arrays.asList(ocorrencia));
        when(mariaPenhaService.buscarOcorrenciasComFiltros(any(), any(), any(), any(), any())).thenReturn(pagina);
        when(mariaPenhaService.getTiposOcorrencia()).thenReturn(Arrays.asList(TipoOcorrenciaMariaPenha.values()));
        when(mariaPenhaService.listarVitimasAtivas()).thenReturn(Arrays.asList(vitima));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/ocorrencias"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/ocorrencias/lista"))
                .andExpect(model().attributeExists("ocorrencias"))
                .andExpect(model().attributeExists("tiposList"));
    }

    @Test
    @DisplayName("Deve exibir formulario de nova ocorrencia")
    void deveExibirFormularioNovaOcorrencia() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimaPorId(1L)).thenReturn(Optional.of(vitima));
        when(mariaPenhaService.getTiposOcorrencia()).thenReturn(Arrays.asList(TipoOcorrenciaMariaPenha.values()));
        when(mariaPenhaService.getGcmsAtivos()).thenReturn(Arrays.asList(gcm));
        when(mariaPenhaService.listarAgressoresPorVitima(1L)).thenReturn(Arrays.asList(agressor));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/vitimas/1/ocorrencias/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/ocorrencias/form"))
                .andExpect(model().attributeExists("ocorrencia"))
                .andExpect(model().attributeExists("vitima"))
                .andExpect(model().attributeExists("agressores"));
    }

    @Test
    @DisplayName("Deve salvar ocorrencia")
    void deveSalvarOcorrencia() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimaPorId(1L)).thenReturn(Optional.of(vitima));
        when(mariaPenhaService.getGcmsAtivos()).thenReturn(Arrays.asList(gcm));
        when(mariaPenhaService.salvarOcorrencia(any(OcorrenciaMariaPenha.class))).thenReturn(ocorrencia);

        // Act & Assert
        mockMvc.perform(post("/maria-penha/ocorrencias/salvar")
                        .with(csrf())
                        .param("vitimaId", "1")
                        .param("gcmId", "1")
                        .param("tipo", "DESCUMPRIMENTO_MEDIDA")
                        .param("descricao", "Agressor foi visto proximo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/vitimas/1"));

        verify(mariaPenhaService).salvarOcorrencia(any(OcorrenciaMariaPenha.class));
    }

    @Test
    @DisplayName("Deve concluir acompanhamento de ocorrencia")
    void deveConcluirAcompanhamento() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/maria-penha/ocorrencias/1/concluir-acompanhamento")
                        .with(csrf())
                        .param("observacoes", "Situacao resolvida"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/maria-penha/ocorrencias/1"));

        verify(mariaPenhaService).concluirAcompanhamento(1L, "Situacao resolvida");
    }

    // ============================================
    // API ENDPOINTS
    // ============================================

    @Test
    @DisplayName("Deve retornar KPIs via API")
    void deveRetornarKPIsAPI() throws Exception {
        // Arrange
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalVitimas", 50L);
        kpis.put("medidasVigentes", 30L);
        when(mariaPenhaService.getKPIs()).thenReturn(kpis);

        // Act & Assert
        mockMvc.perform(get("/maria-penha/api/kpis"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalVitimas").value(50))
                .andExpect(jsonPath("$.medidasVigentes").value(30));
    }

    @Test
    @DisplayName("Deve retornar alertas via API")
    void deveRetornarAlertasAPI() throws Exception {
        // Arrange
        List<Map<String, Object>> alertas = new ArrayList<>();
        Map<String, Object> alerta = new HashMap<>();
        alerta.put("tipo", "URGENTE");
        alerta.put("mensagem", "Vitima requer visita");
        alertas.add(alerta);
        when(mariaPenhaService.getAlertas()).thenReturn(alertas);

        // Act & Assert
        mockMvc.perform(get("/maria-penha/api/alertas"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].tipo").value("URGENTE"));
    }

    @Test
    @DisplayName("Deve buscar vitimas por termo via API")
    void deveBuscarVitimasAPI() throws Exception {
        // Arrange
        when(mariaPenhaService.buscarVitimasPorNomeOuCpf("Maria")).thenReturn(Arrays.asList(vitima));

        // Act & Assert
        mockMvc.perform(get("/maria-penha/api/buscar-vitimas")
                        .param("termo", "Maria"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].nome").value("Maria Silva"));
    }

    @Test
    @DisplayName("Deve retornar vitimas para mapa via API")
    void deveRetornarVitimasParaMapa() throws Exception {
        // Arrange
        List<Map<String, Object>> vitimasMapa = new ArrayList<>();
        Map<String, Object> item = new HashMap<>();
        item.put("id", 1L);
        item.put("nome", "Maria Silva");
        item.put("latitude", -20.7889);
        item.put("longitude", -49.3794);
        vitimasMapa.add(item);
        when(mariaPenhaService.getVitimasParaMapa()).thenReturn(vitimasMapa);

        // Act & Assert
        mockMvc.perform(get("/maria-penha/api/vitimas-mapa"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].latitude").value(-20.7889))
                .andExpect(jsonPath("$[0].longitude").value(-49.3794));
    }

    // ============================================
    // MAPA
    // ============================================

    @Test
    @DisplayName("Deve exibir pagina de mapa")
    void deveExibirMapa() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/maria-penha/mapa"))
                .andExpect(status().isOk())
                .andExpect(view().name("maria-penha/mapa"));
    }
}
