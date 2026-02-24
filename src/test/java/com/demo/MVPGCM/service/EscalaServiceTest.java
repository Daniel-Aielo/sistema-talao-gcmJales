package com.demo.MVPGCM.service;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.EscalaRepository;
import com.demo.MVPGCM.repository.EscalaItemRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do EscalaService")
class EscalaServiceTest {

    @Mock
    private EscalaRepository escalaRepository;

    @Mock
    private EscalaItemRepository itemRepository;

    @Mock
    private TurnoService turnoService;

    @Mock
    private GcmService gcmService;

    @InjectMocks
    private EscalaService escalaService;

    private Turno turno;
    private Escala escala;
    private Gcm gcm;
    private Usuario usuario;
    private EscalaItem item;

    @BeforeEach
    void setUp() {
        turno = new Turno();
        turno.setId(1L);
        turno.setNome("Alfa");
        turno.setRegime(RegimeTurno.REGIME_12X36);
        turno.setMinimoAgentes(2);
        turno.setAtivo(true);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Admin");
        usuario.setLogin("admin");
        usuario.setPerfil(Perfil.ADMIN);

        escala = new Escala();
        escala.setId(1L);
        escala.setMes(2);
        escala.setAno(2024);
        escala.setTurno(turno);
        escala.setStatus(StatusEscala.RASCUNHO);
        escala.setCriadoPor(usuario);
        escala.setDataCriacao(LocalDateTime.now());
        escala.setItens(new ArrayList<>());

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);

        item = new EscalaItem();
        item.setId(1L);
        item.setEscala(escala);
        item.setGcm(gcm);
        item.setData(LocalDate.of(2024, 2, 1));
        item.setTipo(TipoEscalaItem.SERVICO);
    }

    // ========== TESTES CRUD ESCALA ==========

    @Test
    @DisplayName("Deve listar todas as escalas")
    void deveListarTodasEscalas() {
        // Arrange
        List<Escala> escalas = Arrays.asList(escala);
        when(escalaRepository.findAllByOrderByAnoDescMesDescTurnoNomeAsc()).thenReturn(escalas);

        // Act
        List<Escala> resultado = escalaService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar escalas por ano")
    void deveListarPorAno() {
        // Arrange
        List<Escala> escalas = Arrays.asList(escala);
        when(escalaRepository.findByAnoOrderByMesDescTurnoNomeAsc(2024)).thenReturn(escalas);

        // Act
        List<Escala> resultado = escalaService.listarPorAno(2024);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(2024, resultado.get(0).getAno());
    }

    @Test
    @DisplayName("Deve listar escalas com filtros")
    void deveListarComFiltros() {
        // Arrange
        List<Escala> escalas = Arrays.asList(escala);
        when(escalaRepository.findComFiltros(2024, 2, 1L)).thenReturn(escalas);

        // Act
        List<Escala> resultado = escalaService.listarComFiltros(2024, 2, 1L);

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve buscar escala por ID")
    void deveBuscarPorId() {
        // Arrange
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));

        // Act
        Optional<Escala> resultado = escalaService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(2, resultado.get().getMes());
    }

    @Test
    @DisplayName("Deve criar nova escala")
    void deveCriarNovaEscala() {
        // Arrange
        when(turnoService.buscarPorId(1L)).thenReturn(Optional.of(turno));
        when(escalaRepository.existsByMesAndAnoAndTurno(2, 2024, turno)).thenReturn(false);
        when(escalaRepository.save(any(Escala.class))).thenAnswer(inv -> {
            Escala e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });

        // Act
        Escala resultado = escalaService.criar(2, 2024, 1L, usuario);

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.getMes());
        assertEquals(2024, resultado.getAno());
        assertEquals(StatusEscala.RASCUNHO, resultado.getStatus());
        assertEquals(usuario, resultado.getCriadoPor());
        verify(escalaRepository, times(1)).save(any(Escala.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar escala duplicada")
    void deveLancarExcecaoAoCriarEscalaDuplicada() {
        // Arrange
        when(turnoService.buscarPorId(1L)).thenReturn(Optional.of(turno));
        when(escalaRepository.existsByMesAndAnoAndTurno(2, 2024, turno)).thenReturn(true);

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            escalaService.criar(2, 2024, 1L, usuario)
        );
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar escala com turno inexistente")
    void deveLancarExcecaoQuandoTurnoNaoEncontrado() {
        // Arrange
        when(turnoService.buscarPorId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            escalaService.criar(2, 2024, 999L, usuario)
        );
    }

    // ========== TESTES PUBLICACAO ==========

    @Test
    @DisplayName("Deve publicar escala com sucesso")
    void devePublicarEscala() {
        // Arrange
        escala.getItens().add(item);
        escala.getItens().add(item); // 2 itens para atingir minimo

        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));
        when(itemRepository.countServicosNaData(eq(escala), any(LocalDate.class))).thenReturn(2L);
        when(escalaRepository.save(any(Escala.class))).thenReturn(escala);

        // Act
        Escala resultado = escalaService.publicar(1L, usuario);

        // Assert
        assertEquals(StatusEscala.PUBLICADA, resultado.getStatus());
        assertEquals(usuario, resultado.getPublicadoPor());
        assertNotNull(resultado.getDataPublicacao());
    }

    @Test
    @DisplayName("Deve lancar excecao ao publicar escala sem itens")
    void deveLancarExcecaoAoPublicarEscalaSemItens() {
        // Arrange - escala sem itens
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            escalaService.publicar(1L, usuario)
        );
    }

    @Test
    @DisplayName("Deve lancar excecao ao publicar escala ja publicada")
    void deveLancarExcecaoAoPublicarEscalaJaPublicada() {
        // Arrange
        escala.setStatus(StatusEscala.PUBLICADA);
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            escalaService.publicar(1L, usuario)
        );
    }

    @Test
    @DisplayName("Deve excluir escala em rascunho")
    void deveExcluirEscalaRascunho() {
        // Arrange
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));

        // Act
        escalaService.excluir(1L);

        // Assert
        verify(escalaRepository, times(1)).delete(escala);
    }

    @Test
    @DisplayName("Deve lancar excecao ao excluir escala publicada")
    void deveLancarExcecaoAoExcluirEscalaPublicada() {
        // Arrange
        escala.setStatus(StatusEscala.PUBLICADA);
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            escalaService.excluir(1L)
        );
    }

    // ========== TESTES ITENS ==========

    @Test
    @DisplayName("Deve adicionar item a escala")
    void deveAdicionarItem() {
        // Arrange
        LocalDate data = LocalDate.of(2024, 2, 15);
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
        when(itemRepository.findByEscalaAndGcmAndData(escala, gcm, data)).thenReturn(Optional.empty());
        when(itemRepository.save(any(EscalaItem.class))).thenAnswer(inv -> {
            EscalaItem i = inv.getArgument(0);
            i.setId(1L);
            return i;
        });

        // Act
        EscalaItem resultado = escalaService.adicionarItem(1L, 1L, data, TipoEscalaItem.SERVICO, "Obs", usuario);

        // Assert
        assertNotNull(resultado);
        assertEquals(gcm, resultado.getGcm());
        assertEquals(data, resultado.getData());
        assertEquals(TipoEscalaItem.SERVICO, resultado.getTipo());
    }

    @Test
    @DisplayName("Deve lancar excecao ao adicionar item duplicado")
    void deveLancarExcecaoAoAdicionarItemDuplicado() {
        // Arrange
        LocalDate data = LocalDate.of(2024, 2, 15);
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));
        when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
        when(itemRepository.findByEscalaAndGcmAndData(escala, gcm, data)).thenReturn(Optional.of(item));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            escalaService.adicionarItem(1L, 1L, data, TipoEscalaItem.SERVICO, null, usuario)
        );
    }

    @Test
    @DisplayName("Deve lancar excecao ao adicionar item em escala nao editavel")
    void deveLancarExcecaoAoAdicionarItemEmEscalaNaoEditavel() {
        // Arrange
        escala.setStatus(StatusEscala.PUBLICADA);
        LocalDate data = LocalDate.of(2024, 2, 15);
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            escalaService.adicionarItem(1L, 1L, data, TipoEscalaItem.SERVICO, null, usuario)
        );
    }

    @Test
    @DisplayName("Deve remover item da escala")
    void deveRemoverItem() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        // Act
        escalaService.removerItem(1L);

        // Assert
        verify(itemRepository, times(1)).delete(item);
    }

    @Test
    @DisplayName("Deve atualizar item da escala")
    void deveAtualizarItem() {
        // Arrange
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemRepository.save(any(EscalaItem.class))).thenReturn(item);

        // Act
        EscalaItem resultado = escalaService.atualizarItem(1L, TipoEscalaItem.FOLGA, "Nova obs");

        // Assert
        assertEquals(TipoEscalaItem.FOLGA, resultado.getTipo());
        assertEquals("Nova obs", resultado.getObservacao());
    }

    // ========== TESTES CALENDARIO ==========

    @Test
    @DisplayName("Deve retornar calendario mensal")
    void deveRetornarCalendarioMensal() {
        // Arrange
        List<EscalaItem> itens = Arrays.asList(item);
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));
        when(itemRepository.findByEscalaOrderByDataAscGcmNomeAsc(escala)).thenReturn(itens);

        // Act
        Map<LocalDate, List<EscalaItem>> calendario = escalaService.getCalendarioMensal(1L);

        // Assert
        assertNotNull(calendario);
        assertTrue(calendario.containsKey(LocalDate.of(2024, 2, 1)));
    }

    @Test
    @DisplayName("Deve retornar dias do mes")
    void deveRetornarDiasMes() {
        // Arrange
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));

        // Act
        List<LocalDate> dias = escalaService.getDiasMes(1L);

        // Assert
        assertNotNull(dias);
        assertEquals(29, dias.size()); // Fevereiro 2024 tem 29 dias (ano bissexto)
        assertEquals(LocalDate.of(2024, 2, 1), dias.get(0));
        assertEquals(LocalDate.of(2024, 2, 29), dias.get(28));
    }

    // ========== TESTES VALIDACAO E DEFICIT ==========

    @Test
    @DisplayName("Deve identificar dias com deficit")
    void deveIdentificarDiasComDeficit() {
        // Arrange
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));
        // Simula que todos os dias tem apenas 1 agente (minimo é 2)
        when(itemRepository.countServicosNaData(eq(escala), any(LocalDate.class))).thenReturn(1L);

        // Act
        List<LocalDate> diasDeficit = escalaService.getDiasComDeficit(1L);

        // Assert
        assertNotNull(diasDeficit);
        assertEquals(29, diasDeficit.size()); // Todos os dias tem deficit
    }

    @Test
    @DisplayName("Deve retornar cobertura por dia")
    void deveRetornarCoberturaPorDia() {
        // Arrange
        Object[] row1 = {LocalDate.of(2024, 2, 1), 3L};
        Object[] row2 = {LocalDate.of(2024, 2, 2), 2L};
        List<Object[]> contagens = Arrays.asList(row1, row2);

        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));
        when(itemRepository.countServicosPorDia(escala)).thenReturn(contagens);

        // Act
        Map<LocalDate, Long> cobertura = escalaService.getCoberturaPorDia(1L);

        // Assert
        assertNotNull(cobertura);
        assertEquals(2, cobertura.size());
        assertEquals(3L, cobertura.get(LocalDate.of(2024, 2, 1)));
        assertEquals(2L, cobertura.get(LocalDate.of(2024, 2, 2)));
    }

    // ========== TESTES ESTATISTICAS ==========

    @Test
    @DisplayName("Deve retornar estatisticas gerais")
    void deveRetornarEstatisticasGerais() {
        // Arrange
        when(escalaRepository.count()).thenReturn(10L);
        when(escalaRepository.countByStatus(StatusEscala.RASCUNHO)).thenReturn(3L);
        when(escalaRepository.countByStatus(StatusEscala.PUBLICADA)).thenReturn(7L);
        when(turnoService.contarAtivos()).thenReturn(2L);
        when(gcmService.contarDisponiveis()).thenReturn(20L);

        // Act
        Map<String, Object> stats = escalaService.getEstatisticas();

        // Assert
        assertNotNull(stats);
        assertEquals(10L, stats.get("totalEscalas"));
        assertEquals(3L, stats.get("escalasRascunho"));
        assertEquals(7L, stats.get("escalasPublicadas"));
        assertEquals(2L, stats.get("totalTurnos"));
        assertEquals(20L, stats.get("gcmsDisponiveis"));
    }

    @Test
    @DisplayName("Deve retornar estatisticas da escala")
    void deveRetornarEstatisticasEscala() {
        // Arrange
        escala.getItens().add(item);
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));
        when(itemRepository.countGcmsNaEscala(escala)).thenReturn(5L);
        when(itemRepository.countServicosNaData(eq(escala), any(LocalDate.class))).thenReturn(2L);

        // Act
        Map<String, Object> stats = escalaService.getEstatisticasEscala(1L);

        // Assert
        assertNotNull(stats);
        assertEquals(5L, stats.get("gcmsEscalados"));
    }

    // ========== TESTES SERVICOS POR GCM ==========

    @Test
    @DisplayName("Deve contar servicos por GCM")
    void deveContarServicosPorGcm() {
        // Arrange
        List<EscalaItem> itens = Arrays.asList(item);
        when(escalaRepository.findById(1L)).thenReturn(Optional.of(escala));
        when(itemRepository.findByEscalaAndTipo(escala, TipoEscalaItem.SERVICO)).thenReturn(itens);

        // Act
        Map<Gcm, Long> servicos = escalaService.getServicosPorGcm(1L);

        // Assert
        assertNotNull(servicos);
        assertEquals(1, servicos.size());
        assertEquals(1L, servicos.get(gcm));
    }

    // ========== TESTES AUXILIARES ==========

    @Test
    @DisplayName("Deve retornar meses corretamente")
    void deveRetornarMeses() {
        // Act
        Map<Integer, String> meses = escalaService.getMeses();

        // Assert
        assertNotNull(meses);
        assertEquals(12, meses.size());
        assertEquals("Janeiro", meses.get(1));
        assertEquals("Dezembro", meses.get(12));
    }

    @Test
    @DisplayName("Deve retornar anos disponiveis")
    void deveRetornarAnosDisponiveis() {
        // Act
        List<Integer> anos = escalaService.getAnosDisponiveis();

        // Assert
        assertNotNull(anos);
        assertEquals(3, anos.size()); // ano anterior, atual e proximo
    }

    @Test
    @DisplayName("Deve retornar tipos de item disponiveis")
    void deveRetornarTiposItem() {
        // Act
        TipoEscalaItem[] tipos = escalaService.getTiposItemDisponiveis();

        // Assert
        assertNotNull(tipos);
        assertTrue(tipos.length > 0);
    }
}
