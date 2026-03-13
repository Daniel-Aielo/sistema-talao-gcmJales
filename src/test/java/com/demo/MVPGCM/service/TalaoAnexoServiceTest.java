package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.talao.service.TalaoAnexoService;

import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.TalaoAnexo;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.talao.repository.TalaoAnexoRepository;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TalaoAnexoService")
class TalaoAnexoServiceTest {

    @Mock
    private TalaoAnexoRepository anexoRepository;

    @Mock
    private TalaoRepository talaoRepository;

    @InjectMocks
    private TalaoAnexoService anexoService;

    private Talao talao;
    private Usuario usuario;
    private TalaoAnexo anexo1;
    private TalaoAnexo anexo2;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Operador");
        usuario.setLogin("operador");

        talao = new Talao();
        talao.setId(1L);
        talao.setNumero("23/02/2026-001");
        talao.setStatus(StatusTalao.ABERTO);

        anexo1 = new TalaoAnexo(talao, "foto1.jpg", "uuid1.jpg", "image/jpeg", 1024L, usuario);
        anexo1.setId(1L);

        anexo2 = new TalaoAnexo(talao, "documento.pdf", "uuid2.pdf", "application/pdf", 2048L, usuario);
        anexo2.setId(2L);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar anexos por talao")
        void deveListarPorTalao() {
            when(anexoRepository.findByTalaoIdOrderByDataUploadDesc(1L))
                .thenReturn(Arrays.asList(anexo1, anexo2));

            List<TalaoAnexo> resultado = anexoService.listarPorTalao(1L);

            assertEquals(2, resultado.size());
            verify(anexoRepository).findByTalaoIdOrderByDataUploadDesc(1L);
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando talao sem anexos")
        void deveRetornarListaVazia() {
            when(anexoRepository.findByTalaoIdOrderByDataUploadDesc(1L))
                .thenReturn(Collections.emptyList());

            List<TalaoAnexo> resultado = anexoService.listarPorTalao(1L);

            assertTrue(resultado.isEmpty());
        }
    }

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar anexo por ID")
        void deveBuscarPorId() {
            when(anexoRepository.findById(1L)).thenReturn(Optional.of(anexo1));

            Optional<TalaoAnexo> resultado = anexoService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("foto1.jpg", resultado.get().getNomeOriginal());
        }

        @Test
        @DisplayName("Deve retornar vazio quando anexo nao encontrado")
        void deveRetornarVazioQuandoNaoEncontrado() {
            when(anexoRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<TalaoAnexo> resultado = anexoService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }
    }

    @Nested
    @DisplayName("Testes de Contagem")
    class ContagemTests {

        @Test
        @DisplayName("Deve contar anexos por talao")
        void deveContarPorTalao() {
            when(anexoRepository.countByTalaoId(1L)).thenReturn(5L);

            long contagem = anexoService.contarPorTalao(1L);

            assertEquals(5L, contagem);
        }

        @Test
        @DisplayName("Deve retornar zero quando talao sem anexos")
        void deveRetornarZeroQuandoSemAnexos() {
            when(anexoRepository.countByTalaoId(1L)).thenReturn(0L);

            long contagem = anexoService.contarPorTalao(1L);

            assertEquals(0L, contagem);
        }
    }
}
