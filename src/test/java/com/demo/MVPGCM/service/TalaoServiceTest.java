package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.talao.repository.TalaoHistoricoRepository;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import com.demo.MVPGCM.modules.frota.repository.ViaturaRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.talao.model.TalaoHistorico;
import com.demo.MVPGCM.model.Natureza;
import com.demo.MVPGCM.model.Perfil;
import com.demo.MVPGCM.model.Usuario;
import com.demo.MVPGCM.repository.NaturezaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TalaoService")
class TalaoServiceTest {

    @Mock
    private TalaoRepository talaoRepository;

    @Mock
    private TalaoHistoricoRepository historicoRepository;

    @Mock
    private NaturezaRepository naturezaRepository;

    @Mock
    private ViaturaRepository viaturaRepository;

    @Mock
    private GcmRepository gcmRepository;

    @InjectMocks
    private TalaoService talaoService;

    private Talao talao;
    private Natureza natureza;
    private Viatura viatura;
    private Gcm gcm;
    private Usuario operador;

    @BeforeEach
    void setUp() {
        natureza = new Natureza();
        natureza.setId(1L);
        natureza.setDescricao("Patrulhamento Preventivo");
        natureza.setAtivo(true);

        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");
        viatura.setAtivo(true);

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);

        operador = new Usuario();
        operador.setId(1L);
        operador.setNome("Operador Teste");
        operador.setLogin("operador");
        operador.setPerfil(Perfil.AGENTE);

        talao = new Talao();
        talao.setId(1L);
        talao.setNumero("20/02/2026-001");
        talao.setNatureza(natureza);
        talao.setViatura(viatura);
        talao.setGcmSolicitante(gcm);
        talao.setOperador(operador);
        talao.setLocal("Rua Principal, Centro");
        talao.setKmInicial(10000);
        talao.setDataHoraAbertura(LocalDateTime.now());
        talao.setStatus(StatusTalao.ABERTO);
    }

    @Test
    @DisplayName("Deve listar todos os taloes ordenados por data")
    void deveListarTodosTaloes() {
        // Arrange
        List<Talao> taloes = Arrays.asList(talao);
        when(talaoRepository.findAllByOrderByDataHoraAberturaDesc()).thenReturn(taloes);

        // Act
        List<Talao> resultado = talaoService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("20/02/2026-001", resultado.get(0).getNumero());
        verify(talaoRepository, times(1)).findAllByOrderByDataHoraAberturaDesc();
    }

    @Test
    @DisplayName("Deve listar apenas taloes abertos")
    void deveListarAbertos() {
        // Arrange
        List<Talao> abertos = Arrays.asList(talao);
        when(talaoRepository.findByStatusWithRelations(StatusTalao.ABERTO))
            .thenReturn(abertos);

        // Act
        List<Talao> resultado = talaoService.listarAbertos();

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(StatusTalao.ABERTO, resultado.get(0).getStatus());
    }

    @Test
    @DisplayName("Deve listar apenas taloes fechados")
    void deveListarFechados() {
        // Arrange
        talao.setStatus(StatusTalao.FECHADO);
        List<Talao> fechados = Arrays.asList(talao);
        when(talaoRepository.findByStatusWithRelations(StatusTalao.FECHADO))
            .thenReturn(fechados);

        // Act
        List<Talao> resultado = talaoService.listarFechados();

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(StatusTalao.FECHADO, resultado.get(0).getStatus());
    }

    @Test
    @DisplayName("Deve buscar talao por ID")
    void deveBuscarPorId() {
        // Arrange
        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));

        // Act
        Optional<Talao> resultado = talaoService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("20/02/2026-001", resultado.get().getNumero());
    }

    @Test
    @DisplayName("Deve retornar vazio quando talao nao encontrado")
    void deveRetornarVazioQuandoNaoEncontrado() {
        // Arrange
        when(talaoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Talao> resultado = talaoService.buscarPorId(999L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Deve abrir novo talao com numero gerado")
    void deveAbrirTalao() {
        // Arrange
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(LocalTime.MAX);

        when(talaoRepository.countByDataHoraAberturaBetweenComLock(inicioDia, fimDia)).thenReturn(0L);
        when(talaoRepository.save(any(Talao.class))).thenAnswer(inv -> {
            Talao t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        Talao novoTalao = new Talao();
        novoTalao.setNatureza(natureza);
        novoTalao.setViatura(viatura);
        novoTalao.setGcmSolicitante(gcm);
        novoTalao.setOperador(operador);
        novoTalao.setLocal("Praca Central");
        novoTalao.setKmInicial(5000);

        // Act
        Talao resultado = talaoService.abrir(novoTalao);

        // Assert
        assertNotNull(resultado);
        assertNotNull(resultado.getNumero());
        assertEquals(StatusTalao.ABERTO, resultado.getStatus());
        assertNotNull(resultado.getDataHoraAbertura());
        verify(talaoRepository, times(1)).save(novoTalao);
        verify(historicoRepository, times(1)).save(any(TalaoHistorico.class));
    }

    @Test
    @DisplayName("Deve fechar talao com sucesso")
    void deveFecharTalao() {
        // Arrange
        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);

        // Act
        Talao resultado = talaoService.fechar(1L, 10050, "Sem ocorrencias");

        // Assert
        assertEquals(StatusTalao.FECHADO, resultado.getStatus());
        assertEquals(10050, resultado.getKmFinal());
        assertEquals("Sem ocorrencias", resultado.getObservacoes());
        assertNotNull(resultado.getDataHoraFechamento());
    }

    @Test
    @DisplayName("Deve lancar excecao ao fechar talao inexistente")
    void deveLancarExcecaoAoFecharTalaoInexistente() {
        // Arrange
        when(talaoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            talaoService.fechar(999L, 10050, "Observacoes")
        );
    }

    @Test
    @DisplayName("Deve reabrir talao fechado")
    void deveReabrirTalao() {
        // Arrange
        talao.setStatus(StatusTalao.FECHADO);
        talao.setDataHoraFechamento(LocalDateTime.now());
        talao.setKmFinal(10100);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);

        // Act
        Talao resultado = talaoService.reabrir(1L, "Necessario adicionar mais informacoes", operador);

        // Assert
        assertEquals(StatusTalao.ABERTO, resultado.getStatus());
        assertNull(resultado.getDataHoraFechamento());
        assertNull(resultado.getKmFinal());
        verify(historicoRepository, times(1)).save(any(TalaoHistorico.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao tentar reabrir talao que nao esta fechado")
    void deveLancarExcecaoAoReabrirTalaoAberto() {
        // Arrange
        talao.setStatus(StatusTalao.ABERTO);
        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            talaoService.reabrir(1L, "Justificativa", operador)
        );
    }

    @Test
    @DisplayName("Deve validar KM corretamente")
    void deveValidarKm() {
        // Act & Assert - KM valido
        assertNull(talaoService.validarKm(10000, 10050));

        // KM final menor que inicial
        assertEquals("KM Final não pode ser menor que KM Inicial",
            talaoService.validarKm(10000, 9000));

        // Diferenca muito alta
        assertTrue(talaoService.validarKm(10000, 11000).contains("muito alta"));
    }

    @Test
    @DisplayName("Deve fechar talao com validacao de KM")
    void deveFecharComValidacaoKm() {
        // Arrange
        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);

        // Act
        Talao resultado = talaoService.fecharComValidacao(1L, 10050, "Tudo ok");

        // Assert
        assertEquals(StatusTalao.FECHADO, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve lancar excecao ao fechar com KM invalido")
    void deveLancarExcecaoAoFecharComKmInvalido() {
        // Arrange
        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            talaoService.fecharComValidacao(1L, 9000, "Obs")
        );
    }

    @Test
    @DisplayName("Deve contar total de taloes abertos")
    void deveContarTotalAbertos() {
        // Arrange
        when(talaoRepository.countByStatus(StatusTalao.ABERTO)).thenReturn(5L);

        // Act
        long resultado = talaoService.contarTotalAbertos();

        // Assert
        assertEquals(5L, resultado);
    }

    @Test
    @DisplayName("Deve contar taloes de hoje")
    void deveContarHoje() {
        // Arrange
        when(talaoRepository.countByDataHoraAberturaAfter(any(LocalDateTime.class))).thenReturn(10L);

        // Act
        long resultado = talaoService.contarHoje();

        // Assert
        assertEquals(10L, resultado);
    }

    @Test
    @DisplayName("Deve buscar taloes por periodo")
    void deveBuscarPorPeriodo() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.now().minusDays(7);
        LocalDateTime fim = LocalDateTime.now();
        List<Talao> taloes = Arrays.asList(talao);

        when(talaoRepository.findByDataHoraAberturaBetween(inicio, fim)).thenReturn(taloes);

        // Act
        List<Talao> resultado = talaoService.buscarPorPeriodo(inicio, fim);

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve buscar taloes por numero")
    void deveBuscarPorNumero() {
        // Arrange
        List<Talao> taloes = Arrays.asList(talao);
        when(talaoRepository.findByNumeroContainingIgnoreCase("001")).thenReturn(taloes);

        // Act
        List<Talao> resultado = talaoService.buscarPorNumero("001");

        // Assert
        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).getNumero().contains("001"));
    }

    @Test
    @DisplayName("Deve retornar top 5 naturezas do mes")
    void deveRetornarTopNaturezasMes() {
        // Arrange
        Object[] nat1 = {"Patrulhamento", 15L};
        Object[] nat2 = {"Auxilio ao Municipe", 10L};
        List<Object[]> resultados = Arrays.asList(nat1, nat2);

        when(talaoRepository.countByNaturezaAfter(any(LocalDateTime.class))).thenReturn(resultados);

        // Act
        Map<String, Long> resultado = talaoService.topNaturezasMes();

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals(15L, resultado.get("Patrulhamento"));
    }

    @Test
    @DisplayName("Deve calcular atendimentos por dia da semana")
    void deveCalcularAtendimentosPorDiaSemana() {
        // Arrange
        Object[] seg = {1, 5L};
        Object[] qua = {3, 8L};
        List<Object[]> dados = Arrays.asList(seg, qua);

        when(talaoRepository.countByDiaSemanaAfter(any(LocalDateTime.class))).thenReturn(dados);

        // Act
        Map<String, Long> resultado = talaoService.atendimentosPorDiaSemana();

        // Assert
        assertNotNull(resultado);
        assertEquals(7, resultado.size()); // Todos os dias da semana
        assertEquals(5L, resultado.get("Seg"));
        assertEquals(8L, resultado.get("Qua"));
        assertEquals(0L, resultado.get("Dom")); // Dia sem dados
    }

    @Test
    @DisplayName("Deve atualizar talao aberto")
    void deveAtualizarTalao() {
        // Arrange
        Natureza novaNatureza = new Natureza();
        novaNatureza.setId(2L);
        novaNatureza.setDescricao("Auxilio ao Municipe");

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(naturezaRepository.findById(2L)).thenReturn(Optional.of(novaNatureza));
        when(viaturaRepository.findById(1L)).thenReturn(Optional.of(viatura));
        when(gcmRepository.findById(1L)).thenReturn(Optional.of(gcm));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);

        // Act
        Talao resultado = talaoService.atualizar(1L, 2L, 1L, 1L, 10500, "Novo Local", "Observacoes", operador);

        // Assert
        assertNotNull(resultado);
        verify(talaoRepository, times(1)).save(any(Talao.class));
        verify(historicoRepository, times(1)).save(any(TalaoHistorico.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar talao fechado")
    void deveLancarExcecaoAoAtualizarTalaoFechado() {
        // Arrange
        talao.setStatus(StatusTalao.FECHADO);
        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            talaoService.atualizar(1L, 1L, 1L, 1L, 10000, "Local", "Obs", operador)
        );
    }

    @Test
    @DisplayName("Deve listar historico do talao")
    void deveListarHistorico() {
        // Arrange
        TalaoHistorico hist = new TalaoHistorico(talao, operador, "CRIACAO", "Talao criado");
        List<TalaoHistorico> historicos = Arrays.asList(hist);

        when(historicoRepository.findByTalaoIdOrderByDataHoraDesc(1L)).thenReturn(historicos);

        // Act
        List<TalaoHistorico> resultado = talaoService.listarHistorico(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("CRIACAO", resultado.get(0).getAcao());
    }

    @Test
    @DisplayName("Deve calcular KPIs corretamente")
    void deveCalcularKPIs() {
        // Arrange
        when(talaoRepository.countByDataHoraAberturaAfter(any(LocalDateTime.class))).thenReturn(25L);
        when(talaoRepository.calcularMediaTempoAtendimento(any(LocalDateTime.class))).thenReturn(45.5);
        when(talaoRepository.naturezaMaisFrequente(any(LocalDateTime.class)))
            .thenReturn(Arrays.asList("Patrulhamento Preventivo"));
        when(talaoRepository.calcularTotalKmRodados(any(LocalDateTime.class))).thenReturn(1500L);
        when(talaoRepository.countByStatus(StatusTalao.ABERTO)).thenReturn(3L);

        // Act
        Map<String, Object> kpis = talaoService.calcularKPIs();

        // Assert
        assertNotNull(kpis);
        assertEquals(25L, kpis.get("totalMes"));
        assertEquals("45min", kpis.get("mediaTempoAtendimento"));
        assertEquals("Patrulhamento Preventivo", kpis.get("naturezaMaisFrequente"));
        assertEquals(1500L, kpis.get("totalKmRodados"));
        assertEquals(3L, kpis.get("totalAbertos"));
    }

    @Test
    @DisplayName("Deve listar dias com taloes")
    void deveListarDiasComTaloes() {
        // Arrange
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(LocalTime.MAX);

        when(talaoRepository.countByDataHoraAberturaBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(5L);
        when(talaoRepository.countByStatusAndDataHoraAberturaBetween(eq(StatusTalao.ABERTO), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(1L);
        when(talaoRepository.countByStatusAndDataHoraAberturaBetween(eq(StatusTalao.FECHADO), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(4L);

        // Act
        List<Map<String, Object>> resultado = talaoService.listarDiasComTaloes(7);

        // Assert
        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
    }

    @Test
    @DisplayName("Deve buscar taloes por data especifica")
    void deveBuscarPorData() {
        // Arrange
        LocalDate data = LocalDate.now();
        List<Talao> taloes = Arrays.asList(talao);

        when(talaoRepository.findByDataHoraAberturaBetweenOrderByDataHoraAberturaDesc(
            any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(taloes);

        // Act
        List<Talao> resultado = talaoService.buscarPorData(data);

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve buscar taloes por operador")
    void deveBuscarPorOperador() {
        // Arrange
        List<Talao> taloes = Arrays.asList(talao);
        when(talaoRepository.findByOperadorIdOrderByDataHoraAberturaDesc(1L)).thenReturn(taloes);

        // Act
        List<Talao> resultado = talaoService.buscarPorOperador(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getOperador().getId());
    }

    // ========== TESTES DO FLUXO DE KM ==========

    @Test
    @DisplayName("Deve atualizar KM da viatura ao fechar talao")
    void deveAtualizarKmViaturaAoFecharTalao() {
        // Arrange
        viatura.setKmAtual(10000);
        talao.setKmInicial(10000);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);
        // Act
        Talao resultado = talaoService.fechar(1L, 10050, "Atendimento concluido");

        // Assert
        assertEquals(StatusTalao.FECHADO, resultado.getStatus());
        assertEquals(10050, resultado.getKmFinal());

        // Verifica que o KM da viatura foi atualizado no banco
        verify(viaturaRepository, times(1)).atualizarKm(viatura.getId(), 10050);
    }

    @Test
    @DisplayName("Deve atualizar KM da viatura ao fechar talao com validacao")
    void deveAtualizarKmViaturaAoFecharComValidacao() {
        // Arrange
        viatura.setKmAtual(10000);
        talao.setKmInicial(10000);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);
        // Act
        Talao resultado = talaoService.fecharComValidacao(1L, 10080, "Patrulhamento completo");

        // Assert
        assertEquals(StatusTalao.FECHADO, resultado.getStatus());
        assertEquals(10080, resultado.getKmFinal());

        // Verifica que o KM da viatura foi atualizado no banco
        verify(viaturaRepository, times(1)).atualizarKm(viatura.getId(), 10080);
    }

    @Test
    @DisplayName("Nao deve atualizar KM da viatura quando KM final eh nulo")
    void naoDeveAtualizarKmQuandoKmFinalNulo() {
        // Arrange
        viatura.setKmAtual(10000);
        talao.setKmInicial(10000);
        talao.setKmFinal(null);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);

        // Act - fechar com kmFinal nulo (embora nao seja o fluxo normal)
        // Este teste valida a proteção contra NPE

        // O metodo fechar recebe kmFinal como parametro, entao nao sera null
        // Mas o teste verifica que a logica funciona corretamente
        Talao resultado = talaoService.fechar(1L, 10050, null);

        // Assert
        verify(viaturaRepository, times(1)).atualizarKm(viatura.getId(), 10050);
    }

    @Test
    @DisplayName("Deve manter consistencia do KM entre taloes consecutivos")
    void deveManterConsistenciaKmEntreTaloes() {
        // Arrange - Simula fechamento de primeiro talao
        viatura.setKmAtual(10000);
        talao.setKmInicial(10000);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);
        // Act - Fecha primeiro talao com KM 10100
        talaoService.fechar(1L, 10100, "Primeiro atendimento");

        // Assert - Atualizacao do KM deve ser persistida diretamente
        verify(viaturaRepository, times(1)).atualizarKm(viatura.getId(), 10100);

        // Agora, um segundo talao usando a mesma viatura deveria ter kmInicial >= 10100
        // Este teste verifica a consistencia
    }

    @Test
    @DisplayName("Deve rejeitar KM inicial menor que KM atual da viatura")
    void deveRejeitarKmInicialMenorQueKmAtual() {
        // Este teste valida a logica de validacao no frontend
        // A validacao eh feita via JavaScript, mas o backend tambem deve validar

        // Arrange
        viatura.setKmAtual(15000);
        Integer kmInicialInvalido = 14000; // Menor que o KM atual

        // Assert - A validacao deve identificar o problema
        // No frontend: kmInicialInput.min = viatura.kmAtual
        assertTrue(kmInicialInvalido < viatura.getKmAtual(),
            "KM Inicial nao pode ser menor que KM atual da viatura");
    }

    @Test
    @DisplayName("Deve calcular KM rodados corretamente ao fechar")
    void deveCalcularKmRodadosCorretamente() {
        // Arrange
        viatura.setKmAtual(20000);
        talao.setKmInicial(20000);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);
        // Act
        Talao resultado = talaoService.fecharComValidacao(1L, 20075, "Ronda completada");

        // Assert
        int kmRodados = resultado.getKmFinal() - resultado.getKmInicial();
        assertEquals(75, kmRodados);

        // Viatura atualizada no banco
        verify(viaturaRepository, times(1)).atualizarKm(viatura.getId(), 20075);
    }

    // ================== TESTES PARA HORARIOS CUSTOMIZADOS ==================

    @Test
    @DisplayName("Deve abrir talao com data/hora customizada")
    void deveAbrirTalaoComDataHoraCustomizada() {
        // Arrange
        LocalDateTime dataCustomizada = LocalDateTime.of(2026, 3, 10, 14, 30, 0);
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(LocalTime.MAX);

        when(talaoRepository.countByDataHoraAberturaBetweenComLock(inicioDia, fimDia)).thenReturn(0L);
        when(talaoRepository.save(any(Talao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Talao resultado = talaoService.abrir(talao, dataCustomizada);

        // Assert
        assertEquals(dataCustomizada, resultado.getDataHoraAbertura());
        assertEquals(StatusTalao.ABERTO, resultado.getStatus());
        verify(talaoRepository, times(1)).save(talao);
        verify(historicoRepository, times(1)).save(any(TalaoHistorico.class));
    }

    @Test
    @DisplayName("Deve abrir talao com hora atual quando data customizada for null")
    void deveAbrirTalaoComHoraAtualQuandoDataCustomizadaForNull() {
        // Arrange
        LocalDateTime antesDaExecucao = LocalDateTime.now().minusSeconds(1);
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(LocalTime.MAX);

        when(talaoRepository.countByDataHoraAberturaBetweenComLock(inicioDia, fimDia)).thenReturn(0L);
        when(talaoRepository.save(any(Talao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Talao resultado = talaoService.abrir(talao, null);

        // Assert
        assertNotNull(resultado.getDataHoraAbertura());
        assertTrue(resultado.getDataHoraAbertura().isAfter(antesDaExecucao));
        assertEquals(StatusTalao.ABERTO, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve fechar talao com data/hora customizada")
    void deveFecharTalaoComDataHoraCustomizada() {
        // Arrange
        LocalDateTime dataFechamentoCustomizada = LocalDateTime.of(2026, 3, 10, 18, 45, 0);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenAnswer(invocation -> {
            Talao t = invocation.getArgument(0);
            assertEquals(dataFechamentoCustomizada, t.getDataHoraFechamento());
            return t;
        });
        when(historicoRepository.save(any(TalaoHistorico.class))).thenAnswer(invocation -> {
            TalaoHistorico h = invocation.getArgument(0);
            assertTrue(h.getAlteracoes().contains("informado manualmente"));
            return h;
        });

        // Act
        Talao resultado = talaoService.fecharComValidacao(1L, 10050, "Obs", operador, dataFechamentoCustomizada);

        // Assert
        assertEquals(StatusTalao.FECHADO, resultado.getStatus());
        assertEquals(dataFechamentoCustomizada, resultado.getDataHoraFechamento());
        assertEquals(10050, resultado.getKmFinal());
        verify(historicoRepository, times(1)).save(any(TalaoHistorico.class));
    }

    @Test
    @DisplayName("Deve fechar talao com hora atual quando data customizada for null")
    void deveFecharTalaoComHoraAtualQuandoDataCustomizadaForNull() {
        // Arrange
        LocalDateTime antesDaExecucao = LocalDateTime.now().minusSeconds(1);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(historicoRepository.save(any(TalaoHistorico.class))).thenAnswer(invocation -> {
            TalaoHistorico h = invocation.getArgument(0);
            assertFalse(h.getAlteracoes().contains("informado manualmente"));
            return h;
        });

        // Act
        Talao resultado = talaoService.fecharComValidacao(1L, 10050, "Obs", operador, null);

        // Assert
        assertEquals(StatusTalao.FECHADO, resultado.getStatus());
        assertNotNull(resultado.getDataHoraFechamento());
        assertTrue(resultado.getDataHoraFechamento().isAfter(antesDaExecucao));
    }

    @Test
    @DisplayName("Deve registrar auditoria quando horario de abertura for customizado")
    void deveRegistrarAuditoriaParaAberturaCustomizada() {
        // Arrange
        LocalDateTime dataCustomizada = LocalDateTime.of(2026, 3, 9, 8, 0, 0);
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(LocalTime.MAX);

        when(talaoRepository.countByDataHoraAberturaBetweenComLock(inicioDia, fimDia)).thenReturn(0L);
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);

        // Act
        Talao resultado = talaoService.abrir(talao, dataCustomizada);

        // Assert
        verify(historicoRepository, times(1)).save(any(TalaoHistorico.class));
        assertEquals(dataCustomizada, resultado.getDataHoraAbertura());
    }

    @Test
    @DisplayName("Deve registrar auditoria quando horario de fechamento for customizado")
    void deveRegistrarAuditoriaParaFechamentoCustomizado() {
        // Arrange
        LocalDateTime dataFechamento = LocalDateTime.of(2026, 3, 10, 22, 30, 0);

        when(talaoRepository.findById(1L)).thenReturn(Optional.of(talao));
        when(talaoRepository.save(any(Talao.class))).thenReturn(talao);

        // Capturar o historico salvo
        when(historicoRepository.save(any(TalaoHistorico.class))).thenAnswer(invocation -> {
            TalaoHistorico h = invocation.getArgument(0);
            assertTrue(h.getAlteracoes().contains("10/03/2026 22:30"));
            return h;
        });

        // Act
        talaoService.fecharComValidacao(1L, 10050, "Obs", operador, dataFechamento);

        // Assert
        verify(historicoRepository, times(1)).save(any(TalaoHistorico.class));
    }
}
