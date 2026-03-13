package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaAnexoRepository;
import com.demo.MVPGCM.modules.corregedoria.model.StatusDenuncia;
import com.demo.MVPGCM.modules.corregedoria.model.Sindicancia;
import com.demo.MVPGCM.modules.corregedoria.repository.DenunciaRepository;
import com.demo.MVPGCM.modules.corregedoria.model.PAD;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.corregedoria.service.AuditoriaCorregedoriaService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.corregedoria.service.DenunciaService;
import com.demo.MVPGCM.modules.corregedoria.model.Denuncia;
import com.demo.MVPGCM.modules.corregedoria.model.TipoDenuncia;
import com.demo.MVPGCM.modules.corregedoria.model.DenunciaAnexo;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.repository.*;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do DenunciaService")
class DenunciaServiceTest {

    @Mock
    private DenunciaRepository denunciaRepository;

    @Mock
    private DenunciaAnexoRepository anexoRepository;

    @Mock
    private GcmRepository gcmRepository;

    @Mock
    private AuditoriaCorregedoriaService auditoriaService;

    @InjectMocks
    private DenunciaService denunciaService;

    private Denuncia denuncia;
    private Gcm gcmDenunciado;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        gcmDenunciado = new Gcm();
        gcmDenunciado.setId(1L);
        gcmDenunciado.setMatricula("001");
        gcmDenunciado.setNome("Silva");
        gcmDenunciado.setAtivo(true);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Corregedor");
        usuario.setLogin("corregedor");
        usuario.setPerfil(Perfil.CORREGEDOR);

        denuncia = new Denuncia();
        denuncia.setId(1L);
        denuncia.setProtocolo("DEN-20260223-001");
        denuncia.setTipo(TipoDenuncia.EXTERNA);
        denuncia.setGcmDenunciado(gcmDenunciado);
        denuncia.setDescricao("Descricao da denuncia com mais de vinte caracteres para validacao");
        denuncia.setDataRecebimento(LocalDateTime.now());
        denuncia.setStatus(StatusDenuncia.RECEBIDA);
        denuncia.setDenuncianteNome("Joao da Silva");
        denuncia.setDenuncianteCpf("123.456.789-00");
        denuncia.setDenuncianteTelefone("(17) 99999-9999");
    }

    // ========== TESTES DE LISTAGEM ==========

    @Test
    @DisplayName("Deve listar todas as denuncias")
    void deveListarTodas() {
        // Arrange
        List<Denuncia> denuncias = Arrays.asList(denuncia);
        when(denunciaRepository.findAllWithRelations()).thenReturn(denuncias);

        // Act
        List<Denuncia> resultado = denunciaService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("DEN-20260223-001", resultado.get(0).getProtocolo());
        verify(denunciaRepository, times(1)).findAllWithRelations();
    }

    @Test
    @DisplayName("Deve listar denuncias por status")
    void deveListarPorStatus() {
        // Arrange
        List<Denuncia> denuncias = Arrays.asList(denuncia);
        when(denunciaRepository.findByStatusWithRelations(StatusDenuncia.RECEBIDA))
            .thenReturn(denuncias);

        // Act
        List<Denuncia> resultado = denunciaService.listarPorStatus(StatusDenuncia.RECEBIDA);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(StatusDenuncia.RECEBIDA, resultado.get(0).getStatus());
    }

    @Test
    @DisplayName("Deve listar denuncias pendentes")
    void deveListarPendentes() {
        // Arrange
        List<Denuncia> pendentes = Arrays.asList(denuncia);
        when(denunciaRepository.findByStatusWithRelations(StatusDenuncia.RECEBIDA))
            .thenReturn(pendentes);

        // Act
        List<Denuncia> resultado = denunciaService.listarPendentes();

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(StatusDenuncia.RECEBIDA, resultado.get(0).getStatus());
    }

    @Test
    @DisplayName("Deve listar denuncias em analise")
    void deveListarEmAnalise() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);
        List<Denuncia> emAnalise = Arrays.asList(denuncia);
        when(denunciaRepository.findByStatusWithRelations(StatusDenuncia.EM_ANALISE))
            .thenReturn(emAnalise);

        // Act
        List<Denuncia> resultado = denunciaService.listarEmAnalise();

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(StatusDenuncia.EM_ANALISE, resultado.get(0).getStatus());
    }

    // ========== TESTES DE BUSCA ==========

    @Test
    @DisplayName("Deve buscar denuncia por ID")
    void deveBuscarPorId() {
        // Arrange
        when(denunciaRepository.findByIdWithRelations(1L)).thenReturn(Optional.of(denuncia));

        // Act
        Optional<Denuncia> resultado = denunciaService.buscarPorId(1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("DEN-20260223-001", resultado.get().getProtocolo());
    }

    @Test
    @DisplayName("Deve retornar vazio quando denuncia nao encontrada")
    void deveRetornarVazioQuandoNaoEncontrada() {
        // Arrange
        when(denunciaRepository.findByIdWithRelations(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Denuncia> resultado = denunciaService.buscarPorId(999L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Deve buscar denuncia por protocolo")
    void deveBuscarPorProtocolo() {
        // Arrange
        when(denunciaRepository.findByProtocolo("DEN-20260223-001"))
            .thenReturn(Optional.of(denuncia));

        // Act
        Optional<Denuncia> resultado = denunciaService.buscarPorProtocolo("DEN-20260223-001");

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getId());
    }

    @Test
    @DisplayName("Deve buscar denuncias por GCM")
    void deveBuscarPorGcm() {
        // Arrange
        List<Denuncia> denuncias = Arrays.asList(denuncia);
        when(denunciaRepository.findByGcmDenunciadoIdOrderByDataRecebimentoDesc(1L))
            .thenReturn(denuncias);

        // Act
        List<Denuncia> resultado = denunciaService.buscarPorGcm(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getGcmDenunciado().getId());
    }

    // ========== TESTES DE OPERACOES ==========

    @Test
    @DisplayName("Deve registrar nova denuncia")
    void deveRegistrarDenuncia() {
        // Arrange
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(LocalTime.MAX);

        when(denunciaRepository.countByDataRecebimentoBetween(inicioDia, fimDia)).thenReturn(0L);
        when(denunciaRepository.save(any(Denuncia.class))).thenAnswer(inv -> {
            Denuncia d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        Denuncia novaDenuncia = new Denuncia();
        novaDenuncia.setTipo(TipoDenuncia.EXTERNA);
        novaDenuncia.setGcmDenunciado(gcmDenunciado);
        novaDenuncia.setDescricao("Nova denuncia com descricao adequada para o teste");

        // Act
        Denuncia resultado = denunciaService.registrar(novaDenuncia);

        // Assert
        assertNotNull(resultado);
        assertNotNull(resultado.getProtocolo());
        assertEquals(StatusDenuncia.RECEBIDA, resultado.getStatus());
        assertNotNull(resultado.getDataRecebimento());
        verify(denunciaRepository, times(1)).save(novaDenuncia);
    }

    @Test
    @DisplayName("Deve atualizar denuncia existente")
    void deveAtualizarDenuncia() {
        // Arrange
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        Denuncia denunciaAtualizada = new Denuncia();
        denunciaAtualizada.setId(1L);
        denunciaAtualizada.setTipo(TipoDenuncia.ANONIMA);
        denunciaAtualizada.setDescricao("Descricao atualizada com mais de vinte caracteres");
        denunciaAtualizada.setLocalFatos("Novo local dos fatos");

        // Act
        Denuncia resultado = denunciaService.atualizar(denunciaAtualizada);

        // Assert
        assertNotNull(resultado);
        verify(denunciaRepository, times(1)).save(any(Denuncia.class));
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar denuncia inexistente")
    void deveLancarExcecaoAoAtualizarInexistente() {
        // Arrange
        when(denunciaRepository.findById(999L)).thenReturn(Optional.empty());

        Denuncia denunciaAtualizada = new Denuncia();
        denunciaAtualizada.setId(999L);

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            denunciaService.atualizar(denunciaAtualizada)
        );
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar denuncia finalizada")
    void deveLancarExcecaoAoAtualizarFinalizada() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.ARQUIVADA);
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));

        Denuncia denunciaAtualizada = new Denuncia();
        denunciaAtualizada.setId(1L);

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            denunciaService.atualizar(denunciaAtualizada)
        );
    }

    @Test
    @DisplayName("Deve iniciar analise da denuncia")
    void deveIniciarAnalise() {
        // Arrange
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        // Act
        Denuncia resultado = denunciaService.iniciarAnalise(1L, usuario);

        // Assert
        assertEquals(StatusDenuncia.EM_ANALISE, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve lancar excecao ao iniciar analise de denuncia ja em analise")
    void deveLancarExcecaoAoIniciarAnaliseJaEmAnalise() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            denunciaService.iniciarAnalise(1L, usuario)
        );
    }

    @Test
    @DisplayName("Deve emitir parecer na denuncia")
    void deveEmitirParecer() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        // Act
        Denuncia resultado = denunciaService.emitirParecer(
            1L,
            "Parecer de arquivamento",
            StatusDenuncia.ARQUIVADA,
            usuario
        );

        // Assert
        assertEquals(StatusDenuncia.ARQUIVADA, resultado.getStatus());
        assertEquals("Parecer de arquivamento", resultado.getParecerAdmissibilidade());
        assertNotNull(resultado.getDataParecer());
        assertEquals(usuario, resultado.getUsuarioParecer());
    }

    @Test
    @DisplayName("Deve lancar excecao ao emitir parecer em denuncia nao analisada")
    void deveLancarExcecaoAoEmitirParecerNaoAnalisada() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.RECEBIDA);
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            denunciaService.emitirParecer(1L, "Parecer", StatusDenuncia.ARQUIVADA, usuario)
        );
    }

    @Test
    @DisplayName("Deve arquivar denuncia")
    void deveArquivarDenuncia() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        // Act
        Denuncia resultado = denunciaService.arquivar(1L, "Motivo do arquivamento", usuario);

        // Assert
        assertEquals(StatusDenuncia.ARQUIVADA, resultado.getStatus());
        assertNotNull(resultado.getDataArquivamento());
    }

    @Test
    @DisplayName("Deve marcar denuncia como improcedente")
    void deveMarcarImprocedente() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        // Act
        Denuncia resultado = denunciaService.marcarImprocedente(1L, "Falta de provas", usuario);

        // Assert
        assertEquals(StatusDenuncia.IMPROCEDENTE, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve marcar sindicancia instaurada")
    void deveMarcarSindicanciaInstaurada() {
        // Arrange
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        // Act
        Denuncia resultado = denunciaService.marcarSindicanciaInstaurada(1L);

        // Assert
        assertEquals(StatusDenuncia.SINDICANCIA_INSTAURADA, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve marcar PAD instaurado")
    void deveMarcarPADInstaurado() {
        // Arrange
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        when(denunciaRepository.save(any(Denuncia.class))).thenReturn(denuncia);

        // Act
        Denuncia resultado = denunciaService.marcarPADInstaurado(1L);

        // Assert
        assertEquals(StatusDenuncia.PAD_INSTAURADO, resultado.getStatus());
    }

    @Test
    @DisplayName("Deve excluir denuncia")
    void deveExcluirDenuncia() {
        // Arrange
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));
        doNothing().when(anexoRepository).deleteByDenunciaId(1L);
        doNothing().when(denunciaRepository).delete(denuncia);

        // Act
        denunciaService.excluir(1L);

        // Assert
        verify(anexoRepository, times(1)).deleteByDenunciaId(1L);
        verify(denunciaRepository, times(1)).delete(denuncia);
    }

    @Test
    @DisplayName("Deve lancar excecao ao excluir denuncia finalizada")
    void deveLancarExcecaoAoExcluirFinalizada() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.ARQUIVADA);
        when(denunciaRepository.findById(1L)).thenReturn(Optional.of(denuncia));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            denunciaService.excluir(1L)
        );
    }

    // ========== TESTES DE ESTATISTICAS ==========

    @Test
    @DisplayName("Deve contar denuncias por status")
    void deveContarPorStatus() {
        // Arrange
        when(denunciaRepository.countByStatus(StatusDenuncia.RECEBIDA)).thenReturn(5L);

        // Act
        long resultado = denunciaService.contarPorStatus(StatusDenuncia.RECEBIDA);

        // Assert
        assertEquals(5L, resultado);
    }

    @Test
    @DisplayName("Deve contar denuncias pendentes")
    void deveContarPendentes() {
        // Arrange
        when(denunciaRepository.countByStatus(StatusDenuncia.RECEBIDA)).thenReturn(3L);

        // Act
        long resultado = denunciaService.contarPendentes();

        // Assert
        assertEquals(3L, resultado);
    }

    @Test
    @DisplayName("Deve contar denuncias em analise")
    void deveContarEmAnalise() {
        // Arrange
        when(denunciaRepository.countByStatus(StatusDenuncia.EM_ANALISE)).thenReturn(2L);

        // Act
        long resultado = denunciaService.contarEmAnalise();

        // Assert
        assertEquals(2L, resultado);
    }

    @Test
    @DisplayName("Deve contar total de denuncias")
    void deveContarTotal() {
        // Arrange
        when(denunciaRepository.count()).thenReturn(10L);

        // Act
        long resultado = denunciaService.contarTotal();

        // Assert
        assertEquals(10L, resultado);
    }

    @Test
    @DisplayName("Deve contar denuncias no mes")
    void deveContarNoMes() {
        // Arrange
        when(denunciaRepository.countByDataRecebimentoAfter(any(LocalDateTime.class)))
            .thenReturn(7L);

        // Act
        long resultado = denunciaService.contarNoMes();

        // Assert
        assertEquals(7L, resultado);
    }

    // ========== TESTES DE ALERTAS ==========

    @Test
    @DisplayName("Deve listar denuncias pendentes antigas")
    void deveListarPendentesAntigas() {
        // Arrange
        List<Denuncia> antigas = Arrays.asList(denuncia);
        when(denunciaRepository.findPendentesAntigas(any(LocalDateTime.class)))
            .thenReturn(antigas);

        // Act
        List<Denuncia> resultado = denunciaService.listarPendentesAntigas(30);

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve listar denuncias em analise antigas")
    void deveListarEmAnaliseAntigas() {
        // Arrange
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);
        List<Denuncia> antigas = Arrays.asList(denuncia);
        when(denunciaRepository.findEmAnaliseAntigas(any(LocalDateTime.class)))
            .thenReturn(antigas);

        // Act
        List<Denuncia> resultado = denunciaService.listarEmAnaliseAntigas(15);

        // Assert
        assertEquals(1, resultado.size());
    }

    // ========== TESTES DE ANEXOS ==========

    @Test
    @DisplayName("Deve listar anexos da denuncia")
    void deveListarAnexos() {
        // Arrange
        DenunciaAnexo anexo = new DenunciaAnexo();
        anexo.setId(1L);
        anexo.setNomeArquivo("documento.pdf");
        List<DenunciaAnexo> anexos = Arrays.asList(anexo);

        when(anexoRepository.findByDenunciaIdOrderByCreatedAtDesc(1L)).thenReturn(anexos);

        // Act
        List<DenunciaAnexo> resultado = denunciaService.listarAnexos(1L);

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("documento.pdf", resultado.get(0).getNomeArquivo());
    }

    @Test
    @DisplayName("Deve buscar anexo por ID")
    void deveBuscarAnexo() {
        // Arrange
        DenunciaAnexo anexo = new DenunciaAnexo();
        anexo.setId(1L);
        anexo.setNomeArquivo("documento.pdf");

        when(anexoRepository.findById(1L)).thenReturn(Optional.of(anexo));

        // Act
        Optional<DenunciaAnexo> resultado = denunciaService.buscarAnexo(1L);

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
        denunciaService.removerAnexo(1L);

        // Assert
        verify(anexoRepository, times(1)).deleteById(1L);
    }

    // ========== TESTES DO MODELO ==========

    @Test
    @DisplayName("Deve identificar denuncia anonima corretamente")
    void deveIdentificarDenunciaAnonima() {
        // Arrange
        denuncia.setTipo(TipoDenuncia.ANONIMA);

        // Assert
        assertTrue(denuncia.isAnonima());
    }

    @Test
    @DisplayName("Deve identificar denuncia formal corretamente")
    void deveIdentificarDenunciaFormal() {
        // Arrange
        denuncia.setTipo(TipoDenuncia.EXTERNA);

        // Assert
        assertFalse(denuncia.isAnonima());
    }

    @Test
    @DisplayName("Deve verificar se permite edicao")
    void deveVerificarPermiteEdicao() {
        // Status RECEBIDA permite edicao
        denuncia.setStatus(StatusDenuncia.RECEBIDA);
        assertTrue(denuncia.permiteEdicao());

        // Status EM_ANALISE permite edicao
        denuncia.setStatus(StatusDenuncia.EM_ANALISE);
        assertTrue(denuncia.permiteEdicao());

        // Status ARQUIVADA nao permite edicao
        denuncia.setStatus(StatusDenuncia.ARQUIVADA);
        assertFalse(denuncia.permiteEdicao());
    }

    @Test
    @DisplayName("Deve verificar se denuncia esta finalizada")
    void deveVerificarFinalizada() {
        // Arrange & Assert
        denuncia.setStatus(StatusDenuncia.ARQUIVADA);
        assertTrue(denuncia.isFinalizada());

        denuncia.setStatus(StatusDenuncia.IMPROCEDENTE);
        assertTrue(denuncia.isFinalizada());

        denuncia.setStatus(StatusDenuncia.RECEBIDA);
        assertFalse(denuncia.isFinalizada());
    }

    @Test
    @DisplayName("Deve gerar protocolo no formato correto")
    void deveGerarProtocolo() {
        // Act
        String protocolo = Denuncia.gerarProtocolo(1);

        // Assert
        assertNotNull(protocolo);
        assertTrue(protocolo.startsWith("DEN-"));
        assertTrue(protocolo.endsWith("-001"));
    }

    @Test
    @DisplayName("Deve retornar resumo truncado para descricoes longas")
    void deveRetornarResumoTruncado() {
        // Arrange
        String descricaoLonga = "Esta e uma descricao muito longa que possui mais de cem caracteres para testar se o metodo getResumo trunca corretamente o texto e adiciona reticencias.";
        denuncia.setDescricao(descricaoLonga);

        // Act
        String resumo = denuncia.getResumo();

        // Assert
        assertEquals(103, resumo.length()); // 100 + "..."
        assertTrue(resumo.endsWith("..."));
    }

    @Test
    @DisplayName("Deve retornar denunciante display para anonima")
    void deveRetornarDenuncianteDisplayAnonima() {
        // Arrange
        denuncia.setTipo(TipoDenuncia.ANONIMA);

        // Assert
        assertEquals("Anonimo", denuncia.getDenuncianteDisplay());
    }

    @Test
    @DisplayName("Deve retornar denunciante display com nome")
    void deveRetornarDenuncianteDisplayComNome() {
        // Assert
        assertEquals("Joao da Silva", denuncia.getDenuncianteDisplay());
    }
}
