package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.GcmRepository;
import com.demo.MVPGCM.repository.TurnoGcmRepository;
import com.demo.MVPGCM.repository.TurnoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TurnoGcmService")
class TurnoGcmServiceTest {

    @Mock
    private TurnoGcmRepository turnoGcmRepository;

    @Mock
    private TurnoRepository turnoRepository;

    @Mock
    private GcmRepository gcmRepository;

    @InjectMocks
    private TurnoGcmService turnoGcmService;

    private Turno turno;
    private Gcm gcm1;
    private Gcm gcm2;
    private Usuario usuario;
    private TurnoGcm turnoGcm;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Admin");

        turno = new Turno();
        turno.setId(1L);
        turno.setNome("Turno Manha");
        turno.setRegime(RegimeTurno.REGIME_12X36);

        gcm1 = new Gcm();
        gcm1.setId(1L);
        gcm1.setNome("Silva");
        gcm1.setMatricula("001");

        gcm2 = new Gcm();
        gcm2.setId(2L);
        gcm2.setNome("Santos");
        gcm2.setMatricula("002");

        turnoGcm = new TurnoGcm(turno, gcm1, TipoEquipe.EQUIPE_A);
        turnoGcm.setId(1L);
        turnoGcm.setAtivo(true);
        turnoGcm.setCriadoPor(usuario);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar equipes por turno")
        void deveListarEquipes() {
            when(turnoGcmRepository.findGcmsByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_A))
                .thenReturn(Arrays.asList(gcm1));
            when(turnoGcmRepository.findGcmsByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_B))
                .thenReturn(Arrays.asList(gcm2));

            Map<TipoEquipe, List<Gcm>> resultado = turnoGcmService.listarEquipes(1L);

            assertEquals(1, resultado.get(TipoEquipe.EQUIPE_A).size());
            assertEquals(1, resultado.get(TipoEquipe.EQUIPE_B).size());
        }

        @Test
        @DisplayName("Deve listar GCMs por equipe")
        void deveListarGcmsPorEquipe() {
            when(turnoGcmRepository.findGcmsByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_A))
                .thenReturn(Arrays.asList(gcm1));

            List<Gcm> resultado = turnoGcmService.listarGcmsPorEquipe(1L, TipoEquipe.EQUIPE_A);

            assertEquals(1, resultado.size());
            assertEquals("Silva", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("Deve listar GCMs disponiveis")
        void deveListarGcmsDisponiveis() {
            when(turnoGcmRepository.findGcmsNaoAlocados(1L))
                .thenReturn(Arrays.asList(gcm2));

            List<Gcm> resultado = turnoGcmService.listarGcmsDisponiveis(1L);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar alocacoes de um turno")
        void deveListarAlocacoes() {
            when(turnoGcmRepository.findByTurnoIdAndAtivoTrue(1L))
                .thenReturn(Arrays.asList(turnoGcm));

            List<TurnoGcm> resultado = turnoGcmService.listarAlocacoes(1L);

            assertEquals(1, resultado.size());
        }
    }

    @Nested
    @DisplayName("Testes de Adicao")
    class AdicaoTests {

        @Test
        @DisplayName("Deve adicionar GCM a equipe")
        void deveAdicionarGcmEquipe() {
            when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
            when(gcmRepository.findById(2L)).thenReturn(Optional.of(gcm2));
            when(turnoGcmRepository.findByTurnoAndGcm(turno, gcm2)).thenReturn(Optional.empty());
            when(turnoGcmRepository.save(any(TurnoGcm.class)))
                .thenAnswer(inv -> {
                    TurnoGcm tg = inv.getArgument(0);
                    tg.setId(2L);
                    return tg;
                });

            TurnoGcm resultado = turnoGcmService.adicionarGcmEquipe(1L, 2L, TipoEquipe.EQUIPE_B, usuario);

            assertNotNull(resultado);
            assertEquals(TipoEquipe.EQUIPE_B, resultado.getEquipe());
        }

        @Test
        @DisplayName("Deve lancar excecao quando turno nao encontrado")
        void deveLancarExcecaoQuandoTurnoNaoEncontrado() {
            when(turnoRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () ->
                turnoGcmService.adicionarGcmEquipe(999L, 1L, TipoEquipe.EQUIPE_A, usuario)
            );
        }

        @Test
        @DisplayName("Deve lancar excecao quando GCM nao encontrado")
        void deveLancarExcecaoQuandoGcmNaoEncontrado() {
            when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
            when(gcmRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () ->
                turnoGcmService.adicionarGcmEquipe(1L, 999L, TipoEquipe.EQUIPE_A, usuario)
            );
        }

        @Test
        @DisplayName("Deve lancar excecao quando GCM ja alocado")
        void deveLancarExcecaoQuandoGcmJaAlocado() {
            when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm1));
            when(turnoGcmRepository.findByTurnoAndGcm(turno, gcm1)).thenReturn(Optional.of(turnoGcm));

            assertThrows(IllegalArgumentException.class, () ->
                turnoGcmService.adicionarGcmEquipe(1L, 1L, TipoEquipe.EQUIPE_B, usuario)
            );
        }

        @Test
        @DisplayName("Deve reativar GCM inativo")
        void deveReativarGcmInativo() {
            turnoGcm.setAtivo(false);
            when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm1));
            when(turnoGcmRepository.findByTurnoAndGcm(turno, gcm1)).thenReturn(Optional.of(turnoGcm));
            when(turnoGcmRepository.save(any(TurnoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            TurnoGcm resultado = turnoGcmService.adicionarGcmEquipe(1L, 1L, TipoEquipe.EQUIPE_B, usuario);

            assertTrue(resultado.getAtivo());
            assertEquals(TipoEquipe.EQUIPE_B, resultado.getEquipe());
        }
    }

    @Nested
    @DisplayName("Testes de Mudanca de Equipe")
    class MudancaEquipeTests {

        @Test
        @DisplayName("Deve mudar GCM de equipe")
        void deveMudarEquipe() {
            when(turnoGcmRepository.findByTurnoIdAndGcmId(1L, 1L)).thenReturn(Optional.of(turnoGcm));
            when(turnoGcmRepository.save(any(TurnoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            TurnoGcm resultado = turnoGcmService.mudarEquipe(1L, 1L, TipoEquipe.EQUIPE_B);

            assertEquals(TipoEquipe.EQUIPE_B, resultado.getEquipe());
        }

        @Test
        @DisplayName("Deve lancar excecao ao mudar GCM nao alocado")
        void deveLancarExcecaoAoMudarNaoAlocado() {
            when(turnoGcmRepository.findByTurnoIdAndGcmId(1L, 999L)).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () ->
                turnoGcmService.mudarEquipe(1L, 999L, TipoEquipe.EQUIPE_B)
            );
        }
    }

    @Nested
    @DisplayName("Testes de Remocao")
    class RemocaoTests {

        @Test
        @DisplayName("Deve remover GCM da equipe (desativar)")
        void deveRemoverGcmEquipe() {
            when(turnoGcmRepository.findByTurnoIdAndGcmId(1L, 1L)).thenReturn(Optional.of(turnoGcm));
            when(turnoGcmRepository.save(any(TurnoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            turnoGcmService.removerGcmEquipe(1L, 1L);

            assertFalse(turnoGcm.getAtivo());
        }
    }

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve retornar estatisticas das equipes")
        void deveRetornarEstatisticas() {
            when(turnoGcmRepository.countByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_A)).thenReturn(5L);
            when(turnoGcmRepository.countByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_B)).thenReturn(4L);

            Map<String, Object> resultado = turnoGcmService.getEstatisticasEquipes(1L);

            assertEquals(5L, resultado.get("equipeA"));
            assertEquals(4L, resultado.get("equipeB"));
            assertEquals(9L, resultado.get("total"));
            assertTrue((Boolean) resultado.get("equilibrado"));
        }

        @Test
        @DisplayName("Deve verificar se turno tem equipes")
        void deveVerificarTurnoTemEquipes() {
            when(turnoGcmRepository.countByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_A)).thenReturn(3L);
            when(turnoGcmRepository.countByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_B)).thenReturn(2L);

            assertTrue(turnoGcmService.turnoTemEquipes(1L));
        }

        @Test
        @DisplayName("Deve retornar false quando turno sem equipes")
        void deveRetornarFalseQuandoSemEquipes() {
            when(turnoGcmRepository.countByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_A)).thenReturn(0L);
            when(turnoGcmRepository.countByTurnoIdAndEquipe(1L, TipoEquipe.EQUIPE_B)).thenReturn(0L);

            assertFalse(turnoGcmService.turnoTemEquipes(1L));
        }

        @Test
        @DisplayName("Deve buscar equipe do GCM")
        void deveBuscarEquipeDoGcm() {
            when(turnoGcmRepository.findByTurnoIdAndGcmId(1L, 1L)).thenReturn(Optional.of(turnoGcm));

            Optional<TipoEquipe> resultado = turnoGcmService.getEquipeDoGcm(1L, 1L);

            assertTrue(resultado.isPresent());
            assertEquals(TipoEquipe.EQUIPE_A, resultado.get());
        }
    }

    @Nested
    @DisplayName("Testes de Adicao em Lote")
    class AdicaoLoteTests {

        @Test
        @DisplayName("Deve adicionar GCMs em lote")
        void deveAdicionarEmLote() {
            when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm1));
            when(gcmRepository.findById(2L)).thenReturn(Optional.of(gcm2));
            when(turnoGcmRepository.findByTurnoAndGcm(any(), any())).thenReturn(Optional.empty());
            when(turnoGcmRepository.save(any(TurnoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            int resultado = turnoGcmService.adicionarGcmsEmLote(1L, Arrays.asList(1L, 2L), TipoEquipe.EQUIPE_A, usuario);

            assertEquals(2, resultado);
        }

        @Test
        @DisplayName("Deve retornar zero quando lista vazia")
        void deveRetornarZeroQuandoListaVazia() {
            int resultado = turnoGcmService.adicionarGcmsEmLote(1L, Collections.emptyList(), TipoEquipe.EQUIPE_A, usuario);

            assertEquals(0, resultado);
        }

        @Test
        @DisplayName("Deve retornar zero quando lista nula")
        void deveRetornarZeroQuandoListaNula() {
            int resultado = turnoGcmService.adicionarGcmsEmLote(1L, null, TipoEquipe.EQUIPE_A, usuario);

            assertEquals(0, resultado);
        }
    }
}
