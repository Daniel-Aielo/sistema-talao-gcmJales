package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.TrocaPlantaoRepository;
import com.demo.MVPGCM.repository.EscalaItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TrocaPlantaoService")
class TrocaPlantaoServiceTest {

    @Mock
    private TrocaPlantaoRepository trocaRepository;

    @Mock
    private EscalaItemRepository escalaItemRepository;

    @Mock
    private EscalaService escalaService;

    @Mock
    private GcmService gcmService;

    @Mock
    private BancoHorasService bancoHorasService;

    @InjectMocks
    private TrocaPlantaoService trocaService;

    private Escala escala;
    private Gcm solicitante;
    private Gcm substituto;
    private Usuario usuario;
    private TrocaPlantao troca;
    private EscalaItem itemSolicitante;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Admin");

        solicitante = new Gcm();
        solicitante.setId(1L);
        solicitante.setNome("Silva");
        solicitante.setMatricula("001");

        substituto = new Gcm();
        substituto.setId(2L);
        substituto.setNome("Santos");
        substituto.setMatricula("002");

        escala = new Escala();
        escala.setId(1L);
        escala.setStatus(StatusEscala.PUBLICADA);
        escala.setMes(LocalDate.now().getMonthValue());
        escala.setAno(LocalDate.now().getYear());

        troca = new TrocaPlantao();
        troca.setId(1L);
        troca.setEscala(escala);
        troca.setSolicitante(solicitante);
        troca.setSubstituto(substituto);
        troca.setData(LocalDate.now().plusDays(5));
        troca.setMotivo("Compromisso pessoal");
        troca.setStatus(StatusTroca.PENDENTE);

        itemSolicitante = new EscalaItem();
        itemSolicitante.setId(1L);
        itemSolicitante.setEscala(escala);
        itemSolicitante.setGcm(solicitante);
        itemSolicitante.setData(LocalDate.now().plusDays(5));
        itemSolicitante.setTipo(TipoEscalaItem.SERVICO);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todas as trocas")
        void deveListarTodas() {
            when(trocaRepository.findAll()).thenReturn(Arrays.asList(troca));

            List<TrocaPlantao> resultado = trocaService.listarTodas();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar trocas por escala")
        void deveListarPorEscala() {
            when(trocaRepository.findByEscalaOrderByDataSolicitacaoDesc(escala))
                .thenReturn(Arrays.asList(troca));

            List<TrocaPlantao> resultado = trocaService.listarPorEscala(escala);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar trocas por status")
        void deveListarPorStatus() {
            when(trocaRepository.findByStatusOrderByDataSolicitacaoDesc(StatusTroca.PENDENTE))
                .thenReturn(Arrays.asList(troca));

            List<TrocaPlantao> resultado = trocaService.listarPorStatus(StatusTroca.PENDENTE);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar trocas aguardando aprovacao")
        void deveListarAguardandoAprovacao() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            when(trocaRepository.findAguardandoAprovacao()).thenReturn(Arrays.asList(troca));

            List<TrocaPlantao> resultado = trocaService.listarAguardandoAprovacao();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar trocas pendentes para GCM")
        void deveListarPendentesParaGcm() {
            when(trocaRepository.findPendentesParaGcm(substituto))
                .thenReturn(Arrays.asList(troca));

            List<TrocaPlantao> resultado = trocaService.listarPendentesParaGcm(substituto);

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar solicitacoes por GCM")
        void deveListarSolicitacoesPorGcm() {
            when(trocaRepository.findByGcmSolicitante(solicitante))
                .thenReturn(Arrays.asList(troca));

            List<TrocaPlantao> resultado = trocaService.listarSolicitacoesPorGcm(solicitante);

            assertEquals(1, resultado.size());
        }
    }

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar troca por ID")
        void deveBuscarPorId() {
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));

            Optional<TrocaPlantao> resultado = trocaService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(StatusTroca.PENDENTE, resultado.get().getStatus());
        }
    }

    @Nested
    @DisplayName("Testes de Resposta do Substituto")
    class RespostaSubstitutoTests {

        @Test
        @DisplayName("Deve aceitar troca")
        void deveAceitarTroca() {
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.aceitar(1L, "Aceito a troca");

            assertEquals(StatusTroca.ACEITA_SUBSTITUTO, resultado.getStatus());
            assertNotNull(resultado.getDataRespostaSubstituto());
            assertEquals("Aceito a troca", resultado.getObservacaoSubstituto());
        }

        @Test
        @DisplayName("Deve recusar troca pelo substituto")
        void deveRecusarTrocaPeloSubstituto() {
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.recusarSubstituto(1L, "Nao posso nesta data");

            assertEquals(StatusTroca.REJEITADA_SUBSTITUTO, resultado.getStatus());
        }

        @Test
        @DisplayName("Deve lancar excecao ao aceitar troca nao pendente")
        void deveLancarExcecaoAoAceitarNaoPendente() {
            troca.setStatus(StatusTroca.APROVADA);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));

            assertThrows(RuntimeException.class, () ->
                trocaService.aceitar(1L, "Aceito")
            );
        }
    }

    @Nested
    @DisplayName("Testes de Aprovacao do Supervisor")
    class AprovacaoSupervisorTests {

        @Test
        @DisplayName("Deve aprovar troca")
        void deveAprovarTroca() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, troca.getData()))
                .thenReturn(Optional.of(itemSolicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, substituto, troca.getData()))
                .thenReturn(Optional.empty());
            when(escalaItemRepository.save(any(EscalaItem.class))).thenAnswer(inv -> inv.getArgument(0));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));
            when(bancoHorasService.registrarDebitoTroca(any(TrocaPlantao.class))).thenReturn(new java.util.ArrayList<>());

            TrocaPlantao resultado = trocaService.aprovar(1L, usuario, "Aprovado");

            assertEquals(StatusTroca.APROVADA, resultado.getStatus());
            assertEquals(usuario, resultado.getAprovadoPor());
            verify(bancoHorasService).registrarDebitoTroca(any(TrocaPlantao.class));
        }

        @Test
        @DisplayName("Deve rejeitar troca pelo supervisor")
        void deveRejeitarTrocaPeloSupervisor() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.rejeitar(1L, usuario, "Necessidade de servico");

            assertEquals(StatusTroca.REJEITADA_SUPERVISOR, resultado.getStatus());
        }

        @Test
        @DisplayName("Deve lancar excecao ao aprovar troca nao aceita")
        void deveLancarExcecaoAoAprovarNaoAceita() {
            troca.setStatus(StatusTroca.PENDENTE);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));

            assertThrows(RuntimeException.class, () ->
                trocaService.aprovar(1L, usuario, "obs")
            );
        }
    }

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve retornar estatisticas")
        void deveRetornarEstatisticas() {
            when(trocaRepository.countByStatus(StatusTroca.PENDENTE)).thenReturn(5L);
            when(trocaRepository.countAguardandoAprovacao()).thenReturn(3L);
            when(trocaRepository.countByStatus(StatusTroca.APROVADA)).thenReturn(10L);
            when(trocaRepository.countByStatus(StatusTroca.REJEITADA_SUBSTITUTO)).thenReturn(2L);
            when(trocaRepository.countByStatus(StatusTroca.REJEITADA_SUPERVISOR)).thenReturn(1L);

            Map<String, Object> resultado = trocaService.getEstatisticas();

            assertEquals(5L, resultado.get("pendentes"));
            assertEquals(3L, resultado.get("aguardandoAprovacao"));
            assertEquals(10L, resultado.get("aprovadas"));
            assertEquals(3L, resultado.get("rejeitadas"));
        }

        @Test
        @DisplayName("Deve listar trocas recentes")
        void deveListarRecentes() {
            when(trocaRepository.findRecentes(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(troca));

            List<TrocaPlantao> resultado = trocaService.listarRecentes();

            assertEquals(1, resultado.size());
        }
    }
}
