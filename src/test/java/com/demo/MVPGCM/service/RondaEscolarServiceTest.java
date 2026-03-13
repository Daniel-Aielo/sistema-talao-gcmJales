package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.rondaescolar.repository.RondaEscolarRepository;
import com.demo.MVPGCM.modules.rondaescolar.repository.EscolaRepository;
import com.demo.MVPGCM.modules.rondaescolar.repository.OcorrenciaEscolarRepository;
import com.demo.MVPGCM.modules.rondaescolar.model.OcorrenciaEscolar;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.rondaescolar.service.RondaEscolarService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.rondaescolar.model.Escola;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.rondaescolar.model.RondaEscolar;

import com.demo.MVPGCM.modules.rondaescolar.model.TipoEscola;
import com.demo.MVPGCM.modules.rondaescolar.model.StatusRonda;
import com.demo.MVPGCM.modules.rondaescolar.model.TipoOcorrenciaEscolar;
import com.demo.MVPGCM.modules.mariapenha.model.GravidadeOcorrencia;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoLocal;
import com.demo.MVPGCM.exception.BusinessException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do RondaEscolarService")
class RondaEscolarServiceTest {

    @Mock
    private EscolaRepository escolaRepository;

    @Mock
    private RondaEscolarRepository rondaRepository;

    @Mock
    private OcorrenciaEscolarRepository ocorrenciaRepository;

    @Mock
    private GcmService gcmService;

    @Mock
    private ViaturaService viaturaService;

    @InjectMocks
    private RondaEscolarService rondaEscolarService;

    private Escola escola;
    private RondaEscolar ronda;
    private OcorrenciaEscolar ocorrencia;
    private Gcm gcm;
    private Viatura viatura;

    @BeforeEach
    void setUp() {
        escola = new Escola();
        escola.setId(1L);
        escola.setNome("Escola Municipal Teste");
        escola.setTipo(TipoEscola.MUNICIPAL);
        escola.setEndereco("Rua Principal, 100");
        escola.setBairro("Centro");
        escola.setLatitude(-20.2687);
        escola.setLongitude(-50.5466);
        escola.setAtiva(true);
        escola.setPrioridadeRonda(1);

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("GCM Silva");
        gcm.setAtivo(true);

        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setAtivo(true);

        ronda = new RondaEscolar();
        ronda.setId(1L);
        ronda.setEscola(escola);
        ronda.setGcm(gcm);
        ronda.setViatura(viatura);
        ronda.setDataHora(LocalDateTime.now());
        ronda.setStatus(StatusRonda.REALIZADA);
        ronda.setLatitudeCheckin(-20.2687);
        ronda.setLongitudeCheckin(-50.5466);

        ocorrencia = new OcorrenciaEscolar();
        ocorrencia.setId(1L);
        ocorrencia.setRonda(ronda);
        ocorrencia.setTipo(TipoOcorrenciaEscolar.VANDALISMO);
        ocorrencia.setDescricao("Pichacao no muro");
        ocorrencia.setDataHora(LocalDateTime.now());
        ocorrencia.setGravidade(GravidadeOcorrencia.MEDIA);
    }

    // ============================================
    // TESTES DE ESCOLAS
    // ============================================

    @Nested
    @DisplayName("Testes de Escolas")
    class EscolasTests {

        @Test
        @DisplayName("Deve listar todas as escolas")
        void deveListarTodasEscolas() {
            when(escolaRepository.findAllByOrderByNomeAsc()).thenReturn(Arrays.asList(escola));

            List<Escola> resultado = rondaEscolarService.listarEscolas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("Escola Municipal Teste", resultado.get(0).getNome());
            verify(escolaRepository).findAllByOrderByNomeAsc();
        }

        @Test
        @DisplayName("Deve listar apenas escolas ativas")
        void deveListarEscolasAtivas() {
            when(escolaRepository.findByAtivaTrueOrderByNomeAsc()).thenReturn(Arrays.asList(escola));

            List<Escola> resultado = rondaEscolarService.listarEscolasAtivas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertTrue(resultado.get(0).getAtiva());
            verify(escolaRepository).findByAtivaTrueOrderByNomeAsc();
        }

        @Test
        @DisplayName("Deve listar escolas paginado")
        void deveListarEscolasPaginado() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Escola> page = new PageImpl<>(Arrays.asList(escola));
            when(escolaRepository.findByAtivaTrueOrderByNomeAsc(pageable)).thenReturn(page);

            Page<Escola> resultado = rondaEscolarService.listarEscolasPaginado(pageable);

            assertNotNull(resultado);
            assertEquals(1, resultado.getTotalElements());
            verify(escolaRepository).findByAtivaTrueOrderByNomeAsc(pageable);
        }

        @Test
        @DisplayName("Deve buscar escola por ID")
        void deveBuscarEscolaPorId() {
            when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));

            Optional<Escola> resultado = rondaEscolarService.buscarEscolaPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("Escola Municipal Teste", resultado.get().getNome());
            verify(escolaRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve salvar escola")
        void deveSalvarEscola() {
            when(escolaRepository.save(any(Escola.class))).thenReturn(escola);

            Escola resultado = rondaEscolarService.salvarEscola(escola);

            assertNotNull(resultado);
            assertEquals("Escola Municipal Teste", resultado.getNome());
            verify(escolaRepository).save(escola);
        }

        @Test
        @DisplayName("Deve ativar/desativar escola")
        void deveAtivarDesativarEscola() {
            escola.setAtiva(false);
            when(escolaRepository.findById(1L)).thenReturn(Optional.of(escola));
            when(escolaRepository.save(any(Escola.class))).thenReturn(escola);

            rondaEscolarService.ativarDesativarEscola(1L);

            verify(escolaRepository).findById(1L);
            verify(escolaRepository).save(escola);
            assertTrue(escola.getAtiva());
        }

        @Test
        @DisplayName("Deve listar bairros distintos")
        void deveListarBairros() {
            when(escolaRepository.findBairrosDistintos()).thenReturn(Arrays.asList("Centro", "Vila Nova"));

            List<String> resultado = rondaEscolarService.listarBairros();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(escolaRepository).findBairrosDistintos();
        }

        @Test
        @DisplayName("Deve listar escolas com coordenadas")
        void deveListarEscolasComCoordenadas() {
            when(escolaRepository.findComCoordenadas()).thenReturn(Arrays.asList(escola));

            List<Escola> resultado = rondaEscolarService.listarEscolasComCoordenadas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(escolaRepository).findComCoordenadas();
        }

        @Test
        @DisplayName("Deve buscar escolas por texto")
        void deveBuscarEscolasPorTexto() {
            when(escolaRepository.buscarPorTexto("Municipal")).thenReturn(Arrays.asList(escola));

            List<Escola> resultado = rondaEscolarService.buscarEscolasPorTexto("Municipal");

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(escolaRepository).buscarPorTexto("Municipal");
        }
    }

    // ============================================
    // TESTES DE RONDAS
    // ============================================

    @Nested
    @DisplayName("Testes de Rondas")
    class RondasTests {

        @Test
        @DisplayName("Deve listar todas as rondas")
        void deveListarTodasRondas() {
            when(rondaRepository.findAllByOrderByDataHoraDesc()).thenReturn(Arrays.asList(ronda));

            List<RondaEscolar> resultado = rondaEscolarService.listarRondas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(rondaRepository).findAllByOrderByDataHoraDesc();
        }

        @Test
        @DisplayName("Deve listar rondas paginadas")
        void deveListarRondasPaginadas() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<RondaEscolar> page = new PageImpl<>(Arrays.asList(ronda));
            when(rondaRepository.findAllByOrderByDataHoraDesc(pageable)).thenReturn(page);

            Page<RondaEscolar> resultado = rondaEscolarService.listarRondasPaginado(pageable);

            assertNotNull(resultado);
            assertEquals(1, resultado.getTotalElements());
            verify(rondaRepository).findAllByOrderByDataHoraDesc(pageable);
        }

        @Test
        @DisplayName("Deve buscar ronda por ID")
        void deveBuscarRondaPorId() {
            when(rondaRepository.findById(1L)).thenReturn(Optional.of(ronda));

            Optional<RondaEscolar> resultado = rondaEscolarService.buscarRondaPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(StatusRonda.REALIZADA, resultado.get().getStatus());
            verify(rondaRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve salvar ronda com calculo de distancia")
        void deveSalvarRondaComCalculoDistancia() {
            when(rondaRepository.save(any(RondaEscolar.class))).thenReturn(ronda);

            RondaEscolar resultado = rondaEscolarService.salvarRonda(ronda);

            assertNotNull(resultado);
            verify(rondaRepository).save(ronda);
        }

        @Test
        @DisplayName("Deve exigir justificativa quando check-in estiver entre 101m e 250m")
        void deveExigirJustificativaEmFaixaIntermediaria() {
            ronda.setLatitudeCheckin(escola.getLatitude() + 0.0015); // ~166m
            ronda.setLongitudeCheckin(escola.getLongitude());
            ronda.setObservacoes(" ");

            assertThrows(BusinessException.class, () -> rondaEscolarService.salvarRonda(ronda));
            verify(rondaRepository, never()).save(any(RondaEscolar.class));
        }

        @Test
        @DisplayName("Deve bloquear ronda com check-in acima de 250m")
        void deveBloquearRondaForaDoLimiteMaximo() {
            ronda.setLatitudeCheckin(escola.getLatitude() + 0.0030); // ~333m
            ronda.setLongitudeCheckin(escola.getLongitude());
            ronda.setObservacoes("Deslocamento por bloqueio da via principal");

            assertThrows(BusinessException.class, () -> rondaEscolarService.salvarRonda(ronda));
            verify(rondaRepository, never()).save(any(RondaEscolar.class));
        }

        @Test
        @DisplayName("Deve permitir faixa intermediaria com justificativa")
        void devePermitirFaixaIntermediariaComJustificativa() {
            ronda.setLatitudeCheckin(escola.getLatitude() + 0.0015); // ~166m
            ronda.setLongitudeCheckin(escola.getLongitude());
            ronda.setObservacoes("Acesso principal fechado, check-in realizado no quarteirao ao lado.");
            when(rondaRepository.save(any(RondaEscolar.class))).thenReturn(ronda);

            RondaEscolar resultado = rondaEscolarService.salvarRonda(ronda);

            assertNotNull(resultado);
            verify(rondaRepository).save(ronda);
        }

        @Test
        @DisplayName("Deve exigir GPS quando escola possui coordenadas")
        void deveExigirGpsQuandoEscolaTemCoordenadas() {
            ronda.setLatitudeCheckin(null);
            ronda.setLongitudeCheckin(null);
            ronda.setObservacoes("Sem sinal");

            assertThrows(BusinessException.class, () -> rondaEscolarService.salvarRonda(ronda));
            verify(rondaRepository, never()).save(any(RondaEscolar.class));
        }

        @Test
        @DisplayName("Deve listar rondas por escola")
        void deveListarRondasPorEscola() {
            when(rondaRepository.findByEscolaIdOrderByDataHoraDesc(1L)).thenReturn(Arrays.asList(ronda));

            List<RondaEscolar> resultado = rondaEscolarService.listarRondasPorEscola(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(rondaRepository).findByEscolaIdOrderByDataHoraDesc(1L);
        }

        @Test
        @DisplayName("Deve listar rondas por GCM")
        void deveListarRondasPorGcm() {
            when(rondaRepository.findByGcmIdOrderByDataHoraDesc(1L)).thenReturn(Arrays.asList(ronda));

            List<RondaEscolar> resultado = rondaEscolarService.listarRondasPorGcm(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(rondaRepository).findByGcmIdOrderByDataHoraDesc(1L);
        }

        @Test
        @DisplayName("Deve listar rondas de hoje")
        void deveListarRondasHoje() {
            when(rondaRepository.findHoje(any(LocalDateTime.class), any(LocalDateTime.class)))
                    .thenReturn(Arrays.asList(ronda));

            List<RondaEscolar> resultado = rondaEscolarService.listarRondasHoje();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar rondas por data")
        void deveListarRondasPorData() {
            LocalDate data = LocalDate.now();
            when(rondaRepository.findByData(any(LocalDateTime.class), any(LocalDateTime.class)))
                    .thenReturn(Arrays.asList(ronda));

            List<RondaEscolar> resultado = rondaEscolarService.listarRondasPorData(data);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar rondas recentes")
        void deveListarRondasRecentes() {
            when(rondaRepository.findRecentes(any(LocalDateTime.class))).thenReturn(Arrays.asList(ronda));

            List<RondaEscolar> resultado = rondaEscolarService.listarRondasRecentes(7);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve buscar ultima ronda da escola")
        void deveBuscarUltimaRondaEscola() {
            when(rondaRepository.findUltimaRondaPorEscola(1L)).thenReturn(Optional.of(ronda));

            Optional<RondaEscolar> resultado = rondaEscolarService.buscarUltimaRondaEscola(1L);

            assertTrue(resultado.isPresent());
            verify(rondaRepository).findUltimaRondaPorEscola(1L);
        }

        @Test
        @DisplayName("Deve cancelar ronda")
        void deveCancelarRonda() {
            when(rondaRepository.findById(1L)).thenReturn(Optional.of(ronda));
            when(rondaRepository.save(any(RondaEscolar.class))).thenReturn(ronda);

            rondaEscolarService.cancelarRonda(1L, "Motivo teste");

            verify(rondaRepository).findById(1L);
            verify(rondaRepository).save(any(RondaEscolar.class));
            assertEquals(StatusRonda.CANCELADA, ronda.getStatus());
        }
    }

    // ============================================
    // TESTES DE OCORRENCIAS
    // ============================================

    @Nested
    @DisplayName("Testes de Ocorrencias")
    class OcorrenciasTests {

        @Test
        @DisplayName("Deve listar todas as ocorrencias")
        void deveListarTodasOcorrencias() {
            when(ocorrenciaRepository.findAllByOrderByDataHoraDesc()).thenReturn(Arrays.asList(ocorrencia));

            List<OcorrenciaEscolar> resultado = rondaEscolarService.listarOcorrencias();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findAllByOrderByDataHoraDesc();
        }

        @Test
        @DisplayName("Deve buscar ocorrencia por ID")
        void deveBuscarOcorrenciaPorId() {
            when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));

            Optional<OcorrenciaEscolar> resultado = rondaEscolarService.buscarOcorrenciaPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(TipoOcorrenciaEscolar.VANDALISMO, resultado.get().getTipo());
            verify(ocorrenciaRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve salvar ocorrencia")
        void deveSalvarOcorrencia() {
            when(ocorrenciaRepository.save(any(OcorrenciaEscolar.class))).thenReturn(ocorrencia);

            OcorrenciaEscolar resultado = rondaEscolarService.salvarOcorrencia(ocorrencia);

            assertNotNull(resultado);
            assertEquals("Pichacao no muro", resultado.getDescricao());
            verify(ocorrenciaRepository).save(ocorrencia);
        }

        @Test
        @DisplayName("Deve listar ocorrencias por ronda")
        void deveListarOcorrenciasPorRonda() {
            when(ocorrenciaRepository.findByRondaIdOrderByDataHoraAsc(1L)).thenReturn(Arrays.asList(ocorrencia));

            List<OcorrenciaEscolar> resultado = rondaEscolarService.listarOcorrenciasPorRonda(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findByRondaIdOrderByDataHoraAsc(1L);
        }

        @Test
        @DisplayName("Deve listar ocorrencias por escola")
        void deveListarOcorrenciasPorEscola() {
            when(ocorrenciaRepository.findByEscolaId(1L)).thenReturn(Arrays.asList(ocorrencia));

            List<OcorrenciaEscolar> resultado = rondaEscolarService.listarOcorrenciasPorEscola(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findByEscolaId(1L);
        }

        @Test
        @DisplayName("Deve listar ocorrencias pendentes de acompanhamento")
        void deveListarOcorrenciasPendentesAcompanhamento() {
            ocorrencia.setRequerAcompanhamento(true);
            ocorrencia.setAcompanhamentoConcluido(false);
            when(ocorrenciaRepository.findPendentesAcompanhamento()).thenReturn(Arrays.asList(ocorrencia));

            List<OcorrenciaEscolar> resultado = rondaEscolarService.listarOcorrenciasPendentesAcompanhamento();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findPendentesAcompanhamento();
        }

        @Test
        @DisplayName("Deve listar ocorrencias graves")
        void deveListarOcorrenciasGraves() {
            when(ocorrenciaRepository.findGraves()).thenReturn(Arrays.asList(ocorrencia));

            List<OcorrenciaEscolar> resultado = rondaEscolarService.listarOcorrenciasGraves();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findGraves();
        }

        @Test
        @DisplayName("Deve concluir acompanhamento")
        void deveConcluirAcompanhamento() {
            when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));
            when(ocorrenciaRepository.save(any(OcorrenciaEscolar.class))).thenReturn(ocorrencia);

            rondaEscolarService.concluirAcompanhamento(1L, "Observacoes do acompanhamento");

            verify(ocorrenciaRepository).findById(1L);
            verify(ocorrenciaRepository).save(any(OcorrenciaEscolar.class));
            assertTrue(ocorrencia.getAcompanhamentoConcluido());
        }
    }

    // ============================================
    // TESTES DE KPIs E ESTATISTICAS
    // ============================================

    @Nested
    @DisplayName("Testes de KPIs e Estatisticas")
    class KPIsTests {

        @Test
        @DisplayName("Deve retornar KPIs")
        void deveRetornarKPIs() {
            when(escolaRepository.countByAtivaTrue()).thenReturn(10L);
            when(escolaRepository.findSemCoordenadas()).thenReturn(Arrays.asList());
            when(rondaRepository.countRealizadasHoje(any(), any())).thenReturn(5L);
            when(rondaRepository.countRealizadasPorPeriodo(any(), any())).thenReturn(20L);
            when(rondaRepository.countEscolasVisitadasPorPeriodo(any(), any())).thenReturn(8L);
            when(escolaRepository.findSemRondaDesde(any())).thenReturn(Arrays.asList(escola));
            when(ocorrenciaRepository.countHoje(any(), any())).thenReturn(2L);
            when(ocorrenciaRepository.countPorPeriodo(any(), any())).thenReturn(10L);
            when(ocorrenciaRepository.countByRequerAcompanhamentoTrueAndAcompanhamentoConcluidoFalse()).thenReturn(1L);
            when(rondaRepository.mediaDuracaoMinutos()).thenReturn(15.0);

            Map<String, Object> kpis = rondaEscolarService.getKPIs();

            assertNotNull(kpis);
            assertEquals(10L, kpis.get("totalEscolas"));
            assertEquals(5L, kpis.get("rondasHoje"));
            assertEquals(2L, kpis.get("ocorrenciasHoje"));
        }

        @Test
        @DisplayName("Deve retornar lista de tipos de escola")
        void deveRetornarTiposEscola() {
            List<TipoEscola> tipos = rondaEscolarService.getTiposEscola();

            assertNotNull(tipos);
            assertTrue(tipos.contains(TipoEscola.MUNICIPAL));
            assertTrue(tipos.contains(TipoEscola.ESTADUAL));
        }

        @Test
        @DisplayName("Deve retornar lista de status de ronda")
        void deveRetornarStatusRonda() {
            List<StatusRonda> status = rondaEscolarService.getStatusRonda();

            assertNotNull(status);
            assertTrue(status.contains(StatusRonda.REALIZADA));
            assertTrue(status.contains(StatusRonda.PENDENTE));
        }

        @Test
        @DisplayName("Deve retornar lista de tipos de ocorrencia")
        void deveRetornarTiposOcorrencia() {
            List<TipoOcorrenciaEscolar> tipos = rondaEscolarService.getTiposOcorrencia();

            assertNotNull(tipos);
            assertTrue(tipos.contains(TipoOcorrenciaEscolar.VANDALISMO));
            assertTrue(tipos.contains(TipoOcorrenciaEscolar.DROGAS));
        }

        @Test
        @DisplayName("Deve retornar gravidades")
        void deveRetornarGravidades() {
            List<GravidadeOcorrencia> gravidades = rondaEscolarService.getGravidades();

            assertNotNull(gravidades);
            assertEquals(3, gravidades.size());
            assertTrue(gravidades.contains(GravidadeOcorrencia.LEVE));
            assertTrue(gravidades.contains(GravidadeOcorrencia.MEDIA));
            assertTrue(gravidades.contains(GravidadeOcorrencia.GRAVE));
        }

        @Test
        @DisplayName("Deve retornar prioridades")
        void deveRetornarPrioridades() {
            List<Integer> prioridades = rondaEscolarService.getPrioridades();

            assertNotNull(prioridades);
            assertEquals(3, prioridades.size());
            assertTrue(prioridades.contains(1));
            assertTrue(prioridades.contains(2));
            assertTrue(prioridades.contains(3));
        }
    }

    // ============================================
    // TESTES DE ALERTAS
    // ============================================

    @Nested
    @DisplayName("Testes de Alertas")
    class AlertasTests {

        @Test
        @DisplayName("Deve retornar escolas sem ronda recente")
        void deveRetornarEscolasSemRondaRecente() {
            when(escolaRepository.findSemRondaDesde(any(LocalDateTime.class)))
                    .thenReturn(Arrays.asList(escola));

            List<Escola> resultado = rondaEscolarService.listarEscolasSemRondaRecente(7);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar escolas sem nenhuma ronda")
        void deveRetornarEscolasSemNenhumaRonda() {
            when(escolaRepository.findSemNenhumaRonda()).thenReturn(Arrays.asList(escola));

            List<Escola> resultado = rondaEscolarService.listarEscolasSemNenhumaRonda();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar escolas com ultima ronda")
        void deveRetornarEscolasComUltimaRonda() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{escola, LocalDateTime.now()});
            when(escolaRepository.findEscolasComUltimaRonda()).thenReturn(rows);

            List<Map<String, Object>> resultado = rondaEscolarService.listarEscolasComUltimaRonda();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }
    }

    // ============================================
    // TESTES DE ESTATISTICAS AGRUPADAS
    // ============================================

    @Nested
    @DisplayName("Testes de Estatisticas Agrupadas")
    class EstatisticasAgrupadasTests {

        @Test
        @DisplayName("Deve retornar contagem por tipo de escola")
        void deveRetornarContagemPorTipoEscola() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{TipoEscola.MUNICIPAL, 5L});
            when(escolaRepository.countByTipo()).thenReturn(rows);

            Map<TipoEscola, Long> resultado = rondaEscolarService.getContagemPorTipoEscola();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(5L, resultado.get(TipoEscola.MUNICIPAL));
        }

        @Test
        @DisplayName("Deve retornar contagem por bairro")
        void deveRetornarContagemPorBairro() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{"Centro", 3L});
            when(escolaRepository.countByBairro()).thenReturn(rows);

            Map<String, Long> resultado = rondaEscolarService.getContagemPorBairro();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(3L, resultado.get("Centro"));
        }

        @Test
        @DisplayName("Deve retornar contagem de ocorrencias por tipo")
        void deveRetornarContagemOcorrenciasPorTipo() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{TipoOcorrenciaEscolar.VANDALISMO, 7L});
            when(ocorrenciaRepository.countByTipoAgrupado()).thenReturn(rows);

            Map<TipoOcorrenciaEscolar, Long> resultado = rondaEscolarService.getContagemOcorrenciasPorTipo();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(7L, resultado.get(TipoOcorrenciaEscolar.VANDALISMO));
        }

        @Test
        @DisplayName("Deve retornar rondas por dia")
        void deveRetornarRondasPorDia() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{LocalDate.now(), 4L});
            when(rondaRepository.countPorDia(any(), any())).thenReturn(rows);

            Map<LocalDate, Long> resultado = rondaEscolarService.getRondasPorDia(7);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar rondas por hora")
        void deveRetornarRondasPorHora() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{"08", 10L});
            when(rondaRepository.countPorHora()).thenReturn(rows);

            Map<String, Long> resultado = rondaEscolarService.getRondasPorHora();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(10L, resultado.get("08h"));
        }
    }

    // ============================================
    // TESTES DE MAPA
    // ============================================

    @Nested
    @DisplayName("Testes de Mapa")
    class MapaTests {

        @Test
        @DisplayName("Deve retornar escolas para mapa")
        void deveRetornarEscolasParaMapa() {
            when(escolaRepository.findComCoordenadas()).thenReturn(Arrays.asList(escola));
            when(rondaRepository.findUltimaRondaPorEscola(1L)).thenReturn(Optional.of(ronda));

            List<Map<String, Object>> resultado = rondaEscolarService.getEscolasParaMapa();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("Escola Municipal Teste", resultado.get(0).get("nome"));
        }

        @Test
        @DisplayName("Deve retornar rondas para mapa")
        void deveRetornarRondasParaMapa() {
            when(rondaRepository.findByData(any(), any())).thenReturn(Arrays.asList(ronda));

            List<Map<String, Object>> resultado = rondaEscolarService.getRondasParaMapa(LocalDate.now());

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }
    }
}
