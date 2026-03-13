package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.service.BancoHorasService;
import com.demo.MVPGCM.modules.efetivo.model.Escala;
import com.demo.MVPGCM.modules.efetivo.model.EscalaOcorrencia;
import com.demo.MVPGCM.modules.efetivo.service.OcorrenciaService;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.model.StatusEscala;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.service.EscalaService;

import com.demo.MVPGCM.modules.efetivo.model.TipoOcorrencia;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.modules.efetivo.repository.EscalaOcorrenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do OcorrenciaService")
class OcorrenciaServiceTest {

    @Mock
    private EscalaOcorrenciaRepository ocorrenciaRepository;

    @Mock
    private EscalaService escalaService;

    @Mock
    private GcmService gcmService;

    @Mock
    private BancoHorasService bancoHorasService;

    @InjectMocks
    private OcorrenciaService ocorrenciaService;

    private Escala escala;
    private Turno turno;
    private Gcm gcmOriginal;
    private Gcm gcmSubstituto;
    private Usuario usuario;
    private EscalaOcorrencia ocorrencia;

    @BeforeEach
    void setUp() {
        turno = new Turno();
        turno.setId(1L);
        turno.setNome("Alfa");
        turno.setMinimoAgentes(2);

        escala = new Escala();
        escala.setId(1L);
        escala.setMes(2);
        escala.setAno(2024);
        escala.setTurno(turno);
        escala.setStatus(StatusEscala.PUBLICADA);

        gcmOriginal = new Gcm();
        gcmOriginal.setId(1L);
        gcmOriginal.setMatricula("001");
        gcmOriginal.setNome("Silva");

        gcmSubstituto = new Gcm();
        gcmSubstituto.setId(2L);
        gcmSubstituto.setMatricula("002");
        gcmSubstituto.setNome("Santos");

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Admin");
        usuario.setLogin("admin");

        ocorrencia = new EscalaOcorrencia();
        ocorrencia.setId(1L);
        ocorrencia.setEscala(escala);
        ocorrencia.setData(LocalDate.of(2024, 2, 15));
        ocorrencia.setTipo(TipoOcorrencia.ATESTADO);
        ocorrencia.setGcmOriginal(gcmOriginal);
        ocorrencia.setGcmSubstituto(null);
        ocorrencia.setResolvida(false);
        ocorrencia.setCriadoPor(usuario);
        ocorrencia.setCriadoEm(LocalDateTime.now());
    }

    // ========== TESTES CRUD ==========

    @Test
    @DisplayName("Deve listar ocorrencias por escala")
    void deveListarPorEscala() {
        // Arrange
        List<EscalaOcorrencia> ocorrencias = Arrays.asList(ocorrencia);
        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(ocorrenciaRepository.findByEscalaOrderByDataDescCriadoEmDesc(escala)).thenReturn(ocorrencias);

        // Act
        List<EscalaOcorrencia> resultado = ocorrenciaService.listarPorEscala(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar ocorrencias por data")
    void deveListarPorData() {
        // Arrange
        LocalDate data = LocalDate.of(2024, 2, 15);
        List<EscalaOcorrencia> ocorrencias = Arrays.asList(ocorrencia);
        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(ocorrenciaRepository.findByEscalaAndDataOrderByCriadoEmDesc(escala, data)).thenReturn(ocorrencias);

        // Act
        List<EscalaOcorrencia> resultado = ocorrenciaService.listarPorData(1L, data);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(data, resultado.get(0).getData());
    }

    @Test
    @DisplayName("Deve listar ocorrencias por GCM")
    void deveListarPorGcm() {
        // Arrange
        List<EscalaOcorrencia> ocorrencias = Arrays.asList(ocorrencia);
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcmOriginal));
        when(ocorrenciaRepository.findByGcmEnvolvido(gcmOriginal)).thenReturn(ocorrencias);

        // Act
        List<EscalaOcorrencia> resultado = ocorrenciaService.listarPorGcm(1L);

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve buscar ocorrencia por ID")
    void deveBuscarPorId() {
        // Arrange
        when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));

        // Act
        Optional<EscalaOcorrencia> resultado = ocorrenciaService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(TipoOcorrencia.ATESTADO, resultado.get().getTipo());
    }

    // ========== TESTES REGISTRAR OCORRENCIA ==========

    @Test
    @DisplayName("Deve registrar nova ocorrencia de atestado")
    void deveRegistrarOcorrenciaAtestado() throws Exception {
        // Arrange
        LocalDate data = LocalDate.of(2024, 2, 20);
        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcmOriginal));
        when(ocorrenciaRepository.save(any(EscalaOcorrencia.class))).thenAnswer(inv -> {
            EscalaOcorrencia o = inv.getArgument(0);
            o.setId(1L);
            return o;
        });

        // Act
        EscalaOcorrencia resultado = ocorrenciaService.registrar(
            1L, data, TipoOcorrencia.ATESTADO, 1L, null, "Atestado medico", null, usuario
        );

        // Assert
        assertNotNull(resultado);
        assertEquals(TipoOcorrencia.ATESTADO, resultado.getTipo());
        assertEquals(gcmOriginal, resultado.getGcmOriginal());
        assertNull(resultado.getGcmSubstituto());
        assertEquals("Atestado medico", resultado.getMotivo());
        verify(ocorrenciaRepository, times(1)).save(any(EscalaOcorrencia.class));
    }

    @Test
    @DisplayName("Deve registrar ocorrencia de troca com substituto")
    void deveRegistrarOcorrenciaTrocaComSubstituto() throws Exception {
        // Arrange
        LocalDate data = LocalDate.of(2024, 2, 20);
        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcmOriginal));
        when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(gcmSubstituto));
        when(ocorrenciaRepository.save(any(EscalaOcorrencia.class))).thenAnswer(inv -> {
            EscalaOcorrencia o = inv.getArgument(0);
            o.setId(1L);
            return o;
        });

        // Act
        EscalaOcorrencia resultado = ocorrenciaService.registrar(
            1L, data, TipoOcorrencia.TROCA, 1L, 2L, "Troca combinada", null, usuario
        );

        // Assert
        assertNotNull(resultado);
        assertEquals(TipoOcorrencia.TROCA, resultado.getTipo());
        assertEquals(gcmOriginal, resultado.getGcmOriginal());
        assertEquals(gcmSubstituto, resultado.getGcmSubstituto());
        assertTrue(resultado.getResolvida());
    }

    @Test
    @DisplayName("Deve lancar excecao quando escala nao encontrada")
    void deveLancarExcecaoQuandoEscalaNaoEncontrada() {
        // Arrange
        when(escalaService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            ocorrenciaService.registrar(999L, LocalDate.now(), TipoOcorrencia.FALTA, 1L, null, null, null, usuario)
        );
    }

    @Test
    @DisplayName("Deve lancar excecao quando GCM nao encontrado")
    void deveLancarExcecaoQuandoGcmNaoEncontrado() {
        // Arrange
        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(gcmService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            ocorrenciaService.registrar(1L, LocalDate.now(), TipoOcorrencia.FALTA, 999L, null, null, null, usuario)
        );
    }

    // ========== TESTES ATRIBUIR SUBSTITUTO ==========

    @Test
    @DisplayName("Deve atribuir substituto a ocorrencia pendente")
    void deveAtribuirSubstituto() {
        // Arrange
        when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));
        when(gcmService.buscarPorId(2L)).thenReturn(Optional.of(gcmSubstituto));
        when(ocorrenciaRepository.save(any(EscalaOcorrencia.class))).thenReturn(ocorrencia);

        // Act
        EscalaOcorrencia resultado = ocorrenciaService.atribuirSubstituto(1L, 2L, usuario);

        // Assert
        assertEquals(gcmSubstituto, resultado.getGcmSubstituto());
        assertTrue(resultado.getResolvida());
        assertEquals(usuario, resultado.getAtualizadoPor());
        verify(ocorrenciaRepository, times(1)).save(ocorrencia);
    }

    @Test
    @DisplayName("Deve lancar excecao ao atribuir substituto para ocorrencia inexistente")
    void deveLancarExcecaoAoAtribuirSubstitutoOcorrenciaInexistente() {
        // Arrange
        when(ocorrenciaRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            ocorrenciaService.atribuirSubstituto(999L, 2L, usuario)
        );
    }

    // ========== TESTES EXCLUIR ==========

    @Test
    @DisplayName("Deve excluir ocorrencia")
    void deveExcluirOcorrencia() {
        // Arrange
        when(ocorrenciaRepository.findById(1L)).thenReturn(Optional.of(ocorrencia));

        // Act
        ocorrenciaService.excluir(1L);

        // Assert
        verify(ocorrenciaRepository, times(1)).delete(ocorrencia);
    }

    @Test
    @DisplayName("Deve lancar excecao ao excluir ocorrencia inexistente")
    void deveLancarExcecaoAoExcluirOcorrenciaInexistente() {
        // Arrange
        when(ocorrenciaRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            ocorrenciaService.excluir(999L)
        );
    }

    // ========== TESTES ESTATISTICAS ==========

    @Test
    @DisplayName("Deve retornar estatisticas da escala")
    void deveRetornarEstatisticasEscala() {
        // Arrange
        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(ocorrenciaRepository.countByEscala(escala)).thenReturn(10L);
        when(ocorrenciaRepository.countByEscalaAndTipo(escala, TipoOcorrencia.ATESTADO)).thenReturn(3L);
        when(ocorrenciaRepository.countByEscalaAndTipo(escala, TipoOcorrencia.FALTA)).thenReturn(2L);
        when(ocorrenciaRepository.countByEscalaAndTipo(escala, TipoOcorrencia.TROCA)).thenReturn(4L);
        when(ocorrenciaRepository.countByEscalaAndTipo(escala, TipoOcorrencia.DISPENSA)).thenReturn(1L);
        when(ocorrenciaRepository.findAusenciasSemCobertura(escala)).thenReturn(Arrays.asList(ocorrencia));

        // Act
        Map<String, Object> stats = ocorrenciaService.getEstatisticasEscala(1L);

        // Assert
        assertNotNull(stats);
        assertEquals(10L, stats.get("totalOcorrencias"));
        assertEquals(3L, stats.get("atestados"));
        assertEquals(2L, stats.get("faltas"));
        assertEquals(4L, stats.get("trocas"));
        assertEquals(1L, stats.get("dispensas"));
        assertEquals(1, stats.get("ausenciasSemCobertura"));
    }

    // ========== TESTES COBERTURAS E SALDO ==========

    @Test
    @DisplayName("Deve calcular coberturas por GCM")
    void deveCalcularCoberturasPorGcm() {
        // Arrange
        Object[] row1 = {gcmSubstituto, 5L};
        List<Object[]> resultados = Collections.singletonList(row1);

        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(ocorrenciaRepository.countCoberturasPorGcm(escala)).thenReturn(resultados);

        // Act
        Map<Gcm, Long> coberturas = ocorrenciaService.getCoberturasPorGcm(1L);

        // Assert
        assertNotNull(coberturas);
        assertEquals(1, coberturas.size());
        assertEquals(5L, coberturas.get(gcmSubstituto));
    }

    @Test
    @DisplayName("Deve calcular ausencias por GCM")
    void deveCalcularAusenciasPorGcm() {
        // Arrange
        Object[] row1 = {gcmOriginal, 3L};
        List<Object[]> resultados = Collections.singletonList(row1);

        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(ocorrenciaRepository.countAusenciasPorGcm(escala)).thenReturn(resultados);

        // Act
        Map<Gcm, Long> ausencias = ocorrenciaService.getAusenciasPorGcm(1L);

        // Assert
        assertNotNull(ausencias);
        assertEquals(1, ausencias.size());
        assertEquals(3L, ausencias.get(gcmOriginal));
    }

    @Test
    @DisplayName("Deve calcular saldo por GCM")
    void deveCalcularSaldoPorGcm() {
        // Arrange
        Object[] cobRow = {gcmSubstituto, 5L};
        Object[] ausRow = {gcmOriginal, 3L};

        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(ocorrenciaRepository.countCoberturasPorGcm(escala)).thenReturn(Collections.singletonList(cobRow));
        when(ocorrenciaRepository.countAusenciasPorGcm(escala)).thenReturn(Collections.singletonList(ausRow));

        // Act
        Map<Gcm, Long> saldo = ocorrenciaService.getSaldoPorGcm(1L);

        // Assert
        assertNotNull(saldo);
        assertEquals(2, saldo.size());
        assertEquals(5L, saldo.get(gcmSubstituto));  // cobriu 5, faltou 0 = +5
        assertEquals(-3L, saldo.get(gcmOriginal));   // cobriu 0, faltou 3 = -3
    }

    @Test
    @DisplayName("Deve retornar ausencias sem cobertura")
    void deveRetornarAusenciasSemCobertura() {
        // Arrange
        List<EscalaOcorrencia> pendentes = Arrays.asList(ocorrencia);
        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(ocorrenciaRepository.findAusenciasSemCobertura(escala)).thenReturn(pendentes);

        // Act
        List<EscalaOcorrencia> resultado = ocorrenciaService.getAusenciasSemCobertura(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertNull(resultado.get(0).getGcmSubstituto());
    }

    // ========== TESTES OCORRENCIAS POR DIA ==========

    @Test
    @DisplayName("Deve retornar ocorrencias agrupadas por dia")
    void deveRetornarOcorrenciasPorDia() {
        // Arrange
        EscalaOcorrencia ocorrencia2 = new EscalaOcorrencia();
        ocorrencia2.setId(2L);
        ocorrencia2.setData(LocalDate.of(2024, 2, 15));
        ocorrencia2.setTipo(TipoOcorrencia.FALTA);

        List<EscalaOcorrencia> ocorrencias = Arrays.asList(ocorrencia, ocorrencia2);
        when(escalaService.buscarPorId(1L)).thenReturn(Optional.of(escala));
        when(ocorrenciaRepository.findByEscalaOrderByDataDescCriadoEmDesc(escala)).thenReturn(ocorrencias);

        // Act
        Map<LocalDate, List<EscalaOcorrencia>> porDia = ocorrenciaService.getOcorrenciasPorDia(1L);

        // Assert
        assertNotNull(porDia);
        assertEquals(1, porDia.size()); // Ambas no mesmo dia
        assertEquals(2, porDia.get(LocalDate.of(2024, 2, 15)).size());
    }

    // ========== TESTES TIPOS ==========

    @Test
    @DisplayName("Deve retornar todos os tipos disponiveis")
    void deveRetornarTiposDisponiveis() {
        // Act
        TipoOcorrencia[] tipos = ocorrenciaService.getTiposDisponiveis();

        // Assert
        assertNotNull(tipos);
        assertEquals(8, tipos.length);
        assertTrue(Arrays.asList(tipos).contains(TipoOcorrencia.ATESTADO));
        assertTrue(Arrays.asList(tipos).contains(TipoOcorrencia.TROCA));
    }

    // ========== TESTES MODELO ==========

    @Test
    @DisplayName("Deve identificar ocorrencia como ausencia sem cobertura")
    void deveIdentificarAusenciaSemCobertura() {
        // Assert
        assertTrue(ocorrencia.isAusenciaSemCobertura());

        // Com substituto
        ocorrencia.setGcmSubstituto(gcmSubstituto);
        assertFalse(ocorrencia.isAusenciaSemCobertura());
    }

    @Test
    @DisplayName("Deve gerar resumo da ocorrencia")
    void deveGerarResumo() {
        // Sem substituto
        String resumo = ocorrencia.getResumo();
        assertTrue(resumo.contains("Atestado"));
        assertTrue(resumo.contains("Silva"));

        // Com substituto
        ocorrencia.setGcmSubstituto(gcmSubstituto);
        resumo = ocorrencia.getResumo();
        assertTrue(resumo.contains("Santos"));
    }

    @Test
    @DisplayName("Deve verificar se tipo exige substituto")
    void deveVerificarSeExigeSubstituto() {
        assertTrue(TipoOcorrencia.TROCA.isExigeSubstituto());
        assertTrue(TipoOcorrencia.COBERTURA.isExigeSubstituto());
        assertFalse(TipoOcorrencia.FALTA.isExigeSubstituto());
        assertFalse(TipoOcorrencia.DISPENSA.isExigeSubstituto());
    }

    @Test
    @DisplayName("Deve verificar se tipo eh ausencia")
    void deveVerificarSeEhAusencia() {
        assertTrue(TipoOcorrencia.ATESTADO.isAusencia());
        assertTrue(TipoOcorrencia.FALTA.isAusencia());
        assertTrue(TipoOcorrencia.FERIAS.isAusencia());
        assertFalse(TipoOcorrencia.TROCA.isAusencia());
        assertFalse(TipoOcorrencia.ATRASO.isAusencia());
    }

    @Test
    @DisplayName("Deve verificar se tipo gera debito")
    void deveVerificarSeGeraDebito() {
        assertTrue(TipoOcorrencia.TROCA.isGeraDebito());
        assertTrue(TipoOcorrencia.COBERTURA.isGeraDebito());
        assertFalse(TipoOcorrencia.ATESTADO.isGeraDebito());
        assertFalse(TipoOcorrencia.FALTA.isGeraDebito());
    }
}
