package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.mariapenha.repository.MedidaProtetivaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.AgressorMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.VisitaMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.model.VisitaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.repository.VitimaMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.repository.OcorrenciaMariaPenhaRepository;
import com.demo.MVPGCM.modules.mariapenha.model.OcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.mariapenha.service.MariaPenhaService;
import com.demo.MVPGCM.modules.mariapenha.model.MedidaProtetiva;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.mariapenha.model.VitimaMariaPenha;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.mariapenha.model.AgressorMariaPenha;

import com.demo.MVPGCM.modules.mariapenha.model.TipoOcorrenciaMariaPenha;
import com.demo.MVPGCM.modules.mariapenha.model.VinculoAgressor;
import com.demo.MVPGCM.modules.mariapenha.model.TipoMedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.StatusMedidaProtetiva;
import com.demo.MVPGCM.modules.mariapenha.model.SituacaoVisita;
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
@DisplayName("Testes do MariaPenhaService")
class MariaPenhaServiceTest {

    @Mock
    private VitimaMariaPenhaRepository vitimaRepository;

    @Mock
    private AgressorMariaPenhaRepository agressorRepository;

    @Mock
    private MedidaProtetivaRepository medidaRepository;

    @Mock
    private VisitaMariaPenhaRepository visitaRepository;

    @Mock
    private OcorrenciaMariaPenhaRepository ocorrenciaRepository;

    @Mock
    private GcmRepository gcmRepository;

    @Mock
    private ViaturaRepository viaturaRepository;

    @InjectMocks
    private MariaPenhaService mariaPenhaService;

    private VitimaMariaPenha vitima;
    private AgressorMariaPenha agressor;
    private MedidaProtetiva medida;
    private VisitaMariaPenha visita;
    private OcorrenciaMariaPenha ocorrencia;
    private Gcm gcm;
    private Viatura viatura;

    @BeforeEach
    void setUp() {
        vitima = new VitimaMariaPenha();
        vitima.setId(1L);
        vitima.setNome("Maria da Silva");
        vitima.setCpf("123.456.789-00");
        vitima.setTelefone("(17) 99999-9999");
        vitima.setEndereco("Rua das Flores, 100");
        vitima.setBairro("Centro");
        vitima.setLatitude(-20.2687);
        vitima.setLongitude(-50.5466);
        vitima.setAtiva(true);
        vitima.setPrioridadeVisita(1);

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("GCM Silva");
        gcm.setAtivo(true);

        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setAtivo(true);

        agressor = new AgressorMariaPenha();
        agressor.setId(1L);
        agressor.setVitima(vitima);
        agressor.setNome("Jose Agressor");
        agressor.setVinculo(VinculoAgressor.EX_MARIDO);
        agressor.setHistoricoViolencia(true); // marca como perigoso

        medida = new MedidaProtetiva();
        medida.setId(1L);
        medida.setVitima(vitima);
        medida.setNumeroProcesso("0001234-56.2024.8.26.0000");
        medida.setTipo(TipoMedidaProtetiva.AFASTAMENTO_LAR);
        medida.setStatus(StatusMedidaProtetiva.VIGENTE);
        medida.setDataExpedicao(LocalDate.now().minusMonths(1));
        medida.setDataValidade(LocalDate.now().plusMonths(5));

        visita = new VisitaMariaPenha();
        visita.setId(1L);
        visita.setVitima(vitima);
        visita.setGcm(gcm);
        visita.setViatura(viatura);
        visita.setDataHora(LocalDateTime.now());
        visita.setSituacao(SituacaoVisita.VITIMA_BEM);
        visita.setLatitudeCheckin(-20.2687);
        visita.setLongitudeCheckin(-50.5466);

        ocorrencia = new OcorrenciaMariaPenha();
        ocorrencia.setId(1L);
        ocorrencia.setVitima(vitima);
        ocorrencia.setTipo(TipoOcorrenciaMariaPenha.DESCUMPRIMENTO_MEDIDA);
        ocorrencia.setDataHora(LocalDateTime.now());
        ocorrencia.setDescricao("Agressor descumpriu medida protetiva");
        ocorrencia.setGravidade("GRAVE");
    }

    // ============================================
    // TESTES DE VITIMAS
    // ============================================

    @Nested
    @DisplayName("Testes de Vitimas")
    class VitimasTests {

        @Test
        @DisplayName("Deve listar todas as vitimas")
        void deveListarTodasVitimas() {
            when(vitimaRepository.findAllByOrderByNomeAsc()).thenReturn(Arrays.asList(vitima));

            List<VitimaMariaPenha> resultado = mariaPenhaService.listarVitimas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("Maria da Silva", resultado.get(0).getNome());
            verify(vitimaRepository).findAllByOrderByNomeAsc();
        }

        @Test
        @DisplayName("Deve listar vitimas ativas")
        void deveListarVitimasAtivas() {
            when(vitimaRepository.findByAtivaOrderByNomeAsc(true)).thenReturn(Arrays.asList(vitima));

            List<VitimaMariaPenha> resultado = mariaPenhaService.listarVitimasAtivas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertTrue(resultado.get(0).getAtiva());
            verify(vitimaRepository).findByAtivaOrderByNomeAsc(true);
        }

        @Test
        @DisplayName("Deve listar vitimas paginado")
        void deveListarVitimasPaginado() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<VitimaMariaPenha> page = new PageImpl<>(Arrays.asList(vitima));
            when(vitimaRepository.findAllByOrderByNomeAsc(pageable)).thenReturn(page);

            Page<VitimaMariaPenha> resultado = mariaPenhaService.listarVitimasPaginado(pageable);

            assertNotNull(resultado);
            assertEquals(1, resultado.getTotalElements());
            verify(vitimaRepository).findAllByOrderByNomeAsc(pageable);
        }

        @Test
        @DisplayName("Deve buscar vitima por ID")
        void deveBuscarVitimaPorId() {
            when(vitimaRepository.findById(1L)).thenReturn(Optional.of(vitima));

            Optional<VitimaMariaPenha> resultado = mariaPenhaService.buscarVitimaPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("Maria da Silva", resultado.get().getNome());
            verify(vitimaRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve buscar vitima por CPF")
        void deveBuscarVitimaPorCpf() {
            when(vitimaRepository.findByCpf("123.456.789-00")).thenReturn(Optional.of(vitima));

            Optional<VitimaMariaPenha> resultado = mariaPenhaService.buscarVitimaPorCpf("123.456.789-00");

            assertTrue(resultado.isPresent());
            assertEquals("Maria da Silva", resultado.get().getNome());
            verify(vitimaRepository).findByCpf("123.456.789-00");
        }

        @Test
        @DisplayName("Deve salvar vitima")
        void deveSalvarVitima() {
            when(vitimaRepository.save(any(VitimaMariaPenha.class))).thenReturn(vitima);

            VitimaMariaPenha resultado = mariaPenhaService.salvarVitima(vitima);

            assertNotNull(resultado);
            assertEquals("Maria da Silva", resultado.getNome());
            verify(vitimaRepository).save(vitima);
        }

        @Test
        @DisplayName("Deve ativar vitima")
        void deveAtivarVitima() {
            vitima.setAtiva(false);
            when(vitimaRepository.findById(1L)).thenReturn(Optional.of(vitima));
            when(vitimaRepository.save(any(VitimaMariaPenha.class))).thenReturn(vitima);

            mariaPenhaService.ativarVitima(1L);

            verify(vitimaRepository).findById(1L);
            verify(vitimaRepository).save(vitima);
            assertTrue(vitima.getAtiva());
        }

        @Test
        @DisplayName("Deve desativar vitima")
        void deveDesativarVitima() {
            when(vitimaRepository.findById(1L)).thenReturn(Optional.of(vitima));
            when(vitimaRepository.save(any(VitimaMariaPenha.class))).thenReturn(vitima);

            mariaPenhaService.desativarVitima(1L);

            verify(vitimaRepository).findById(1L);
            verify(vitimaRepository).save(vitima);
            assertFalse(vitima.getAtiva());
        }

        @Test
        @DisplayName("Deve marcar visita urgente")
        void deveMarcarVisitaUrgente() {
            when(vitimaRepository.findById(1L)).thenReturn(Optional.of(vitima));
            when(vitimaRepository.save(any(VitimaMariaPenha.class))).thenReturn(vitima);

            mariaPenhaService.marcarVisitaUrgente(1L, "Ameaca do agressor");

            verify(vitimaRepository).findById(1L);
            verify(vitimaRepository).save(vitima);
            assertTrue(vitima.getRequerVisitaUrgente());
            assertEquals("Ameaca do agressor", vitima.getMotivoUrgencia());
        }

        @Test
        @DisplayName("Deve desmarcar visita urgente")
        void deveDesmarcarVisitaUrgente() {
            vitima.setRequerVisitaUrgente(true);
            vitima.setMotivoUrgencia("Motivo");
            when(vitimaRepository.findById(1L)).thenReturn(Optional.of(vitima));
            when(vitimaRepository.save(any(VitimaMariaPenha.class))).thenReturn(vitima);

            mariaPenhaService.desmarcarVisitaUrgente(1L);

            verify(vitimaRepository).findById(1L);
            verify(vitimaRepository).save(vitima);
            assertFalse(vitima.getRequerVisitaUrgente());
        }

        @Test
        @DisplayName("Deve buscar vitimas por nome ou CPF")
        void deveBuscarVitimasPorNomeOuCpf() {
            when(vitimaRepository.buscarPorNomeOuCpf("Maria")).thenReturn(Arrays.asList(vitima));

            List<VitimaMariaPenha> resultado = mariaPenhaService.buscarVitimasPorNomeOuCpf("Maria");

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(vitimaRepository).buscarPorNomeOuCpf("Maria");
        }
    }

    // ============================================
    // TESTES DE AGRESSORES
    // ============================================

    @Nested
    @DisplayName("Testes de Agressores")
    class AgressoresTests {

        @Test
        @DisplayName("Deve listar todos os agressores")
        void deveListarTodosAgressores() {
            when(agressorRepository.findAllByOrderByNomeAsc()).thenReturn(Arrays.asList(agressor));

            List<AgressorMariaPenha> resultado = mariaPenhaService.listarAgressores();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(agressorRepository).findAllByOrderByNomeAsc();
        }

        @Test
        @DisplayName("Deve listar agressores por vitima")
        void deveListarAgressoresPorVitima() {
            when(agressorRepository.findByVitimaIdOrderByNomeAsc(1L)).thenReturn(Arrays.asList(agressor));

            List<AgressorMariaPenha> resultado = mariaPenhaService.listarAgressoresPorVitima(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(agressorRepository).findByVitimaIdOrderByNomeAsc(1L);
        }

        @Test
        @DisplayName("Deve buscar agressor por ID")
        void deveBuscarAgressorPorId() {
            when(agressorRepository.findById(1L)).thenReturn(Optional.of(agressor));

            Optional<AgressorMariaPenha> resultado = mariaPenhaService.buscarAgressorPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("Jose Agressor", resultado.get().getNome());
            verify(agressorRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve salvar agressor")
        void deveSalvarAgressor() {
            when(agressorRepository.save(any(AgressorMariaPenha.class))).thenReturn(agressor);

            AgressorMariaPenha resultado = mariaPenhaService.salvarAgressor(agressor);

            assertNotNull(resultado);
            assertEquals("Jose Agressor", resultado.getNome());
            verify(agressorRepository).save(agressor);
        }

        @Test
        @DisplayName("Deve excluir agressor")
        void deveExcluirAgressor() {
            when(agressorRepository.findById(1L)).thenReturn(Optional.of(agressor));

            mariaPenhaService.excluirAgressor(1L);

            verify(agressorRepository).findById(1L);
            verify(agressorRepository).delete(agressor);
        }

        @Test
        @DisplayName("Deve listar agressores perigosos")
        void deveListarAgressoresPerigosos() {
            when(agressorRepository.findPerigosos()).thenReturn(Arrays.asList(agressor));

            List<AgressorMariaPenha> resultado = mariaPenhaService.listarAgressoresPerigosos();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(agressorRepository).findPerigosos();
        }

        @Test
        @DisplayName("Deve listar agressores presos")
        void deveListarAgressoresPresos() {
            when(agressorRepository.findPresos()).thenReturn(Arrays.asList(agressor));

            List<AgressorMariaPenha> resultado = mariaPenhaService.listarAgressoresPresos();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(agressorRepository).findPresos();
        }
    }

    // ============================================
    // TESTES DE MEDIDAS PROTETIVAS
    // ============================================

    @Nested
    @DisplayName("Testes de Medidas Protetivas")
    class MedidasProtetivasTests {

        @Test
        @DisplayName("Deve listar todas as medidas")
        void deveListarTodasMedidas() {
            when(medidaRepository.findAll()).thenReturn(Arrays.asList(medida));

            List<MedidaProtetiva> resultado = mariaPenhaService.listarMedidasProtetivas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(medidaRepository).findAll();
        }

        @Test
        @DisplayName("Deve listar medidas vigentes")
        void deveListarMedidasVigentes() {
            when(medidaRepository.findVigentes()).thenReturn(Arrays.asList(medida));

            List<MedidaProtetiva> resultado = mariaPenhaService.listarMedidasVigentes();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(medidaRepository).findVigentes();
        }

        @Test
        @DisplayName("Deve listar medidas por vitima")
        void deveListarMedidasPorVitima() {
            when(medidaRepository.findByVitimaIdOrderByDataExpedicaoDesc(1L)).thenReturn(Arrays.asList(medida));

            List<MedidaProtetiva> resultado = mariaPenhaService.listarMedidasPorVitima(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(medidaRepository).findByVitimaIdOrderByDataExpedicaoDesc(1L);
        }

        @Test
        @DisplayName("Deve buscar medida por ID")
        void deveBuscarMedidaPorId() {
            when(medidaRepository.findById(1L)).thenReturn(Optional.of(medida));

            Optional<MedidaProtetiva> resultado = mariaPenhaService.buscarMedidaPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("0001234-56.2024.8.26.0000", resultado.get().getNumeroProcesso());
            verify(medidaRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve salvar medida")
        void deveSalvarMedida() {
            when(medidaRepository.save(any(MedidaProtetiva.class))).thenReturn(medida);

            MedidaProtetiva resultado = mariaPenhaService.salvarMedida(medida);

            assertNotNull(resultado);
            assertEquals("0001234-56.2024.8.26.0000", resultado.getNumeroProcesso());
            verify(medidaRepository).save(medida);
        }

        @Test
        @DisplayName("Deve excluir medida")
        void deveExcluirMedida() {
            when(medidaRepository.findById(1L)).thenReturn(Optional.of(medida));

            mariaPenhaService.excluirMedida(1L);

            verify(medidaRepository).findById(1L);
            verify(medidaRepository).delete(medida);
        }

        @Test
        @DisplayName("Deve listar medidas proximas a vencer")
        void deveListarMedidasProximasVencer() {
            when(medidaRepository.findProximasVencer(any(LocalDate.class), any(LocalDate.class)))
                    .thenReturn(Arrays.asList(medida));

            List<MedidaProtetiva> resultado = mariaPenhaService.listarMedidasProximasVencer(15);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve atualizar status de medidas vencidas")
        void deveAtualizarStatusMedidasVencidas() {
            medida.setStatus(StatusMedidaProtetiva.VIGENTE);
            medida.setDataValidade(LocalDate.now().minusDays(1));
            when(medidaRepository.findVencidasNaoAtualizadas(any(LocalDate.class))).thenReturn(Arrays.asList(medida));
            when(medidaRepository.save(any(MedidaProtetiva.class))).thenReturn(medida);

            mariaPenhaService.atualizarStatusMedidasVencidas();

            verify(medidaRepository).findVencidasNaoAtualizadas(any(LocalDate.class));
            verify(medidaRepository).save(medida);
            assertEquals(StatusMedidaProtetiva.VENCIDA, medida.getStatus());
        }
    }

    // ============================================
    // TESTES DE VISITAS
    // ============================================

    @Nested
    @DisplayName("Testes de Visitas")
    class VisitasTests {

        @Test
        @DisplayName("Deve listar todas as visitas")
        void deveListarTodasVisitas() {
            when(visitaRepository.findAllByOrderByDataHoraDesc()).thenReturn(Arrays.asList(visita));

            List<VisitaMariaPenha> resultado = mariaPenhaService.listarVisitas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(visitaRepository).findAllByOrderByDataHoraDesc();
        }

        @Test
        @DisplayName("Deve listar visitas por vitima")
        void deveListarVisitasPorVitima() {
            when(visitaRepository.findByVitimaIdOrderByDataHoraDesc(1L)).thenReturn(Arrays.asList(visita));

            List<VisitaMariaPenha> resultado = mariaPenhaService.listarVisitasPorVitima(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(visitaRepository).findByVitimaIdOrderByDataHoraDesc(1L);
        }

        @Test
        @DisplayName("Deve listar visitas por GCM")
        void deveListarVisitasPorGcm() {
            when(visitaRepository.findByGcmIdOrderByDataHoraDesc(1L)).thenReturn(Arrays.asList(visita));

            List<VisitaMariaPenha> resultado = mariaPenhaService.listarVisitasPorGcm(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(visitaRepository).findByGcmIdOrderByDataHoraDesc(1L);
        }

        @Test
        @DisplayName("Deve buscar visita por ID")
        void deveBuscarVisitaPorId() {
            when(visitaRepository.findById(1L)).thenReturn(Optional.of(visita));

            Optional<VisitaMariaPenha> resultado = mariaPenhaService.buscarVisitaPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(SituacaoVisita.VITIMA_BEM, resultado.get().getSituacao());
            verify(visitaRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve salvar visita")
        void deveSalvarVisita() {
            when(visitaRepository.save(any(VisitaMariaPenha.class))).thenReturn(visita);

            VisitaMariaPenha resultado = mariaPenhaService.salvarVisita(visita);

            assertNotNull(resultado);
            verify(visitaRepository).save(visita);
        }

        @Test
        @DisplayName("Deve listar visitas de hoje")
        void deveListarVisitasHoje() {
            when(visitaRepository.findHoje(any(LocalDateTime.class), any(LocalDateTime.class)))
                    .thenReturn(Arrays.asList(visita));

            List<VisitaMariaPenha> resultado = mariaPenhaService.listarVisitasHoje();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar visitas por periodo")
        void deveListarVisitasPorPeriodo() {
            LocalDateTime inicio = LocalDateTime.now().minusDays(7);
            LocalDateTime fim = LocalDateTime.now();
            when(visitaRepository.findPorPeriodo(any(), any())).thenReturn(Arrays.asList(visita));

            List<VisitaMariaPenha> resultado = mariaPenhaService.listarVisitasPorPeriodo(inicio, fim);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar visitas com alerta")
        void deveListarVisitasComAlerta() {
            when(visitaRepository.findComAlerta()).thenReturn(Arrays.asList(visita));

            List<VisitaMariaPenha> resultado = mariaPenhaService.listarVisitasComAlerta();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(visitaRepository).findComAlerta();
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

            List<OcorrenciaMariaPenha> resultado = mariaPenhaService.listarOcorrencias();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findAllByOrderByDataHoraDesc();
        }

        @Test
        @DisplayName("Deve listar ocorrencias por vitima")
        void deveListarOcorrenciasPorVitima() {
            when(ocorrenciaRepository.findByVitimaIdOrderByDataHoraDesc(1L)).thenReturn(Arrays.asList(ocorrencia));

            List<OcorrenciaMariaPenha> resultado = mariaPenhaService.listarOcorrenciasPorVitima(1L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findByVitimaIdOrderByDataHoraDesc(1L);
        }

        @Test
        @DisplayName("Deve buscar ocorrencia por ID")
        void deveBuscarOcorrenciaPorId() {
            when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));

            Optional<OcorrenciaMariaPenha> resultado = mariaPenhaService.buscarOcorrenciaPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(TipoOcorrenciaMariaPenha.DESCUMPRIMENTO_MEDIDA, resultado.get().getTipo());
            verify(ocorrenciaRepository).findById(1L);
        }

        @Test
        @DisplayName("Deve salvar ocorrencia")
        void deveSalvarOcorrencia() {
            when(ocorrenciaRepository.save(any(OcorrenciaMariaPenha.class))).thenReturn(ocorrencia);

            OcorrenciaMariaPenha resultado = mariaPenhaService.salvarOcorrencia(ocorrencia);

            assertNotNull(resultado);
            verify(ocorrenciaRepository).save(ocorrencia);
        }

        @Test
        @DisplayName("Deve listar ocorrencias graves")
        void deveListarOcorrenciasGraves() {
            when(ocorrenciaRepository.findGraves()).thenReturn(Arrays.asList(ocorrencia));

            List<OcorrenciaMariaPenha> resultado = mariaPenhaService.listarOcorrenciasGraves();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findGraves();
        }

        @Test
        @DisplayName("Deve listar ocorrencias pendentes de acompanhamento")
        void deveListarOcorrenciasPendentesAcompanhamento() {
            when(ocorrenciaRepository.findPendentesAcompanhamento()).thenReturn(Arrays.asList(ocorrencia));

            List<OcorrenciaMariaPenha> resultado = mariaPenhaService.listarOcorrenciasPendentesAcompanhamento();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(ocorrenciaRepository).findPendentesAcompanhamento();
        }

        @Test
        @DisplayName("Deve concluir acompanhamento")
        void deveConcluirAcompanhamento() {
            when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));
            when(ocorrenciaRepository.save(any(OcorrenciaMariaPenha.class))).thenReturn(ocorrencia);

            mariaPenhaService.concluirAcompanhamento(1L, "Observacoes do acompanhamento");

            verify(ocorrenciaRepository).findById(1L);
            verify(ocorrenciaRepository).save(any(OcorrenciaMariaPenha.class));
            assertTrue(ocorrencia.getAcompanhamentoConcluido());
        }
    }

    // ============================================
    // TESTES DE ALERTAS
    // ============================================

    @Nested
    @DisplayName("Testes de Alertas")
    class AlertasTests {

        @Test
        @DisplayName("Deve listar vitimas com visita urgente")
        void deveListarVitimasComVisitaUrgente() {
            when(vitimaRepository.findComVisitaUrgente()).thenReturn(Arrays.asList(vitima));

            List<VitimaMariaPenha> resultado = mariaPenhaService.listarVitimasComVisitaUrgente();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(vitimaRepository).findComVisitaUrgente();
        }

        @Test
        @DisplayName("Deve listar vitimas com visita atrasada")
        void deveListarVitimasComVisitaAtrasada() {
            when(vitimaRepository.findComVisitaAtrasada(any(LocalDateTime.class))).thenReturn(Arrays.asList(vitima));

            List<VitimaMariaPenha> resultado = mariaPenhaService.listarVitimasComVisitaAtrasada(7);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar lista de alertas")
        void deveRetornarAlertas() {
            when(vitimaRepository.findComVisitaUrgente()).thenReturn(Arrays.asList(vitima));
            when(vitimaRepository.findComVisitaAtrasada(any(LocalDateTime.class))).thenReturn(new ArrayList<>());
            when(medidaRepository.findProximasVencer(any(), any())).thenReturn(new ArrayList<>());
            when(ocorrenciaRepository.findPendentesAcompanhamento()).thenReturn(new ArrayList<>());

            List<Map<String, Object>> resultado = mariaPenhaService.getAlertas();

            assertNotNull(resultado);
            assertFalse(resultado.isEmpty());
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
            when(vitimaRepository.countByAtiva(true)).thenReturn(10L);
            when(vitimaRepository.countComMedidaVigente()).thenReturn(8L);
            when(medidaRepository.countVigentes()).thenReturn(12L);
            when(medidaRepository.countProximasVencer(any(), any())).thenReturn(2L);
            when(visitaRepository.countHoje(any(), any())).thenReturn(5L);
            when(visitaRepository.countPorPeriodo(any(), any())).thenReturn(50L);
            when(visitaRepository.countVitimasVisitadasPorPeriodo(any(), any())).thenReturn(20L);
            when(ocorrenciaRepository.countHoje(any(), any())).thenReturn(1L);
            when(ocorrenciaRepository.countPorPeriodo(any(), any())).thenReturn(10L);
            when(ocorrenciaRepository.countDescumprimentosMedida()).thenReturn(3L);
            when(ocorrenciaRepository.countComPrisao()).thenReturn(2L);
            when(vitimaRepository.findComVisitaUrgente()).thenReturn(new ArrayList<>());
            when(ocorrenciaRepository.countByRequerAcompanhamentoTrueAndAcompanhamentoConcluidoFalse()).thenReturn(4L);
            when(agressorRepository.countPerigosos()).thenReturn(5L);

            Map<String, Object> kpis = mariaPenhaService.getKPIs();

            assertNotNull(kpis);
            assertEquals(10L, kpis.get("totalVitimas"));
            assertEquals(12L, kpis.get("medidasVigentes"));
            assertEquals(5L, kpis.get("visitasHoje"));
        }

        @Test
        @DisplayName("Deve retornar estatisticas por bairro")
        void deveRetornarEstatisticasPorBairro() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{"Centro", 5L});
            when(vitimaRepository.countPorBairro()).thenReturn(rows);

            List<Map<String, Object>> resultado = mariaPenhaService.getEstatisticasPorBairro();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("Centro", resultado.get(0).get("bairro"));
        }

        @Test
        @DisplayName("Deve retornar estatisticas de visitas por dia")
        void deveRetornarEstatisticasVisitasPorDia() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{LocalDate.now(), 3L});
            when(visitaRepository.countPorDia(any(), any())).thenReturn(rows);

            List<Map<String, Object>> resultado = mariaPenhaService.getEstatisticasVisitasPorDia(
                    LocalDateTime.now().minusDays(7), LocalDateTime.now());

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar estatisticas de ocorrencias por tipo")
        void deveRetornarEstatisticasOcorrenciasPorTipo() {
            List<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{TipoOcorrenciaMariaPenha.DESCUMPRIMENTO_MEDIDA, 4L});
            when(ocorrenciaRepository.countPorTipo()).thenReturn(rows);

            List<Map<String, Object>> resultado = mariaPenhaService.getEstatisticasOcorrenciasPorTipo();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }
    }

    // ============================================
    // TESTES DE AUXILIARES
    // ============================================

    @Nested
    @DisplayName("Testes Auxiliares")
    class AuxiliaresTests {

        @Test
        @DisplayName("Deve retornar tipos de medida protetiva")
        void deveRetornarTiposMedidaProtetiva() {
            List<TipoMedidaProtetiva> tipos = mariaPenhaService.getTiposMedidaProtetiva();

            assertNotNull(tipos);
            assertTrue(tipos.contains(TipoMedidaProtetiva.AFASTAMENTO_LAR));
            assertTrue(tipos.contains(TipoMedidaProtetiva.PROIBICAO_APROXIMACAO));
        }

        @Test
        @DisplayName("Deve retornar status de medida protetiva")
        void deveRetornarStatusMedidaProtetiva() {
            List<StatusMedidaProtetiva> status = mariaPenhaService.getStatusMedidaProtetiva();

            assertNotNull(status);
            assertTrue(status.contains(StatusMedidaProtetiva.VIGENTE));
            assertTrue(status.contains(StatusMedidaProtetiva.VENCIDA));
        }

        @Test
        @DisplayName("Deve retornar situacoes de visita")
        void deveRetornarSituacoesVisita() {
            List<SituacaoVisita> situacoes = mariaPenhaService.getSituacoesVisita();

            assertNotNull(situacoes);
            assertTrue(situacoes.contains(SituacaoVisita.VITIMA_BEM));
            assertTrue(situacoes.contains(SituacaoVisita.EMERGENCIA));
        }

        @Test
        @DisplayName("Deve retornar vinculos de agressor")
        void deveRetornarVinculosAgressor() {
            List<VinculoAgressor> vinculos = mariaPenhaService.getVinculosAgressor();

            assertNotNull(vinculos);
            assertTrue(vinculos.contains(VinculoAgressor.MARIDO));
            assertTrue(vinculos.contains(VinculoAgressor.EX_MARIDO));
        }

        @Test
        @DisplayName("Deve retornar tipos de ocorrencia")
        void deveRetornarTiposOcorrencia() {
            List<TipoOcorrenciaMariaPenha> tipos = mariaPenhaService.getTiposOcorrencia();

            assertNotNull(tipos);
            assertTrue(tipos.contains(TipoOcorrenciaMariaPenha.DESCUMPRIMENTO_MEDIDA));
            assertTrue(tipos.contains(TipoOcorrenciaMariaPenha.AMEACA));
        }

        @Test
        @DisplayName("Deve retornar GCMs ativos")
        void deveRetornarGcmsAtivos() {
            when(gcmRepository.findByAtivoTrueOrderByNomeAsc()).thenReturn(Arrays.asList(gcm));

            List<Gcm> resultado = mariaPenhaService.getGcmsAtivos();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(gcmRepository).findByAtivoTrueOrderByNomeAsc();
        }

        @Test
        @DisplayName("Deve retornar viaturas ativas")
        void deveRetornarViaturasAtivas() {
            when(viaturaRepository.findByAtivoTrueOrderByPrefixoAsc()).thenReturn(Arrays.asList(viatura));

            List<Viatura> resultado = mariaPenhaService.getViaturasAtivas();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(viaturaRepository).findByAtivoTrueOrderByPrefixoAsc();
        }

        @Test
        @DisplayName("Deve retornar bairros")
        void deveRetornarBairros() {
            when(vitimaRepository.findAllBairros()).thenReturn(Arrays.asList("Centro", "Vila Nova"));

            List<String> resultado = mariaPenhaService.getBairros();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            verify(vitimaRepository).findAllBairros();
        }

        @Test
        @DisplayName("Deve listar vitimas por prioridade")
        void deveListarVitimasPorPrioridade() {
            when(vitimaRepository.findPorPrioridade()).thenReturn(Arrays.asList(vitima));

            List<VitimaMariaPenha> resultado = mariaPenhaService.listarVitimasPorPrioridade();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            verify(vitimaRepository).findPorPrioridade();
        }
    }

    // ============================================
    // TESTES DE MAPA
    // ============================================

    @Nested
    @DisplayName("Testes de Mapa")
    class MapaTests {

        @Test
        @DisplayName("Deve retornar vitimas para mapa")
        void deveRetornarVitimasParaMapa() {
            when(vitimaRepository.findComCoordenadas()).thenReturn(Arrays.asList(vitima));

            List<Map<String, Object>> resultado = mariaPenhaService.getVitimasParaMapa();

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals("Maria da Silva", resultado.get(0).get("nome"));
        }

        @Test
        @DisplayName("Deve retornar visitas para mapa")
        void deveRetornarVisitasParaMapa() {
            when(visitaRepository.findComCoordenadasPorPeriodo(any(), any())).thenReturn(Arrays.asList(visita));

            List<Map<String, Object>> resultado = mariaPenhaService.getVisitasParaMapa(LocalDate.now());

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
        }
    }

    // ============================================
    // TESTES DE RELATORIOS
    // ============================================

    @Nested
    @DisplayName("Testes de Relatorios")
    class RelatoriosTests {

        @Test
        @DisplayName("Deve gerar relatorio mensal")
        void deveGerarRelatorioMensal() {
            when(visitaRepository.countPorPeriodo(any(), any())).thenReturn(30L);
            when(visitaRepository.countVitimasVisitadasPorPeriodo(any(), any())).thenReturn(15L);
            when(ocorrenciaRepository.countPorPeriodo(any(), any())).thenReturn(10L);
            when(visitaRepository.countAlertasPorPeriodo(any(), any())).thenReturn(5L);
            when(medidaRepository.countPorPeriodo(any(), any())).thenReturn(8L);
            when(vitimaRepository.countCadastrosPorPeriodo(any(), any())).thenReturn(3L);
            when(ocorrenciaRepository.countEncaminhadosDelegaciaPorPeriodo(any(), any())).thenReturn(7L);
            when(ocorrenciaRepository.countEncaminhadosHospitalPorPeriodo(any(), any())).thenReturn(2L);
            List<Object[]> visitasPorDia = new ArrayList<>();
            when(visitaRepository.countPorDia(any(), any())).thenReturn(visitasPorDia);
            List<Object[]> ocorrenciasPorTipo = new ArrayList<>();
            when(ocorrenciaRepository.countPorTipoPorPeriodo(any(), any())).thenReturn(ocorrenciasPorTipo);
            List<Object[]> visitasPorSituacao = new ArrayList<>();
            when(visitaRepository.countPorSituacaoPorPeriodo(any(), any())).thenReturn(visitasPorSituacao);

            Map<String, Object> relatorio = mariaPenhaService.gerarRelatorioMensal(3, 2024);

            assertNotNull(relatorio);
            assertEquals(3, relatorio.get("mes"));
            assertEquals(2024, relatorio.get("ano"));
            assertEquals(30L, relatorio.get("totalVisitas"));
        }
    }
}
