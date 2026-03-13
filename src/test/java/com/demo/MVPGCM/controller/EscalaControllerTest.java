package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.efetivo.service.EscalaHistoricoService;
import com.demo.MVPGCM.modules.efetivo.controller.EscalaController;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.TipoEscalaItem;
import com.demo.MVPGCM.modules.efetivo.service.TurnoService;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

@WebMvcTest(EscalaController.class)
@DisplayName("Testes do EscalaController")
class EscalaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EscalaService escalaService;

    @MockBean
    private EscalaHistoricoService historicoService;

    @MockBean
    private TurnoService turnoService;

    @MockBean
    private GcmService gcmService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Escala escala;
    private Turno turno;
    private Gcm gcm;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        turno = new Turno();
        turno.setId(1L);
        turno.setNome("Turno A");
        turno.setAtivo(true);

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("GCM Silva");
        gcm.setAtivo(true);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Admin");
        usuario.setLogin("admin");
        usuario.setPerfil(Perfil.ADMIN);
        usuario.setAtivo(true);

        escala = new Escala();
        escala.setId(1L);
        escala.setMes(2);
        escala.setAno(2026);
        escala.setTurno(turno);
        escala.setStatus(StatusEscala.RASCUNHO);
        escala.setCriadoPor(usuario);

        when(usuarioService.buscarPorLogin("admin")).thenReturn(Optional.of(usuario));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve criar nova escala")
    void deveCriarEscala() throws Exception {
        when(escalaService.criar(eq(2), eq(2026), eq(1L), any(Usuario.class))).thenReturn(escala);

        mockMvc.perform(post("/efetivo/escalas/criar")
                .with(csrf())
                .param("mes", "2")
                .param("ano", "2026")
                .param("turnoId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).criar(eq(2), eq(2026), eq(1L), any(Usuario.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve redirecionar ao falhar criar escala")
    void deveRedirecionarAoFalharCriar() throws Exception {
        when(escalaService.criar(anyInt(), anyInt(), anyLong(), any(Usuario.class)))
            .thenThrow(new RuntimeException("Escala ja existe para este turno e periodo"));

        mockMvc.perform(post("/efetivo/escalas/criar")
                .with(csrf())
                .param("mes", "2")
                .param("ano", "2026")
                .param("turnoId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/nova"))
            .andExpect(flash().attributeExists("erro"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve redirecionar quando escala nao encontrada")
    void deveRedirecionarQuandoEscalaNaoEncontrada() throws Exception {
        when(escalaService.buscarPorId(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/efetivo/escalas/999"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas"))
            .andExpect(flash().attributeExists("erro"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve adicionar item a escala")
    void deveAdicionarItem() throws Exception {
        mockMvc.perform(post("/efetivo/escalas/1/item")
                .with(csrf())
                .param("gcmId", "1")
                .param("data", "2026-02-15")
                .param("tipo", "SERVICO")
                .param("observacao", "Teste"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).adicionarItem(eq(1L), eq(1L), any(LocalDate.class),
            eq(TipoEscalaItem.SERVICO), eq("Teste"), any(Usuario.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve excluir item da escala")
    void deveExcluirItem() throws Exception {
        mockMvc.perform(post("/efetivo/escalas/item/1/excluir")
                .with(csrf())
                .param("escalaId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).removerItem(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve atualizar item da escala")
    void deveAtualizarItem() throws Exception {
        mockMvc.perform(post("/efetivo/escalas/item/1/atualizar")
                .with(csrf())
                .param("tipo", "FOLGA")
                .param("observacao", "Atualizado")
                .param("escalaId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).atualizarItem(1L, TipoEscalaItem.FOLGA, "Atualizado");
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve publicar escala")
    void devePublicarEscala() throws Exception {
        mockMvc.perform(post("/efetivo/escalas/1/publicar")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).publicar(eq(1L), any(Usuario.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve excluir escala")
    void deveExcluirEscala() throws Exception {
        mockMvc.perform(post("/efetivo/escalas/1/excluir")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).excluir(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve duplicar escala")
    void deveDuplicarEscala() throws Exception {
        Escala novaEscala = new Escala();
        novaEscala.setId(2L);
        novaEscala.setMes(3);
        novaEscala.setAno(2026);
        novaEscala.setTurno(turno);

        when(escalaService.duplicarEscala(eq(1L), eq(3), eq(2026), any(Usuario.class))).thenReturn(novaEscala);
        when(escalaService.getMeses()).thenReturn(createMesesMap());

        mockMvc.perform(post("/efetivo/escalas/1/duplicar")
                .with(csrf())
                .param("mesDestino", "3")
                .param("anoDestino", "2026"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/2"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).duplicarEscala(eq(1L), eq(3), eq(2026), any(Usuario.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve gerar escala automatica")
    void deveGerarEscalaAutomatica() throws Exception {
        when(escalaService.gerarEscalaAutomatica(eq(1L), anyList(), any(Usuario.class))).thenReturn(30);

        mockMvc.perform(post("/efetivo/escalas/1/gerar")
                .with(csrf())
                .param("gcmIds", "1", "2", "3"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).gerarEscalaAutomatica(eq(1L), anyList(), any(Usuario.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve rejeitar geracao sem GCMs selecionados")
    void deveRejeitarGeracaoSemGcms() throws Exception {
        mockMvc.perform(post("/efetivo/escalas/1/gerar")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("erro"));

        verify(escalaService, never()).gerarEscalaAutomatica(anyLong(), anyList(), any(Usuario.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve limpar escala")
    void deveLimparEscala() throws Exception {
        mockMvc.perform(post("/efetivo/escalas/1/limpar")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).limparEscala(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve gerar escala com GCMs do turno")
    void deveGerarEscalaComGcmsDoTurno() throws Exception {
        when(escalaService.gerarEscalaComGcmsDoTurno(eq(1L), any(Usuario.class))).thenReturn(30);

        mockMvc.perform(post("/efetivo/escalas/1/gerar-turno")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/efetivo/escalas/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(escalaService, times(1)).gerarEscalaComGcmsDoTurno(eq(1L), any(Usuario.class));
    }

    private Map<Integer, String> createMesesMap() {
        Map<Integer, String> meses = new LinkedHashMap<>();
        meses.put(1, "Janeiro");
        meses.put(2, "Fevereiro");
        meses.put(3, "Marco");
        meses.put(4, "Abril");
        meses.put(5, "Maio");
        meses.put(6, "Junho");
        meses.put(7, "Julho");
        meses.put(8, "Agosto");
        meses.put(9, "Setembro");
        meses.put(10, "Outubro");
        meses.put(11, "Novembro");
        meses.put(12, "Dezembro");
        return meses;
    }
}
