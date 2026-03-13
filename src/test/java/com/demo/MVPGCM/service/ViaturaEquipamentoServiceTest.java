package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.service.ViaturaEquipamentoService;
import com.demo.MVPGCM.modules.frota.model.ViaturaEquipamento;
import com.demo.MVPGCM.modules.frota.model.TipoEquipamento;
import com.demo.MVPGCM.modules.frota.repository.ViaturaEquipamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ViaturaEquipamentoService")
class ViaturaEquipamentoServiceTest {

    @Mock
    private ViaturaEquipamentoRepository equipamentoRepository;

    @InjectMocks
    private ViaturaEquipamentoService equipamentoService;

    private Viatura viatura;
    private ViaturaEquipamento extintor;
    private ViaturaEquipamento triangulo;
    private ViaturaEquipamento primeirosSocorros;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");

        extintor = new ViaturaEquipamento();
        extintor.setId(1L);
        extintor.setViatura(viatura);
        extintor.setTipo(TipoEquipamento.EXTINTOR);
        extintor.setDescricao("Extintor ABC 4kg");
        extintor.setOperacional(true);
        extintor.setDataValidade(LocalDate.now().plusMonths(6));

        triangulo = new ViaturaEquipamento();
        triangulo.setId(2L);
        triangulo.setViatura(viatura);
        triangulo.setTipo(TipoEquipamento.TRIANGULO);
        triangulo.setDescricao("Triangulo de seguranca");
        triangulo.setOperacional(true);

        primeirosSocorros = new ViaturaEquipamento();
        primeirosSocorros.setId(3L);
        primeirosSocorros.setViatura(viatura);
        primeirosSocorros.setTipo(TipoEquipamento.KIT_PRIMEIROS_SOCORROS);
        primeirosSocorros.setDescricao("Kit completo");
        primeirosSocorros.setOperacional(false);
        primeirosSocorros.setDataValidade(LocalDate.now().minusDays(10));
    }

    @Nested
    @DisplayName("Testes de Listagem")
    class ListagemTests {

        @Test
        @DisplayName("Deve listar todos os equipamentos")
        void deveListarTodos() {
            when(equipamentoRepository.findAll())
                .thenReturn(Arrays.asList(extintor, triangulo, primeirosSocorros));

            List<ViaturaEquipamento> resultado = equipamentoService.listarTodos();

            assertEquals(3, resultado.size());
        }

        @Test
        @DisplayName("Deve listar equipamentos por viatura")
        void deveListarPorViatura() {
            when(equipamentoRepository.findByViaturaIdOrderByTipoAsc(1L))
                .thenReturn(Arrays.asList(extintor, triangulo));

            List<ViaturaEquipamento> resultado = equipamentoService.listarPorViatura(1L);

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("Deve listar equipamentos operacionais por viatura")
        void deveListarOperacionaisPorViatura() {
            when(equipamentoRepository.findByViaturaIdAndOperacionalTrue(1L))
                .thenReturn(Arrays.asList(extintor, triangulo));

            List<ViaturaEquipamento> resultado = equipamentoService.listarOperacionaisPorViatura(1L);

            assertEquals(2, resultado.size());
            assertTrue(resultado.stream().allMatch(ViaturaEquipamento::getOperacional));
        }

        @Test
        @DisplayName("Deve listar equipamentos vencidos")
        void deveListarVencidos() {
            when(equipamentoRepository.findVencidos(any(LocalDate.class)))
                .thenReturn(Arrays.asList(primeirosSocorros));

            List<ViaturaEquipamento> resultado = equipamentoService.listarVencidos();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar equipamentos proximos de vencer")
        void deveListarProximosVencer() {
            when(equipamentoRepository.findProximosVencer(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(extintor));

            List<ViaturaEquipamento> resultado = equipamentoService.listarProximosVencer();

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve listar equipamentos nao operacionais")
        void deveListarNaoOperacionais() {
            when(equipamentoRepository.findByOperacionalFalse())
                .thenReturn(Arrays.asList(primeirosSocorros));

            List<ViaturaEquipamento> resultado = equipamentoService.listarNaoOperacionais();

            assertEquals(1, resultado.size());
        }
    }

    @Nested
    @DisplayName("Testes de Busca")
    class BuscaTests {

        @Test
        @DisplayName("Deve buscar equipamento por ID")
        void deveBuscarPorId() {
            when(equipamentoRepository.findById(1L)).thenReturn(Optional.of(extintor));

            Optional<ViaturaEquipamento> resultado = equipamentoService.buscarPorId(1L);

            assertTrue(resultado.isPresent());
            assertEquals(TipoEquipamento.EXTINTOR, resultado.get().getTipo());
        }

        @Test
        @DisplayName("Deve retornar vazio quando equipamento nao encontrado")
        void deveRetornarVazioQuandoNaoEncontrado() {
            when(equipamentoRepository.findById(999L)).thenReturn(Optional.empty());

            Optional<ViaturaEquipamento> resultado = equipamentoService.buscarPorId(999L);

            assertTrue(resultado.isEmpty());
        }
    }

    @Nested
    @DisplayName("Testes de CRUD")
    class CrudTests {

        @Test
        @DisplayName("Deve salvar equipamento")
        void deveSalvarEquipamento() {
            when(equipamentoRepository.save(any(ViaturaEquipamento.class)))
                .thenAnswer(inv -> {
                    ViaturaEquipamento e = inv.getArgument(0);
                    e.setId(4L);
                    return e;
                });

            ViaturaEquipamento novoEquipamento = new ViaturaEquipamento();
            novoEquipamento.setViatura(viatura);
            novoEquipamento.setTipo(TipoEquipamento.SIRENE);
            novoEquipamento.setDescricao("Sirene principal");

            ViaturaEquipamento resultado = equipamentoService.salvar(novoEquipamento);

            assertNotNull(resultado.getId());
            verify(equipamentoRepository).save(novoEquipamento);
        }

        @Test
        @DisplayName("Deve excluir equipamento")
        void deveExcluirEquipamento() {
            doNothing().when(equipamentoRepository).deleteById(1L);

            equipamentoService.excluir(1L);

            verify(equipamentoRepository).deleteById(1L);
        }

        @Test
        @DisplayName("Deve marcar como operacional")
        void deveMarcarComoOperacional() {
            primeirosSocorros.setOperacional(false);
            when(equipamentoRepository.findById(3L)).thenReturn(Optional.of(primeirosSocorros));
            when(equipamentoRepository.save(any(ViaturaEquipamento.class))).thenReturn(primeirosSocorros);

            equipamentoService.marcarOperacional(3L, true);

            assertTrue(primeirosSocorros.getOperacional());
        }

        @Test
        @DisplayName("Deve marcar como nao operacional")
        void deveMarcarComoNaoOperacional() {
            when(equipamentoRepository.findById(1L)).thenReturn(Optional.of(extintor));
            when(equipamentoRepository.save(any(ViaturaEquipamento.class))).thenReturn(extintor);

            equipamentoService.marcarOperacional(1L, false);

            assertFalse(extintor.getOperacional());
        }
    }

    @Nested
    @DisplayName("Testes de Contagem")
    class ContagemTests {

        @Test
        @DisplayName("Deve contar equipamentos por viatura")
        void deveContarPorViatura() {
            when(equipamentoRepository.countByViaturaId(1L)).thenReturn(5L);

            long resultado = equipamentoService.contarPorViatura(1L);

            assertEquals(5L, resultado);
        }

        @Test
        @DisplayName("Deve retornar problemas por viatura")
        void deveRetornarProblemasPorViatura() {
            List<Object[]> dados = new ArrayList<>();
            dados.add(new Object[]{1L, 2L});
            dados.add(new Object[]{2L, 1L});

            when(equipamentoRepository.countProblemasPorViatura(any(LocalDate.class)))
                .thenReturn(dados);

            Map<Long, Long> resultado = equipamentoService.getProblemasPorViatura();

            assertEquals(2L, resultado.get(1L));
            assertEquals(1L, resultado.get(2L));
        }
    }

    @Nested
    @DisplayName("Testes de Alertas")
    class AlertasTests {

        @Test
        @DisplayName("Deve retornar alertas de equipamentos")
        void deveRetornarAlertas() {
            when(equipamentoRepository.findVencidos(any(LocalDate.class)))
                .thenReturn(Arrays.asList(primeirosSocorros));
            when(equipamentoRepository.findProximosVencer(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(extintor));
            when(equipamentoRepository.findByOperacionalFalse())
                .thenReturn(Arrays.asList(primeirosSocorros));

            Map<String, Object> resultado = equipamentoService.getAlertas();

            assertEquals(1, resultado.get("vencidos"));
            assertEquals(1, resultado.get("proximosVencer"));
            assertEquals(1, resultado.get("naoOperacionais"));
        }
    }

    @Nested
    @DisplayName("Testes de Tipos")
    class TiposTests {

        @Test
        @DisplayName("Deve retornar todos os tipos de equipamento")
        void deveRetornarTipos() {
            TipoEquipamento[] tipos = equipamentoService.getTipos();

            assertNotNull(tipos);
            assertTrue(tipos.length > 0);
            assertEquals(TipoEquipamento.values().length, tipos.length);
        }
    }
}
