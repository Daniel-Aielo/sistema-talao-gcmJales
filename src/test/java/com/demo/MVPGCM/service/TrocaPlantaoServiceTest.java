package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.service.BancoHorasService;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.TipoEscalaItem;
import com.demo.MVPGCM.modules.efetivo.service.TrocaPlantaoService;
import com.demo.MVPGCM.modules.efetivo.model.TrocaPlantao;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;
import com.demo.MVPGCM.modules.efetivo.model.StatusTroca;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.repository.TrocaPlantaoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import com.demo.MVPGCM.util.DiaUtilUtil;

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
        @DisplayName("Deve aprovar troca (apos aprovacao do inspetor)")
        void deveAprovarTroca() {
            // Mudanca 1: Agora precisa de APROVADA_INSPETOR para aprovar pelo Comando
            troca.setStatus(StatusTroca.APROVADA_INSPETOR);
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
        @DisplayName("Deve rejeitar troca pelo supervisor (apos aprovacao do inspetor)")
        void deveRejeitarTrocaPeloSupervisor() {
            // Mudanca 1: Agora precisa de APROVADA_INSPETOR para rejeitar pelo Comando
            troca.setStatus(StatusTroca.APROVADA_INSPETOR);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.rejeitar(1L, usuario, "Necessidade de servico");

            assertEquals(StatusTroca.REJEITADA_SUPERVISOR, resultado.getStatus());
        }

        @Test
        @DisplayName("Deve lancar excecao ao aprovar troca nao aprovada pelo inspetor")
        void deveLancarExcecaoAoAprovarNaoAceita() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO); // Status anterior ao do inspetor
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

    // ========== TESTES DE REGRAS DE NEGOCIO ==========

    @Nested
    @DisplayName("Regra: Antecedencia minima de 3 dias uteis")
    class AntecedenciaMinimaTests {

        private LocalDate proximoDiaUtil(int diasUteis) {
            return DiaUtilUtil.adicionarDiasUteis(LocalDate.now(), diasUteis);
        }

        @Test
        @DisplayName("Deve rejeitar solicitacao com menos de 3 dias uteis de antecedencia")
        void deveRejeitarComAntecedenciaInsuficiente() {
            // Data com apenas 2 dias uteis de antecedencia
            LocalDate dataComAntecedenciaInsuficiente = proximoDiaUtil(2);

            // Configurar escala para o mes/ano correto
            escala.setMes(dataComAntecedenciaInsuficiente.getMonthValue());
            escala.setAno(dataComAntecedenciaInsuficiente.getYear());

            itemSolicitante.setData(dataComAntecedenciaInsuficiente);

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(substituto));

            // Validacao de antecedencia ocorre antes da validacao de reposicao
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                trocaService.solicitar(1L, 1L, 2L, dataComAntecedenciaInsuficiente, null, "motivo", usuario)
            );

            assertTrue(exception.getMessage().contains("dias uteis de antecedencia"));
        }

        @Test
        @DisplayName("Deve aceitar solicitacao com exatamente 3 dias uteis de antecedencia")
        void deveAceitarComAntecedenciaExata() {
            // Data com exatamente 3 dias uteis de antecedencia
            LocalDate dataValida = proximoDiaUtil(3);
            // Data de reposicao (folga) no mesmo mes
            LocalDate dataReposicao = dataValida.plusDays(2);
            if (dataReposicao.getMonth() != dataValida.getMonth()) {
                dataReposicao = dataValida.minusDays(2);
            }

            // Configurar escala para o mes/ano correto
            escala.setMes(dataValida.getMonthValue());
            escala.setAno(dataValida.getYear());

            itemSolicitante.setData(dataValida);

            EscalaItem itemFolga = new EscalaItem();
            itemFolga.setEscala(escala);
            itemFolga.setGcm(solicitante);
            itemFolga.setData(dataReposicao);
            itemFolga.setTipo(TipoEscalaItem.FOLGA);

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(substituto));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataValida))
                .thenReturn(Optional.of(itemSolicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataReposicao))
                .thenReturn(Optional.of(itemFolga));
            when(trocaRepository.existsTrocaAtivaParaGcmNaData(solicitante, dataValida))
                .thenReturn(false);
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.solicitar(1L, 1L, 2L, dataValida, dataReposicao, "motivo", usuario);

            assertNotNull(resultado);
            assertEquals(StatusTroca.PENDENTE, resultado.getStatus());
        }

        @Test
        @DisplayName("Deve aceitar solicitacao com mais de 3 dias uteis de antecedencia")
        void deveAceitarComAntecedenciaSuficiente() {
            // Data com 5 dias uteis de antecedencia
            LocalDate dataValida = proximoDiaUtil(5);
            // Data de reposicao (folga) no mesmo mes
            LocalDate dataReposicao = dataValida.plusDays(2);
            if (dataReposicao.getMonth() != dataValida.getMonth()) {
                dataReposicao = dataValida.minusDays(2);
            }

            // Configurar escala para o mes/ano correto
            escala.setMes(dataValida.getMonthValue());
            escala.setAno(dataValida.getYear());

            itemSolicitante.setData(dataValida);

            EscalaItem itemFolga = new EscalaItem();
            itemFolga.setEscala(escala);
            itemFolga.setGcm(solicitante);
            itemFolga.setData(dataReposicao);
            itemFolga.setTipo(TipoEscalaItem.FOLGA);

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(substituto));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataValida))
                .thenReturn(Optional.of(itemSolicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataReposicao))
                .thenReturn(Optional.of(itemFolga));
            when(trocaRepository.existsTrocaAtivaParaGcmNaData(solicitante, dataValida))
                .thenReturn(false);
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.solicitar(1L, 1L, 2L, dataValida, dataReposicao, "motivo", usuario);

            assertNotNull(resultado);
        }

        @Test
        @DisplayName("Deve rejeitar multiplas datas com antecedencia insuficiente")
        void deveRejeitarMultiplasDatasComAntecedenciaInsuficiente() {
            // Todas as datas com antecedencia insuficiente
            LocalDate data1 = proximoDiaUtil(1);
            LocalDate data2 = proximoDiaUtil(2);
            List<LocalDate> datasInvalidas = Arrays.asList(data1, data2);

            // Configurar escala para o mes/ano correto
            escala.setMes(data1.getMonthValue());
            escala.setAno(data1.getYear());

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(substituto));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                trocaService.solicitarMultiplasDatas(1L, 1L, 2L, datasInvalidas, "motivo", usuario)
            );

            assertTrue(exception.getMessage().contains("Nenhuma data valida"));
        }
    }

    @Nested
    @DisplayName("Regra: Prazo de 2 dias uteis para supervisor")
    class PrazoSupervisorTests {

        @Test
        @DisplayName("Deve definir dataLimiteSupervisor ao aceitar troca")
        void deveDefinirDataLimiteAoAceitar() {
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.aceitar(1L, "Aceito");

            assertNotNull(resultado.getDataLimiteSupervisor());
            // O prazo deve ser 2 dias uteis a partir de hoje
            LocalDate prazoEsperado = DiaUtilUtil.adicionarDiasUteis(LocalDate.now(), 2);
            assertEquals(prazoEsperado, resultado.getDataLimiteSupervisor());
        }

        @Test
        @DisplayName("Prazo supervisor deve considerar fim de semana")
        void prazoDeveConsiderarFimDeSemana() {
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.aceitar(1L, "Aceito");

            // O prazo nao pode cair em sabado ou domingo
            DayOfWeek diaSemana = resultado.getDataLimiteSupervisor().getDayOfWeek();
            assertNotEquals(DayOfWeek.SATURDAY, diaSemana);
            assertNotEquals(DayOfWeek.SUNDAY, diaSemana);
        }
    }

    @Nested
    @DisplayName("Modelo TrocaPlantao: Metodos de prazo")
    class TrocaPlantaoModelTests {

        @Test
        @DisplayName("isPrazoSupervisorExpirado deve retornar false se nao aguardando aprovacao")
        void prazoNaoExpiradoSeNaoAguardando() {
            troca.setStatus(StatusTroca.PENDENTE);
            troca.setDataLimiteSupervisor(LocalDate.now().minusDays(5));

            assertFalse(troca.isPrazoSupervisorExpirado());
        }

        @Test
        @DisplayName("isPrazoSupervisorExpirado deve retornar false se prazo nao definido")
        void prazoNaoExpiradoSeSemPrazo() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            troca.setDataLimiteSupervisor(null);

            assertFalse(troca.isPrazoSupervisorExpirado());
        }

        @Test
        @DisplayName("isPrazoSupervisorExpirado deve retornar true se prazo passou")
        void prazoExpiradoSePrazoPassou() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            troca.setDataLimiteSupervisor(LocalDate.now().minusDays(1));

            assertTrue(troca.isPrazoSupervisorExpirado());
        }

        @Test
        @DisplayName("isPrazoSupervisorExpirado deve retornar false se prazo e hoje ou futuro")
        void prazoNaoExpiradoSeHojeOuFuturo() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            troca.setDataLimiteSupervisor(LocalDate.now());

            assertFalse(troca.isPrazoSupervisorExpirado());

            troca.setDataLimiteSupervisor(LocalDate.now().plusDays(1));
            assertFalse(troca.isPrazoSupervisorExpirado());
        }

        @Test
        @DisplayName("getDiasRestantesSupervisor retorna -1 se prazo nao definido")
        void diasRestantesRetornaMenosUmSeSemPrazo() {
            troca.setDataLimiteSupervisor(null);

            assertEquals(-1, troca.getDiasRestantesSupervisor());
        }

        @Test
        @DisplayName("getDiasRestantesSupervisor retorna 0 se prazo e hoje")
        void diasRestantesRetornaZeroSeHoje() {
            troca.setDataLimiteSupervisor(LocalDate.now());

            assertEquals(0, troca.getDiasRestantesSupervisor());
        }

        @Test
        @DisplayName("isPrazoSupervisorProximo deve retornar true se 0 ou 1 dia restante")
        void prazoProximoSeUmDiaOuMenos() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            troca.setDataLimiteSupervisor(LocalDate.now());

            assertTrue(troca.isPrazoSupervisorProximo());

            // Proximo dia util
            troca.setDataLimiteSupervisor(DiaUtilUtil.adicionarDiasUteis(LocalDate.now(), 1));
            assertTrue(troca.isPrazoSupervisorProximo());
        }

        @Test
        @DisplayName("isPrazoSupervisorProximo deve retornar false se mais de 1 dia restante")
        void prazoNaoProximoSeMaisDeUmDia() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            // Prazo em 3 dias uteis
            troca.setDataLimiteSupervisor(DiaUtilUtil.adicionarDiasUteis(LocalDate.now(), 3));

            assertFalse(troca.isPrazoSupervisorProximo());
        }
    }

    // ========== MUDANCA 1: FLUXO 3 NIVEIS ==========

    @Nested
    @DisplayName("Mudanca 1: Aprovacao pelo Inspetor (3 niveis)")
    class AprovacaoInspetorTests {

        @Test
        @DisplayName("Deve aprovar troca pelo inspetor")
        void deveAprovarPeloInspetor() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.aprovarInspetor(1L, usuario, "Aprovado pelo inspetor");

            assertEquals(StatusTroca.APROVADA_INSPETOR, resultado.getStatus());
            assertEquals(usuario, resultado.getAprovadoInspetorPor());
            assertNotNull(resultado.getDataAprovacaoInspetor());
            assertEquals("Aprovado pelo inspetor", resultado.getObservacaoInspetor());
            assertNotNull(resultado.getDataLimiteComando());
        }

        @Test
        @DisplayName("Deve rejeitar troca pelo inspetor")
        void deveRejeitarPeloInspetor() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.rejeitarInspetor(1L, usuario, "Motivo da rejeicao");

            assertEquals(StatusTroca.REJEITADA_INSPETOR, resultado.getStatus());
            assertEquals(usuario, resultado.getAprovadoInspetorPor());
            assertNotNull(resultado.getDataAprovacaoInspetor());
        }

        @Test
        @DisplayName("Deve lancar excecao ao aprovar inspetor se status nao e ACEITA_SUBSTITUTO")
        void deveLancarExcecaoSeStatusInvalidoParaAprovacaoInspetor() {
            troca.setStatus(StatusTroca.PENDENTE);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                trocaService.aprovarInspetor(1L, usuario, "obs")
            );

            assertTrue(exception.getMessage().contains("nao pode ser aprovada pelo inspetor"));
        }

        @Test
        @DisplayName("Deve definir dataLimiteComando ao aprovar pelo inspetor")
        void deveDefinirDataLimiteComandoAoAprovarInspetor() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.aprovarInspetor(1L, usuario, "Aprovado");

            assertNotNull(resultado.getDataLimiteComando());
            // Deve ser 2 dias uteis a partir de hoje
            LocalDate prazoEsperado = DiaUtilUtil.adicionarDiasUteis(LocalDate.now(), 2);
            assertEquals(prazoEsperado, resultado.getDataLimiteComando());
        }

        @Test
        @DisplayName("Comando so pode aprovar apos aprovacao do inspetor")
        void comandoSoAprovaAposInspetor() {
            troca.setStatus(StatusTroca.APROVADA_INSPETOR);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, troca.getData()))
                .thenReturn(Optional.of(itemSolicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, substituto, troca.getData()))
                .thenReturn(Optional.empty());
            when(escalaItemRepository.save(any(EscalaItem.class))).thenAnswer(inv -> inv.getArgument(0));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));
            when(bancoHorasService.registrarDebitoTroca(any(TrocaPlantao.class))).thenReturn(new java.util.ArrayList<>());

            TrocaPlantao resultado = trocaService.aprovar(1L, usuario, "Aprovado pelo comando");

            assertEquals(StatusTroca.APROVADA, resultado.getStatus());
        }

        @Test
        @DisplayName("Deve lancar excecao se comando tentar aprovar sem aprovacao do inspetor")
        void deveLancarExcecaoSeSemAprovacaoInspetor() {
            troca.setStatus(StatusTroca.ACEITA_SUBSTITUTO);
            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                trocaService.aprovar(1L, usuario, "obs")
            );

            assertTrue(exception.getMessage().contains("Inspetor primeiro"));
        }
    }

    // ========== MUDANCA 3: REPOSICAO OBRIGATORIA ==========

    @Nested
    @DisplayName("Mudanca 3: Reposicao obrigatoria no mesmo mes")
    class ReposicaoObrigatoriaTests {

        private LocalDate proximoDiaUtil(int diasUteis) {
            return DiaUtilUtil.adicionarDiasUteis(LocalDate.now(), diasUteis);
        }

        @Test
        @DisplayName("Deve rejeitar solicitacao sem data de reposicao")
        void deveRejeitarSemDataReposicao() {
            LocalDate dataTroca = proximoDiaUtil(5);

            escala.setMes(dataTroca.getMonthValue());
            escala.setAno(dataTroca.getYear());

            itemSolicitante.setData(dataTroca);

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(substituto));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataTroca))
                .thenReturn(Optional.of(itemSolicitante));
            when(trocaRepository.existsTrocaAtivaParaGcmNaData(solicitante, dataTroca))
                .thenReturn(false);

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                trocaService.solicitar(1L, 1L, 2L, dataTroca, null, "motivo", usuario)
            );

            assertTrue(exception.getMessage().contains("Data de reposicao e obrigatoria"));
        }

        @Test
        @DisplayName("Deve rejeitar reposicao fora do mesmo mes")
        void deveRejeitarReposicaoForaDoMes() {
            LocalDate dataTroca = proximoDiaUtil(5);
            LocalDate dataReposicao = dataTroca.plusMonths(1);

            escala.setMes(dataTroca.getMonthValue());
            escala.setAno(dataTroca.getYear());

            itemSolicitante.setData(dataTroca);

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(substituto));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataTroca))
                .thenReturn(Optional.of(itemSolicitante));
            when(trocaRepository.existsTrocaAtivaParaGcmNaData(solicitante, dataTroca))
                .thenReturn(false);

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                trocaService.solicitar(1L, 1L, 2L, dataTroca, dataReposicao, "motivo", usuario)
            );

            assertTrue(exception.getMessage().contains("mesmo mes"));
        }

        @Test
        @DisplayName("Deve aceitar solicitacao com reposicao no mesmo mes")
        void deveAceitarComReposicaoNoMesmoMes() {
            LocalDate dataTroca = proximoDiaUtil(5);
            // Encontrar um dia de folga no mesmo mes
            LocalDate dataReposicao = dataTroca.plusDays(3);
            while (dataReposicao.getMonth() != dataTroca.getMonth()) {
                dataReposicao = dataReposicao.minusDays(1);
            }

            escala.setMes(dataTroca.getMonthValue());
            escala.setAno(dataTroca.getYear());

            itemSolicitante.setData(dataTroca);

            EscalaItem itemFolga = new EscalaItem();
            itemFolga.setId(2L);
            itemFolga.setEscala(escala);
            itemFolga.setGcm(solicitante);
            itemFolga.setData(dataReposicao);
            itemFolga.setTipo(TipoEscalaItem.FOLGA);

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(substituto));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataTroca))
                .thenReturn(Optional.of(itemSolicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataReposicao))
                .thenReturn(Optional.of(itemFolga));
            when(trocaRepository.existsTrocaAtivaParaGcmNaData(solicitante, dataTroca))
                .thenReturn(false);
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.solicitar(1L, 1L, 2L, dataTroca, dataReposicao, "motivo", usuario);

            assertNotNull(resultado);
            assertEquals(dataReposicao, resultado.getDataReposicao());
            assertEquals(StatusTroca.PENDENTE, resultado.getStatus());
        }

        @Test
        @DisplayName("Deve rejeitar reposicao em dia que nao e folga")
        void deveRejeitarReposicaoEmDiaDeServico() {
            LocalDate dataTroca = proximoDiaUtil(5);
            LocalDate tempReposicao = dataTroca.plusDays(2);
            while (tempReposicao.getMonth() != dataTroca.getMonth()) {
                tempReposicao = tempReposicao.minusDays(1);
            }
            final LocalDate dataReposicao = tempReposicao;

            escala.setMes(dataTroca.getMonthValue());
            escala.setAno(dataTroca.getYear());

            itemSolicitante.setData(dataTroca);

            // Item de servico na data de reposicao (nao e folga)
            EscalaItem itemServico = new EscalaItem();
            itemServico.setId(2L);
            itemServico.setEscala(escala);
            itemServico.setGcm(solicitante);
            itemServico.setData(dataReposicao);
            itemServico.setTipo(TipoEscalaItem.SERVICO);

            when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(solicitante));
            when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(substituto));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataTroca))
                .thenReturn(Optional.of(itemSolicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataReposicao))
                .thenReturn(Optional.of(itemServico));

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                trocaService.solicitar(1L, 1L, 2L, dataTroca, dataReposicao, "motivo", usuario)
            );

            assertTrue(exception.getMessage().contains("FOLGA"));
        }

        @Test
        @DisplayName("Reposicao efetivada deve alterar escala de FOLGA para SERVICO")
        void deveEfetuarReposicaoNaAprovacao() {
            LocalDate dataTroca = proximoDiaUtil(5);
            LocalDate tempReposicao = dataTroca.plusDays(2);
            while (tempReposicao.getMonth() != dataTroca.getMonth()) {
                tempReposicao = tempReposicao.minusDays(1);
            }
            final LocalDate dataReposicao = tempReposicao;

            troca.setStatus(StatusTroca.APROVADA_INSPETOR);
            troca.setData(dataTroca);
            troca.setDataReposicao(dataReposicao);

            EscalaItem itemFolga = new EscalaItem();
            itemFolga.setId(2L);
            itemFolga.setEscala(escala);
            itemFolga.setGcm(solicitante);
            itemFolga.setData(dataReposicao);
            itemFolga.setTipo(TipoEscalaItem.FOLGA);

            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataTroca))
                .thenReturn(Optional.of(itemSolicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, substituto, dataTroca))
                .thenReturn(Optional.empty());
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataReposicao))
                .thenReturn(Optional.of(itemFolga));
            when(escalaItemRepository.save(any(EscalaItem.class))).thenAnswer(inv -> inv.getArgument(0));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            TrocaPlantao resultado = trocaService.aprovar(1L, usuario, "Aprovado");

            assertEquals(StatusTroca.APROVADA, resultado.getStatus());
            assertTrue(resultado.getReposicaoEfetivada());
            // Verificar que a folga virou servico
            verify(escalaItemRepository, atLeast(1)).save(argThat(item ->
                item.getData().equals(dataReposicao) && item.getTipo() == TipoEscalaItem.SERVICO
            ));
        }

        @Test
        @DisplayName("Troca com reposicao nao deve gerar debito no banco de horas")
        void naoDeveGerarDebitoComReposicao() {
            LocalDate dataTroca = proximoDiaUtil(5);
            LocalDate dataReposicao = dataTroca.plusDays(2);

            troca.setStatus(StatusTroca.APROVADA_INSPETOR);
            troca.setData(dataTroca);
            troca.setDataReposicao(dataReposicao);

            EscalaItem itemFolga = new EscalaItem();
            itemFolga.setId(2L);
            itemFolga.setEscala(escala);
            itemFolga.setGcm(solicitante);
            itemFolga.setData(dataReposicao);
            itemFolga.setTipo(TipoEscalaItem.FOLGA);

            when(trocaRepository.findById(1L)).thenReturn(Optional.of(troca));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataTroca))
                .thenReturn(Optional.of(itemSolicitante));
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, substituto, dataTroca))
                .thenReturn(Optional.empty());
            when(escalaItemRepository.findByEscalaAndGcmAndData(escala, solicitante, dataReposicao))
                .thenReturn(Optional.of(itemFolga));
            when(escalaItemRepository.save(any(EscalaItem.class))).thenAnswer(inv -> inv.getArgument(0));
            when(trocaRepository.save(any(TrocaPlantao.class))).thenAnswer(inv -> inv.getArgument(0));

            trocaService.aprovar(1L, usuario, "Aprovado");

            // Nao deve chamar registrarDebitoTroca quando ha reposicao
            verify(bancoHorasService, never()).registrarDebitoTroca(any(TrocaPlantao.class));
        }
    }
}
