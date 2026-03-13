package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.talao.service.TalaoTemplateService;
import com.demo.MVPGCM.modules.talao.model.TalaoTemplate;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import com.demo.MVPGCM.modules.efetivo.service.GcmService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.talao.repository.TalaoTemplateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do TalaoTemplateService")
class TalaoTemplateServiceTest {

    @Mock
    private TalaoTemplateRepository templateRepository;

    @Mock
    private NaturezaService naturezaService;

    @Mock
    private ViaturaService viaturaService;

    @Mock
    private GcmService gcmService;

    @InjectMocks
    private TalaoTemplateService templateService;

    private TalaoTemplate template1;
    private TalaoTemplate template2;
    private Usuario usuario;
    private Natureza natureza;
    private Viatura viatura;
    private Gcm gcm;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Admin");
        usuario.setLogin("admin");

        natureza = new Natureza();
        natureza.setId(1L);
        natureza.setNome("Patrulhamento");

        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setNome("Silva");

        template1 = new TalaoTemplate();
        template1.setId(1L);
        template1.setNome("Patrulhamento Rotina");
        template1.setDescricao("Template para patrulhamento de rotina");
        template1.setAtivo(true);
        template1.setCriadoPor(usuario);

        template2 = new TalaoTemplate();
        template2.setId(2L);
        template2.setNome("Ocorrencia Transito");
        template2.setDescricao("Template para ocorrencias de transito");
        template2.setAtivo(true);
        template2.setCriadoPor(usuario);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar templates ativos")
        void deveListarAtivos() {
            when(templateRepository.findByAtivoTrueOrderByNomeAsc())
                .thenReturn(Arrays.asList(template1, template2));

            List<TalaoTemplate> resultado = templateService.listarAtivos();

            assertEquals(2, resultado.size());
            verify(templateRepository).findByAtivoTrueOrderByNomeAsc();
        }

        @Test
        @DisplayName("Deve listar todos os templates")
        void deveListarTodos() {
            when(templateRepository.findAllByOrderByNomeAsc())
                .thenReturn(Arrays.asList(template1, template2));

            List<TalaoTemplate> resultado = templateService.listarTodos();

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando nao houver templates")
        void deveRetornarListaVazia() {
            when(templateRepository.findByAtivoTrueOrderByNomeAsc())
                .thenReturn(Collections.emptyList());

            List<TalaoTemplate> resultado = templateService.listarAtivos();

            assertTrue(resultado.isEmpty());
        }
    }

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar template por ID")
        void deveBuscarPorId() {
            when(templateRepository.findById(1L)).thenReturn(Optional.of(template1));

            Optional<TalaoTemplate> resultado = templateService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals("Patrulhamento Rotina", resultado.get().getNome());
        }

        @Test
        @DisplayName("Deve retornar vazio quando template nao encontrado")
        void deveRetornarVazioQuandoNaoEncontrado() {
            when(templateRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<TalaoTemplate> resultado = templateService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }
    }

    @Nested
    @DisplayName("Testes de CRUD")
    class CrudTests {

        @Test
        @DisplayName("Deve salvar novo template")
        void deveSalvarTemplate() {
            when(naturezaService.buscarPorId(1L)).thenReturn(Optional.of(natureza));
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(gcmService.buscarPorId(1L)).thenReturn(Optional.of(gcm));
            when(templateRepository.save(any(TalaoTemplate.class)))
                .thenAnswer(inv -> {
                    TalaoTemplate t = inv.getArgument(0);
                    t.setId(3L);
                    return t;
                });

            TalaoTemplate resultado = templateService.salvar(
                "Novo Template", "Descricao", 1L, 1L, 1L, "Centro", usuario
            );

            assertNotNull(resultado);
            assertEquals("Novo Template", resultado.getNome());
            assertEquals(natureza, resultado.getNatureza());
            assertEquals(viatura, resultado.getViatura());
            assertEquals(gcm, resultado.getGcmSolicitante());
        }

        @Test
        @DisplayName("Deve salvar template sem entidades opcionais")
        void deveSalvarTemplateSemEntidadesOpcionais() {
            when(templateRepository.save(any(TalaoTemplate.class)))
                .thenAnswer(inv -> {
                    TalaoTemplate t = inv.getArgument(0);
                    t.setId(3L);
                    return t;
                });

            TalaoTemplate resultado = templateService.salvar(
                "Template Simples", "Descricao", null, null, null, "Local", usuario
            );

            assertNotNull(resultado);
            assertNull(resultado.getNatureza());
            assertNull(resultado.getViatura());
            assertNull(resultado.getGcmSolicitante());
        }

        @Test
        @DisplayName("Deve atualizar template existente")
        void deveAtualizarTemplate() {
            when(templateRepository.findById(1L)).thenReturn(Optional.of(template1));
            when(naturezaService.buscarPorId(1L)).thenReturn(Optional.of(natureza));
            when(templateRepository.save(any(TalaoTemplate.class))).thenReturn(template1);

            TalaoTemplate resultado = templateService.atualizar(
                1L, "Nome Atualizado", "Nova descricao", 1L, null, null, "Novo local"
            );

            assertEquals("Nome Atualizado", resultado.getNome());
            assertEquals("Nova descricao", resultado.getDescricao());
        }

        @Test
        @DisplayName("Deve lancar excecao ao atualizar template inexistente")
        void deveLancarExcecaoAoAtualizarInexistente() {
            when(templateRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () ->
                templateService.atualizar(999L, "Nome", "Desc", null, null, null, null)
            );
        }

        @Test
        @DisplayName("Deve ativar template")
        void deveAtivarTemplate() {
            template1.setAtivo(false);
            when(templateRepository.findById(1L)).thenReturn(Optional.of(template1));
            when(templateRepository.save(any(TalaoTemplate.class))).thenReturn(template1);

            templateService.ativar(1L);

            assertTrue(template1.getAtivo());
        }

        @Test
        @DisplayName("Deve desativar template")
        void deveDesativarTemplate() {
            when(templateRepository.findById(1L)).thenReturn(Optional.of(template1));
            when(templateRepository.save(any(TalaoTemplate.class))).thenReturn(template1);

            templateService.desativar(1L);

            assertFalse(template1.getAtivo());
        }

        @Test
        @DisplayName("Deve excluir template")
        void deveExcluirTemplate() {
            doNothing().when(templateRepository).deleteById(1L);

            templateService.excluir(1L);

            verify(templateRepository).deleteById(1L);
        }
    }
}
