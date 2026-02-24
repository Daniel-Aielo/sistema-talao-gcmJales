package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do UsuarioDetailsService")
class UsuarioDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioDetailsService usuarioDetailsService;

    private Usuario usuarioAtivo;
    private Usuario usuarioInativo;

    @BeforeEach
    void setUp() {
        usuarioAtivo = new Usuario();
        usuarioAtivo.setId(1L);
        usuarioAtivo.setNome("Admin Teste");
        usuarioAtivo.setLogin("admin");
        usuarioAtivo.setSenha("$2a$10$encodedpassword");
        usuarioAtivo.setPerfil(Perfil.ADMIN);
        usuarioAtivo.setAtivo(true);

        usuarioInativo = new Usuario();
        usuarioInativo.setId(2L);
        usuarioInativo.setNome("Usuario Inativo");
        usuarioInativo.setLogin("inativo");
        usuarioInativo.setSenha("$2a$10$encodedpassword");
        usuarioInativo.setPerfil(Perfil.AGENTE);
        usuarioInativo.setAtivo(false);
    }

    @Nested
    @DisplayName("Testes de Carregamento de Usuario")
    class CarregamentoTests {

        @Test
        @DisplayName("Deve carregar usuario ativo por login")
        void deveCarregarUsuarioAtivo() {
            when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuarioAtivo));

            UserDetails resultado = usuarioDetailsService.loadUserByUsername("admin");

            assertNotNull(resultado);
            assertEquals("admin", resultado.getUsername());
            assertEquals("$2a$10$encodedpassword", resultado.getPassword());
            assertTrue(resultado.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        }

        @Test
        @DisplayName("Deve carregar usuario com perfil AGENTE")
        void deveCarregarUsuarioAgente() {
            usuarioAtivo.setPerfil(Perfil.AGENTE);
            when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuarioAtivo));

            UserDetails resultado = usuarioDetailsService.loadUserByUsername("admin");

            assertTrue(resultado.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENTE")));
        }

        @Test
        @DisplayName("Deve carregar usuario com perfil COMANDANTE")
        void deveCarregarUsuarioComandante() {
            usuarioAtivo.setPerfil(Perfil.COMANDANTE);
            when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuarioAtivo));

            UserDetails resultado = usuarioDetailsService.loadUserByUsername("admin");

            assertTrue(resultado.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_COMANDANTE")));
        }
    }

    @Nested
    @DisplayName("Testes de Excecoes")
    class ExcecaoTests {

        @Test
        @DisplayName("Deve lancar excecao quando usuario nao encontrado")
        void deveLancarExcecaoQuandoNaoEncontrado() {
            when(usuarioRepository.findByLogin("inexistente")).thenReturn(Optional.empty());

            UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioDetailsService.loadUserByUsername("inexistente")
            );

            assertTrue(exception.getMessage().contains("inexistente"));
        }

        @Test
        @DisplayName("Deve lancar excecao quando usuario inativo")
        void deveLancarExcecaoQuandoInativo() {
            when(usuarioRepository.findByLogin("inativo")).thenReturn(Optional.of(usuarioInativo));

            UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioDetailsService.loadUserByUsername("inativo")
            );

            assertTrue(exception.getMessage().contains("inativo"));
        }
    }

    @Nested
    @DisplayName("Testes de Autoridades")
    class AutoridadesTests {

        @Test
        @DisplayName("Deve ter apenas uma autoridade")
        void deveTerApenasUmaAutoridade() {
            when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuarioAtivo));

            UserDetails resultado = usuarioDetailsService.loadUserByUsername("admin");

            assertEquals(1, resultado.getAuthorities().size());
        }

        @Test
        @DisplayName("Autoridade deve comecar com ROLE_")
        void autoridadeDeveComecarComRole() {
            when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuarioAtivo));

            UserDetails resultado = usuarioDetailsService.loadUserByUsername("admin");

            assertTrue(resultado.getAuthorities().stream()
                .allMatch(a -> a.getAuthority().startsWith("ROLE_")));
        }
    }
}
