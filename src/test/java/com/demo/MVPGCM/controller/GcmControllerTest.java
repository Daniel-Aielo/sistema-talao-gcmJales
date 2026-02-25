package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.service.GcmService;
import com.demo.MVPGCM.service.LoginRateLimitingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GcmController.class)
@DisplayName("Testes do GcmController")
class GcmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GcmService gcmService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Gcm gcm;
    private Gcm gcm2;
    private Map<String, Object> estatisticas;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Joao Silva");
        gcm.setPosto(PostoGcm.GCM);
        gcm.setSituacao(SituacaoGcm.ATIVO);
        gcm.setLotacao("Operacional");
        gcm.setAtivo(true);
        gcm.setDataAdmissao(LocalDate.of(2020, 1, 15));
        gcm.setCnhCategoria("AB");
        gcm.setCnhValidade(LocalDate.now().plusMonths(6));
        gcm.setPossuiPorteArma(true);
        gcm.setValidadePorte(LocalDate.now().plusMonths(12));
        gcm.setAptoServicoArmado(true);

        gcm2 = new Gcm();
        gcm2.setId(2L);
        gcm2.setMatricula("002");
        gcm2.setNome("Maria Santos");
        gcm2.setPosto(PostoGcm.INSPETOR);
        gcm2.setSituacao(SituacaoGcm.ATIVO);
        gcm2.setLotacao("Administrativo");
        gcm2.setAtivo(true);
        gcm2.setPossuiPorteArma(false);
        gcm2.setAptoServicoArmado(false);

        estatisticas = new LinkedHashMap<>();
        estatisticas.put("totalAtivos", 50L);
        estatisticas.put("disponiveis", 40L);
        estatisticas.put("armados", 30L);
        estatisticas.put("comAlertas", 5);
        estatisticas.put("afastados", 10L);
    }

    // ==================== TESTES DE LISTAGEM ====================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        private Page<Gcm> gcmsPage;

        @BeforeEach
        void setUpListagem() {
            gcmsPage = new PageImpl<>(Arrays.asList(gcm, gcm2));
        }

        @Test
        @DisplayName("Deve listar todos os agentes")
        @WithMockUser(roles = "ADMIN")
        void deveListarTodosAgentes() throws Exception {
            when(gcmService.listarTodosPaginado(anyInt())).thenReturn(gcmsPage);
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Arrays.asList("Operacional", "Administrativo"));
            when(gcmService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarComAlertas()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/agentes/lista"))
                .andExpect(model().attributeExists("gcms"))
                .andExpect(model().attributeExists("estatisticas"))
                .andExpect(model().attributeExists("situacoes"))
                .andExpect(model().attributeExists("postos"))
                .andExpect(model().attributeExists("lotacoes"));
        }

        @Test
        @DisplayName("Deve listar agentes com filtros")
        @WithMockUser(roles = "ADMIN")
        void deveListarAgentesComFiltros() throws Exception {
            Page<Gcm> filteredPage = new PageImpl<>(Arrays.asList(gcm));
            when(gcmService.buscarComFiltrosPaginado(eq(true), eq(SituacaoGcm.ATIVO), any(), any(), any(), anyInt()))
                .thenReturn(filteredPage);
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Arrays.asList("Operacional"));
            when(gcmService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarComAlertas()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes")
                    .param("ativo", "true")
                    .param("situacao", "ATIVO"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/agentes/lista"))
                .andExpect(model().attributeExists("gcms"));

            verify(gcmService).buscarComFiltrosPaginado(eq(true), eq(SituacaoGcm.ATIVO), any(), any(), any(), anyInt());
        }

        @Test
        @DisplayName("Deve listar agentes com busca por texto")
        @WithMockUser(roles = "ADMIN")
        void deveListarAgentesComBusca() throws Exception {
            Page<Gcm> searchPage = new PageImpl<>(Arrays.asList(gcm));
            when(gcmService.buscarComFiltrosPaginado(any(), any(), any(), any(), eq("Silva"), anyInt()))
                .thenReturn(searchPage);
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Arrays.asList("Operacional"));
            when(gcmService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarComAlertas()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes")
                    .param("busca", "Silva"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("buscaAtual", "Silva"));
        }

        @Test
        @DisplayName("Deve carregar a pagina para usuario com permissao")
        @WithMockUser(roles = "ADMIN")
        void deveCarregarPaginaParaUsuarioComPermissao() throws Exception {
            when(gcmService.listarTodosPaginado(anyInt())).thenReturn(gcmsPage);
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Arrays.asList("Operacional", "Administrativo"));
            when(gcmService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarComAlertas()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("gcms"));
        }
    }

    // ==================== TESTES DE FORMULARIO ====================

    @Nested
    @DisplayName("Testes de Formulario")
    class FormularioTests {

        @Test
        @DisplayName("Deve exibir formulario de novo agente")
        @WithMockUser(roles = "ADMIN")
        void deveExibirFormularioNovoAgente() throws Exception {
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Arrays.asList("Operacional"));
            when(gcmService.getCnhCategorias()).thenReturn(Arrays.asList("A", "B", "AB"));
            when(gcmService.getTiposSanguineos()).thenReturn(Arrays.asList("A+", "O+"));

            mockMvc.perform(get("/efetivo/agentes/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/agentes/form"))
                .andExpect(model().attributeExists("gcm"))
                .andExpect(model().attributeExists("situacoes"))
                .andExpect(model().attributeExists("postos"))
                .andExpect(model().attributeExists("cnhCategorias"))
                .andExpect(model().attributeExists("tiposSanguineos"));
        }

        @Test
        @DisplayName("Deve exibir formulario de edicao")
        @WithMockUser(roles = "ADMIN")
        void deveExibirFormularioEdicao() throws Exception {
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Arrays.asList("Operacional"));
            when(gcmService.getCnhCategorias()).thenReturn(Arrays.asList("A", "B", "AB"));
            when(gcmService.getTiposSanguineos()).thenReturn(Arrays.asList("A+", "O+"));

            mockMvc.perform(get("/efetivo/agentes/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/agentes/form"))
                .andExpect(model().attribute("gcm", gcm));
        }

        @Test
        @DisplayName("Deve redirecionar quando agente nao encontrado para edicao")
        @WithMockUser(roles = "ADMIN")
        void deveRedirecionarQuandoNaoEncontradoParaEdicao() throws Exception {
            when(gcmService.buscarPorId(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/efetivo/agentes/editar/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes"))
                .andExpect(flash().attributeExists("erro"));
        }
    }

    // ==================== TESTES DE VISUALIZACAO ====================

    @Nested
    @DisplayName("Testes de Visualizacao")
    class VisualizacaoTests {

        @Test
        @DisplayName("Deve exibir detalhes do agente")
        @WithMockUser(roles = "ADMIN")
        void deveExibirDetalhesAgente() throws Exception {
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());

            mockMvc.perform(get("/efetivo/agentes/ver/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/agentes/ver"))
                .andExpect(model().attribute("gcm", gcm))
                .andExpect(model().attributeExists("situacoes"));
        }

        @Test
        @DisplayName("Deve redirecionar quando agente nao encontrado para visualizacao")
        @WithMockUser(roles = "ADMIN")
        void deveRedirecionarQuandoNaoEncontradoParaVisualizacao() throws Exception {
            when(gcmService.buscarPorId(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/efetivo/agentes/ver/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes"))
                .andExpect(flash().attributeExists("erro"));
        }
    }

    // ==================== TESTES DE SALVAR ====================

    @Nested
    @DisplayName("Testes de Salvar")
    class SalvarTests {

        @Test
        @DisplayName("Deve salvar novo agente")
        @WithMockUser(roles = "ADMIN")
        void deveSalvarNovoAgente() throws Exception {
            when(gcmService.existeMatricula("003")).thenReturn(false);
            when(gcmService.salvar(any(Gcm.class))).thenReturn(gcm);

            mockMvc.perform(post("/efetivo/agentes/salvar")
                    .with(csrf())
                    .param("matricula", "003")
                    .param("nome", "Novo Agente")
                    .param("posto", "GCM")
                    .param("situacao", "ATIVO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(gcmService).salvar(any(Gcm.class));
        }

        @Test
        @DisplayName("Deve rejeitar matricula duplicada ao criar")
        @WithMockUser(roles = "ADMIN")
        void deveRejeitarMatriculaDuplicadaAoCriar() throws Exception {
            when(gcmService.existeMatricula("001")).thenReturn(true);

            mockMvc.perform(post("/efetivo/agentes/salvar")
                    .with(csrf())
                    .param("matricula", "001")
                    .param("nome", "Duplicado"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes/novo"))
                .andExpect(flash().attributeExists("erro"));

            verify(gcmService, never()).salvar(any());
        }

        @Test
        @DisplayName("Deve rejeitar matricula duplicada ao editar")
        @WithMockUser(roles = "ADMIN")
        void deveRejeitarMatriculaDuplicadaAoEditar() throws Exception {
            when(gcmService.existeMatriculaOutroGcm("001", 2L)).thenReturn(true);

            mockMvc.perform(post("/efetivo/agentes/salvar")
                    .with(csrf())
                    .param("id", "2")
                    .param("matricula", "001")
                    .param("nome", "Maria Santos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes/editar/2"))
                .andExpect(flash().attributeExists("erro"));

            verify(gcmService, never()).salvar(any());
        }

        @Test
        @DisplayName("Deve salvar agente com foto")
        @WithMockUser(roles = "ADMIN")
        void deveSalvarAgenteComFoto() throws Exception {
            MockMultipartFile foto = new MockMultipartFile(
                "fotoArquivo", "foto.jpg", "image/jpeg", "foto-bytes".getBytes()
            );

            when(gcmService.existeMatricula("003")).thenReturn(false);
            when(gcmService.salvarComFoto(any(Gcm.class), any())).thenReturn(gcm);

            mockMvc.perform(multipart("/efetivo/agentes/salvar")
                    .file(foto)
                    .with(csrf())
                    .param("matricula", "003")
                    .param("nome", "Agente com Foto"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes"));

            verify(gcmService).salvarComFoto(any(Gcm.class), any());
        }

        @Test
        @DisplayName("Deve manter foto existente ao editar sem nova foto")
        @WithMockUser(roles = "ADMIN")
        void deveManterFotoExistenteAoEditarSemNovaFoto() throws Exception {
            gcm.setFoto(new byte[]{1, 2, 3});
            gcm.setFotoTipo("image/jpeg");

            when(gcmService.existeMatriculaOutroGcm("001", 1L)).thenReturn(false);
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(gcmService.salvar(any(Gcm.class))).thenReturn(gcm);

            mockMvc.perform(post("/efetivo/agentes/salvar")
                    .with(csrf())
                    .param("id", "1")
                    .param("matricula", "001")
                    .param("nome", "Joao Silva Atualizado"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes"));

            verify(gcmService).salvar(any(Gcm.class));
        }
    }

    // ==================== TESTES DE ATIVAR/DESATIVAR ====================

    @Nested
    @DisplayName("Testes de Ativar/Desativar")
    class AtivarDesativarTests {

        @Test
        @DisplayName("Deve desativar agente")
        @WithMockUser(roles = "ADMIN")
        void deveDesativarAgente() throws Exception {
            mockMvc.perform(post("/efetivo/agentes/desativar/1")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(gcmService).desativar(eq(1L), anyString());
        }

        @Test
        @DisplayName("Deve ativar agente")
        @WithMockUser(roles = "ADMIN")
        void deveAtivarAgente() throws Exception {
            mockMvc.perform(post("/efetivo/agentes/ativar/1")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(gcmService).ativar(eq(1L), anyString());
        }
    }

    // ==================== TESTES DE ALTERAR SITUACAO ====================

    @Nested
    @DisplayName("Testes de Alterar Situacao")
    class AlterarSituacaoTests {

        @Test
        @DisplayName("Deve alterar situacao do agente")
        @WithMockUser(roles = "ADMIN")
        void deveAlterarSituacao() throws Exception {
            mockMvc.perform(post("/efetivo/agentes/situacao/1")
                    .with(csrf())
                    .param("situacao", "FERIAS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/efetivo/agentes/ver/1"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(gcmService).alterarSituacao(eq(1L), eq(SituacaoGcm.FERIAS), anyString());
        }
    }

    // ==================== TESTES DE FOTO ====================

    @Nested
    @DisplayName("Testes de Foto")
    class FotoTests {

        @Test
        @DisplayName("Deve retornar foto do agente")
        @WithMockUser(roles = "ADMIN")
        void deveRetornarFoto() throws Exception {
            gcm.setFoto(new byte[]{1, 2, 3, 4, 5});
            gcm.setFotoTipo("image/jpeg");

            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));

            mockMvc.perform(get("/efetivo/agentes/foto/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG));
        }

        @Test
        @DisplayName("Deve retornar 404 quando agente sem foto")
        @WithMockUser(roles = "ADMIN")
        void deveRetornar404QuandoSemFoto() throws Exception {
            gcm.setFoto(null);

            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));

            mockMvc.perform(get("/efetivo/agentes/foto/1"))
                .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Deve retornar 404 quando agente nao existe")
        @WithMockUser(roles = "ADMIN")
        void deveRetornar404QuandoAgenteNaoExiste() throws Exception {
            when(gcmService.buscarPorId(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/efetivo/agentes/foto/999"))
                .andExpect(status().isNotFound());
        }
    }

    // ==================== TESTES DE ALERTAS ====================

    @Nested
    @DisplayName("Testes de Alertas")
    class AlertasTests {

        @Test
        @DisplayName("Deve exibir pagina de alertas")
        @WithMockUser(roles = "ADMIN")
        void deveExibirPaginaAlertas() throws Exception {
            when(gcmService.listarComPorteVencendo()).thenReturn(Arrays.asList(gcm));
            when(gcmService.listarComCnhVencendo()).thenReturn(Collections.emptyList());
            when(gcmService.listarComAvaliacaoVencendo()).thenReturn(Collections.emptyList());
            when(gcmService.listarComTreinamentoTiroVencendo()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes/alertas"))
                .andExpect(status().isOk())
                .andExpect(view().name("efetivo/agentes/alertas"))
                .andExpect(model().attributeExists("porteVencendo"))
                .andExpect(model().attributeExists("cnhVencendo"))
                .andExpect(model().attributeExists("avaliacaoVencendo"))
                .andExpect(model().attributeExists("treinamentoVencendo"));
        }

        @Test
        @DisplayName("Deve exibir alertas vazios quando nao houver pendencias")
        @WithMockUser(roles = "ADMIN")
        void deveExibirAlertasVazios() throws Exception {
            when(gcmService.listarComPorteVencendo()).thenReturn(Collections.emptyList());
            when(gcmService.listarComCnhVencendo()).thenReturn(Collections.emptyList());
            when(gcmService.listarComAvaliacaoVencendo()).thenReturn(Collections.emptyList());
            when(gcmService.listarComTreinamentoTiroVencendo()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes/alertas"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("porteVencendo", Collections.emptyList()))
                .andExpect(model().attribute("cnhVencendo", Collections.emptyList()));
        }
    }

    // ==================== TESTES DE SEGURANCA ====================
    // Nota: Testes de seguranca completos requerem @SpringBootTest com contexto completo.
    // Estes testes verificam apenas o funcionamento do controller com usuarios mockados.

    @Nested
    @DisplayName("Testes de Seguranca")
    class SegurancaTests {

        private Page<Gcm> gcmsPage;

        @BeforeEach
        void setUpSeguranca() {
            gcmsPage = new PageImpl<>(Arrays.asList(gcm));
        }

        @Test
        @DisplayName("Deve permitir acesso para COMANDANTE")
        @WithMockUser(roles = "COMANDANTE")
        void devePermitirAcessoComandante() throws Exception {
            when(gcmService.listarTodosPaginado(anyInt())).thenReturn(gcmsPage);
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Collections.emptyList());
            when(gcmService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarComAlertas()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes"))
                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Deve permitir acesso para SUBCOMANDANTE")
        @WithMockUser(roles = "SUBCOMANDANTE")
        void devePermitirAcessoSubcomandante() throws Exception {
            when(gcmService.listarTodosPaginado(anyInt())).thenReturn(gcmsPage);
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Collections.emptyList());
            when(gcmService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarComAlertas()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes"))
                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Deve permitir acesso para CORREGEDOR")
        @WithMockUser(roles = "CORREGEDOR")
        void devePermitirAcessoCorregedor() throws Exception {
            when(gcmService.listarTodosPaginado(anyInt())).thenReturn(gcmsPage);
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Collections.emptyList());
            when(gcmService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarComAlertas()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes"))
                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Deve permitir acesso para ADMIN")
        @WithMockUser(roles = "ADMIN")
        void devePermitirAcessoAdmin() throws Exception {
            when(gcmService.listarTodosPaginado(anyInt())).thenReturn(gcmsPage);
            when(gcmService.getSituacoesDisponiveis()).thenReturn(SituacaoGcm.values());
            when(gcmService.getPostosDisponiveis()).thenReturn(PostoGcm.values());
            when(gcmService.listarLotacoes()).thenReturn(Collections.emptyList());
            when(gcmService.getEstatisticasGerais()).thenReturn(estatisticas);
            when(gcmService.listarComAlertas()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/efetivo/agentes"))
                .andExpect(status().isOk());
        }
    }
}
