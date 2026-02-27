package com.demo.MVPGCM.controller;

import com.demo.MVPGCM.service.LoginRateLimitingService;
import com.demo.MVPGCM.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoginController.class)
@DisplayName("Testes do LoginController")
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    @Test
    @DisplayName("Deve exibir pagina de login")
    void deveExibirPaginaLogin() throws Exception {
        // A pagina de login deve estar acessivel sem autenticacao
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Deve aceitar parametro de erro na pagina de login")
    void deveAceitarParametroErro() throws Exception {
        mockMvc.perform(get("/login").param("error", "true"))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Deve aceitar parametro de logout na pagina de login")
    void deveAceitarParametroLogout() throws Exception {
        mockMvc.perform(get("/login").param("logout", "true"))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Usuario autenticado deve ter acesso a pagina de login")
    void usuarioAutenticadoDeveAcessarLogin() throws Exception {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk());
    }
}
