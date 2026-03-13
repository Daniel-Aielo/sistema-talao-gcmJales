package com.demo.MVPGCM.service;

import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private GcmRepository gcmRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario;
    private Usuario usuario2;
    private Gcm gcm;

    @BeforeEach
    void setUp() {
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Joao Silva");
        gcm.setAtivo(true);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Operador Teste");
        usuario.setLogin("operador");
        usuario.setSenha("Senha123");
        usuario.setPerfil(Perfil.AGENTE);
        usuario.setAtivo(true);

        usuario2 = new Usuario();
        usuario2.setId(2L);
        usuario2.setNome("Admin Sistema");
        usuario2.setLogin("admin");
        usuario2.setSenha("Admin123");
        usuario2.setPerfil(Perfil.ADMIN);
        usuario2.setAtivo(true);
    }

    // ==================== TESTES DE LISTAGEM ====================

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todos os usuarios")
        void deveListarTodos() {
            List<Usuario> usuarios = Arrays.asList(usuario, usuario2);
            when(usuarioRepository.findAll()).thenReturn(usuarios);

            List<Usuario> resultado = usuarioService.listarTodos();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(usuarioRepository).findAll();
        }

        @Test
        @DisplayName("Deve listar apenas usuarios ativos")
        void deveListarAtivos() {
            List<Usuario> ativos = Arrays.asList(usuario);
            when(usuarioRepository.findByAtivoTrue()).thenReturn(ativos);

            List<Usuario> resultado = usuarioService.listarAtivos();

            assertEquals(1, resultado.size());
            assertTrue(resultado.get(0).getAtivo());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando nao houver usuarios")
        void deveRetornarListaVazia() {
            when(usuarioRepository.findAll()).thenReturn(Collections.emptyList());

            List<Usuario> resultado = usuarioService.listarTodos();

            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE BUSCA ====================

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar usuario por ID")
        void deveBuscarPorId() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

            Optional<Usuario> resultado = usuarioService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("operador", resultado.get().getLogin());
        }

        @Test
        @DisplayName("Deve retornar vazio quando usuario nao encontrado")
        void deveRetornarVazioQuandoNaoEncontrado() {
            when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<Usuario> resultado = usuarioService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve buscar usuario por login")
        void deveBuscarPorLogin() {
            when(usuarioRepository.findByLogin("operador")).thenReturn(Optional.of(usuario));

            Optional<Usuario> resultado = usuarioService.buscarPorLogin("operador");

            assertTrue(resultado.isPresent());
            assertEquals("Operador Teste", resultado.get().getNome());
        }
    }

    // ==================== TESTES DE CRUD ====================

    @Nested
    @DisplayName("Testes de CRUD")
    class CrudTests {

        @Test
        @DisplayName("Deve salvar novo usuario com senha criptografada")
        void deveSalvarNovoUsuarioComSenhaCriptografada() {
            Usuario novoUsuario = new Usuario();
            novoUsuario.setNome("Novo Usuario");
            novoUsuario.setLogin("novo");
            novoUsuario.setSenha("Senha123");
            novoUsuario.setPerfil(Perfil.AGENTE);

            when(passwordEncoder.encode("Senha123")).thenReturn("$2a$10$encodedpassword");
            when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
                Usuario u = inv.getArgument(0);
                u.setId(3L);
                return u;
            });

            Usuario resultado = usuarioService.salvar(novoUsuario);

            assertNotNull(resultado);
            assertEquals("$2a$10$encodedpassword", resultado.getSenha());
            verify(passwordEncoder).encode("Senha123");
            verify(usuarioRepository).save(novoUsuario);
        }

        @Test
        @DisplayName("Nao deve criptografar senha ao atualizar usuario existente")
        void naoDeveCriptografarSenhaAoAtualizar() {
            usuario.setId(1L);
            String senhaAtual = usuario.getSenha();

            when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

            Usuario resultado = usuarioService.salvar(usuario);

            assertEquals(senhaAtual, resultado.getSenha());
            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("Deve atualizar usuario com nova senha")
        void deveAtualizarComNovaSenha() {
            when(passwordEncoder.encode("NovaSenha1")).thenReturn("$2a$10$newpassword");
            when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

            Usuario resultado = usuarioService.atualizar(usuario, "NovaSenha1");

            assertEquals("$2a$10$newpassword", resultado.getSenha());
            verify(passwordEncoder).encode("NovaSenha1");
        }

        @Test
        @DisplayName("Deve atualizar usuario sem alterar senha")
        void deveAtualizarSemAlterarSenha() {
            String senhaOriginal = usuario.getSenha();
            when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

            Usuario resultado = usuarioService.atualizar(usuario, null);

            assertEquals(senhaOriginal, resultado.getSenha());
            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("Deve atualizar usuario com senha vazia sem alterar")
        void deveAtualizarComSenhaVaziaSemAlterar() {
            String senhaOriginal = usuario.getSenha();
            when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

            Usuario resultado = usuarioService.atualizar(usuario, "");

            assertEquals(senhaOriginal, resultado.getSenha());
            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("Deve desativar usuario")
        void deveDesativarUsuario() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

            usuarioService.desativar(1L);

            assertFalse(usuario.getAtivo());
            verify(usuarioRepository).save(usuario);
        }

        @Test
        @DisplayName("Nao deve fazer nada ao desativar usuario inexistente")
        void naoDeveFazerNadaAoDesativarInexistente() {
            when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

            usuarioService.desativar(999L);

            verify(usuarioRepository, never()).save(any());
        }
    }

    // ==================== TESTES DE VALIDACAO ====================

    @Nested
    @DisplayName("Testes de Validacao")
    class ValidacaoTests {

        @Test
        @DisplayName("Deve retornar true se login existe")
        void deveRetornarTrueSeLoginExiste() {
            when(usuarioRepository.existsByLogin("operador")).thenReturn(true);

            assertTrue(usuarioService.existeLogin("operador"));
        }

        @Test
        @DisplayName("Deve retornar false se login nao existe")
        void deveRetornarFalseSeLoginNaoExiste() {
            when(usuarioRepository.existsByLogin("inexistente")).thenReturn(false);

            assertFalse(usuarioService.existeLogin("inexistente"));
        }

        @Test
        @DisplayName("Deve validar senha forte com sucesso")
        void deveValidarSenhaForteComSucesso() {
            assertDoesNotThrow(() -> usuarioService.validarForcaSenha("Senha123"));
            assertDoesNotThrow(() -> usuarioService.validarForcaSenha("MinhaSenhaForte1"));
        }

        @Test
        @DisplayName("Deve rejeitar senha muito curta")
        void deveRejeitarSenhaMuitoCurta() {
            com.demo.MVPGCM.exception.ValidationException ex = assertThrows(
                com.demo.MVPGCM.exception.ValidationException.class,
                () -> usuarioService.validarForcaSenha("Abc1")
            );
            assertTrue(ex.getMessage().contains("8 caracteres"));
        }

        @Test
        @DisplayName("Deve rejeitar senha sem letra maiuscula")
        void deveRejeitarSenhaSemMaiuscula() {
            com.demo.MVPGCM.exception.ValidationException ex = assertThrows(
                com.demo.MVPGCM.exception.ValidationException.class,
                () -> usuarioService.validarForcaSenha("senha123")
            );
            assertTrue(ex.getMessage().contains("maiuscula"));
        }

        @Test
        @DisplayName("Deve rejeitar senha sem letra minuscula")
        void deveRejeitarSenhaSemMinuscula() {
            com.demo.MVPGCM.exception.ValidationException ex = assertThrows(
                com.demo.MVPGCM.exception.ValidationException.class,
                () -> usuarioService.validarForcaSenha("SENHA123")
            );
            assertTrue(ex.getMessage().contains("minuscula"));
        }

        @Test
        @DisplayName("Deve rejeitar senha sem numero")
        void deveRejeitarSenhaSemNumero() {
            com.demo.MVPGCM.exception.ValidationException ex = assertThrows(
                com.demo.MVPGCM.exception.ValidationException.class,
                () -> usuarioService.validarForcaSenha("SenhaForte")
            );
            assertTrue(ex.getMessage().contains("numero"));
        }

        @Test
        @DisplayName("Deve rejeitar senha nula")
        void deveRejeitarSenhaNula() {
            assertThrows(
                com.demo.MVPGCM.exception.ValidationException.class,
                () -> usuarioService.validarForcaSenha(null)
            );
        }
    }

    // ==================== TESTES DE VINCULO GCM ====================

    @Nested
    @DisplayName("Testes de Vinculo GCM")
    class VinculoGcmTests {

        @Test
        @DisplayName("Deve vincular GCM ao usuario")
        void deveVincularGcm() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));
            when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

            usuarioService.vincularGcm(1L, 1L);

            assertEquals(gcm, usuario.getGcm());
            verify(usuarioRepository).save(usuario);
        }

        @Test
        @DisplayName("Nao deve vincular GCM quando usuario nao existe")
        void naoDeveVincularQuandoUsuarioNaoExiste() {
            when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

            usuarioService.vincularGcm(999L, 1L);

            verify(gcmRepository, never()).findById(anyLong());
            verify(usuarioRepository, never()).save(any());
        }

        @Test
        @DisplayName("Nao deve vincular quando GCM nao existe")
        void naoDeveVincularQuandoGcmNaoExiste() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(gcmRepository.findById(999L)).thenReturn(Optional.empty());

            usuarioService.vincularGcm(1L, 999L);

            assertNull(usuario.getGcm());
            verify(usuarioRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve desvincular GCM do usuario")
        void deveDesvincularGcm() {
            usuario.setGcm(gcm);
            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

            usuarioService.desvincularGcm(1L);

            assertNull(usuario.getGcm());
            verify(usuarioRepository).save(usuario);
        }

        @Test
        @DisplayName("Deve buscar usuario por GCM")
        void deveBuscarPorGcm() {
            usuario.setGcm(gcm);
            when(usuarioRepository.findByGcmId(1L)).thenReturn(Optional.of(usuario));

            Optional<Usuario> resultado = usuarioService.buscarPorGcm(1L);

            assertTrue(resultado.isPresent());
            assertEquals(gcm, resultado.get().getGcm());
        }

        @Test
        @DisplayName("Deve verificar se GCM ja esta vinculado")
        void deveVerificarGcmJaVinculado() {
            when(usuarioRepository.existsByGcmId(1L)).thenReturn(true);

            assertTrue(usuarioService.gcmJaVinculado(1L));
        }

        @Test
        @DisplayName("Deve verificar se GCM esta vinculado a outro usuario")
        void deveVerificarGcmVinculadoOutroUsuario() {
            when(usuarioRepository.existsByGcmIdAndIdNot(1L, 2L)).thenReturn(true);

            assertTrue(usuarioService.gcmVinculadoOutroUsuario(1L, 2L));
        }

        @Test
        @DisplayName("Deve listar usuarios com GCM vinculado")
        void deveListarComGcmVinculado() {
            usuario.setGcm(gcm);
            when(usuarioRepository.findAllWithGcm()).thenReturn(Arrays.asList(usuario));

            List<Usuario> resultado = usuarioService.listarComGcmVinculado();

            assertEquals(1, resultado.size());
            assertNotNull(resultado.get(0).getGcm());
        }

        @Test
        @DisplayName("Deve listar usuarios sem GCM vinculado")
        void deveListarSemGcmVinculado() {
            when(usuarioRepository.findAllWithoutGcm()).thenReturn(Arrays.asList(usuario2));

            List<Usuario> resultado = usuarioService.listarSemGcmVinculado();

            assertEquals(1, resultado.size());
        }
    }

    // ==================== TESTES DE GCMS DISPONIVEIS ====================

    @Nested
    @DisplayName("Testes de GCMs Disponiveis")
    class GcmsDisponiveisTests {

        @Test
        @DisplayName("Deve listar GCMs disponiveis para vinculo")
        void deveListarGcmsDisponiveis() {
            Gcm gcm2 = new Gcm();
            gcm2.setId(2L);
            gcm2.setNome("Maria Santos");
            gcm2.setAtivo(true);

            when(gcmRepository.findByAtivoTrueOrderByNomeAsc())
                .thenReturn(Arrays.asList(gcm, gcm2));
            when(usuarioRepository.existsByGcmId(1L)).thenReturn(true);  // gcm ja vinculado
            when(usuarioRepository.existsByGcmId(2L)).thenReturn(false); // gcm2 disponivel

            List<Gcm> resultado = usuarioService.listarGcmsDisponiveisParaVinculo();

            assertEquals(1, resultado.size());
            assertEquals("Maria Santos", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("Deve listar GCMs disponiveis incluindo o vinculado ao usuario atual")
        void deveListarGcmsDisponiveisIncluindoVinculadoAtual() {
            usuario.setGcm(gcm);
            Gcm gcm2 = new Gcm();
            gcm2.setId(2L);
            gcm2.setNome("Maria Santos");
            gcm2.setAtivo(true);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(gcmRepository.findByAtivoTrueOrderByNomeAsc())
                .thenReturn(Arrays.asList(gcm, gcm2));
            when(usuarioRepository.existsByGcmId(1L)).thenReturn(true);
            when(usuarioRepository.existsByGcmId(2L)).thenReturn(false);

            List<Gcm> resultado = usuarioService.listarGcmsDisponiveisParaVinculo(1L);

            // Deve retornar gcm (vinculado ao usuario atual) e gcm2 (disponivel)
            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando todos GCMs estao vinculados")
        void deveRetornarListaVaziaQuandoTodosVinculados() {
            when(gcmRepository.findByAtivoTrueOrderByNomeAsc()).thenReturn(Arrays.asList(gcm));
            when(usuarioRepository.existsByGcmId(1L)).thenReturn(true);

            List<Gcm> resultado = usuarioService.listarGcmsDisponiveisParaVinculo();

            assertTrue(resultado.isEmpty());
        }
    }
}
