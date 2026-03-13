package com.demo.MVPGCM.repository;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.talao.repository.TalaoRepository;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import com.demo.MVPGCM.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Testes do TalaoRepository")
class TalaoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TalaoRepository talaoRepository;

    private Natureza natureza;
    private Viatura viatura;
    private Gcm gcm;
    private Usuario operador;
    private Talao talao;

    @BeforeEach
    void setUp() {
        // Criar natureza
        natureza = new Natureza();
        natureza.setNome("Patrulhamento Preventivo");
        natureza.setDescricao("Z15 - Patrulhamento Preventivo");
        natureza.setAtivo(true);
        entityManager.persist(natureza);

        // Criar viatura
        viatura = new Viatura();
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");
        viatura.setModelo("Chevrolet Spin");
        viatura.setAtivo(true);
        entityManager.persist(viatura);

        // Criar GCM
        gcm = new Gcm();
        gcm.setMatricula("001");
        gcm.setNome("Silva");
        gcm.setAtivo(true);
        entityManager.persist(gcm);

        // Criar operador
        operador = new Usuario();
        operador.setNome("Operador Teste");
        operador.setLogin("operador");
        operador.setSenha("senha123");
        operador.setPerfil(Perfil.AGENTE);
        operador.setAtivo(true);
        entityManager.persist(operador);

        // Criar talao
        talao = new Talao();
        talao.setNumero("20/02/2026-001");
        talao.setNatureza(natureza);
        talao.setViatura(viatura);
        talao.setGcmSolicitante(gcm);
        talao.setOperador(operador);
        talao.setLocal("Rua Principal, Centro");
        talao.setKmInicial(10000);
        talao.setDataHoraAbertura(LocalDateTime.now());
        talao.setStatus(StatusTalao.ABERTO);
        entityManager.persist(talao);

        entityManager.flush();
    }

    @Test
    @DisplayName("Deve salvar e buscar talao por ID")
    void deveSalvarEBuscarPorId() {
        // Act
        Talao encontrado = talaoRepository.findById(talao.getId()).orElse(null);

        // Assert
        assertNotNull(encontrado);
        assertEquals("20/02/2026-001", encontrado.getNumero());
        assertEquals("Rua Principal, Centro", encontrado.getLocal());
    }

    @Test
    @DisplayName("Deve listar taloes por status")
    void deveListarPorStatus() {
        // Act
        List<Talao> abertos = talaoRepository.findByStatus(StatusTalao.ABERTO);
        List<Talao> fechados = talaoRepository.findByStatus(StatusTalao.FECHADO);

        // Assert
        assertEquals(1, abertos.size());
        assertEquals(0, fechados.size());
    }

    @Test
    @DisplayName("Deve listar taloes ordenados por data")
    void deveListarOrdenadosPorData() {
        // Arrange - criar mais um talao
        Talao talao2 = new Talao();
        talao2.setNumero("20/02/2026-002");
        talao2.setNatureza(natureza);
        talao2.setViatura(viatura);
        talao2.setGcmSolicitante(gcm);
        talao2.setOperador(operador);
        talao2.setLocal("Praca Central");
        talao2.setKmInicial(10500);
        talao2.setDataHoraAbertura(LocalDateTime.now().plusMinutes(30));
        talao2.setStatus(StatusTalao.ABERTO);
        entityManager.persist(talao2);
        entityManager.flush();

        // Act
        List<Talao> resultado = talaoRepository.findAllByOrderByDataHoraAberturaDesc();

        // Assert
        assertEquals(2, resultado.size());
        // O mais recente deve vir primeiro
        assertEquals("20/02/2026-002", resultado.get(0).getNumero());
    }

    @Test
    @DisplayName("Deve contar taloes por status")
    void deveContarPorStatus() {
        // Act
        long abertos = talaoRepository.countByStatus(StatusTalao.ABERTO);
        long fechados = talaoRepository.countByStatus(StatusTalao.FECHADO);

        // Assert
        assertEquals(1, abertos);
        assertEquals(0, fechados);
    }

    @Test
    @DisplayName("Deve buscar taloes por periodo")
    void deveBuscarPorPeriodo() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.now().minusHours(1);
        LocalDateTime fim = LocalDateTime.now().plusHours(1);

        // Act
        List<Talao> resultado = talaoRepository.findByDataHoraAberturaBetween(inicio, fim);

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve buscar taloes por operador")
    void deveBuscarPorOperador() {
        // Act
        List<Talao> resultado = talaoRepository.findByOperadorIdOrderByDataHoraAberturaDesc(operador.getId());

        // Assert
        assertEquals(1, resultado.size());
        assertEquals(operador.getId(), resultado.get(0).getOperador().getId());
    }

    @Test
    @DisplayName("Deve buscar taloes por numero")
    void deveBuscarPorNumero() {
        // Act
        List<Talao> resultado = talaoRepository.findByNumeroContainingIgnoreCase("001");

        // Assert
        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).getNumero().contains("001"));
    }

    @Test
    @DisplayName("Deve paginar taloes fechados")
    void devePaginarTaloesFechados() {
        // Arrange - fechar talao
        talao.setStatus(StatusTalao.FECHADO);
        talao.setDataHoraFechamento(LocalDateTime.now());
        talao.setKmFinal(10050);
        entityManager.persist(talao);
        entityManager.flush();

        // Act
        Page<Talao> pagina = talaoRepository.findByStatusOrderByDataHoraAberturaDesc(
            StatusTalao.FECHADO, PageRequest.of(0, 10));

        // Assert
        assertEquals(1, pagina.getTotalElements());
        assertEquals(1, pagina.getContent().size());
    }

    @Test
    @DisplayName("Deve contar taloes por data")
    void deveContarPorData() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime fim = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

        // Act
        long count = talaoRepository.countByDataHoraAberturaBetween(inicio, fim);

        // Assert
        assertEquals(1, count);
    }

    @Test
    @DisplayName("Deve buscar top 10 fechados")
    void deveBuscarTop10Fechados() {
        // Arrange - fechar talao
        talao.setStatus(StatusTalao.FECHADO);
        talao.setDataHoraFechamento(LocalDateTime.now());
        talao.setKmFinal(10050);
        entityManager.persist(talao);
        entityManager.flush();

        // Act
        List<Talao> resultado = talaoRepository.findTop10ByStatusOrderByDataHoraFechamentoDesc(StatusTalao.FECHADO);

        // Assert
        assertFalse(resultado.isEmpty());
        assertEquals(StatusTalao.FECHADO, resultado.get(0).getStatus());
    }

    @Test
    @DisplayName("Deve buscar com filtros paginado")
    void deveBuscarComFiltrosPaginado() {
        // Arrange - fechar talao
        talao.setStatus(StatusTalao.FECHADO);
        talao.setDataHoraFechamento(LocalDateTime.now());
        talao.setKmFinal(10050);
        entityManager.persist(talao);
        entityManager.flush();

        LocalDateTime inicio = LocalDateTime.now().minusDays(1);
        LocalDateTime fim = LocalDateTime.now().plusDays(1);

        // Act
        Page<Talao> resultado = talaoRepository.findComFiltros(
            StatusTalao.FECHADO,
            operador.getId(),
            natureza.getId(),
            viatura.getId(),
            inicio,
            fim,
            PageRequest.of(0, 10)
        );

        // Assert
        assertEquals(1, resultado.getTotalElements());
    }

    @Test
    @DisplayName("Deve buscar geral por texto")
    void deveBuscarGeralPorTexto() {
        // Act
        List<Talao> resultado = talaoRepository.buscarGeral("Principal");

        // Assert
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando nenhum talao encontrado")
    void deveRetornarListaVaziaQuandoNaoEncontrado() {
        // Act
        List<Talao> resultado = talaoRepository.buscarGeral("TEXTO_INEXISTENTE");

        // Assert
        assertTrue(resultado.isEmpty());
    }
}
