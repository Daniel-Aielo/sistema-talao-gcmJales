package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.corregedoria.model.StatusSindicancia;
import com.demo.MVPGCM.modules.corregedoria.controller.CorregedoriaController;
import com.demo.MVPGCM.modules.corregedoria.model.StatusPAD;
import com.demo.MVPGCM.modules.corregedoria.model.StatusDenuncia;
import com.demo.MVPGCM.modules.corregedoria.model.TipoPenalidade;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.Penalidade;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.modules.corregedoria.service.PenalidadeService;
import com.demo.MVPGCM.modules.corregedoria.service.PADService;
import com.demo.MVPGCM.modules.corregedoria.service.SindicanciaService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.service.DenunciaService;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.TipoDenuncia;
import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.service.LoginRateLimitingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

@WebMvcTest(CorregedoriaController.class)
@DisplayName("Testes do CorregedoriaController")
class CorregedoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DenunciaService denunciaService;

    @MockBean
    private SindicanciaService sindicanciaService;

    @MockBean
    private PADService padService;

    @MockBean
    private PenalidadeService penalidadeService;

    @MockBean
    private GcmService gcmService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    @MockBean
    private AuditoriaCorregedoriaService auditoriaService;

    private Usuario usuarioCorregedor;
    private Usuario usuarioOperador;
    private Gcm gcm;
    private Gcm gcm2;
    private Denuncia denuncia;
    private Sindicancia sindicancia;
    private PAD pad;
    private Penalidade penalidade;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);

        gcm2 = new Gcm();
        gcm2.setId(2L);
        gcm2.setMatricula("002");
        gcm2.setNome("Santos");
        gcm2.setAtivo(true);

        usuarioCorregedor = new Usuario();
        usuarioCorregedor.setId(1L);
        usuarioCorregedor.setNome("Corregedor");
        usuarioCorregedor.setLogin("corregedor");
        usuarioCorregedor.setPerfil(Perfil.CORREGEDOR);
        usuarioCorregedor.setAtivo(true);

        usuarioOperador = new Usuario();
        usuarioOperador.setId(2L);
        usuarioOperador.setNome("Operador");
        usuarioOperador.setLogin("operador");
        usuarioOperador.setPerfil(Perfil.AGENTE);
        usuarioOperador.setAtivo(true);

        denuncia = new Denuncia();
        denuncia.setId(1L);
        denuncia.setProtocolo("DEN-20260223-001");
        denuncia.setTipo(TipoDenuncia.EXTERNA);
        denuncia.setGcmDenunciado(gcm);
        denuncia.setDescricao("Descricao da denuncia com mais de vinte caracteres");
        denuncia.setDataRecebimento(LocalDateTime.now());
        denuncia.setStatus(StatusDenuncia.RECEBIDA);

        sindicancia = new Sindicancia();
        sindicancia.setId(1L);
        sindicancia.setNumero("SIN-2026-001");
        sindicancia.setGcmSindicado(gcm);
        sindicancia.setGcmSindicante(gcm2);
        sindicancia.setDataAbertura(LocalDate.now());
        sindicancia.setPrazo(LocalDate.now().plusDays(30));
        sindicancia.setFatos("Fatos da sindicancia com mais de vinte caracteres");
        sindicancia.setStatus(StatusSindicancia.EM_ANDAMENTO);

        pad = new PAD();
        pad.setId(1L);
        pad.setNumero("PAD-2026-001");
        pad.setGcmAcusado(gcm);
        pad.setGcmRelator(gcm2);
        pad.setDataInstauracao(LocalDate.now());
        pad.setPrazo(LocalDate.now().plusDays(60));
        pad.setFatos("Fatos do PAD com mais de vinte caracteres");
        pad.setStatus(StatusPAD.INSTAURADO);

        penalidade = new Penalidade();
        penalidade.setId(1L);
        penalidade.setGcm(gcm);
        penalidade.setTipo(TipoPenalidade.ADVERTENCIA_ESCRITA);
        penalidade.setDataAplicacao(LocalDate.now());
        penalidade.setFundamentacao("Fundamentacao da penalidade com mais de vinte caracteres");
    }

    // ========== TESTES DE ACESSO ==========

    @Test
    @DisplayName("Deve redirecionar usuario nao autorizado para home")
    @WithMockUser(username = "operador", roles = {"AGENTE"})
    void deveRedirecionarUsuarioNaoAutorizado() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuarioOperador));

        // Act & Assert
        mockMvc.perform(get("/corregedoria"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Deve redirecionar usuario nao autorizado na lista de denuncias")
    @WithMockUser(username = "operador", roles = {"AGENTE"})
    void deveRedirecionarNaoAutorizadoDenuncias() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuarioOperador));

        // Act & Assert
        mockMvc.perform(get("/corregedoria/denuncias"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Deve redirecionar usuario nao autorizado na lista de sindicancias")
    @WithMockUser(username = "operador", roles = {"AGENTE"})
    void deveRedirecionarNaoAutorizadoSindicancias() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuarioOperador));

        // Act & Assert
        mockMvc.perform(get("/corregedoria/sindicancias"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Deve redirecionar usuario nao autorizado na lista de PADs")
    @WithMockUser(username = "operador", roles = {"AGENTE"})
    void deveRedirecionarNaoAutorizadoPADs() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuarioOperador));

        // Act & Assert
        mockMvc.perform(get("/corregedoria/pads"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Deve redirecionar usuario nao autorizado na lista de penalidades")
    @WithMockUser(username = "operador", roles = {"AGENTE"})
    void deveRedirecionarNaoAutorizadoPenalidades() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuarioOperador));

        // Act & Assert
        mockMvc.perform(get("/corregedoria/penalidades"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

    // ========== TESTES DE SALVAMENTO ==========

    @Test
    @DisplayName("Deve salvar nova denuncia com sucesso")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveSalvarNovaDenuncia() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
        when(denunciaService.registrar(any(Denuncia.class))).thenReturn(denuncia);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/denuncias/salvar")
                .with(csrf())
                .param("gcmDenunciadoId", "1")
                .param("tipo", "EXTERNA")
                .param("descricao", "Descricao da denuncia com mais de vinte caracteres para teste"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/denuncias"));
    }

    @Test
    @DisplayName("Deve salvar nova sindicancia com sucesso")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveSalvarNovaSindicancia() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
        when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(gcm2));
        when(sindicanciaService.instaurar(any(Sindicancia.class))).thenReturn(sindicancia);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/sindicancias/salvar")
                .with(csrf())
                .param("gcmSindicadoId", "1")
                .param("gcmSindicanteId", "2")
                .param("fatos", "Fatos da sindicancia com mais de vinte caracteres para teste"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/sindicancias"));
    }

    @Test
    @DisplayName("Deve salvar novo PAD com sucesso")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveSalvarNovoPAD() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
        when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(gcm2));
        when(padService.instaurar(any(PAD.class))).thenReturn(pad);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/pads/salvar")
                .with(csrf())
                .param("gcmAcusadoId", "1")
                .param("gcmRelatorId", "2")
                .param("fatos", "Fatos do PAD com mais de vinte caracteres para teste"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/pads"));
    }

    // ========== TESTES DE REDIRECIONAMENTO QUANDO NAO ENCONTRADO ==========

    @Test
    @DisplayName("Deve redirecionar quando denuncia nao encontrada")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveRedirecionarQuandoDenunciaNaoEncontrada() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(denunciaService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/corregedoria/denuncias/999"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/denuncias"));
    }

    @Test
    @DisplayName("Deve redirecionar quando sindicancia nao encontrada")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveRedirecionarQuandoSindicanciaNaoEncontrada() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(sindicanciaService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/corregedoria/sindicancias/999"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/sindicancias"));
    }

    @Test
    @DisplayName("Deve redirecionar quando PAD nao encontrado")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveRedirecionarQuandoPADNaoEncontrado() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(padService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/corregedoria/pads/999"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/pads"));
    }

    @Test
    @DisplayName("Deve redirecionar quando penalidade nao encontrada")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveRedirecionarQuandoPenalidadeNaoEncontrada() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(penalidadeService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/corregedoria/penalidades/999"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/penalidades"));
    }

    @Test
    @DisplayName("Deve redirecionar quando GCM nao encontrado no historico")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveRedirecionarQuandoGcmNaoEncontradoHistorico() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(gcmService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/corregedoria/gcm/999/historico"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria"));
    }

    // ========== TESTES DE ACOES ==========

    @Test
    @DisplayName("Deve iniciar analise de denuncia")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveIniciarAnaliseDenuncia() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(denunciaService.iniciarAnalise(eq(1L), any(Usuario.class))).thenReturn(denuncia);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/denuncias/1/iniciar-analise")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/denuncias/1"));
    }

    @Test
    @DisplayName("Deve prorrogar sindicancia")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveProrrogarSindicancia() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(sindicanciaService.prorrogar(eq(1L), anyString())).thenReturn(sindicancia);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/sindicancias/1/prorrogar")
                .with(csrf())
                .param("motivo", "Necessidade de mais provas"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/sindicancias/1"));
    }

    @Test
    @DisplayName("Deve marcar penalidade como cumprida")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveMarcarPenalidadeComoCumprida() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(penalidadeService.marcarComoCumprida(eq(1L), anyString())).thenReturn(penalidade);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/penalidades/1/cumprida")
                .with(csrf())
                .param("observacoes", "Cumprida integralmente"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/penalidades/1"));
    }

    @Test
    @DisplayName("Deve concluir sindicancia com sucesso")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveConcluirSindicancia() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(sindicanciaService.concluir(eq(1L), anyString(), anyString(), any(StatusSindicancia.class)))
            .thenReturn(sindicancia);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/sindicancias/1/concluir")
                .with(csrf())
                .param("conclusao", "Conclusao da sindicancia")
                .param("recomendacao", "Recomendacao")
                .param("resultado", "ARQUIVADA"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/sindicancias/1"));
    }

    @Test
    @DisplayName("Deve julgar PAD com sucesso")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveJulgarPAD() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(padService.julgar(eq(1L), anyString(), anyString(), any(StatusPAD.class)))
            .thenReturn(pad);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/pads/1/julgar")
                .with(csrf())
                .param("fundamentacao", "Fundamentacao do julgamento")
                .param("decisao", "Decisao final")
                .param("resultado", "ABSOLVIDO"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/pads/1"));
    }

    @Test
    @DisplayName("Deve emitir parecer de denuncia")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveEmitirParecerDenuncia() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(denunciaService.emitirParecer(eq(1L), anyString(), any(StatusDenuncia.class), any(Usuario.class)))
            .thenReturn(denuncia);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/denuncias/1/parecer")
                .with(csrf())
                .param("parecer", "Parecer sobre a denuncia")
                .param("novoStatus", "IMPROCEDENTE"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/denuncias/1"));
    }

    @Test
    @DisplayName("Deve indiciar acusado no PAD")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveIndiciarAcusadoPAD() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(padService.indiciar(eq(1L), anyString())).thenReturn(pad);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/pads/1/indiciar")
                .with(csrf())
                .param("transgressao", "Descricao da transgressao"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/pads/1"));
    }

    @Test
    @DisplayName("Deve registrar defesa no PAD")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveRegistrarDefesaPAD() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(padService.registrarDefesa(eq(1L), anyString())).thenReturn(pad);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/pads/1/defesa")
                .with(csrf())
                .param("defesa", "Texto da defesa do acusado"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/pads/1"));
    }

    @Test
    @DisplayName("Deve iniciar instrucao do PAD")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveIniciarInstrucaoPAD() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(padService.iniciarInstrucao(1L)).thenReturn(pad);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/pads/1/iniciar-instrucao")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/pads/1"));
    }

    @Test
    @DisplayName("Deve aplicar penalidade a partir de PAD")
    @WithMockUser(username = "corregedor", roles = {"CORREGEDOR"})
    void deveAplicarPenalidade() throws Exception {
        // Arrange
        when(usuarioService.buscarPorLogin("corregedor")).thenReturn(Optional.of(usuarioCorregedor));
        when(penalidadeService.aplicarDePAD(eq(1L), any(TipoPenalidade.class), anyString(), any()))
            .thenReturn(penalidade);

        // Act & Assert
        mockMvc.perform(post("/corregedoria/penalidades/aplicar")
                .with(csrf())
                .param("padId", "1")
                .param("tipo", "ADVERTENCIA_ESCRITA")
                .param("fundamentacao", "Fundamentacao da penalidade"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/corregedoria/pads/1"));
    }
}
