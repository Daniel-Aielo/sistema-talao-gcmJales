package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.service.LoginRateLimitingService;
import com.demo.MVPGCM.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@DisplayName("Testes do UsuarioController")
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Usuario usuario;
    private Gcm gcm;

    @BeforeEach
    void setUp() {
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
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve listar todos os usuarios")
    void deveListarUsuarios() throws Exception {
        when(usuarioService.listarTodos()).thenReturn(Arrays.asList(usuario));

        mockMvc.perform(get("/usuarios"))
            .andExpect(status().isOk())
            .andExpect(view().name("usuarios/lista"))
            .andExpect(model().attributeExists("usuarios"))
            .andExpect(model().attribute("currentPage", "usuarios"));

        verify(usuarioService, times(1)).listarTodos();
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve exibir formulario de novo usuario")
    void deveExibirFormularioNovo() throws Exception {
        when(usuarioService.listarGcmsDisponiveisParaVinculo()).thenReturn(Arrays.asList(gcm));

        mockMvc.perform(get("/usuarios/novo"))
            .andExpect(status().isOk())
            .andExpect(view().name("usuarios/form"))
            .andExpect(model().attributeExists("usuario"))
            .andExpect(model().attributeExists("perfis"))
            .andExpect(model().attributeExists("gcmsDisponiveis"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve exibir formulario de edicao")
    void deveExibirFormularioEdicao() throws Exception {
        when(usuarioService.buscarPorId(1L)).thenReturn(Optional.of(usuario));
        when(usuarioService.listarGcmsDisponiveisParaVinculo(1L)).thenReturn(Arrays.asList(gcm));

        mockMvc.perform(get("/usuarios/editar/1"))
            .andExpect(status().isOk())
            .andExpect(view().name("usuarios/form"))
            .andExpect(model().attributeExists("usuario"))
            .andExpect(model().attributeExists("perfis"))
            .andExpect(model().attributeExists("gcmsDisponiveis"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve salvar novo usuario")
    void deveSalvarNovoUsuario() throws Exception {
        Usuario novoUsuario = new Usuario();
        novoUsuario.setId(2L);
        when(usuarioService.salvar(any(Usuario.class))).thenReturn(novoUsuario);

        mockMvc.perform(post("/usuarios/salvar")
                .with(csrf())
                .param("nome", "Novo Usuario")
                .param("login", "novo")
                .param("senha", "senha123")
                .param("perfil", "AGENTE"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(usuarioService, times(1)).salvar(any(Usuario.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve salvar novo usuario com GCM vinculado")
    void deveSalvarNovoUsuarioComGcm() throws Exception {
        Usuario novoUsuario = new Usuario();
        novoUsuario.setId(2L);
        when(usuarioService.salvar(any(Usuario.class))).thenReturn(novoUsuario);
        when(usuarioService.gcmJaVinculado(1L)).thenReturn(false);

        mockMvc.perform(post("/usuarios/salvar")
                .with(csrf())
                .param("nome", "Novo Usuario")
                .param("login", "novo")
                .param("senha", "senha123")
                .param("perfil", "AGENTE")
                .param("gcmId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios"));

        verify(usuarioService, times(1)).vincularGcm(2L, 1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve rejeitar novo usuario quando GCM ja vinculado")
    void deveRejeitarNovoUsuarioQuandoGcmJaVinculado() throws Exception {
        when(usuarioService.gcmJaVinculado(1L)).thenReturn(true);

        mockMvc.perform(post("/usuarios/salvar")
                .with(csrf())
                .param("nome", "Novo Usuario")
                .param("login", "novo")
                .param("senha", "senha123")
                .param("perfil", "AGENTE")
                .param("gcmId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios/novo"))
            .andExpect(flash().attributeExists("erro"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve atualizar usuario existente")
    void deveAtualizarUsuarioExistente() throws Exception {
        usuario.setId(1L);

        mockMvc.perform(post("/usuarios/salvar")
                .with(csrf())
                .param("id", "1")
                .param("nome", "Usuario Atualizado")
                .param("login", "admin")
                .param("perfil", "ADMIN")
                .param("novaSenha", "novaSenha123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios"));

        verify(usuarioService, times(1)).atualizar(any(Usuario.class), eq("novaSenha123"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve rejeitar atualizacao quando GCM vinculado a outro usuario")
    void deveRejeitarAtualizacaoQuandoGcmVinculadoOutro() throws Exception {
        when(usuarioService.gcmVinculadoOutroUsuario(1L, 1L)).thenReturn(true);

        mockMvc.perform(post("/usuarios/salvar")
                .with(csrf())
                .param("id", "1")
                .param("nome", "Usuario Atualizado")
                .param("login", "admin")
                .param("perfil", "ADMIN")
                .param("gcmId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios/editar/1"))
            .andExpect(flash().attributeExists("erro"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve desativar usuario")
    void deveDesativarUsuario() throws Exception {
        mockMvc.perform(post("/usuarios/desativar/1")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(usuarioService, times(1)).desativar(1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve vincular GCM ao usuario")
    void deveVincularGcm() throws Exception {
        when(usuarioService.gcmJaVinculado(1L)).thenReturn(false);

        mockMvc.perform(post("/usuarios/vincular-gcm/1")
                .with(csrf())
                .param("gcmId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios/editar/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(usuarioService, times(1)).vincularGcm(1L, 1L);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve rejeitar vincular GCM ja vinculado")
    void deveRejeitarVincularGcmJaVinculado() throws Exception {
        when(usuarioService.gcmJaVinculado(1L)).thenReturn(true);

        mockMvc.perform(post("/usuarios/vincular-gcm/1")
                .with(csrf())
                .param("gcmId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios/editar/1"))
            .andExpect(flash().attributeExists("erro"));

        verify(usuarioService, never()).vincularGcm(anyLong(), anyLong());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Deve desvincular GCM do usuario")
    void deveDesvincularGcm() throws Exception {
        mockMvc.perform(post("/usuarios/desvincular-gcm/1")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/usuarios/editar/1"))
            .andExpect(flash().attributeExists("mensagem"));

        verify(usuarioService, times(1)).desvincularGcm(1L);
    }
}
