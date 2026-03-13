package com.demo.MVPGCM.repository;
import com.demo.MVPGCM.modules.frota.repository.ManutencaoRepository;

import com.demo.MVPGCM.modules.frota.model.Manutencao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.frota.model.StatusViatura;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Testes do ManutencaoRepository")
class ManutencaoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ManutencaoRepository manutencaoRepository;

    private Viatura viatura;

    @BeforeEach
    void setUp() {
        viatura = new Viatura();
        viatura.setPrefixo("J01");
        viatura.setPlaca("ABC-1234");
        viatura.setModelo("Spin");
        viatura.setAnoFabricacao(2023);
        viatura.setStatus(StatusViatura.OPERACIONAL);
        viatura.setAtivo(true);
        viatura = entityManager.persistAndFlush(viatura);
    }

    @Test
    @DisplayName("Deve salvar e buscar manutenção")
    void deveSalvarEBuscarManutencao() {
        // Arrange
        Manutencao manutencao = criarManutencao("Troca de Óleo", LocalDate.now(), false);

        // Act
        Manutencao salva = manutencaoRepository.save(manutencao);
        entityManager.flush();
        entityManager.clear();

        // Assert
        Manutencao encontrada = manutencaoRepository.findById(salva.getId()).orElse(null);
        assertNotNull(encontrada);
        assertEquals("Troca de Óleo", encontrada.getTipo());
    }

    @Test
    @DisplayName("Deve listar manutenções ordenadas por data decrescente")
    void deveListarOrdenadasPorData() {
        // Arrange
        criarEPersistirManutencao("Troca de Óleo", LocalDate.now().minusDays(5), true);
        criarEPersistirManutencao("Freios", LocalDate.now().minusDays(2), true);
        criarEPersistirManutencao("Revisão", LocalDate.now(), false);

        // Act
        List<Manutencao> resultado = manutencaoRepository.findAllByOrderByDataDesc();

        // Assert
        assertEquals(3, resultado.size());
        assertEquals("Revisão", resultado.get(0).getTipo()); // Mais recente primeiro
        assertEquals("Troca de Óleo", resultado.get(2).getTipo()); // Mais antiga por último
    }

    @Test
    @DisplayName("Deve listar manutenções pendentes ordenadas por data crescente")
    void deveListarPendentes() {
        // Arrange
        criarEPersistirManutencao("Concluída 1", LocalDate.now().minusDays(10), true);
        criarEPersistirManutencao("Pendente 1", LocalDate.now().minusDays(5), false);
        criarEPersistirManutencao("Pendente 2", LocalDate.now(), false);

        // Act
        List<Manutencao> resultado = manutencaoRepository.findByConcluidaFalseOrderByDataAsc();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals("Pendente 1", resultado.get(0).getTipo()); // Data mais antiga primeiro
    }

    @Test
    @DisplayName("Deve listar manutenções por viatura")
    void deveListarPorViatura() {
        // Arrange
        Viatura outraViatura = new Viatura();
        outraViatura.setPrefixo("J02");
        outraViatura.setPlaca("XYZ-9876");
        outraViatura.setModelo("Duster");
        outraViatura.setAnoFabricacao(2022);
        outraViatura.setStatus(StatusViatura.OPERACIONAL);
        outraViatura.setAtivo(true);
        outraViatura = entityManager.persistAndFlush(outraViatura);

        criarEPersistirManutencao("Manutenção J01", LocalDate.now(), false);

        Manutencao mOutra = new Manutencao();
        mOutra.setViatura(outraViatura);
        mOutra.setTipo("Manutenção J02");
        mOutra.setCategoria("CORRETIVA");
        mOutra.setPrioridade("MEDIA");
        mOutra.setData(LocalDate.now());
        mOutra.setConcluida(false);
        entityManager.persistAndFlush(mOutra);

        // Act
        List<Manutencao> resultado = manutencaoRepository.findByViaturaIdOrderByDataDesc(viatura.getId());

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Manutenção J01", resultado.get(0).getTipo());
    }

    @Test
    @DisplayName("Deve encontrar manutenções atrasadas")
    void deveEncontrarAtrasadas() {
        // Arrange
        Manutencao atrasada = criarManutencao("Atrasada", LocalDate.now().minusDays(10), false);
        atrasada.setDataPrevisao(LocalDate.now().minusDays(5)); // Previsão no passado
        entityManager.persistAndFlush(atrasada);

        Manutencao noPrazo = criarManutencao("No Prazo", LocalDate.now(), false);
        noPrazo.setDataPrevisao(LocalDate.now().plusDays(10)); // Previsão no futuro
        entityManager.persistAndFlush(noPrazo);

        // Act
        List<Manutencao> resultado = manutencaoRepository.findAtrasadas(LocalDate.now());

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Atrasada", resultado.get(0).getTipo());
    }

    @Test
    @DisplayName("Deve encontrar manutenções próximas a vencer")
    void deveEncontrarProximasVencer() {
        // Arrange
        Manutencao proxima = criarManutencao("Próxima", LocalDate.now(), false);
        proxima.setDataPrevisao(LocalDate.now().plusDays(3)); // Vence em 3 dias
        entityManager.persistAndFlush(proxima);

        Manutencao distante = criarManutencao("Distante", LocalDate.now(), false);
        distante.setDataPrevisao(LocalDate.now().plusDays(30)); // Vence em 30 dias
        entityManager.persistAndFlush(distante);

        // Act
        List<Manutencao> resultado = manutencaoRepository.findProximasVencer(
                LocalDate.now(),
                LocalDate.now().plusDays(7)
        );

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Próxima", resultado.get(0).getTipo());
    }

    @Test
    @DisplayName("Deve contar manutenções por viatura")
    void deveContarPorViatura() {
        // Arrange
        criarEPersistirManutencao("Manutenção 1", LocalDate.now().minusDays(10), true);
        criarEPersistirManutencao("Manutenção 2", LocalDate.now().minusDays(5), true);
        criarEPersistirManutencao("Manutenção 3", LocalDate.now(), false);

        // Act
        long count = manutencaoRepository.countByViaturaId(viatura.getId());

        // Assert
        assertEquals(3, count);
    }

    @Test
    @DisplayName("Deve somar custo total após data")
    void deveSomarCustoAposData() {
        // Arrange
        Manutencao m1 = criarManutencao("M1", LocalDate.now().minusDays(5), true);
        m1.setCusto(new BigDecimal("100.00"));
        entityManager.persistAndFlush(m1);

        Manutencao m2 = criarManutencao("M2", LocalDate.now(), true);
        m2.setCusto(new BigDecimal("250.50"));
        entityManager.persistAndFlush(m2);

        Manutencao antiga = criarManutencao("Antiga", LocalDate.now().minusDays(60), true);
        antiga.setCusto(new BigDecimal("500.00"));
        entityManager.persistAndFlush(antiga);

        // Act
        BigDecimal total = manutencaoRepository.sumCustoAfter(LocalDate.now().minusDays(30));

        // Assert
        assertNotNull(total);
        assertEquals(new BigDecimal("350.50"), total);
    }

    @Test
    @DisplayName("Deve listar manutenções agendadas")
    void deveListarAgendadas() {
        // Arrange - Manutenção agendada (sem data de execução, mas com data de previsão futura)
        Manutencao agendada = criarManutencao("Agendada", LocalDate.now().minusDays(1), false);
        agendada.setDataPrevisao(LocalDate.now().plusDays(7));
        entityManager.persistAndFlush(agendada);

        Manutencao semAgendamento = criarManutencao("Sem Agendamento", LocalDate.now(), false);
        // Não define dataPrevisao - não é agendada
        entityManager.persistAndFlush(semAgendamento);

        // Act
        List<Manutencao> resultado = manutencaoRepository.findAgendadas();

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Agendada", resultado.get(0).getTipo());
    }

    @Test
    @DisplayName("Deve aplicar filtros combinados")
    void deveAplicarFiltrosCombinados() {
        // Arrange
        criarEPersistirManutencao("Troca de Óleo", LocalDate.now().minusDays(5), false);
        criarEPersistirManutencao("Freios", LocalDate.now().minusDays(3), true);

        Manutencao preventiva = criarManutencao("Revisão", LocalDate.now(), false);
        preventiva.setCategoria("PREVENTIVA");
        entityManager.persistAndFlush(preventiva);

        // Act - Filtrar por não concluídas
        List<Manutencao> pendentes = manutencaoRepository.findComFiltros(
                null, null, null, false, null, null
        );

        // Assert
        assertEquals(2, pendentes.size());

        // Act - Filtrar por categoria PREVENTIVA
        List<Manutencao> preventivas = manutencaoRepository.findComFiltros(
                null, null, "PREVENTIVA", null, null, null
        );

        // Assert
        assertEquals(1, preventivas.size());
        assertEquals("Revisão", preventivas.get(0).getTipo());
    }

    // Métodos auxiliares

    private Manutencao criarManutencao(String tipo, LocalDate data, boolean concluida) {
        Manutencao m = new Manutencao();
        m.setViatura(viatura);
        m.setTipo(tipo);
        m.setCategoria("CORRETIVA");
        m.setPrioridade("MEDIA");
        m.setData(data);
        m.setConcluida(concluida);
        return m;
    }

    private void criarEPersistirManutencao(String tipo, LocalDate data, boolean concluida) {
        Manutencao m = criarManutencao(tipo, data, concluida);
        entityManager.persistAndFlush(m);
    }
}
