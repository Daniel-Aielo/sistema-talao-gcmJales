package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.corregedoria.model.StatusSindicancia;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaAnexoRepository;
import com.demo.MVPGCM.modules.corregedoria.model.StatusDenuncia;
import com.demo.MVPGCM.modules.corregedoria.repository.DepoimentoRepository;
import com.demo.MVPGCM.modules.corregedoria.repository.SindicanciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.corregedoria.service.SindicanciaService;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.Depoimento;
import com.demo.MVPGCM.modules.corregedoria.model.TipoDenuncia;
import com.demo.MVPGCM.modules.corregedoria.model.SindicanciaAnexo;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do SindicanciaService")
class SindicanciaServiceTest {

    @Mock
    private SindicanciaRepository sindicanciaRepository;

    @Mock
    private SindicanciaAnexoRepository anexoRepository;

    @Mock
    private DepoimentoRepository depoimentoRepository;

    @Mock
    private DenunciaRepository denunciaRepository;

    @Mock
    private GcmRepository gcmRepository;

    @Mock
    private AuditoriaCorregedoriaService auditoriaService;

    @InjectMocks
    private SindicanciaService sindicanciaService;

    private Sindicancia sindicancia;
    private Gcm gcmSindicado;
    private Gcm gcmSindicante;
    private Denuncia denuncia;

    @BeforeEach
    void setUp() {
        gcmSindicado = new Gcm();
        gcmSindicado.setId(1L);
        gcmSindicado.setMatricula("001");
        gcmSindicado.setNome("Silva");
        gcmSindicado.setAtivo(true);

        gcmSindicante = new Gcm();
        gcmSindicante.setId(2L);
        gcmSindicante.setMatricula("002");
        gcmSindicante.setNome("Santos");
        gcmSindicante.setAtivo(true);

        denuncia = new Denuncia();
        denuncia.setId(1L);
        denuncia.setProtocolo("DEN-20260223-001");
        denuncia.setTipo(TipoDenuncia.EXTERNA);
        denuncia.setGcmDenunciado(gcmSindicado);
        denuncia.setDescricao("Descricao da denuncia com mais de vinte caracteres");
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);

        sindicancia = new Sindicancia();
        sindicancia.setId(1L);
        sindicancia.setNumero("SIN-2026-001");
        sindicancia.setGcmSindicado(gcmSindicado);
        sindicancia.setGcmSindicante(gcmSindicante);
        sindicancia.setDataAbertura(LocalDate.now());
        sindicancia.setPrazo(LocalDate.now().plusDays(30));
        sindicancia.setFatos("Descricao dos fatos com mais de vinte caracteres para validacao");
        sindicancia.setStatus(StatusSindicancia.EM_ANDAMENTO);
        sindicancia.setProrrogada(false);
    }

    // ========== TESTES DE LISTAGEM ==========

    @Test
    @DisplayName("Deve listar todas as sindicancias")
    void deveListarTodas() {
        // Arrange
        List<Sindicancia> sindicancias = Arrays.asList(sindicancia);
        when(sindicanciaRepository.findAllWithRelations()).thenReturn(sindicancias);

        // Act
        List<Sindicancia> resultado = sindicanciaService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("SIN-2026-001", resultado.get(0).getNumero());
        verify(sindicanciaRepository, times(1)).findAllWithRelations();
    }

    @Test
    @DisplayName("Deve listar sindicancias por status")
    void deveListarPorStatus() {
        // Arrange
        List<Sindicancia> sindicancias = Arrays.asList(sindicancia);
        when(sindicanciaRepository.findByStatusWithRelations(StatusSindicancia.EM_ANDAMENTO))
            .thenReturn(sindicancias);

        // Act
        List<Sindicancia> resultado = sindicanciaService.listarPorStatus(StatusSindicancia.EM_ANDAMENTO);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(StatusSindicancia.EM_ANDAMENTO, resultado.get(0).getStatus());
    }

    @Test
    @DisplayName("Deve listar sindicancias em andamento")
    void deveListarEmAndamento() {
        // Arrange
        List<Sindicancia> emAndamento = Arrays.asList(sindicancia);
        when(sindicanciaRepository.findByStatusWithRelations(StatusSindicancia.EM_ANDAMENTO))
            .thenReturn(emAndamento);

        // Act
        List<Sindicancia> resultado = sindicanciaService.listarEmAndamento();

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(StatusSindicancia.EM_ANDAMENTO, resultado.get(0).getStatus());
    }

    // ========== TESTES DE BUSCA ==========

    @Test
    @DisplayName("Deve buscar sindicancia por ID")
    void deveBuscarPorId() {
        // Arrange
        when(sindicanciaRepository.findByIdWithRelations(1L)).thenReturn(Optional.of(sindicancia));

        // Act
        Optional<Sindicancia> resultado = sindicanciaService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("SIN-2026-001", resultado.get().getNumero());
    }

    @Test
    @DisplayName("Deve retornar vazio quando sindicancia nao encontrada")
    void deveRetornarVazioQuandoNaoEncontrada() {
        // Arrange
        when(sindicanciaRepository.findByIdWithRelations(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Sindicancia> resultado = sindicanciaService.buscarPorId(999L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Deve buscar sindicancia por numero")
    void deveBuscarPorNumero() {
        // Arrange
        when(sindicanciaRepository.findByNumero("SIN-2026-001"))
            .thenReturn(Optional.of(sindicancia));

        // Act
        Optional<Sindicancia> resultado = sindicanciaService.buscarPorNumero("SIN-2026-001");

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getId());
    }

    @Test
    @DisplayName("Deve buscar sindicancias por GCM sindicado")
    void deveBuscarPorGcmSindicado() {
        // Arrange
        List<Sindicancia> sindicancias = Arrays.asList(sindicancia);
        when(sindicanciaRepository.findByGcmSindicadoIdOrderByDataAberturaDesc(1L))
            .thenReturn(sindicancias);

        // Act
        List<Sindicancia> resultado = sindicanciaService.buscarPorGcmSindicado(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getGcmSindicado().getId());
    }

    @Test
    @DisplayName("Deve buscar sindicancias por GCM sindicante")
    void deveBuscarPorGcmSindicante() {
        // Arrange
        List<Sindicancia> sindicancias = Arrays.asList(sindicancia);
        when(sindicanciaRepository.findByGcmSindicanteIdOrderByDataAberturaDesc(2L))
            .thenReturn(sindicancias);

        // Act
        List<Sindicancia> resultado = sindicanciaService.buscarPorGcmSindicante(2L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(2L, resultado.get(0).getGcmSindicante().getId());
    }

    // ========== TESTES DE OPERACOES ==========

    @Test
    @DisplayName("Deve instaurar nova sindicancia")
    void deveInstaurarSindicancia() {
        // Arrange
        int ano = LocalDate.now().getYear();
        when(sindicanciaRepository.countByAno(ano)).thenReturn(0L);
        when(sindicanciaRepository.save(any(Sindicancia.class))).thenAnswer(inv -> {
            Sindicancia s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        Sindicancia novaSindicancia = new Sindicancia();
        novaSindicancia.setGcmSindicado(gcmSindicado);
        novaSindicancia.setGcmSindicante(gcmSindicante);
        novaSindicancia.setFatos("Fatos apurados com mais de vinte caracteres para teste");

        // Act
        Sindicancia resultado = sindicanciaService.instaurar(novaSindicancia);

        // Assert
        assertNotNull(resultado);
        assertNotNull(resultado.getNumero());
        assertTrue(resultado.getNumero().startsWith("SIN-"));
        assertEquals(StatusSindicancia.EM_ANDAMENTO, resultado.getStatus());
        assertNotNull(resultado.getDataAbertura());
        assertNotNull(resultado.getPrazo());
        assertFalse(resultado.getProrrogada());
        verify(sindicanciaRepository, times(1)).save(novaSindicancia);
    }

    @Test
    @DisplayName("Deve instaurar sindicancia a partir de denuncia")
    void deveInstaurarDeDenuncia() {
        // Arrange
        int ano = LocalDate.now().getYear();
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        when(gcmRepository.findById(2L)).thenReturn(Optional.of(gcmSindicante));
        when(sindicanciaRepository.countByAno(ano)).thenReturn(0L);
        when(sindicanciaRepository.save(any(Sindicancia.class))).thenAnswer(inv -> {
            Sindicancia s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        // Act
        Sindicancia resultado = sindicanciaService.instaurarDeDenuncia(1L, 2L, null);

        // Assert
        assertNotNull(resultado);
        assertEquals(gcmSindicado, resultado.getGcmSindicado());
        assertEquals(gcmSindicante, resultado.getGcmSindicante());
        assertEquals(denuncia, resultado.getDenuncia());
        verify(denunciaRepository, times(1)).save(any(Denuncia.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao instaurar de denuncia inexistente")
    void deveLancarExcecaoAoInstaurarDeDenunciaInexistente() {
        // Arrange
        when(denunciaRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            sindicanciaService.instaurarDeDenuncia(999L, 2L, null)
        );
    }

    @Test
    @DisplayName("Deve lancar excecao ao instaurar de denuncia com status invalido")
    void deveLancarExcecaoAoInstaurarDeDenunciaStatusInvalido() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.ARQUIVADA);
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            sindicanciaService.instaurarDeDenuncia(1L, 2L, null)
        );
    }

    @Test
    @DisplayName("Deve atualizar sindicancia existente")
    void deveAtualizarSindicancia() {
        // Arrange
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));
        when(sindicanciaRepository.save(any(Sindicancia.class))).thenReturn(sindicancia);

        Sindicancia sindicanciaAtualizada = new Sindicancia();
        sindicanciaAtualizada.setId(1L);
        sindicanciaAtualizada.setFatos("Fatos atualizados com mais de vinte caracteres");
        sindicanciaAtualizada.setEnquadramento("Art. 123 do Estatuto");
        sindicanciaAtualizada.setObservacoes("Novas observacoes");

        // Act
        Sindicancia resultado = sindicanciaService.atualizar(sindicanciaAtualizada);

        // Assert
        assertNotNull(resultado);
        verify(sindicanciaRepository, times(1)).save(any(Sindicancia.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar sindicancia finalizada")
    void deveLancarExcecaoAoAtualizarFinalizada() {
        // Arrange
        sindicancia.setStatus(StatusSindicancia.ARQUIVADA);
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));

        Sindicancia sindicanciaAtualizada = new Sindicancia();
        sindicanciaAtualizada.setId(1L);

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            sindicanciaService.atualizar(sindicanciaAtualizada)
        );
    }

    @Test
    @DisplayName("Deve prorrogar sindicancia")
    void deveProrrogarSindicancia() {
        // Arrange
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));
        when(sindicanciaRepository.save(any(Sindicancia.class))).thenReturn(sindicancia);

        // Act
        Sindicancia resultado = sindicanciaService.prorrogar(1L, "Necessidade de mais tempo");

        // Assert
        assertTrue(resultado.getProrrogada());
        assertNotNull(resultado.getDataProrrogacao());
        assertEquals("Necessidade de mais tempo", resultado.getMotivoProrrogacao());
        assertEquals(StatusSindicancia.PRORROGADA, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve lancar excecao ao prorrogar sindicancia ja prorrogada")
    void deveLancarExcecaoAoProrrogarJaProrrogada() {
        // Arrange
        sindicancia.setProrrogada(true);
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            sindicanciaService.prorrogar(1L, "Motivo")
        );
    }

    @Test
    @DisplayName("Deve concluir sindicancia")
    void deveConcluirSindicancia() {
        // Arrange
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));
        when(sindicanciaRepository.save(any(Sindicancia.class))).thenReturn(sindicancia);

        // Act
        Sindicancia resultado = sindicanciaService.concluir(
            1L,
            "Conclusao da sindicancia",
            "Recomendacao de advertencia",
            StatusSindicancia.CONCLUIDA
        );

        // Assert
        assertEquals(StatusSindicancia.CONCLUIDA, resultado.getStatus());
        assertEquals("Conclusao da sindicancia", resultado.getConclusao());
        assertEquals("Recomendacao de advertencia", resultado.getRecomendacao());
        assertNotNull(resultado.getDataConclusao());
    }

    @Test
    @DisplayName("Deve lancar excecao ao concluir sindicancia ja finalizada")
    void deveLancarExcecaoAoConcluirJaFinalizada() {
        // Arrange
        sindicancia.setStatus(StatusSindicancia.ARQUIVADA);
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            sindicanciaService.concluir(1L, "Conclusao", "Recomendacao", StatusSindicancia.CONCLUIDA)
        );
    }

    @Test
    @DisplayName("Deve arquivar sindicancia")
    void deveArquivarSindicancia() {
        // Arrange
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));
        when(sindicanciaRepository.save(any(Sindicancia.class))).thenReturn(sindicancia);

        // Act
        Sindicancia resultado = sindicanciaService.arquivar(1L, "Sem provas suficientes");

        // Assert
        assertEquals(StatusSindicancia.ARQUIVADA, resultado.getStatus());
        assertEquals("Sem provas suficientes", resultado.getConclusao());
    }

    @Test
    @DisplayName("Deve excluir sindicancia")
    void deveExcluirSindicancia() {
        // Arrange
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));
        doNothing().when(depoimentoRepository).deleteBySindicanciaId(1L);
        doNothing().when(anexoRepository).deleteBySindicanciaId(1L);
        doNothing().when(sindicanciaRepository).delete(sindicancia);

        // Act
        sindicanciaService.excluir(1L);

        // Assert
        verify(depoimentoRepository, times(1)).deleteBySindicanciaId(1L);
        verify(anexoRepository, times(1)).deleteBySindicanciaId(1L);
        verify(sindicanciaRepository, times(1)).delete(sindicancia);
    }

    @Test
    @DisplayName("Deve lancar excecao ao excluir sindicancia finalizada")
    void deveLancarExcecaoAoExcluirFinalizada() {
        // Arrange
        sindicancia.setStatus(StatusSindicancia.ARQUIVADA);
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            sindicanciaService.excluir(1L)
        );
    }

    // ========== TESTES DE DEPOIMENTOS ==========

    @Test
    @DisplayName("Deve adicionar depoimento")
    void deveAdicionarDepoimento() {
        // Arrange
        when(sindicanciaRepository.findById(1L)).thenReturn(Optional.of(sindicancia));

        Depoimento depoimento = new Depoimento();
        depoimento.setConteudo("Conteudo do depoimento");

        when(depoimentoRepository.save(any(Depoimento.class))).thenAnswer(inv -> {
            Depoimento d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        // Act
        Depoimento resultado = sindicanciaService.adicionarDepoimento(1L, depoimento);

        // Assert
        assertNotNull(resultado);
        assertEquals(sindicancia, resultado.getSindicancia());
        verify(depoimentoRepository, times(1)).save(depoimento);
    }

    @Test
    @DisplayName("Deve listar depoimentos da sindicancia")
    void deveListarDepoimentos() {
        // Arrange
        Depoimento depoimento = new Depoimento();
        depoimento.setId(1L);
        depoimento.setConteudo("Conteudo do depoimento");
        List<Depoimento> depoimentos = Arrays.asList(depoimento);

        when(depoimentoRepository.findBySindicanciaWithRelations(1L)).thenReturn(depoimentos);

        // Act
        List<Depoimento> resultado = sindicanciaService.listarDepoimentos(1L);

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve remover depoimento")
    void deveRemoverDepoimento() {
        // Arrange
        doNothing().when(depoimentoRepository).deleteById(1L);

        // Act
        sindicanciaService.removerDepoimento(1L);

        // Assert
        verify(depoimentoRepository, times(1)).deleteById(1L);
    }

    // ========== TESTES DE ANEXOS ==========

    @Test
    @DisplayName("Deve listar anexos da sindicancia")
    void deveListarAnexos() {
        // Arrange
        SindicanciaAnexo anexo = new SindicanciaAnexo();
        anexo.setId(1L);
        anexo.setNomeArquivo("documento.pdf");
        List<SindicanciaAnexo> anexos = Arrays.asList(anexo);

        when(anexoRepository.findBySindicanciaIdOrderByCreatedAtDesc(1L)).thenReturn(anexos);

        // Act
        List<SindicanciaAnexo> resultado = sindicanciaService.listarAnexos(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("documento.pdf", resultado.get(0).getNomeArquivo());
    }

    @Test
    @DisplayName("Deve buscar anexo por ID")
    void deveBuscarAnexo() {
        // Arrange
        SindicanciaAnexo anexo = new SindicanciaAnexo();
        anexo.setId(1L);
        anexo.setNomeArquivo("documento.pdf");

        when(anexoRepository.findById(1L)).thenReturn(Optional.of(anexo));

        // Act
        Optional<SindicanciaAnexo> resultado = sindicanciaService.buscarAnexo(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("documento.pdf", resultado.get().getNomeArquivo());
    }

    @Test
    @DisplayName("Deve remover anexo")
    void deveRemoverAnexo() {
        // Arrange
        doNothing().when(anexoRepository).deleteById(1L);

        // Act
        sindicanciaService.removerAnexo(1L);

        // Assert
        verify(anexoRepository, times(1)).deleteById(1L);
    }

    // ========== TESTES DE ESTATISTICAS ==========

    @Test
    @DisplayName("Deve contar sindicancias por status")
    void deveContarPorStatus() {
        // Arrange
        when(sindicanciaRepository.countByStatus(StatusSindicancia.EM_ANDAMENTO)).thenReturn(5L);

        // Act
        long resultado = sindicanciaService.contarPorStatus(StatusSindicancia.EM_ANDAMENTO);

        // Assert
        assertEquals(5L, resultado);
    }

    @Test
    @DisplayName("Deve contar sindicancias em andamento")
    void deveContarEmAndamento() {
        // Arrange
        when(sindicanciaRepository.countEmAndamento()).thenReturn(3L);

        // Act
        long resultado = sindicanciaService.contarEmAndamento();

        // Assert
        assertEquals(3L, resultado);
    }

    @Test
    @DisplayName("Deve contar total de sindicancias")
    void deveContarTotal() {
        // Arrange
        when(sindicanciaRepository.count()).thenReturn(10L);

        // Act
        long resultado = sindicanciaService.contarTotal();

        // Assert
        assertEquals(10L, resultado);
    }

    // ========== TESTES DE ALERTAS ==========

    @Test
    @DisplayName("Deve listar sindicancias com prazo vencido")
    void deveListarComPrazoVencido() {
        // Arrange
        sindicancia.setPrazo(LocalDate.now().minusDays(5));
        List<Sindicancia> vencidas = Arrays.asList(sindicancia);
        when(sindicanciaRepository.findComPrazoVencido(any(LocalDate.class)))
            .thenReturn(vencidas);

        // Act
        List<Sindicancia> resultado = sindicanciaService.listarComPrazoVencido();

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar sindicancias com prazo proximo a vencer")
    void deveListarComPrazoProximoVencer() {
        // Arrange
        sindicancia.setPrazo(LocalDate.now().plusDays(3));
        List<Sindicancia> proximas = Arrays.asList(sindicancia);
        when(sindicanciaRepository.findComPrazoProximoVencer(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(proximas);

        // Act
        List<Sindicancia> resultado = sindicanciaService.listarComPrazoProximoVencer();

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve contar alertas")
    void deveContarAlertas() {
        // Arrange
        when(sindicanciaRepository.findComPrazoVencido(any(LocalDate.class)))
            .thenReturn(Arrays.asList(sindicancia));
        when(sindicanciaRepository.findComPrazoProximoVencer(any(LocalDate.class), any(LocalDate.class)))
            .thenReturn(Arrays.asList(sindicancia));

        // Act
        long resultado = sindicanciaService.contarAlertas();

        // Assert
        assertEquals(2L, resultado);
    }

    // ========== TESTES DO MODELO ==========

    @Test
    @DisplayName("Deve verificar se sindicancia esta em andamento")
    void deveVerificarEmAndamento() {
        // Assert
        sindicancia.setStatus(StatusSindicancia.EM_ANDAMENTO);
        assertTrue(sindicancia.isEmAndamento());

        sindicancia.setStatus(StatusSindicancia.PRORROGADA);
        assertTrue(sindicancia.isEmAndamento());

        sindicancia.setStatus(StatusSindicancia.ARQUIVADA);
        assertFalse(sindicancia.isEmAndamento());
    }

    @Test
    @DisplayName("Deve verificar se prazo esta vencido")
    void deveVerificarPrazoVencido() {
        // Arrange - Prazo vencido
        sindicancia.setPrazo(LocalDate.now().minusDays(1));
        assertTrue(sindicancia.isPrazoVencido());

        // Prazo nao vencido
        sindicancia.setPrazo(LocalDate.now().plusDays(10));
        assertFalse(sindicancia.isPrazoVencido());

        // Sindicancia finalizada nao considera prazo vencido
        sindicancia.setStatus(StatusSindicancia.ARQUIVADA);
        assertFalse(sindicancia.isPrazoVencido());
    }

    @Test
    @DisplayName("Deve verificar se prazo esta proximo a vencer")
    void deveVerificarPrazoProximoVencer() {
        // Arrange - Prazo proximo (3 dias)
        sindicancia.setPrazo(LocalDate.now().plusDays(3));
        assertTrue(sindicancia.isPrazoProximoVencer());

        // Prazo distante (10 dias)
        sindicancia.setPrazo(LocalDate.now().plusDays(10));
        assertFalse(sindicancia.isPrazoProximoVencer());
    }

    @Test
    @DisplayName("Deve calcular dias restantes")
    void deveCalcularDiasRestantes() {
        // Arrange
        sindicancia.setPrazo(LocalDate.now().plusDays(10));

        // Act
        long diasRestantes = sindicancia.getDiasRestantes();

        // Assert
        assertEquals(10, diasRestantes);
    }

    @Test
    @DisplayName("Deve verificar se pode prorrogar")
    void deveVerificarPodeProrrogar() {
        // Pode prorrogar (em andamento e nao prorrogada)
        assertTrue(sindicancia.podeProrrogar());

        // Ja prorrogada
        sindicancia.setProrrogada(true);
        assertFalse(sindicancia.podeProrrogar());

        // Reset e testar status diferente
        sindicancia.setProrrogada(false);
        sindicancia.setStatus(StatusSindicancia.PRORROGADA);
        assertFalse(sindicancia.podeProrrogar());
    }

    @Test
    @DisplayName("Deve verificar se pode converter em PAD")
    void deveVerificarPodeConverterPAD() {
        // Pode converter
        assertTrue(sindicancia.podeConverterPAD());

        // Status diferente
        sindicancia.setStatus(StatusSindicancia.ARQUIVADA);
        assertFalse(sindicancia.podeConverterPAD());
    }

    @Test
    @DisplayName("Deve gerar numero no formato correto")
    void deveGerarNumero() {
        // Act
        String numero = Sindicancia.gerarNumero(2026, 1);

        // Assert
        assertEquals("SIN-2026-001", numero);
    }

    @Test
    @DisplayName("Deve calcular prazo inicial corretamente")
    void deveCalcularPrazoInicial() {
        // Arrange
        LocalDate dataAbertura = LocalDate.of(2026, 2, 23);

        // Act
        LocalDate prazo = Sindicancia.calcularPrazoInicial(dataAbertura);

        // Assert
        assertEquals(LocalDate.of(2026, 3, 25), prazo);
    }

    @Test
    @DisplayName("Deve calcular novo prazo apos prorrogacao")
    void deveCalcularNovoPrazo() {
        // Arrange
        sindicancia.setPrazo(LocalDate.of(2026, 3, 25));

        // Act
        LocalDate novoPrazo = sindicancia.calcularNovoPrazo();

        // Assert
        assertEquals(LocalDate.of(2026, 4, 24), novoPrazo);
    }
}
