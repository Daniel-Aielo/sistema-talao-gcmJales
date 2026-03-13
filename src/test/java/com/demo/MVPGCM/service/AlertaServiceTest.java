package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaOcorrenciaRepository;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.TipoEscalaItem;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.frota.repository.ViaturaChecklistRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaEquipamentoRepository;
import com.demo.MVPGCM.modules.efetivo.model.EscalaItem;
import com.demo.MVPGCM.modules.efetivo.model.EscalaOcorrencia;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaRepository;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.TipoOcorrencia;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Testes do AlertaService")
class AlertaServiceTest {

    @Mock
    private ViaturaRepository viaturaRepository;

    @Mock
    private ViaturaEquipamentoRepository equipamentoRepository;

    @Mock
    private ViaturaChecklistRepository checklistRepository;

    @Mock
    private EscalaRepository escalaRepository;

    @Mock
    private EscalaOcorrenciaRepository ocorrenciaRepository;

    @Mock
    private GcmRepository gcmRepository;

    @InjectMocks
    private AlertaService alertaService;

    private Turno turno;
    private Escala escalaRascunho;
    private Escala escalaPublicada;
    private Gcm gcm;
    private Gcm gcmComAlertaCnh;
    private Gcm gcmComAlertaPorte;
    private EscalaOcorrencia ocorrenciaSemCobertura;

    @BeforeEach
    void setUp() {
        // Turno
        turno = new Turno();
        turno.setId(1L);
        turno.setNome("Alfa");
        turno.setMinimoAgentes(2);

        // Escala em rascunho
        escalaRascunho = new Escala();
        escalaRascunho.setId(1L);
        escalaRascunho.setMes(LocalDate.now().getMonthValue());
        escalaRascunho.setAno(LocalDate.now().getYear());
        escalaRascunho.setTurno(turno);
        escalaRascunho.setStatus(StatusEscala.RASCUNHO);
        escalaRascunho.setItens(new ArrayList<>());

        // Escala publicada
        escalaPublicada = new Escala();
        escalaPublicada.setId(2L);
        escalaPublicada.setMes(LocalDate.now().getMonthValue());
        escalaPublicada.setAno(LocalDate.now().getYear());
        escalaPublicada.setTurno(turno);
        escalaPublicada.setStatus(StatusEscala.PUBLICADA);
        escalaPublicada.setItens(new ArrayList<>());

        // GCM
        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setNome("Silva");
        gcm.setMatricula("001");
        gcm.setAtivo(true);

        // GCM com CNH vencida
        gcmComAlertaCnh = new Gcm();
        gcmComAlertaCnh.setId(2L);
        gcmComAlertaCnh.setNome("Santos");
        gcmComAlertaCnh.setMatricula("002");
        gcmComAlertaCnh.setAtivo(true);
        gcmComAlertaCnh.setCnhValidade(LocalDate.now().minusDays(10)); // CNH vencida

        // GCM com Porte proximo de vencer
        gcmComAlertaPorte = new Gcm();
        gcmComAlertaPorte.setId(3L);
        gcmComAlertaPorte.setNome("Oliveira");
        gcmComAlertaPorte.setMatricula("003");
        gcmComAlertaPorte.setAtivo(true);
        gcmComAlertaPorte.setPossuiPorteArma(true);
        gcmComAlertaPorte.setValidadePorte(LocalDate.now().plusDays(30)); // Porte proximo de vencer

        // Ocorrencia sem cobertura
        ocorrenciaSemCobertura = new EscalaOcorrencia();
        ocorrenciaSemCobertura.setId(1L);
        ocorrenciaSemCobertura.setEscala(escalaPublicada);
        ocorrenciaSemCobertura.setData(LocalDate.now());
        ocorrenciaSemCobertura.setTipo(TipoOcorrencia.ATESTADO);
        ocorrenciaSemCobertura.setGcmOriginal(gcm);
        ocorrenciaSemCobertura.setGcmSubstituto(null);
        ocorrenciaSemCobertura.setResolvida(false);

        // Mocks padrão para as novas queries otimizadas
        when(viaturaRepository.findComAlertas(any(), any(), any())).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findComAlertasPendentes(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Collections.emptyList());
    }

    // ========== TESTES DE ESCALAS ==========

    @Test
    @DisplayName("Deve gerar alerta para escala em rascunho")
    void deveGerarAlertaEscalaEmRascunho() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaRascunho));
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasEscalas();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getDescricao().contains("RASCUNHO") &&
            a.getCategoria() == Alerta.CategoriaAlerta.ESCALA
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta para escala com cobertura insuficiente")
    void deveGerarAlertaEscalaComCoberturaInsuficiente() {
        // Arrange
        // Escala publicada sem nenhum item (cobertura 0, minimo 2)
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaPublicada));
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasEscalas();

        // Assert
        assertTrue(alertas.stream().anyMatch(a ->
            a.getDescricao().contains("cobertura insuficiente") &&
            a.getCategoria() == Alerta.CategoriaAlerta.ESCALA
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta quando proximo mes sem escala")
    void deveGerarAlertaProximoMesSemEscala() {
        // Arrange
        // Simular dia 15 ou posterior do mes
        LocalDate hoje = LocalDate.now();
        if (hoje.getDayOfMonth() < 15) {
            // Se estamos antes do dia 15, este teste nao se aplica
            return;
        }

        int proximoMes = hoje.getMonthValue() == 12 ? 1 : hoje.getMonthValue() + 1;
        int anoProximoMes = hoje.getMonthValue() == 12 ? hoje.getYear() + 1 : hoje.getYear();

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(hoje.getMonthValue(), hoje.getYear()))
            .thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(proximoMes, anoProximoMes))
            .thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasEscalas();

        // Assert
        assertTrue(alertas.stream().anyMatch(a ->
            a.getDescricao().contains("Nenhuma escala criada") &&
            a.getCategoria() == Alerta.CategoriaAlerta.ESCALA
        ));
    }

    @Test
    @DisplayName("Nao deve gerar alerta para escala publicada com cobertura suficiente")
    void naoDeveGerarAlertaEscalaComCoberturaSuficiente() {
        // Arrange
        // Adicionar itens de servico para cobrir o minimo
        LocalDate hoje = LocalDate.now();
        EscalaItem item1 = new EscalaItem();
        item1.setId(1L);
        item1.setEscala(escalaPublicada);
        item1.setData(hoje);
        item1.setTipo(TipoEscalaItem.SERVICO);

        EscalaItem item2 = new EscalaItem();
        item2.setId(2L);
        item2.setEscala(escalaPublicada);
        item2.setData(hoje);
        item2.setTipo(TipoEscalaItem.SERVICO);

        escalaPublicada.setItens(Arrays.asList(item1, item2));

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaPublicada));
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasEscalas();

        // Assert - pode ainda ter alerta de dias sem cobertura, mas nao de rascunho
        assertFalse(alertas.stream().anyMatch(a -> a.getDescricao().contains("RASCUNHO")));
    }

    // ========== TESTES DE OCORRENCIAS ==========

    @Test
    @DisplayName("Deve gerar alerta critico para ausencia sem cobertura hoje")
    void deveGerarAlertaCriticoAusenciaSemCoberturaHoje() {
        // Arrange
        ocorrenciaSemCobertura.setData(LocalDate.now());

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaPublicada));
        when(ocorrenciaRepository.findAusenciasSemCobertura(escalaPublicada))
            .thenReturn(Arrays.asList(ocorrenciaSemCobertura));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasOcorrencias();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.CRITICO &&
            a.getCategoria() == Alerta.CategoriaAlerta.OCORRENCIA &&
            a.getDescricao().contains("SEM COBERTURA para hoje")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta urgente para ausencia sem cobertura futura")
    void deveGerarAlertaUrgenteAusenciaSemCoberturaFutura() {
        // Arrange
        ocorrenciaSemCobertura.setData(LocalDate.now().plusDays(3));

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaPublicada));
        when(ocorrenciaRepository.findAusenciasSemCobertura(escalaPublicada))
            .thenReturn(Arrays.asList(ocorrenciaSemCobertura));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasOcorrencias();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.URGENTE &&
            a.getCategoria() == Alerta.CategoriaAlerta.OCORRENCIA &&
            a.getDescricao().contains("sem cobertura definida")
        ));
    }

    @Test
    @DisplayName("Nao deve gerar alerta para ocorrencia passada")
    void naoDeveGerarAlertaOcorrenciaPassada() {
        // Arrange
        ocorrenciaSemCobertura.setData(LocalDate.now().minusDays(1));

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaPublicada));
        when(ocorrenciaRepository.findAusenciasSemCobertura(escalaPublicada))
            .thenReturn(Arrays.asList(ocorrenciaSemCobertura));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasOcorrencias();

        // Assert
        assertTrue(alertas.isEmpty());
    }

    @Test
    @DisplayName("Nao deve gerar alerta para escala em rascunho (ocorrencias)")
    void naoDeveGerarAlertaOcorrenciaEscalaRascunho() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaRascunho));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasOcorrencias();

        // Assert - nao deve buscar ocorrencias de escala em rascunho
        assertTrue(alertas.isEmpty());
        verify(ocorrenciaRepository, never()).findAusenciasSemCobertura(escalaRascunho);
    }

    // ========== TESTES DE CONTADORES ==========

    @Test
    @DisplayName("Deve retornar contadores corretos")
    void deveRetornarContadoresCorretos() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaRascunho));
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());

        // Act
        Map<String, Object> contadores = alertaService.getContadores();

        // Assert
        assertNotNull(contadores);
        assertTrue(contadores.containsKey("total"));
        assertTrue(contadores.containsKey("criticos"));
        assertTrue(contadores.containsKey("urgentes"));
        assertTrue(contadores.containsKey("atencao"));
        assertTrue(contadores.containsKey("escalas"));
        assertTrue(contadores.containsKey("ocorrencias"));
    }

    @Test
    @DisplayName("Deve incluir contagem de escalas nos contadores")
    void deveIncluirContagemEscalasContadores() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaRascunho));
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());

        // Act
        Map<String, Object> contadores = alertaService.getContadores();

        // Assert
        int escalas = (int) contadores.get("escalas");
        assertTrue(escalas >= 1); // Pelo menos o alerta de rascunho
    }

    @Test
    @DisplayName("Deve incluir contagem de ocorrencias nos contadores")
    void deveIncluirContagemOcorrenciasContadores() {
        // Arrange
        ocorrenciaSemCobertura.setData(LocalDate.now());

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaPublicada));
        when(ocorrenciaRepository.findAusenciasSemCobertura(escalaPublicada))
            .thenReturn(Arrays.asList(ocorrenciaSemCobertura));

        // Act
        Map<String, Object> contadores = alertaService.getContadores();

        // Assert
        int ocorrencias = (int) contadores.get("ocorrencias");
        assertTrue(ocorrencias >= 1);
    }

    // ========== TESTES DE BUSCA POR ESCALA ==========

    @Test
    @DisplayName("Deve buscar alertas por escala especifica")
    void deveBuscarAlertasPorEscala() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Arrays.asList(escalaRascunho));
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasPorEscala(1L);

        // Assert
        assertNotNull(alertas);
        assertTrue(alertas.stream().allMatch(a ->
            a.getEntidadeId().equals(1L) || a.getLinkAcao().contains("/1")
        ));
    }

    // ========== TESTES DE ORDENACAO ==========

    @Test
    @DisplayName("Deve ordenar alertas por criticidade")
    void deveOrdenarAlertasPorCriticidade() {
        // Arrange
        ocorrenciaSemCobertura.setData(LocalDate.now()); // Critico

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt()))
            .thenReturn(Arrays.asList(escalaRascunho, escalaPublicada));
        when(ocorrenciaRepository.findAusenciasSemCobertura(escalaPublicada))
            .thenReturn(Arrays.asList(ocorrenciaSemCobertura));

        // Act
        List<Alerta> alertas = alertaService.buscarTodosAlertas();

        // Assert
        if (alertas.size() > 1) {
            // Primeiro alerta deve ser critico ou urgente
            Alerta primeiro = alertas.get(0);
            assertTrue(
                primeiro.getTipo() == Alerta.TipoAlerta.CRITICO ||
                primeiro.getTipo() == Alerta.TipoAlerta.URGENTE
            );
        }
    }

    // ========== TESTE DO MODELO ALERTA ==========

    @Test
    @DisplayName("Deve criar alerta com todos os campos")
    void deveCriarAlertaComTodosCampos() {
        // Act
        Alerta alerta = new Alerta(
            1L, "ESCALA",
            "Alfa - Fevereiro/2024",
            "Escala em rascunho",
            Alerta.TipoAlerta.URGENTE,
            Alerta.CategoriaAlerta.ESCALA,
            "/efetivo/escalas/1"
        );
        alerta.setDataReferencia(LocalDate.now());

        // Assert
        assertEquals(1L, alerta.getEntidadeId());
        assertEquals("ESCALA", alerta.getEntidadeTipo());
        assertEquals("Alfa - Fevereiro/2024", alerta.getTitulo());
        assertEquals("Escala em rascunho", alerta.getDescricao());
        assertEquals(Alerta.TipoAlerta.URGENTE, alerta.getTipo());
        assertEquals(Alerta.CategoriaAlerta.ESCALA, alerta.getCategoria());
        assertEquals("/efetivo/escalas/1", alerta.getLinkAcao());
        assertEquals(LocalDate.now(), alerta.getDataReferencia());
    }

    @Test
    @DisplayName("Deve retornar badge e descricao corretos para TipoAlerta")
    void deveRetornarBadgeDescricaoTipoAlerta() {
        assertEquals("danger", Alerta.TipoAlerta.CRITICO.getBadge());
        assertEquals("Critico", Alerta.TipoAlerta.CRITICO.getDescricao());

        assertEquals("warning", Alerta.TipoAlerta.URGENTE.getBadge());
        assertEquals("Urgente", Alerta.TipoAlerta.URGENTE.getDescricao());

        assertEquals("info", Alerta.TipoAlerta.ATENCAO.getBadge());
        assertEquals("Atencao", Alerta.TipoAlerta.ATENCAO.getDescricao());
    }

    @Test
    @DisplayName("Deve retornar icone e descricao corretos para CategoriaAlerta")
    void deveRetornarIconeDescricaoCategoriaAlerta() {
        assertEquals("fa-calendar-alt", Alerta.CategoriaAlerta.ESCALA.getIcone());
        assertEquals("Escala", Alerta.CategoriaAlerta.ESCALA.getDescricao());

        assertEquals("fa-clipboard-list", Alerta.CategoriaAlerta.OCORRENCIA.getIcone());
        assertEquals("Ocorrencia", Alerta.CategoriaAlerta.OCORRENCIA.getDescricao());

        assertEquals("fa-user-shield", Alerta.CategoriaAlerta.GCM.getIcone());
        assertEquals("GCM", Alerta.CategoriaAlerta.GCM.getDescricao());
    }

    // ========== TESTES DE ALERTAS GCM ==========

    @Test
    @DisplayName("Deve gerar alerta critico para CNH vencida")
    void deveGerarAlertaCriticoCnhVencida() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmComAlertaCnh));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.CRITICO &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("CNH VENCIDA")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta urgente para CNH proxima de vencer")
    void deveGerarAlertaUrgenteCnhProximaVencer() {
        // Arrange
        Gcm gcmCnhProxima = new Gcm();
        gcmCnhProxima.setId(10L);
        gcmCnhProxima.setNome("Teste CNH");
        gcmCnhProxima.setMatricula("010");
        gcmCnhProxima.setAtivo(true);
        gcmCnhProxima.setCnhValidade(LocalDate.now().plusDays(20)); // Dentro de 30 dias

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmCnhProxima));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.URGENTE &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("CNH vence em")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta critico para Porte de Arma vencido")
    void deveGerarAlertaCriticoPorteVencido() {
        // Arrange
        Gcm gcmPorteVencido = new Gcm();
        gcmPorteVencido.setId(11L);
        gcmPorteVencido.setNome("Teste Porte");
        gcmPorteVencido.setMatricula("011");
        gcmPorteVencido.setAtivo(true);
        gcmPorteVencido.setPossuiPorteArma(true);
        gcmPorteVencido.setValidadePorte(LocalDate.now().minusDays(5)); // Vencido

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmPorteVencido));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.CRITICO &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("Porte de Arma VENCIDO")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta urgente para Porte de Arma proximo de vencer")
    void deveGerarAlertaUrgentePorteProximoVencer() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmComAlertaPorte));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.URGENTE &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("Porte de Arma vence em")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta critico para Avaliacao Psicologica vencida")
    void deveGerarAlertaCriticoAvaliacaoVencida() {
        // Arrange
        Gcm gcmAvaliacaoVencida = new Gcm();
        gcmAvaliacaoVencida.setId(12L);
        gcmAvaliacaoVencida.setNome("Teste Avaliacao");
        gcmAvaliacaoVencida.setMatricula("012");
        gcmAvaliacaoVencida.setAtivo(true);
        gcmAvaliacaoVencida.setProximaAvaliacaoPsicologica(LocalDate.now().minusDays(30));

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmAvaliacaoVencida));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.CRITICO &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("Avaliacao Psicologica VENCIDA")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta urgente para Avaliacao Psicologica proxima de vencer")
    void deveGerarAlertaUrgenteAvaliacaoProximaVencer() {
        // Arrange
        Gcm gcmAvaliacaoProxima = new Gcm();
        gcmAvaliacaoProxima.setId(13L);
        gcmAvaliacaoProxima.setNome("Teste Avaliacao Proxima");
        gcmAvaliacaoProxima.setMatricula("013");
        gcmAvaliacaoProxima.setAtivo(true);
        gcmAvaliacaoProxima.setProximaAvaliacaoPsicologica(LocalDate.now().plusDays(15));

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmAvaliacaoProxima));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.URGENTE &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("Avaliacao Psicologica vence em")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta critico para Treinamento de Tiro vencido")
    void deveGerarAlertaCriticoTreinamentoTiroVencido() {
        // Arrange
        Gcm gcmTreinamentoVencido = new Gcm();
        gcmTreinamentoVencido.setId(14L);
        gcmTreinamentoVencido.setNome("Teste Treinamento");
        gcmTreinamentoVencido.setMatricula("014");
        gcmTreinamentoVencido.setAtivo(true);
        gcmTreinamentoVencido.setProximoTreinamentoTiro(LocalDate.now().minusDays(15));

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmTreinamentoVencido));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.CRITICO &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("Treinamento de Tiro VENCIDO")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta urgente para Treinamento de Tiro proximo de vencer")
    void deveGerarAlertaUrgenteTreinamentoTiroProximoVencer() {
        // Arrange
        Gcm gcmTreinamentoProximo = new Gcm();
        gcmTreinamentoProximo.setId(15L);
        gcmTreinamentoProximo.setNome("Teste Treinamento Proximo");
        gcmTreinamentoProximo.setMatricula("015");
        gcmTreinamentoProximo.setAtivo(true);
        gcmTreinamentoProximo.setProximoTreinamentoTiro(LocalDate.now().plusDays(20));

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmTreinamentoProximo));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.URGENTE &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("Treinamento de Tiro vence em")
        ));
    }

    @Test
    @DisplayName("Deve gerar alerta atencao para GCM com porte mas nao apto")
    void deveGerarAlertaAtencaoPorteNaoApto() {
        // Arrange
        Gcm gcmPorteNaoApto = new Gcm();
        gcmPorteNaoApto.setId(16L);
        gcmPorteNaoApto.setNome("Teste Porte Nao Apto");
        gcmPorteNaoApto.setMatricula("016");
        gcmPorteNaoApto.setAtivo(true);
        gcmPorteNaoApto.setPossuiPorteArma(true);
        gcmPorteNaoApto.setAptoServicoArmado(false);
        gcmPorteNaoApto.setValidadePorte(LocalDate.now().plusYears(1)); // Porte valido

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmPorteNaoApto));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().anyMatch(a ->
            a.getTipo() == Alerta.TipoAlerta.ATENCAO &&
            a.getCategoria() == Alerta.CategoriaAlerta.GCM &&
            a.getDescricao().contains("NAO APTO para servico armado")
        ));
    }

    @Test
    @DisplayName("Nao deve gerar alerta para GCM sem pendencias")
    void naoDeveGerarAlertaGcmSemPendencias() {
        // Arrange
        Gcm gcmOk = new Gcm();
        gcmOk.setId(17L);
        gcmOk.setNome("Teste OK");
        gcmOk.setMatricula("017");
        gcmOk.setAtivo(true);
        gcmOk.setCnhValidade(LocalDate.now().plusYears(2));
        gcmOk.setPossuiPorteArma(false); // Sem porte

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmOk));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertTrue(alertas.isEmpty());
    }

    @Test
    @DisplayName("Deve incluir contagem de GCMs nos contadores")
    void deveIncluirContagemGcmsContadores() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmComAlertaCnh, gcmComAlertaPorte));

        // Act
        Map<String, Object> contadores = alertaService.getContadores();

        // Assert
        assertNotNull(contadores.get("gcms"));
        int gcms = (int) contadores.get("gcms");
        assertTrue(gcms >= 2); // Pelo menos os 2 GCMs com alertas
    }

    @Test
    @DisplayName("Deve buscar alertas por GCM especifico")
    void deveBuscarAlertasPorGcm() {
        // Arrange
        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmComAlertaCnh, gcmComAlertaPorte));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasPorGcm(2L); // ID do gcmComAlertaCnh

        // Assert
        assertFalse(alertas.isEmpty());
        assertTrue(alertas.stream().allMatch(a ->
            a.getEntidadeId().equals(2L) && a.getEntidadeTipo().equals("GCM")
        ));
    }

    @Test
    @DisplayName("Deve gerar multiplos alertas para mesmo GCM com varias pendencias")
    void deveGerarMultiplosAlertasMesmoGcm() {
        // Arrange
        Gcm gcmComVarios = new Gcm();
        gcmComVarios.setId(18L);
        gcmComVarios.setNome("Teste Varios");
        gcmComVarios.setMatricula("018");
        gcmComVarios.setAtivo(true);
        gcmComVarios.setCnhValidade(LocalDate.now().minusDays(5)); // CNH vencida
        gcmComVarios.setPossuiPorteArma(true);
        gcmComVarios.setValidadePorte(LocalDate.now().minusDays(3)); // Porte vencido
        gcmComVarios.setProximaAvaliacaoPsicologica(LocalDate.now().minusDays(10)); // Avaliacao vencida

        when(viaturaRepository.findByAtivoTrue()).thenReturn(Collections.emptyList());
        when(equipamentoRepository.findAll()).thenReturn(Collections.emptyList());
        when(checklistRepository.findByDataHoraBetween(any(), any())).thenReturn(Collections.emptyList());
        when(escalaRepository.findByMesAndAno(anyInt(), anyInt())).thenReturn(Collections.emptyList());
        when(ocorrenciaRepository.findAusenciasSemCobertura(any())).thenReturn(Collections.emptyList());
        when(gcmRepository.findComAlertasPendentes(any())).thenReturn(Arrays.asList(gcmComVarios));

        // Act
        List<Alerta> alertas = alertaService.buscarAlertasGcms();

        // Assert
        assertTrue(alertas.size() >= 3); // CNH + Porte + Avaliacao
        assertTrue(alertas.stream().filter(a -> a.getDescricao().contains("CNH")).count() >= 1);
        assertTrue(alertas.stream().filter(a -> a.getDescricao().contains("Porte")).count() >= 1);
        assertTrue(alertas.stream().filter(a -> a.getDescricao().contains("Avaliacao")).count() >= 1);
    }
}
