package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.talao.model.TalaoVinculo;
import com.demo.MVPGCM.modules.talao.service.TalaoVinculoService;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.talao.model.TipoVinculo;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.talao.repository.TalaoVinculoRepository;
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
@DisplayName("Testes do TalaoVinculoService")
class TalaoVinculoServiceTest {

    @Mock
    private TalaoVinculoRepository vinculoRepository;

    @Mock
    private TalaoRepository talaoRepository;

    @InjectMocks
    private TalaoVinculoService vinculoService;

    private Talao talaoOrigem;
    private Talao talaoDestino;
    private Usuario usuario;
    private TalaoVinculo vinculo;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Operador");
        usuario.setLogin("operador");

        talaoOrigem = new Talao();
        talaoOrigem.setId(1L);
        talaoOrigem.setNumero("23/02/2026-001");
        talaoOrigem.setStatus(StatusTalao.ABERTO);

        talaoDestino = new Talao();
        talaoDestino.setId(2L);
        talaoDestino.setNumero("23/02/2026-002");
        talaoDestino.setStatus(StatusTalao.FECHADO);

        vinculo = new TalaoVinculo(talaoOrigem, talaoDestino, TipoVinculo.RELACIONADO, "Ocorrencia relacionada", usuario);
        vinculo.setId(1L);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar vinculos por talao")
        void deveListarPorTalao() {
            when(vinculoRepository.findByTalaoId(1L))
                .thenReturn(Arrays.asList(vinculo));

            List<TalaoVinculo> resultado = vinculoService.listarPorTalao(1L);

            assertEquals(1, resultado.size());
            assertEquals(TipoVinculo.RELACIONADO, resultado.get(0).getTipo());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando talao sem vinculos")
        void deveRetornarListaVazia() {
            when(vinculoRepository.findByTalaoId(1L))
                .thenReturn(Collections.emptyList());

            List<TalaoVinculo> resultado = vinculoService.listarPorTalao(1L);

            assertTrue(resultado.isEmpty());
        }
    }

    @Nested
    @DisplayName("Testes de Vinculacao")
    class VinculacaoTests {

        @Test
        @DisplayName("Deve vincular dois taloes")
        void deveVincularTaloes() {
            when(talaoRepository.findById(1L)).thenReturn(Optional.of(talaoOrigem));
            when(talaoRepository.findById(2L)).thenReturn(Optional.of(talaoDestino));
            when(vinculoRepository.existsVinculoEntre(1L, 2L)).thenReturn(false);
            when(vinculoRepository.save(any(TalaoVinculo.class)))
                .thenAnswer(inv -> {
                    TalaoVinculo v = inv.getArgument(0);
                    v.setId(2L);
                    return v;
                });

            TalaoVinculo resultado = vinculoService.vincular(
                1L, 2L, TipoVinculo.DESDOBRAMENTO, "Desdobramento da ocorrencia", usuario
            );

            assertNotNull(resultado);
            assertEquals(talaoOrigem, resultado.getTalaoOrigem());
            assertEquals(talaoDestino, resultado.getTalaoDestino());
            assertEquals(TipoVinculo.DESDOBRAMENTO, resultado.getTipo());
        }

        @Test
        @DisplayName("Deve lancar excecao ao vincular talao a ele mesmo")
        void deveLancarExcecaoAoVincularAEleMesmo() {
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                vinculoService.vincular(1L, 1L, TipoVinculo.RELACIONADO, "obs", usuario)
            );

            assertEquals("Nao e possivel vincular um talao a ele mesmo", exception.getMessage());
        }

        @Test
        @DisplayName("Deve lancar excecao quando vinculo ja existe")
        void deveLancarExcecaoQuandoVinculoJaExiste() {
            when(vinculoRepository.existsVinculoEntre(1L, 2L)).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                vinculoService.vincular(1L, 2L, TipoVinculo.RELACIONADO, "obs", usuario)
            );

            assertEquals("Ja existe vinculo entre estes taloes", exception.getMessage());
        }

        @Test
        @DisplayName("Deve lancar excecao quando talao origem nao encontrado")
        void deveLancarExcecaoQuandoOrigemNaoEncontrado() {
            when(vinculoRepository.existsVinculoEntre(1L, 2L)).thenReturn(false);
            when(talaoRepository.findById(1L)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                vinculoService.vincular(1L, 2L, TipoVinculo.RELACIONADO, "obs", usuario)
            );

            assertEquals("Talao origem nao encontrado", exception.getMessage());
        }

        @Test
        @DisplayName("Deve lancar excecao quando talao destino nao encontrado")
        void deveLancarExcecaoQuandoDestinoNaoEncontrado() {
            when(vinculoRepository.existsVinculoEntre(1L, 2L)).thenReturn(false);
            when(talaoRepository.findById(1L)).thenReturn(Optional.of(talaoOrigem));
            when(talaoRepository.findById(2L)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                vinculoService.vincular(1L, 2L, TipoVinculo.RELACIONADO, "obs", usuario)
            );

            assertEquals("Talao destino nao encontrado", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Testes de Remocao")
    class RemocaoTests {

        @Test
        @DisplayName("Deve remover vinculo")
        void deveRemoverVinculo() {
            doNothing().when(vinculoRepository).deleteById(1L);

            vinculoService.remover(1L);

            verify(vinculoRepository).deleteById(1L);
        }
    }
}
