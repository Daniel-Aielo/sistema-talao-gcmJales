package com.demo.MVPGCM.service;

import com.demo.MVPGCM.modules.efetivo.model.TurnoGcm;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.efetivo.service.TurnoGcmService;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoGcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TrocaPlantaoRepository;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.RegimeTurno;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;
import com.demo.MVPGCM.model.Usuario;
import java.time.LocalDate;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoRepository;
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

    @Mock
    private TrocaPlantaoRepository trocaPlantaoRepository;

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

        turnoGcm = new TurnoGcm(turno, gcm1);
        turnoGcm.setId(1L);
        turnoGcm.setAtivo(true);
        turnoGcm.setCriadoPor(usuario);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar GCMs do turno")
        void deveListarGcmsDoTurno() {
            when(turnoGcmRepository.findGcmsByTurnoId(1L))
                .thenReturn(Arrays.asList(gcm1, gcm2));

            List<Gcm> resultado = turnoGcmService.listarGcmsDoTurno(1L);

            assertEquals(2, resultado.size());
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
        @DisplayName("Deve adicionar GCM ao turno")
        void deveAdicionarGcmAoTurno() {
            when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
            when(gcmRepository.findById(2L)).thenReturn(Optional.of(gcm2));
            when(turnoGcmRepository.findByTurnoAndGcm(turno, gcm2)).thenReturn(Optional.empty());
            when(turnoGcmRepository.save(any(TurnoGcm.class)))
                .thenAnswer(inv -> {
                    TurnoGcm tg = inv.getArgument(0);
                    tg.setId(2L);
                    return tg;
                });

            TurnoGcm resultado = turnoGcmService.adicionarGcmAoTurno(1L, 2L, usuario);

            assertNotNull(resultado);
            verify(turnoGcmRepository).save(any(TurnoGcm.class));
        }

        @Test
        @DisplayName("Deve lancar excecao quando turno nao encontrado")
        void deveLancarExcecaoQuandoTurnoNaoEncontrado() {
            when(turnoRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () ->
                turnoGcmService.adicionarGcmAoTurno(999L, 1L, usuario)
            );
        }

        @Test
        @DisplayName("Deve lancar excecao quando GCM nao encontrado")
        void deveLancarExcecaoQuandoGcmNaoEncontrado() {
            when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
            when(gcmRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () ->
                turnoGcmService.adicionarGcmAoTurno(1L, 999L, usuario)
            );
        }

        @Test
        @DisplayName("Deve lancar excecao quando GCM ja alocado")
        void deveLancarExcecaoQuandoGcmJaAlocado() {
            when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
            when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm1));
            when(turnoGcmRepository.findByTurnoAndGcm(turno, gcm1)).thenReturn(Optional.of(turnoGcm));

            assertThrows(IllegalArgumentException.class, () ->
                turnoGcmService.adicionarGcmAoTurno(1L, 1L, usuario)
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

            TurnoGcm resultado = turnoGcmService.adicionarGcmAoTurno(1L, 1L, usuario);

            assertTrue(resultado.getAtivo());
        }
    }

    @Nested
    @DisplayName("Testes de Remocao")
    class RemocaoTests {

        @Test
        @DisplayName("Deve remover GCM do turno (desativar)")
        void deveRemoverGcmDoTurno() {
            when(turnoGcmRepository.findByTurnoIdAndGcmId(1L, 1L)).thenReturn(Optional.of(turnoGcm));
            when(turnoGcmRepository.save(any(TurnoGcm.class))).thenAnswer(inv -> inv.getArgument(0));

            turnoGcmService.removerGcmDoTurno(1L, 1L);

            assertFalse(turnoGcm.getAtivo());
        }

        @Test
        @DisplayName("Deve lancar excecao ao remover GCM nao alocado")
        void deveLancarExcecaoAoRemoverNaoAlocado() {
            when(turnoGcmRepository.findByTurnoIdAndGcmId(1L, 999L)).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () ->
                turnoGcmService.removerGcmDoTurno(1L, 999L)
            );
        }
    }

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve retornar estatisticas do turno")
        void deveRetornarEstatisticas() {
            // Configura gcm1 como motorista e graduado
            gcm1.setCnhCategoria("AB");
            gcm1.setCnhValidade(LocalDate.now().plusYears(1));
            gcm1.setPosto(PostoGcm.INSPETOR); // Posto graduado

            // gcm2 nao e motorista nem graduado
            gcm2.setCnhCategoria(null);
            gcm2.setPosto(PostoGcm.GCM); // Posto nao graduado

            when(turnoGcmRepository.findGcmsByTurnoId(1L))
                .thenReturn(Arrays.asList(gcm1, gcm2));

            Map<String, Object> resultado = turnoGcmService.getEstatisticasTurno(1L);

            assertEquals(2L, resultado.get("totalGcms"));
            assertEquals(1L, resultado.get("motoristas"));
            assertEquals(1L, resultado.get("graduados"));
        }

        @Test
        @DisplayName("Deve verificar se turno tem GCMs")
        void deveVerificarTurnoTemGcms() {
            when(turnoGcmRepository.countByTurnoId(1L)).thenReturn(3L);

            assertTrue(turnoGcmService.turnoTemGcms(1L));
        }

        @Test
        @DisplayName("Deve retornar false quando turno sem GCMs")
        void deveRetornarFalseQuandoSemGcms() {
            when(turnoGcmRepository.countByTurnoId(1L)).thenReturn(0L);

            assertFalse(turnoGcmService.turnoTemGcms(1L));
        }

        @Test
        @DisplayName("Deve buscar turno do GCM")
        void deveBuscarTurnoDoGcm() {
            when(turnoGcmRepository.findTurnoAtivoDoGcm(1L)).thenReturn(Optional.of(turno));

            Optional<Turno> resultado = turnoGcmService.getTurnoDoGcm(1L);

            assertTrue(resultado.isPresent());
            assertEquals("Turno Manha", resultado.get().getNome());
        }

        @Test
        @DisplayName("Deve contar GCMs no turno")
        void deveContarGcmsNoTurno() {
            when(turnoGcmRepository.countByTurnoId(1L)).thenReturn(5L);

            long resultado = turnoGcmService.contarGcmsNoTurno(1L);

            assertEquals(5L, resultado);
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

            int resultado = turnoGcmService.adicionarGcmsEmLote(1L, Arrays.asList(1L, 2L), usuario);

            assertEquals(2, resultado);
        }

        @Test
        @DisplayName("Deve retornar zero quando lista vazia")
        void deveRetornarZeroQuandoListaVazia() {
            int resultado = turnoGcmService.adicionarGcmsEmLote(1L, Collections.emptyList(), usuario);

            assertEquals(0, resultado);
        }

        @Test
        @DisplayName("Deve retornar zero quando lista nula")
        void deveRetornarZeroQuandoListaNula() {
            int resultado = turnoGcmService.adicionarGcmsEmLote(1L, null, usuario);

            assertEquals(0, resultado);
        }
    }

    @Nested
    @DisplayName("Testes de Visibilidade por Turno")
    class VisibilidadeTurnoTests {

        private Turno turnoAlfa;
        private Turno turnoBravo;
        private Gcm gcmJoao;
        private Gcm gcmPedro;

        @BeforeEach
        void setUpVisibilidade() {
            turnoAlfa = new Turno();
            turnoAlfa.setId(10L);
            turnoAlfa.setNome("Turno Alfa");
            turnoAlfa.setRegime(RegimeTurno.REGIME_12X36);

            turnoBravo = new Turno();
            turnoBravo.setId(20L);
            turnoBravo.setNome("Turno Bravo");
            turnoBravo.setRegime(RegimeTurno.REGIME_12X36);

            gcmJoao = new Gcm();
            gcmJoao.setId(100L);
            gcmJoao.setNome("Joao");
            gcmJoao.setMatricula("100");

            gcmPedro = new Gcm();
            gcmPedro.setId(200L);
            gcmPedro.setNome("Pedro");
            gcmPedro.setMatricula("200");
        }

        @Test
        @DisplayName("Deve retornar turno fixo quando GCM nao tem trocas")
        void deveRetornarTurnoFixoQuandoSemTrocas() {
            LocalDate hoje = LocalDate.now();

            when(turnoGcmRepository.findTurnoAtivoDoGcm(100L)).thenReturn(Optional.of(turnoAlfa));
            when(trocaPlantaoRepository.findAprovadasComoSolicitanteNaData(100L, hoje))
                .thenReturn(Collections.emptyList());
            when(trocaPlantaoRepository.findAprovadasComoSubstitutoNaData(100L, hoje))
                .thenReturn(Collections.emptyList());

            Set<Long> turnos = turnoGcmService.getTurnosVisiveis(100L, hoje);

            assertEquals(1, turnos.size());
            assertTrue(turnos.contains(10L));
        }

        @Test
        @DisplayName("Deve remover turno fixo quando GCM foi substituido (solicitante)")
        void deveRemoverTurnoQuandoFoiSubstituido() {
            LocalDate hoje = LocalDate.now();

            TrocaPlantao troca = new TrocaPlantao();
            troca.setSolicitante(gcmJoao);
            troca.setSubstituto(gcmPedro);

            when(turnoGcmRepository.findTurnoAtivoDoGcm(100L)).thenReturn(Optional.of(turnoAlfa));
            when(trocaPlantaoRepository.findAprovadasComoSolicitanteNaData(100L, hoje))
                .thenReturn(Arrays.asList(troca));
            when(trocaPlantaoRepository.findAprovadasComoSubstitutoNaData(100L, hoje))
                .thenReturn(Collections.emptyList());

            Set<Long> turnos = turnoGcmService.getTurnosVisiveis(100L, hoje);

            // Quando e solicitante, perde acesso ao turno fixo
            assertTrue(turnos.isEmpty());
        }

        @Test
        @DisplayName("Deve adicionar turno do solicitante quando GCM e substituto")
        void deveAdicionarTurnoQuandoEhSubstituto() {
            LocalDate hoje = LocalDate.now();

            TrocaPlantao troca = new TrocaPlantao();
            troca.setSolicitante(gcmJoao);
            troca.setSubstituto(gcmPedro);

            // Pedro (200L) e substituto
            when(turnoGcmRepository.findTurnoAtivoDoGcm(200L)).thenReturn(Optional.of(turnoBravo));
            when(trocaPlantaoRepository.findAprovadasComoSolicitanteNaData(200L, hoje))
                .thenReturn(Collections.emptyList());
            when(trocaPlantaoRepository.findAprovadasComoSubstitutoNaData(200L, hoje))
                .thenReturn(Arrays.asList(troca));
            // Joao (solicitante) esta no turnoAlfa
            when(turnoGcmRepository.findTurnoAtivoDoGcm(100L)).thenReturn(Optional.of(turnoAlfa));

            Set<Long> turnos = turnoGcmService.getTurnosVisiveis(200L, hoje);

            // Deve ver o turno fixo (Bravo) + turno do solicitante (Alfa)
            assertEquals(2, turnos.size());
            assertTrue(turnos.contains(10L)); // Alfa (do solicitante)
            assertTrue(turnos.contains(20L)); // Bravo (proprio)
        }

        @Test
        @DisplayName("Deve retornar vazio quando GCM nao tem turno")
        void deveRetornarVazioQuandoSemTurno() {
            LocalDate hoje = LocalDate.now();

            when(turnoGcmRepository.findTurnoAtivoDoGcm(999L)).thenReturn(Optional.empty());
            when(trocaPlantaoRepository.findAprovadasComoSolicitanteNaData(999L, hoje))
                .thenReturn(Collections.emptyList());
            when(trocaPlantaoRepository.findAprovadasComoSubstitutoNaData(999L, hoje))
                .thenReturn(Collections.emptyList());

            Set<Long> turnos = turnoGcmService.getTurnosVisiveis(999L, hoje);

            assertTrue(turnos.isEmpty());
        }

        @Test
        @DisplayName("Deve retornar usuarios do turno")
        void deveRetornarUsuariosDoTurno() {
            when(turnoGcmRepository.findUsuarioIdsByTurnoId(10L))
                .thenReturn(Arrays.asList(1L, 2L, 3L));

            List<Long> usuarios = turnoGcmService.getUsuariosDoTurno(10L);

            assertEquals(3, usuarios.size());
            assertTrue(usuarios.contains(1L));
            assertTrue(usuarios.contains(2L));
            assertTrue(usuarios.contains(3L));
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando turno sem usuarios")
        void deveRetornarVazioQuandoTurnoSemUsuarios() {
            when(turnoGcmRepository.findUsuarioIdsByTurnoId(999L))
                .thenReturn(Collections.emptyList());

            List<Long> usuarios = turnoGcmService.getUsuariosDoTurno(999L);

            assertTrue(usuarios.isEmpty());
        }
    }
}
