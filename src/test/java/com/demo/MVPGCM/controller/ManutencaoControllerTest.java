package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.frota.controller.ManutencaoController;

import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.service.LoginRateLimitingService;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ManutencaoController.class)
@DisplayName("Testes do ManutencaoController")
class ManutencaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManutencaoService manutencaoService;

    @MockBean
    private ViaturaService viaturaService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    @MockBean
    private UsuarioService usuarioService;

    private Viatura viatura;
    private Manutencao manutencao;
    private Map<String, Object> kpis;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("J01");
        viatura.setPlaca("ABC-1234");
        viatura.setModelo("Spin");

        manutencao = new Manutencao();
        manutencao.setId(1L);
        manutencao.setViatura(viatura);
        manutencao.setTipo("Troca de Óleo");
        manutencao.setCategoria("PREVENTIVA");
        manutencao.setPrioridade("MEDIA");
        manutencao.setData(LocalDate.now());
        manutencao.setCusto(new BigDecimal("150.00"));
        manutencao.setConcluida(false);

        kpis = new LinkedHashMap<>();
        kpis.put("totalPendentes", 1L);
        kpis.put("totalConcluidas", 5L);
        kpis.put("totalAtrasadas", 0);
        kpis.put("totalProximas", 0);
        kpis.put("totalAgendadas", 0);
        kpis.put("custoMes", BigDecimal.ZERO);
        kpis.put("custoAno", BigDecimal.ZERO);
        kpis.put("mediaCusto", BigDecimal.ZERO);
        kpis.put("custoMesAnterior", BigDecimal.ZERO);
        kpis.put("variacaoCusto", BigDecimal.ZERO);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve listar manutenções com sucesso")
    void deveListarManutencoes() throws Exception {
        // Arrange
        when(manutencaoService.listarTodas()).thenReturn(Arrays.asList(manutencao));
        when(manutencaoService.getKPIs()).thenReturn(kpis);
        when(manutencaoService.getContagemPorTipo()).thenReturn(new LinkedHashMap<>());
        when(manutencaoService.getCustoPorTipo()).thenReturn(new LinkedHashMap<>());
        when(manutencaoService.listarAtrasadas()).thenReturn(new ArrayList<>());
        when(manutencaoService.listarProximasVencer(7)).thenReturn(new ArrayList<>());
        when(manutencaoService.calcularCustoTotal(any())).thenReturn(new BigDecimal("150.00"));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(manutencaoService.getTiposPadrao()).thenReturn(Arrays.asList("Troca de Óleo"));
        when(manutencaoService.getCategorias()).thenReturn(Arrays.asList("PREVENTIVA", "CORRETIVA"));

        // Act & Assert
        mockMvc.perform(get("/manutencoes"))
                .andExpect(status().isOk())
                .andExpect(view().name("manutencoes/lista"))
                .andExpect(model().attributeExists("manutencoes"))
                .andExpect(model().attributeExists("kpis"))
                .andExpect(model().attributeExists("viaturas"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve exibir formulário de nova manutenção")
    void deveExibirFormularioNova() throws Exception {
        // Arrange
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(manutencaoService.getTiposPadrao()).thenReturn(Arrays.asList("Troca de Óleo"));
        when(manutencaoService.getCategorias()).thenReturn(Arrays.asList("PREVENTIVA", "CORRETIVA"));
        when(manutencaoService.getPrioridades()).thenReturn(Arrays.asList("BAIXA", "MEDIA", "ALTA", "URGENTE"));

        // Act & Assert
        mockMvc.perform(get("/manutencoes/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("manutencoes/form"))
                .andExpect(model().attributeExists("manutencao"))
                .andExpect(model().attributeExists("viaturas"))
                .andExpect(model().attributeExists("tipos"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve exibir formulário de edição")
    void deveExibirFormularioEdicao() throws Exception {
        // Arrange
        when(manutencaoService.buscarPorId(1L)).thenReturn(Optional.of(manutencao));
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(manutencaoService.getTiposPadrao()).thenReturn(Arrays.asList("Troca de Óleo"));
        when(manutencaoService.getCategorias()).thenReturn(Arrays.asList("PREVENTIVA", "CORRETIVA"));
        when(manutencaoService.getPrioridades()).thenReturn(Arrays.asList("BAIXA", "MEDIA", "ALTA", "URGENTE"));

        // Act & Assert
        mockMvc.perform(get("/manutencoes/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("manutencoes/form"))
                .andExpect(model().attributeExists("manutencao"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve redirecionar quando manutenção não encontrada para edição")
    void deveRedirecionarQuandoNaoEncontrada() throws Exception {
        // Arrange
        when(manutencaoService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/manutencoes/editar/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manutencoes"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve salvar manutenção com sucesso")
    void deveSalvarManutencao() throws Exception {
        // Arrange
        when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
        when(manutencaoService.salvar(any(Manutencao.class))).thenReturn(manutencao);

        // Act & Assert
        mockMvc.perform(post("/manutencoes/salvar")
                        .with(csrf())
                        .param("viaturaId", "1")
                        .param("tipo", "Troca de Óleo")
                        .param("categoria", "PREVENTIVA")
                        .param("data", LocalDate.now().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manutencoes"))
                .andExpect(flash().attributeExists("mensagem"));

        verify(manutencaoService, times(1)).salvar(any(Manutencao.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve concluir manutenção")
    void deveConcluirManutencao() throws Exception {
        // Arrange
        doNothing().when(manutencaoService).marcarConcluida(1L);

        // Act & Assert
        mockMvc.perform(get("/manutencoes/concluir/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manutencoes"))
                .andExpect(flash().attributeExists("mensagem"));

        verify(manutencaoService, times(1)).marcarConcluida(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve reabrir manutenção")
    void deveReabrirManutencao() throws Exception {
        // Arrange
        doNothing().when(manutencaoService).reabrirManutencao(1L);

        // Act & Assert
        mockMvc.perform(get("/manutencoes/reabrir/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manutencoes"))
                .andExpect(flash().attributeExists("mensagem"));

        verify(manutencaoService, times(1)).reabrirManutencao(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve excluir manutenção")
    void deveExcluirManutencao() throws Exception {
        // Arrange
        doNothing().when(manutencaoService).excluir(1L);

        // Act & Assert
        mockMvc.perform(post("/manutencoes/excluir/1")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manutencoes"))
                .andExpect(flash().attributeExists("mensagem"));

        verify(manutencaoService, times(1)).excluir(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve exibir detalhes da manutenção")
    void deveExibirDetalhes() throws Exception {
        // Arrange
        when(manutencaoService.buscarPorId(1L)).thenReturn(Optional.of(manutencao));
        when(manutencaoService.listarPorViatura(1L)).thenReturn(Arrays.asList(manutencao));
        when(manutencaoService.getUltimaManutencaoPorTipo(1L, "Troca de Óleo"))
                .thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/manutencoes/ver/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("manutencoes/ver"))
                .andExpect(model().attributeExists("manutencao"))
                .andExpect(model().attributeExists("historicoViatura"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve listar manutenções atrasadas")
    void deveListarAtrasadas() throws Exception {
        // Arrange
        when(manutencaoService.listarAtrasadas()).thenReturn(Arrays.asList(manutencao));
        when(manutencaoService.getKPIs()).thenReturn(kpis);
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(manutencaoService.getTiposPadrao()).thenReturn(Arrays.asList("Troca de Óleo"));
        when(manutencaoService.getCategorias()).thenReturn(Arrays.asList("PREVENTIVA", "CORRETIVA"));

        // Act & Assert
        mockMvc.perform(get("/manutencoes/atrasadas"))
                .andExpect(status().isOk())
                .andExpect(view().name("manutencoes/lista"))
                .andExpect(model().attribute("filtroAtrasadas", true));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve listar manutenções agendadas")
    void deveListarAgendadas() throws Exception {
        // Arrange
        when(manutencaoService.listarAgendadas()).thenReturn(Arrays.asList(manutencao));
        when(manutencaoService.getKPIs()).thenReturn(kpis);
        when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));
        when(manutencaoService.getTiposPadrao()).thenReturn(Arrays.asList("Troca de Óleo"));
        when(manutencaoService.getCategorias()).thenReturn(Arrays.asList("PREVENTIVA", "CORRETIVA"));

        // Act & Assert
        mockMvc.perform(get("/manutencoes/agendadas"))
                .andExpect(status().isOk())
                .andExpect(view().name("manutencoes/lista"))
                .andExpect(model().attribute("filtroAgendadas", true));
    }

    @Test
    @DisplayName("Deve retornar erro de autenticação quando não autenticado")
    void deveRetornarErroQuandoNaoAutenticado() throws Exception {
        // Spring Security com @WebMvcTest retorna 401 (Unauthorized) por padrão
        mockMvc.perform(get("/manutencoes"))
                .andExpect(status().isUnauthorized());
    }
}
