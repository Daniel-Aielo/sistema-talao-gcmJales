package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.efetivo.service.TurnoService;
import com.demo.MVPGCM.modules.efetivo.model.Turno;
import com.demo.MVPGCM.modules.efetivo.model.RegimeTurno;
import com.demo.MVPGCM.modules.efetivo.repository.TurnoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TurnoService")
class TurnoServiceTest {

    @Mock
    private TurnoRepository turnoRepository;

    @InjectMocks
    private TurnoService turnoService;

    private Turno turnoAlfa;
    private Turno turnoBravo;

    @BeforeEach
    void setUp() {
        turnoAlfa = new Turno();
        turnoAlfa.setId(1L);
        turnoAlfa.setNome("Alfa");
        turnoAlfa.setDescricao("Turno diurno");
        turnoAlfa.setHorarioInicio(LocalTime.of(6, 0));
        turnoAlfa.setHorarioFim(LocalTime.of(18, 0));
        turnoAlfa.setRegime(RegimeTurno.REGIME_12X36);
        turnoAlfa.setMinimoAgentes(2);
        turnoAlfa.setCor("#4CAF50");
        turnoAlfa.setAtivo(true);

        turnoBravo = new Turno();
        turnoBravo.setId(2L);
        turnoBravo.setNome("Bravo");
        turnoBravo.setDescricao("Turno noturno");
        turnoBravo.setHorarioInicio(LocalTime.of(18, 0));
        turnoBravo.setHorarioFim(LocalTime.of(6, 0));
        turnoBravo.setRegime(RegimeTurno.REGIME_12X36);
        turnoBravo.setMinimoAgentes(2);
        turnoBravo.setCor("#2196F3");
        turnoBravo.setAtivo(true);
    }

    @Test
    @DisplayName("Deve listar todos os turnos")
    void deveListarTodosTurnos() {
        // Arrange
        List<Turno> turnos = Arrays.asList(turnoAlfa, turnoBravo);
        when(turnoRepository.findAllByOrderByNomeAsc()).thenReturn(turnos);

        // Act
        List<Turno> resultado = turnoService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(turnoRepository, times(1)).findAllByOrderByNomeAsc();
    }

    @Test
    @DisplayName("Deve listar apenas turnos ativos")
    void deveListarTurnosAtivos() {
        // Arrange
        List<Turno> ativos = Arrays.asList(turnoAlfa, turnoBravo);
        when(turnoRepository.findByAtivoTrueOrderByNomeAsc()).thenReturn(ativos);

        // Act
        List<Turno> resultado = turnoService.listarAtivos();

        // Assert
        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().allMatch(Turno::getAtivo));
    }

    @Test
    @DisplayName("Deve buscar turno por ID")
    void deveBuscarPorId() {
        // Arrange
        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turnoAlfa));

        // Act
        Optional<Turno> resultado = turnoService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("Alfa", resultado.get().getNome());
    }

    @Test
    @DisplayName("Deve retornar vazio quando turno nao encontrado")
    void deveRetornarVazioQuandoNaoEncontrado() {
        // Arrange
        when(turnoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Turno> resultado = turnoService.buscarPorId(999L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Deve buscar turno por nome")
    void deveBuscarPorNome() {
        // Arrange
        when(turnoRepository.findByNome("Alfa")).thenReturn(Optional.of(turnoAlfa));

        // Act
        Optional<Turno> resultado = turnoService.buscarPorNome("Alfa");

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("Alfa", resultado.get().getNome());
    }

    @Test
    @DisplayName("Deve salvar turno")
    void deveSalvarTurno() {
        // Arrange
        when(turnoRepository.save(any(Turno.class))).thenReturn(turnoAlfa);

        // Act
        Turno resultado = turnoService.salvar(turnoAlfa);

        // Assert
        assertNotNull(resultado);
        assertEquals("Alfa", resultado.getNome());
        verify(turnoRepository, times(1)).save(turnoAlfa);
    }

    @Test
    @DisplayName("Deve excluir turno")
    void deveExcluirTurno() {
        // Act
        turnoService.excluir(1L);

        // Assert
        verify(turnoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Deve desativar turno")
    void deveDesativarTurno() {
        // Arrange
        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turnoAlfa));
        when(turnoRepository.save(any(Turno.class))).thenReturn(turnoAlfa);

        // Act
        turnoService.desativar(1L);

        // Assert
        assertFalse(turnoAlfa.getAtivo());
        verify(turnoRepository, times(1)).save(turnoAlfa);
    }

    @Test
    @DisplayName("Deve ativar turno")
    void deveAtivarTurno() {
        // Arrange
        turnoAlfa.setAtivo(false);
        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turnoAlfa));
        when(turnoRepository.save(any(Turno.class))).thenReturn(turnoAlfa);

        // Act
        turnoService.ativar(1L);

        // Assert
        assertTrue(turnoAlfa.getAtivo());
        verify(turnoRepository, times(1)).save(turnoAlfa);
    }

    @Test
    @DisplayName("Deve contar turnos ativos")
    void deveContarTurnosAtivos() {
        // Arrange
        when(turnoRepository.countByAtivoTrue()).thenReturn(2L);

        // Act
        long resultado = turnoService.contarAtivos();

        // Assert
        assertEquals(2L, resultado);
    }

    @Test
    @DisplayName("Deve listar turnos por regime")
    void deveListarPorRegime() {
        // Arrange
        List<Turno> turnos = Arrays.asList(turnoAlfa, turnoBravo);
        when(turnoRepository.findByRegimeAndAtivoTrue(RegimeTurno.REGIME_12X36))
            .thenReturn(turnos);

        // Act
        List<Turno> resultado = turnoService.listarPorRegime(RegimeTurno.REGIME_12X36);

        // Assert
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve listar turnos por setor")
    void deveListarPorSetor() {
        // Arrange
        turnoAlfa.setSetor("Operacional");
        List<Turno> turnos = Arrays.asList(turnoAlfa);
        when(turnoRepository.findBySetorAndAtivoTrue("Operacional")).thenReturn(turnos);

        // Act
        List<Turno> resultado = turnoService.listarPorSetor("Operacional");

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar setores distintos")
    void deveListarSetoresDistintos() {
        // Arrange
        List<String> setores = Arrays.asList("Operacional", "ROMU");
        when(turnoRepository.findSetoresDistintos()).thenReturn(setores);

        // Act
        List<String> resultado = turnoService.listarSetores();

        // Assert
        assertEquals(2, resultado.size());
        assertTrue(resultado.contains("Operacional"));
        assertTrue(resultado.contains("ROMU"));
    }

    @Test
    @DisplayName("Deve verificar se existe nome")
    void deveVerificarSeExisteNome() {
        // Arrange
        when(turnoRepository.existsByNome("Alfa")).thenReturn(true);
        when(turnoRepository.existsByNome("Charlie")).thenReturn(false);

        // Act & Assert
        assertTrue(turnoService.existeNome("Alfa"));
        assertFalse(turnoService.existeNome("Charlie"));
    }

    @Test
    @DisplayName("Deve verificar se existe nome em outro turno")
    void deveVerificarSeExisteNomeOutroTurno() {
        // Arrange
        when(turnoRepository.existsByNomeAndIdNot("Alfa", 2L)).thenReturn(true);
        when(turnoRepository.existsByNomeAndIdNot("Alfa", 1L)).thenReturn(false);

        // Act & Assert
        assertTrue(turnoService.existeNomeOutroTurno("Alfa", 2L));
        assertFalse(turnoService.existeNomeOutroTurno("Alfa", 1L));
    }

    @Test
    @DisplayName("Deve formatar horario corretamente")
    void deveFormatarHorario() {
        // Act
        String horarioFormatado = turnoAlfa.getHorarioFormatado();

        // Assert
        assertEquals("06:00 - 18:00", horarioFormatado);
    }

    @Test
    @DisplayName("Deve formatar duracao do turno diurno")
    void deveFormatarDuracaoTurnoDiurno() {
        // Act
        String duracao = turnoAlfa.getDuracaoFormatada();

        // Assert
        assertEquals("12h", duracao);
    }

    @Test
    @DisplayName("Deve formatar duracao do turno noturno")
    void deveFormatarDuracaoTurnoNoturno() {
        // Act
        String duracao = turnoBravo.getDuracaoFormatada();

        // Assert
        assertEquals("12h", duracao);
    }

    @Test
    @DisplayName("Deve identificar turno noturno")
    void deveIdentificarTurnoNoturno() {
        // Assert
        assertFalse(turnoAlfa.isNoturno());
        assertTrue(turnoBravo.isNoturno());
    }

    @Test
    @DisplayName("Deve retornar nome completo")
    void deveRetornarNomeCompleto() {
        // Act
        String nomeCompleto = turnoAlfa.getNomeCompleto();

        // Assert
        assertEquals("Alfa (06:00 - 18:00)", nomeCompleto);
    }

    @Test
    @DisplayName("Deve retornar estatisticas dos turnos")
    void deveRetornarEstatisticas() {
        // Arrange
        when(turnoRepository.count()).thenReturn(2L);
        when(turnoRepository.countByAtivoTrue()).thenReturn(2L);

        // Act
        var stats = turnoService.getEstatisticas();

        // Assert
        assertNotNull(stats);
        assertEquals(2L, stats.get("totalTurnos"));
        assertEquals(2L, stats.get("turnosAtivos"));
    }

    @Test
    @DisplayName("Deve retornar regimes disponiveis")
    void deveRetornarRegimesDisponiveis() {
        // Act
        RegimeTurno[] regimes = turnoService.getRegimesDisponiveis();

        // Assert
        assertNotNull(regimes);
        assertEquals(4, regimes.length); // REGIME_12X36, REGIME_24X72, ADMINISTRATIVO, PLANTAO
    }
}
