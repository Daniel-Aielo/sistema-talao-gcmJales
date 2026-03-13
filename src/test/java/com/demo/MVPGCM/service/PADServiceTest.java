package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.corregedoria.model.StatusSindicancia;
import com.demo.MVPGCM.modules.corregedoria.model.StatusPAD;
import com.demo.MVPGCM.modules.corregedoria.model.StatusDenuncia;
import com.demo.MVPGCM.modules.corregedoria.repository.PADAnexoRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.DepoimentoRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.corregedoria.service.PADService;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.repository.PADRepository;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.Depoimento;
import com.demo.MVPGCM.modules.corregedoria.model.PADAnexo;
import com.demo.MVPGCM.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do PADService")
class PADServiceTest {

    @Mock
    private PADRepository padRepository;

    @Mock
    private PADAnexoRepository anexoRepository;

    @Mock
    private DepoimentoRepository depoimentoRepository;

    @Mock
    private SindicanciaRepository sindicanciaRepository;

    @Mock
    private DenunciaRepository denunciaRepository;

    @Mock
    private GcmRepository gcmRepository;

    @Mock
    private AuditoriaCorregedoriaService auditoriaService;

    @InjectMocks
    private PADService padService;

    private PAD pad;
    private Gcm gcmAcusado;
    private Gcm gcmRelator;
    private Sindicancia sindicancia;
    private Denuncia denuncia;

    @BeforeEach
    void setUp() {
        gcmAcusado = new Gcm();
        gcmAcusado.setId(1L);
        gcmAcusado.setMatricula("001");
        gcmAcusado.setNome("Silva");
        gcmAcusado.setAtivo(true);

        gcmRelator = new Gcm();
        gcmRelator.setId(2L);
        gcmRelator.setMatricula("002");
        gcmRelator.setNome("Santos");
        gcmRelator.setAtivo(true);

        denuncia = new Denuncia();
        denuncia.setId(1L);
        denuncia.setProtocolo("DEN-20260223-001");
        denuncia.setGcmDenunciado(gcmAcusado);
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);

        sindicancia = new Sindicancia();
        sindicancia.setId(1L);
        sindicancia.setNumero("SIN-2026-001");
        sindicancia.setGcmSindicado(gcmAcusado);
        sindicancia.setGcmSindicante(gcmRelator);
        sindicancia.setFatos("Fatos da sindicancia com mais de vinte caracteres");
        sindicancia.setStatus(StatusSindicancia.EM_ANDAMENTO);
        sindicancia.setDenuncia(denuncia);

        pad = new PAD();
        pad.setId(1L);
        pad.setNumero("PAD-2026-001");
        pad.setGcmAcusado(gcmAcusado);
        pad.setGcmRelator(gcmRelator);
        pad.setDataInstauracao(LocalDate.now());
        pad.setPrazo(LocalDate.now().plusDays(60));
        pad.setFatos("Descricao dos fatos com mais de vinte caracteres para validacao do teste");
        pad.setStatus(StatusPAD.INSTAURADO);
        pad.setProrrogado(false);
    }

    // ========== TESTES DE LISTAGEM ==========

    @Test
    @DisplayName("Deve listar todos os PADs")
    void deveListarTodos() {
        // Arrange
        List<PAD> pads = Arrays.asList(pad);
        when(padRepository.findAllWithRelations()).thenReturn(pads);

        // Act
        List<PAD> resultado = padService.listarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("PAD-2026-001", resultado.get(0).getNumero());
        verify(padRepository, times(1)).findAllWithRelations();
    }

    @Test
    @DisplayName("Deve listar PADs por status")
    void deveListarPorStatus() {
        // Arrange
        pad.setStatus(StatusPAD.EM_INSTRUCAO);
        List<PAD> pads = Arrays.asList(pad);
        when(padRepository.findByStatusWithRelations(StatusPAD.EM_INSTRUCAO))
            .thenReturn(pads);

        // Act
        List<PAD> resultado = padService.listarPorStatus(StatusPAD.EM_INSTRUCAO);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(StatusPAD.EM_INSTRUCAO, resultado.get(0).getStatus());
    }

    @Test
    @DisplayName("Deve listar PADs em andamento")
    void deveListarEmAndamento() {
        // Arrange
        pad.setStatus(StatusPAD.EM_INSTRUCAO);
        List<PAD> emAndamento = Arrays.asList(pad);
        when(padRepository.findByStatusWithRelations(StatusPAD.EM_INSTRUCAO))
            .thenReturn(emAndamento);

        // Act
        List<PAD> resultado = padService.listarEmAndamento();

        // Assert
        assertEquals(1, resultado.size());
    }

    // ========== TESTES DE BUSCA ==========

    @Test
    @DisplayName("Deve buscar PAD por ID")
    void deveBuscarPorId() {
        // Arrange
        when(padRepository.findByIdWithRelations(1L)).thenReturn(Optional.of(pad));

        // Act
        Optional<PAD> resultado = padService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("PAD-2026-001", resultado.get().getNumero());
    }

    @Test
    @DisplayName("Deve retornar vazio quando PAD nao encontrado")
    void deveRetornarVazioQuandoNaoEncontrado() {
        // Arrange
        when(padRepository.findByIdWithRelations(999L)).thenReturn(Optional.empty());

        // Act
        Optional<PAD> resultado = padService.buscarPorId(999L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Deve buscar PAD por numero")
    void deveBuscarPorNumero() {
        // Arrange
        when(padRepository.findByNumero("PAD-2026-001"))
            .thenReturn(Optional.of(pad));

        // Act
        Optional<PAD> resultado = padService.buscarPorNumero("PAD-2026-001");

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getId());
    }

    @Test
    @DisplayName("Deve buscar PADs por GCM acusado")
    void deveBuscarPorGcmAcusado() {
        // Arrange
        List<PAD> pads = Arrays.asList(pad);
        when(padRepository.findByGcmAcusadoIdOrderByDataInstauracaoDesc(1L))
            .thenReturn(pads);

        // Act
        List<PAD> resultado = padService.buscarPorGcmAcusado(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getGcmAcusado().getId());
    }

    @Test
    @DisplayName("Deve buscar PADs por GCM relator")
    void deveBuscarPorGcmRelator() {
        // Arrange
        List<PAD> pads = Arrays.asList(pad);
        when(padRepository.findByGcmRelatorIdOrderByDataInstauracaoDesc(2L))
            .thenReturn(pads);

        // Act
        List<PAD> resultado = padService.buscarPorGcmRelator(2L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(2L, resultado.get(0).getGcmRelator().getId());
    }

    // ========== TESTES DE OPERACOES ==========

    @Test
    @DisplayName("Deve instaurar novo PAD")
    void deveInstaurarPAD() {
        // Arrange
        int ano = LocalDate.now().getYear();
        when(padRepository.countByAno(ano)).thenReturn(0L);
        when(padRepository.save(any(PAD.class))).thenAnswer(inv -> {
            PAD p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        PAD novoPad = new PAD();
        novoPad.setGcmAcusado(gcmAcusado);
        novoPad.setGcmRelator(gcmRelator);
        novoPad.setFatos("Fatos do PAD com mais de vinte caracteres para validacao");

        // Act
        PAD resultado = padService.instaurar(novoPad);

        // Assert
        assertNotNull(resultado);
        assertNotNull(resultado.getNumero());
        assertTrue(resultado.getNumero().startsWith("PAD-"));
        assertEquals(StatusPAD.INSTAURADO, resultado.getStatus());
        assertNotNull(resultado.getDataInstauracao());
        assertNotNull(resultado.getPrazo());
        assertFalse(resultado.getProrrogado());
        verify(padRepository, times(1)).save(novoPad);
    }

    @Test
    @DisplayName("Deve instaurar PAD a partir de sindicancia")
    void deveInstaurarDeSindicancia() {
        // Arrange
        int ano = LocalDate.now().getYear();
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));
        when(gcmRepository.findById(2L)).thenReturn(Optional.of(gcmRelator));
        when(padRepository.countByAno(ano)).thenReturn(0L);
        when(padRepository.save(any(PAD.class))).thenAnswer(inv -> {
            PAD p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(sindicanciaRepository.save(any(Sindicancia.class))).thenReturn(sindicancia);
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        // Act
        PAD resultado = padService.instaurarDeSindicancia(1L, 2L, null);

        // Assert
        assertNotNull(resultado);
        assertEquals(gcmAcusado, resultado.getGcmAcusado());
        assertEquals(gcmRelator, resultado.getGcmRelator());
        assertEquals(sindicancia, resultado.getSindicancia());
        verify(sindicanciaRepository, times(1)).save(any(Sindicancia.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao instaurar de sindicancia inexistente")
    void deveLancarExcecaoAoInstaurarDeSindicanciaInexistente() {
        // Arrange
        when(sindicanciaRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            padService.instaurarDeSindicancia(999L, 2L, null)
        );
    }

    @Test
    @DisplayName("Deve atualizar PAD existente")
    void deveAtualizarPAD() {
        // Arrange
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        PAD padAtualizado = new PAD();
        padAtualizado.setId(1L);
        padAtualizado.setFatos("Fatos atualizados com mais de vinte caracteres");
        padAtualizado.setTransgressao("Art. 123 do Estatuto");
        padAtualizado.setMembrosComissao("Membro 1, Membro 2");

        // Act
        PAD resultado = padService.atualizar(padAtualizado);

        // Assert
        assertNotNull(resultado);
        verify(padRepository, times(1)).save(any(PAD.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar PAD finalizado")
    void deveLancarExcecaoAoAtualizarFinalizado() {
        // Arrange
        pad.setStatus(StatusPAD.ARQUIVADO);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));

        PAD padAtualizado = new PAD();
        padAtualizado.setId(1L);

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            padService.atualizar(padAtualizado)
        );
    }

    @Test
    @DisplayName("Deve iniciar instrucao do PAD")
    void deveIniciarInstrucao() {
        // Arrange
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        PAD resultado = padService.iniciarInstrucao(1L);

        // Assert
        assertEquals(StatusPAD.EM_INSTRUCAO, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve lancar excecao ao iniciar instrucao de PAD ja em instrucao")
    void deveLancarExcecaoAoIniciarInstrucaoJaEmInstrucao() {
        // Arrange
        pad.setStatus(StatusPAD.EM_INSTRUCAO);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            padService.iniciarInstrucao(1L)
        );
    }

    @Test
    @DisplayName("Deve indiciar acusado")
    void deveIndiciarAcusado() {
        // Arrange
        pad.setStatus(StatusPAD.EM_INSTRUCAO);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        PAD resultado = padService.indiciar(1L, "Art. 123 - Falta grave");

        // Assert
        assertEquals(StatusPAD.INDICIADO, resultado.getStatus());
        assertEquals("Art. 123 - Falta grave", resultado.getTransgressao());
        assertNotNull(resultado.getDataIndiciamento());
        assertNotNull(resultado.getPrazoDefesa());
    }

    @Test
    @DisplayName("Deve lancar excecao ao indiciar PAD que nao pode ser indiciado")
    void deveLancarExcecaoAoIndiciarPADNaoPodeIndiciar() {
        // Arrange
        pad.setStatus(StatusPAD.INSTAURADO); // Precisa estar EM_INSTRUCAO
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            padService.indiciar(1L, "Transgressao")
        );
    }

    @Test
    @DisplayName("Deve registrar defesa do acusado")
    void deveRegistrarDefesa() {
        // Arrange
        pad.setStatus(StatusPAD.INDICIADO);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        PAD resultado = padService.registrarDefesa(1L, "Defesa escrita do acusado");

        // Assert
        assertEquals(StatusPAD.EM_DEFESA, resultado.getStatus());
        assertEquals("Defesa escrita do acusado", resultado.getDefesaEscrita());
        assertNotNull(resultado.getDataDefesa());
    }

    @Test
    @DisplayName("Deve enviar PAD para julgamento")
    void deveEnviarParaJulgamento() {
        // Arrange
        pad.setStatus(StatusPAD.EM_DEFESA);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        PAD resultado = padService.enviarParaJulgamento(1L, "Relatorio final da comissao");

        // Assert
        assertEquals(StatusPAD.EM_JULGAMENTO, resultado.getStatus());
        assertEquals("Relatorio final da comissao", resultado.getRelatorioFinal());
    }

    @Test
    @DisplayName("Deve prorrogar PAD")
    void deveProrrogarPAD() {
        // Arrange
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        PAD resultado = padService.prorrogar(1L, "Necessidade de mais provas");

        // Assert
        assertTrue(resultado.getProrrogado());
        assertNotNull(resultado.getDataProrrogacao());
        assertEquals("Necessidade de mais provas", resultado.getMotivoProrrogacao());
    }

    @Test
    @DisplayName("Deve lancar excecao ao prorrogar PAD ja prorrogado")
    void deveLancarExcecaoAoProrrogarJaProrrogado() {
        // Arrange
        pad.setProrrogado(true);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            padService.prorrogar(1L, "Motivo")
        );
    }

    @Test
    @DisplayName("Deve julgar PAD")
    void deveJulgarPAD() {
        // Arrange
        pad.setStatus(StatusPAD.EM_JULGAMENTO);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        PAD resultado = padService.julgar(
            1L,
            "Fundamentacao do julgamento",
            "Condenado a advertencia",
            StatusPAD.CONDENADO
        );

        // Assert
        assertEquals(StatusPAD.CONDENADO, resultado.getStatus());
        assertEquals("Fundamentacao do julgamento", resultado.getFundamentacao());
        assertEquals("Condenado a advertencia", resultado.getDecisao());
        assertNotNull(resultado.getDataJulgamento());
        assertNotNull(resultado.getDataConclusao());
    }

    @Test
    @DisplayName("Deve absolver acusado")
    void deveAbsolverAcusado() {
        // Arrange
        pad.setStatus(StatusPAD.EM_JULGAMENTO);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        PAD resultado = padService.absolver(1L, "Insuficiencia de provas");

        // Assert
        assertEquals(StatusPAD.ABSOLVIDO, resultado.getStatus());
        assertEquals("Absolvido", resultado.getDecisao());
    }

    @Test
    @DisplayName("Deve arquivar PAD")
    void deveArquivarPAD() {
        // Arrange
        pad.setStatus(StatusPAD.EM_JULGAMENTO);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        when(padRepository.save(any(PAD.class))).thenReturn(pad);

        // Act
        PAD resultado = padService.arquivar(1L, "Prescricao");

        // Assert
        assertEquals(StatusPAD.ARQUIVADO, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve excluir PAD")
    void deveExcluirPAD() {
        // Arrange
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));
        doNothing().when(depoimentoRepository).deleteByPadId(1L);
        doNothing().when(anexoRepository).deleteByPadId(1L);
        doNothing().when(padRepository).delete(pad);

        // Act
        padService.excluir(1L);

        // Assert
        verify(depoimentoRepository, times(1)).deleteByPadId(1L);
        verify(anexoRepository, times(1)).deleteByPadId(1L);
        verify(padRepository, times(1)).delete(pad);
    }

    @Test
    @DisplayName("Deve lancar excecao ao excluir PAD finalizado")
    void deveLancarExcecaoAoExcluirFinalizado() {
        // Arrange
        pad.setStatus(StatusPAD.ARQUIVADO);
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            padService.excluir(1L)
        );
    }

    // ========== TESTES DE DEPOIMENTOS ==========

    @Test
    @DisplayName("Deve adicionar depoimento ao PAD")
    void deveAdicionarDepoimento() {
        // Arrange
        when(padRepository.findById(1L)).thenReturn(Optional.of(pad));

        Depoimento depoimento = new Depoimento();
        depoimento.setConteudo("Conteudo do depoimento");

        when(depoimentoRepository.save(any(Depoimento.class))).thenAnswer(inv -> {
            Depoimento d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        // Act
        Depoimento resultado = padService.adicionarDepoimento(1L, depoimento);

        // Assert
        assertNotNull(resultado);
        assertEquals(pad, resultado.getPad());
        verify(depoimentoRepository, times(1)).save(depoimento);
    }

    @Test
    @DisplayName("Deve listar depoimentos do PAD")
    void deveListarDepoimentos() {
        // Arrange
        Depoimento depoimento = new Depoimento();
        depoimento.setId(1L);
        depoimento.setConteudo("Conteudo do depoimento");
        List<Depoimento> depoimentos = Arrays.asList(depoimento);

        when(depoimentoRepository.findByPadWithRelations(1L)).thenReturn(depoimentos);

        // Act
        List<Depoimento> resultado = padService.listarDepoimentos(1L);

        // Assert
        assertEquals(1, resultado.size());
    }

    // ========== TESTES DE ANEXOS ==========

    @Test
    @DisplayName("Deve listar anexos do PAD")
    void deveListarAnexos() {
        // Arrange
        PADAnexo anexo = new PADAnexo();
        anexo.setId(1L);
        anexo.setNomeArquivo("documento.pdf");
        List<PADAnexo> anexos = Arrays.asList(anexo);

        when(anexoRepository.findByPadIdOrderByCreatedAtDesc(1L)).thenReturn(anexos);

        // Act
        List<PADAnexo> resultado = padService.listarAnexos(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("documento.pdf", resultado.get(0).getNomeArquivo());
    }

    @Test
    @DisplayName("Deve buscar anexo por ID")
    void deveBuscarAnexo() {
        // Arrange
        PADAnexo anexo = new PADAnexo();
        anexo.setId(1L);
        anexo.setNomeArquivo("documento.pdf");

        when(anexoRepository.findById(1L)).thenReturn(Optional.of(anexo));

        // Act
        Optional<PADAnexo> resultado = padService.buscarAnexo(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("documento.pdf", resultado.get().getNomeArquivo());
    }

    // ========== TESTES DE ESTATISTICAS ==========

    @Test
    @DisplayName("Deve contar PADs por status")
    void deveContarPorStatus() {
        // Arrange
        when(padRepository.countByStatus(StatusPAD.EM_INSTRUCAO)).thenReturn(5L);

        // Act
        long resultado = padService.contarPorStatus(StatusPAD.EM_INSTRUCAO);

        // Assert
        assertEquals(5L, resultado);
    }

    @Test
    @DisplayName("Deve contar PADs em andamento")
    void deveContarEmAndamento() {
        // Arrange
        when(padRepository.countEmAndamento()).thenReturn(3L);

        // Act
        long resultado = padService.contarEmAndamento();

        // Assert
        assertEquals(3L, resultado);
    }

    @Test
    @DisplayName("Deve contar total de PADs")
    void deveContarTotal() {
        // Arrange
        when(padRepository.count()).thenReturn(10L);

        // Act
        long resultado = padService.contarTotal();

        // Assert
        assertEquals(10L, resultado);
    }

    @Test
    @DisplayName("Deve calcular taxa de condenacao")
    void deveCalcularTaxaCondenacao() {
        // Arrange
        LocalDate inicio = LocalDate.now().minusMonths(6);
        when(padRepository.countCondenados(inicio)).thenReturn(7L);
        when(padRepository.countFinalizados(inicio)).thenReturn(10L);

        // Act
        double resultado = padService.taxaCondenacao(inicio);

        // Assert
        assertEquals(70.0, resultado, 0.01);
    }

    @Test
    @DisplayName("Deve retornar zero quando nao ha finalizados")
    void deveRetornarZeroQuandoNaoHaFinalizados() {
        // Arrange
        LocalDate inicio = LocalDate.now().minusMonths(6);
        when(padRepository.countCondenados(inicio)).thenReturn(0L);
        when(padRepository.countFinalizados(inicio)).thenReturn(0L);

        // Act
        double resultado = padService.taxaCondenacao(inicio);

        // Assert
        assertEquals(0.0, resultado, 0.01);
    }

    // ========== TESTES DE ALERTAS ==========

    @Test
    @DisplayName("Deve listar PADs com prazo vencido")
    void deveListarComPrazoVencido() {
        // Arrange
        pad.setPrazo(LocalDate.now().minusDays(5));
        List<PAD> vencidos = Arrays.asList(pad);
        when(padRepository.findComPrazoVencido(any(LocalDate.class)))
            .thenReturn(vencidos);

        // Act
        List<PAD> resultado = padService.listarComPrazoVencido();

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar PADs com prazo proximo a vencer")
    void deveListarComPrazoProximoVencer() {
        // Arrange
        pad.setPrazo(LocalDate.now().plusDays(5));
        List<PAD> proximos = Arrays.asList(pad);
        when(padRepository.findComPrazoProximoVencer(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(proximos);

        // Act
        List<PAD> resultado = padService.listarComPrazoProximoVencer();

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar PADs com prazo de defesa vencido")
    void deveListarComPrazoDefesaVencido() {
        // Arrange
        pad.setPrazoDefesa(LocalDate.now().minusDays(2));
        List<PAD> vencidos = Arrays.asList(pad);
        when(padRepository.findComPrazoDefesaVencido(any(LocalDate.class)))
            .thenReturn(vencidos);

        // Act
        List<PAD> resultado = padService.listarComPrazoDefesaVencido();

        // Assert
        assertEquals(1, resultado.size());
    }

    // ========== TESTES DO MODELO ==========

    @Test
    @DisplayName("Deve verificar se PAD esta em andamento")
    void deveVerificarEmAndamento() {
        // Assert
        pad.setStatus(StatusPAD.INSTAURADO);
        assertTrue(pad.isEmAndamento());

        pad.setStatus(StatusPAD.EM_INSTRUCAO);
        assertTrue(pad.isEmAndamento());

        pad.setStatus(StatusPAD.INDICIADO);
        assertTrue(pad.isEmAndamento());

        pad.setStatus(StatusPAD.ARQUIVADO);
        assertFalse(pad.isEmAndamento());
    }

    @Test
    @DisplayName("Deve verificar se prazo esta vencido")
    void deveVerificarPrazoVencido() {
        // Prazo vencido
        pad.setPrazo(LocalDate.now().minusDays(1));
        assertTrue(pad.isPrazoVencido());

        // Prazo nao vencido
        pad.setPrazo(LocalDate.now().plusDays(10));
        assertFalse(pad.isPrazoVencido());

        // PAD finalizado nao considera prazo vencido
        pad.setStatus(StatusPAD.ARQUIVADO);
        assertFalse(pad.isPrazoVencido());
    }

    @Test
    @DisplayName("Deve verificar se pode prorrogar")
    void deveVerificarPodeProrrogar() {
        // Pode prorrogar
        assertTrue(pad.podeProrrogar());

        // Ja prorrogado
        pad.setProrrogado(true);
        assertFalse(pad.podeProrrogar());

        // Status finalizado
        pad.setProrrogado(false);
        pad.setStatus(StatusPAD.ARQUIVADO);
        assertFalse(pad.podeProrrogar());
    }

    @Test
    @DisplayName("Deve gerar numero no formato correto")
    void deveGerarNumero() {
        // Act
        String numero = PAD.gerarNumero(2026, 1);

        // Assert
        assertEquals("PAD-2026-001", numero);
    }

    @Test
    @DisplayName("Deve calcular prazo inicial corretamente")
    void deveCalcularPrazoInicial() {
        // Arrange
        LocalDate dataInstauracao = LocalDate.of(2026, 2, 23);

        // Act
        LocalDate prazo = PAD.calcularPrazoInicial(dataInstauracao);

        // Assert
        assertEquals(LocalDate.of(2026, 4, 24), prazo);
    }

    @Test
    @DisplayName("Deve calcular prazo de defesa corretamente")
    void deveCalcularPrazoDefesa() {
        // Arrange
        LocalDate dataIndiciamento = LocalDate.of(2026, 3, 1);

        // Act
        LocalDate prazoDefesa = PAD.calcularPrazoDefesa(dataIndiciamento);

        // Assert
        assertEquals(LocalDate.of(2026, 3, 11), prazoDefesa);
    }

    @Test
    @DisplayName("Deve retornar origem corretamente")
    void deveRetornarOrigem() {
        // Origem de sindicancia
        pad.setSindicancia(sindicancia);
        assertEquals("Sindicancia SIN-2026-001", pad.getOrigem());

        // Origem de denuncia
        pad.setSindicancia(null);
        pad.setDenuncia(denuncia);
        assertEquals("Denuncia DEN-20260223-001", pad.getOrigem());

        // Instaurado de oficio
        pad.setDenuncia(null);
        assertEquals("Instaurado de oficio", pad.getOrigem());
    }
}
