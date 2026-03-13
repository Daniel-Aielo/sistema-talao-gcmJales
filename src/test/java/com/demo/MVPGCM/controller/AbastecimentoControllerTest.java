package com.demo.MVPGCM.controller;
import com.demo.MVPGCM.modules.frota.controller.AbastecimentoController;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.model.Abastecimento;
import com.demo.MVPGCM.modules.frota.model.TipoCombustivel;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.model.*;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;
import com.demo.MVPGCM.service.LoginRateLimitingService;
import com.demo.MVPGCM.service.UsuarioService;
import com.demo.MVPGCM.modules.frota.service.ViaturaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AbastecimentoController.class)
@DisplayName("Testes do AbastecimentoController")
class AbastecimentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AbastecimentoService abastecimentoService;

    @MockBean
    private ViaturaService viaturaService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private LoginRateLimitingService loginRateLimitingService;

    private Abastecimento abastecimento;
    private Viatura viatura;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");
        viatura.setKmAtual(50000);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Operador");
        usuario.setLogin("operador");
        usuario.setPerfil(Perfil.AGENTE);

        abastecimento = new Abastecimento();
        abastecimento.setId(1L);
        abastecimento.setViatura(viatura);
        abastecimento.setKmAtual(50100);
        abastecimento.setLitros(new BigDecimal("45.50"));
        abastecimento.setValorTotal(new BigDecimal("250.00"));
        abastecimento.setTipoCombustivel(TipoCombustivel.GASOLINA);
        abastecimento.setPosto("Posto Shell");
        abastecimento.setDataHora(LocalDateTime.now());
        abastecimento.setResponsavel(usuario);
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @WithMockUser
        @DisplayName("Deve listar todos os abastecimentos")
        void deveListarTodosAbastecimentos() throws Exception {
            when(abastecimentoService.listarTodos()).thenReturn(Arrays.asList(abastecimento));
            when(abastecimentoService.getTotalGastoMes()).thenReturn(new BigDecimal("1500.00"));
            when(abastecimentoService.getTotalLitrosMes()).thenReturn(new BigDecimal("275.00"));
            when(abastecimentoService.getGastoPorViaturaMes()).thenReturn(new HashMap<>());

            mockMvc.perform(get("/abastecimentos"))
                .andExpect(status().isOk())
                .andExpect(view().name("abastecimentos/lista"))
                .andExpect(model().attributeExists("abastecimentos"))
                .andExpect(model().attributeExists("totalGastoMes"))
                .andExpect(model().attributeExists("totalLitrosMes"))
                .andExpect(model().attributeExists("gastoPorViatura"));

            verify(abastecimentoService).listarTodos();
        }

        @Test
        @WithMockUser
        @DisplayName("Deve listar abastecimentos por viatura")
        void deveListarAbastecimentosPorViatura() throws Exception {
            when(abastecimentoService.listarPorViatura(1L)).thenReturn(Arrays.asList(abastecimento));
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(abastecimentoService.calcularConsumoMedio(1L)).thenReturn(new BigDecimal("8.5"));

            mockMvc.perform(get("/abastecimentos/viatura/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("abastecimentos/lista"))
                .andExpect(model().attributeExists("abastecimentos"))
                .andExpect(model().attributeExists("viatura"))
                .andExpect(model().attributeExists("consumoMedio"));

            verify(abastecimentoService).listarPorViatura(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Formulario")
    class FormularioTests {

        @Test
        @WithMockUser
        @DisplayName("Deve exibir formulario de novo abastecimento")
        void deveExibirFormularioNovo() throws Exception {
            when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));

            mockMvc.perform(get("/abastecimentos/novo"))
                .andExpect(status().isOk())
                .andExpect(view().name("abastecimentos/form"))
                .andExpect(model().attributeExists("abastecimento"))
                .andExpect(model().attributeExists("viaturas"))
                .andExpect(model().attributeExists("tiposCombustivel"));
        }

        @Test
        @WithMockUser
        @DisplayName("Deve exibir formulario com viatura pre-selecionada")
        void deveExibirFormularioComViaturaSelecionada() throws Exception {
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));

            mockMvc.perform(get("/abastecimentos/novo")
                    .param("viaturaId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("abastecimentos/form"))
                .andExpect(model().attributeExists("abastecimento"));

            verify(viaturaService).buscarPorId(1L);
        }

        @Test
        @WithMockUser
        @DisplayName("Deve exibir formulario de edicao")
        void deveExibirFormularioEdicao() throws Exception {
            when(abastecimentoService.buscarPorId(1L)).thenReturn(Optional.of(abastecimento));
            when(viaturaService.listarAtivas()).thenReturn(Arrays.asList(viatura));

            mockMvc.perform(get("/abastecimentos/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("abastecimentos/form"))
                .andExpect(model().attributeExists("abastecimento"))
                .andExpect(model().attributeExists("viaturas"));

            verify(abastecimentoService).buscarPorId(1L);
        }
    }

    @Nested
    @DisplayName("Testes de Salvamento")
    class SalvamentoTests {

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve salvar novo abastecimento")
        void deveSalvarNovoAbastecimento() throws Exception {
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(abastecimentoService.salvar(any(Abastecimento.class))).thenReturn(abastecimento);

            mockMvc.perform(post("/abastecimentos/salvar")
                    .with(csrf())
                    .param("viaturaId", "1")
                    .param("litros", "45.50")
                    .param("valorTotal", "250.00")
                    .param("kmAtual", "50100")
                    .param("posto", "Posto Shell")
                    .param("tipoCombustivel", "GASOLINA"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/abastecimentos"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(abastecimentoService).salvar(any(Abastecimento.class));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve salvar abastecimento sem valor total")
        void deveSalvarAbastecimentoSemValorTotal() throws Exception {
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(abastecimentoService.salvar(any(Abastecimento.class))).thenReturn(abastecimento);

            mockMvc.perform(post("/abastecimentos/salvar")
                    .with(csrf())
                    .param("viaturaId", "1")
                    .param("litros", "45.50")
                    .param("kmAtual", "50100")
                    .param("tipoCombustivel", "ETANOL"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/abastecimentos"));

            verify(abastecimentoService).salvar(any(Abastecimento.class));
        }

        @Test
        @WithMockUser(username = "operador")
        @DisplayName("Deve salvar abastecimento com observacao")
        void deveSalvarAbastecimentoComObservacao() throws Exception {
            when(viaturaService.buscarPorId(1L)).thenReturn(Optional.of(viatura));
            when(usuarioService.buscarPorLogin("operador")).thenReturn(Optional.of(usuario));
            when(abastecimentoService.salvar(any(Abastecimento.class))).thenReturn(abastecimento);

            mockMvc.perform(post("/abastecimentos/salvar")
                    .with(csrf())
                    .param("viaturaId", "1")
                    .param("litros", "45.50")
                    .param("kmAtual", "50100")
                    .param("observacao", "Abastecimento de rotina"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/abastecimentos"));

            verify(abastecimentoService).salvar(any(Abastecimento.class));
        }
    }

    @Nested
    @DisplayName("Testes de Exclusao")
    class ExclusaoTests {

        @Test
        @WithMockUser
        @DisplayName("Deve excluir abastecimento")
        void deveExcluirAbastecimento() throws Exception {
            doNothing().when(abastecimentoService).excluir(1L);

            mockMvc.perform(post("/abastecimentos/excluir/1")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/abastecimentos"))
                .andExpect(flash().attributeExists("mensagem"));

            verify(abastecimentoService).excluir(1L);
        }
    }
}
