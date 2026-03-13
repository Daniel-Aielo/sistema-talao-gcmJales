package com.demo.MVPGCM.repository;
import com.demo.MVPGCM.modules.armamento.model.Arma;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import com.demo.MVPGCM.modules.efetivo.model.SituacaoGcm;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.efetivo.model.PostoGcm;

import com.demo.MVPGCM.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Testes do GcmRepository")
class GcmRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private GcmRepository gcmRepository;

    private Gcm gcm1;
    private Gcm gcm2;
    private Gcm gcm3;

    @BeforeEach
    void setUp() {
        // GCM 1 - Ativo, Operacional, com porte
        gcm1 = new Gcm();
        gcm1.setMatricula("001");
        gcm1.setNome("Joao Silva");
        gcm1.setPosto(PostoGcm.GCM);
        gcm1.setSituacao(SituacaoGcm.ATIVO);
        gcm1.setLotacao("Operacional");
        gcm1.setAtivo(true);
        gcm1.setCpf("111.111.111-11");
        gcm1.setDataAdmissao(LocalDate.of(2020, 1, 15));
        gcm1.setDataNascimento(LocalDate.of(1990, 5, 20));
        gcm1.setCnhCategoria("AB");
        gcm1.setCnhValidade(LocalDate.now().plusMonths(6));
        gcm1.setPossuiPorteArma(true);
        gcm1.setValidadePorte(LocalDate.now().plusMonths(12));
        gcm1.setAptoServicoArmado(true);
        entityManager.persist(gcm1);

        // GCM 2 - Ativo, Administrativo, sem porte
        gcm2 = new Gcm();
        gcm2.setMatricula("002");
        gcm2.setNome("Maria Santos");
        gcm2.setPosto(PostoGcm.INSPETOR);
        gcm2.setSituacao(SituacaoGcm.ATIVO);
        gcm2.setLotacao("Administrativo");
        gcm2.setAtivo(true);
        gcm2.setCpf("222.222.222-22");
        gcm2.setCnhCategoria("B");
        gcm2.setCnhValidade(LocalDate.now().plusYears(2));
        gcm2.setPossuiPorteArma(false);
        gcm2.setAptoServicoArmado(false);
        entityManager.persist(gcm2);

        // GCM 3 - Inativo (demitido)
        gcm3 = new Gcm();
        gcm3.setMatricula("003");
        gcm3.setNome("Pedro Oliveira");
        gcm3.setPosto(PostoGcm.GCM);
        gcm3.setSituacao(SituacaoGcm.DEMITIDO);
        gcm3.setLotacao("Operacional");
        gcm3.setAtivo(false);
        gcm3.setPossuiPorteArma(false);
        gcm3.setAptoServicoArmado(false);
        entityManager.persist(gcm3);

        entityManager.flush();
    }

    // ==================== TESTES DE BUSCA BASICA ====================

    @Nested
    @DisplayName("Testes de Busca Basica")
    class BuscaBasicaTests {

        @Test
        @DisplayName("Deve encontrar todos os GCMs")
        void deveEncontrarTodos() {
            List<Gcm> resultado = gcmRepository.findAll();

            assertEquals(3, resultado.size());
        }

        @Test
        @DisplayName("Deve encontrar apenas GCMs ativos ordenados por nome")
        void deveEncontrarApenasAtivosOrdenados() {
            List<Gcm> resultado = gcmRepository.findByAtivoTrueOrderByNomeAsc();

            assertEquals(2, resultado.size());
            assertEquals("Joao Silva", resultado.get(0).getNome());
            assertEquals("Maria Santos", resultado.get(1).getNome());
        }

        @Test
        @DisplayName("Deve encontrar todos ordenados por nome")
        void deveEncontrarTodosOrdenados() {
            List<Gcm> resultado = gcmRepository.findAllByOrderByNomeAsc();

            assertEquals(3, resultado.size());
            assertEquals("Joao Silva", resultado.get(0).getNome());
            assertEquals("Maria Santos", resultado.get(1).getNome());
            assertEquals("Pedro Oliveira", resultado.get(2).getNome());
        }

        @Test
        @DisplayName("Deve verificar se matricula existe")
        void deveVerificarSeMatriculaExiste() {
            assertTrue(gcmRepository.existsByMatricula("001"));
            assertFalse(gcmRepository.existsByMatricula("999"));
        }

        @Test
        @DisplayName("Deve encontrar GCM por matricula")
        void deveEncontrarPorMatricula() {
            Optional<Gcm> resultado = gcmRepository.findByMatricula("001");

            assertTrue(resultado.isPresent());
            assertEquals("Joao Silva", resultado.get().getNome());
        }

        @Test
        @DisplayName("Deve retornar vazio para matricula inexistente")
        void deveRetornarVazioParaMatriculaInexistente() {
            Optional<Gcm> resultado = gcmRepository.findByMatricula("999");

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve encontrar GCM por CPF")
        void deveEncontrarPorCpf() {
            Optional<Gcm> resultado = gcmRepository.findByCpf("111.111.111-11");

            assertTrue(resultado.isPresent());
            assertEquals("001", resultado.get().getMatricula());
        }
    }

    // ==================== TESTES DE BUSCA POR SITUACAO ====================

    @Nested
    @DisplayName("Testes de Busca por Situacao")
    class BuscaPorSituacaoTests {

        @Test
        @DisplayName("Deve encontrar GCMs por situacao")
        void deveEncontrarPorSituacao() {
            List<Gcm> ativos = gcmRepository.findBySituacaoAndAtivoTrue(SituacaoGcm.ATIVO);

            assertEquals(2, ativos.size());
        }

        @Test
        @DisplayName("Deve encontrar GCMs disponiveis")
        void deveEncontrarDisponiveis() {
            List<Gcm> disponiveis = gcmRepository.findDisponiveis();

            assertEquals(2, disponiveis.size());
        }

        @Test
        @DisplayName("Deve retornar lista vazia para situacao sem GCMs")
        void deveRetornarListaVaziaParaSituacaoSemGcms() {
            List<Gcm> resultado = gcmRepository.findBySituacaoAndAtivoTrue(SituacaoGcm.FERIAS);

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve encontrar GCMs com multiplas situacoes")
        void deveEncontrarComMultiplasSituacoes() {
            // Adicionar GCM de ferias
            Gcm gcmFerias = new Gcm();
            gcmFerias.setMatricula("004");
            gcmFerias.setNome("Ana Costa");
            gcmFerias.setSituacao(SituacaoGcm.FERIAS);
            gcmFerias.setAtivo(true);
            gcmFerias.setPossuiPorteArma(false);
            gcmFerias.setAptoServicoArmado(false);
            entityManager.persist(gcmFerias);
            entityManager.flush();

            List<SituacaoGcm> situacoes = List.of(SituacaoGcm.ATIVO, SituacaoGcm.FERIAS);
            List<Gcm> resultado = gcmRepository.findBySituacaoInAndAtivoTrue(situacoes);

            assertEquals(3, resultado.size());
        }
    }

    // ==================== TESTES DE BUSCA POR POSTO ====================

    @Nested
    @DisplayName("Testes de Busca por Posto")
    class BuscaPorPostoTests {

        @Test
        @DisplayName("Deve encontrar GCMs por posto")
        void deveEncontrarPorPosto() {
            List<Gcm> gcms = gcmRepository.findByPostoAndAtivoTrue(PostoGcm.GCM);

            assertEquals(1, gcms.size());
            assertEquals("001", gcms.get(0).getMatricula());
        }

        @Test
        @DisplayName("Deve encontrar inspetores")
        void deveEncontrarInspetores() {
            List<Gcm> inspetores = gcmRepository.findByPostoAndAtivoTrue(PostoGcm.INSPETOR);

            assertEquals(1, inspetores.size());
            assertEquals("Maria Santos", inspetores.get(0).getNome());
        }
    }

    // ==================== TESTES DE BUSCA POR LOTACAO ====================

    @Nested
    @DisplayName("Testes de Busca por Lotacao")
    class BuscaPorLotacaoTests {

        @Test
        @DisplayName("Deve encontrar GCMs por lotacao")
        void deveEncontrarPorLotacao() {
            List<Gcm> operacionais = gcmRepository.findByLotacaoAndAtivoTrue("Operacional");

            assertEquals(1, operacionais.size());
            assertEquals("001", operacionais.get(0).getMatricula());
        }

        @Test
        @DisplayName("Deve listar lotacoes distintas")
        void deveListarLotacoesDistintas() {
            List<String> lotacoes = gcmRepository.findLotacoesDistintas();

            assertEquals(2, lotacoes.size());
            assertTrue(lotacoes.contains("Operacional"));
            assertTrue(lotacoes.contains("Administrativo"));
        }
    }

    // ==================== TESTES DE BUSCA POR TEXTO ====================

    @Nested
    @DisplayName("Testes de Busca por Texto")
    class BuscaPorTextoTests {

        @Test
        @DisplayName("Deve buscar por nome parcial")
        void deveBuscarPorNomeParcial() {
            List<Gcm> resultado = gcmRepository.buscarPorTexto("Silva");

            assertEquals(1, resultado.size());
            assertEquals("Joao Silva", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("Deve buscar por matricula")
        void deveBuscarPorMatricula() {
            List<Gcm> resultado = gcmRepository.buscarPorTexto("001");

            assertEquals(1, resultado.size());
            assertEquals("Joao Silva", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("Deve buscar ignorando case")
        void deveBuscarIgnorandoCase() {
            List<Gcm> resultado = gcmRepository.buscarPorTexto("silva");

            assertEquals(1, resultado.size());
        }

        @Test
        @DisplayName("Deve retornar vazio para texto nao encontrado")
        void deveRetornarVazioParaTextoNaoEncontrado() {
            List<Gcm> resultado = gcmRepository.buscarPorTexto("XYZ123");

            assertTrue(resultado.isEmpty());
        }
    }

    // ==================== TESTES DE FILTROS COMBINADOS ====================

    @Nested
    @DisplayName("Testes de Filtros Combinados")
    class FiltrosCombinados {

        @Test
        @DisplayName("Deve filtrar por ativo e situacao")
        void deveFiltrarPorAtivoESituacao() {
            List<Gcm> resultado = gcmRepository.buscarComFiltros(
                true, SituacaoGcm.ATIVO.name(), null, null, null
            );

            assertEquals(2, resultado.size());
        }

        @Test
        @DisplayName("Deve filtrar por posto e lotacao e ativo")
        void deveFiltrarPorPostoELotacao() {
            // Filtra apenas ativos com posto GCM e lotacao Operacional
            List<Gcm> resultado = gcmRepository.buscarComFiltros(
                true, null, PostoGcm.GCM.name(), "Operacional", null
            );

            assertEquals(1, resultado.size());
            assertEquals("001", resultado.get(0).getMatricula());
        }

        @Test
        @DisplayName("Deve filtrar por texto e situacao")
        void deveFiltrarPorTextoESituacao() {
            List<Gcm> resultado = gcmRepository.buscarComFiltros(
                true, SituacaoGcm.ATIVO.name(), null, null, "Maria"
            );

            assertEquals(1, resultado.size());
            assertEquals("Maria Santos", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("Deve retornar todos quando filtros nulos")
        void deveRetornarTodosQuandoFiltrosNulos() {
            List<Gcm> resultado = gcmRepository.buscarComFiltros(
                null, null, null, null, null
            );

            assertEquals(3, resultado.size());
        }
    }

    // ==================== TESTES DE ALERTAS DE VENCIMENTO ====================

    @Nested
    @DisplayName("Testes de Alertas de Vencimento")
    class AlertasVencimentoTests {

        @Test
        @DisplayName("Deve encontrar GCMs com porte vencendo")
        void deveEncontrarComPorteVencendo() {
            // Criar GCM com porte vencendo em 30 dias
            Gcm gcmPorteVencendo = new Gcm();
            gcmPorteVencendo.setMatricula("004");
            gcmPorteVencendo.setNome("Carlos Mendes");
            gcmPorteVencendo.setSituacao(SituacaoGcm.ATIVO);
            gcmPorteVencendo.setAtivo(true);
            gcmPorteVencendo.setPossuiPorteArma(true);
            gcmPorteVencendo.setValidadePorte(LocalDate.now().plusDays(30));
            gcmPorteVencendo.setAptoServicoArmado(true);
            entityManager.persist(gcmPorteVencendo);
            entityManager.flush();

            LocalDate dataLimite = LocalDate.now().plusDays(60);
            List<Gcm> resultado = gcmRepository.findComPorteVencendo(dataLimite);

            assertEquals(1, resultado.size());
            assertEquals("004", resultado.get(0).getMatricula());
        }

        @Test
        @DisplayName("Deve encontrar GCMs com CNH vencendo")
        void deveEncontrarComCnhVencendo() {
            // Criar GCM com CNH vencendo em 15 dias
            Gcm gcmCnhVencendo = new Gcm();
            gcmCnhVencendo.setMatricula("005");
            gcmCnhVencendo.setNome("Ana Paula");
            gcmCnhVencendo.setSituacao(SituacaoGcm.ATIVO);
            gcmCnhVencendo.setAtivo(true);
            gcmCnhVencendo.setCnhValidade(LocalDate.now().plusDays(15));
            gcmCnhVencendo.setPossuiPorteArma(false);
            gcmCnhVencendo.setAptoServicoArmado(false);
            entityManager.persist(gcmCnhVencendo);
            entityManager.flush();

            LocalDate dataLimite = LocalDate.now().plusDays(30);
            List<Gcm> resultado = gcmRepository.findComCnhVencendo(dataLimite);

            assertEquals(1, resultado.size());
            assertEquals("005", resultado.get(0).getMatricula());
        }

        @Test
        @DisplayName("Deve encontrar GCMs com avaliacao psicologica vencendo")
        void deveEncontrarComAvaliacaoVencendo() {
            // Criar GCM com avaliacao vencendo
            Gcm gcmAvalVencendo = new Gcm();
            gcmAvalVencendo.setMatricula("006");
            gcmAvalVencendo.setNome("Roberto Lima");
            gcmAvalVencendo.setSituacao(SituacaoGcm.ATIVO);
            gcmAvalVencendo.setAtivo(true);
            gcmAvalVencendo.setProximaAvaliacaoPsicologica(LocalDate.now().plusDays(20));
            gcmAvalVencendo.setPossuiPorteArma(false);
            gcmAvalVencendo.setAptoServicoArmado(false);
            entityManager.persist(gcmAvalVencendo);
            entityManager.flush();

            LocalDate dataLimite = LocalDate.now().plusDays(30);
            List<Gcm> resultado = gcmRepository.findComAvaliacaoPsicologicaVencendo(dataLimite);

            assertEquals(1, resultado.size());
            assertEquals("006", resultado.get(0).getMatricula());
        }

        @Test
        @DisplayName("Deve encontrar GCMs com treinamento de tiro vencendo")
        void deveEncontrarComTreinamentoTiroVencendo() {
            // Criar GCM com treinamento vencendo
            Gcm gcmTiroVencendo = new Gcm();
            gcmTiroVencendo.setMatricula("007");
            gcmTiroVencendo.setNome("Fernando Souza");
            gcmTiroVencendo.setSituacao(SituacaoGcm.ATIVO);
            gcmTiroVencendo.setAtivo(true);
            gcmTiroVencendo.setProximoTreinamentoTiro(LocalDate.now().plusDays(10));
            gcmTiroVencendo.setPossuiPorteArma(true);
            gcmTiroVencendo.setAptoServicoArmado(true);
            entityManager.persist(gcmTiroVencendo);
            entityManager.flush();

            LocalDate dataLimite = LocalDate.now().plusDays(30);
            List<Gcm> resultado = gcmRepository.findComTreinamentoTiroVencendo(dataLimite);

            assertEquals(1, resultado.size());
            assertEquals("007", resultado.get(0).getMatricula());
        }

        @Test
        @DisplayName("Nao deve incluir inativos em alertas")
        void naoDeveIncluirInativosEmAlertas() {
            // GCM3 esta inativo, mesmo com dados vencidos nao deve aparecer
            gcm3.setCnhValidade(LocalDate.now().minusDays(30));
            entityManager.persist(gcm3);
            entityManager.flush();

            LocalDate dataLimite = LocalDate.now().plusDays(30);
            List<Gcm> resultado = gcmRepository.findComCnhVencendo(dataLimite);

            // Nao deve incluir gcm3 pois esta inativo
            assertTrue(resultado.stream().noneMatch(g -> g.getMatricula().equals("003")));
        }
    }

    // ==================== TESTES DE ESTATISTICAS ====================

    @Nested
    @DisplayName("Testes de Estatisticas")
    class EstatisticasTests {

        @Test
        @DisplayName("Deve contar GCMs ativos")
        void deveContarAtivos() {
            long count = gcmRepository.countByAtivoTrue();

            assertEquals(2, count);
        }

        @Test
        @DisplayName("Deve contar GCMs por situacao")
        void deveContarPorSituacao() {
            long countAtivos = gcmRepository.countBySituacaoAndAtivoTrue(SituacaoGcm.ATIVO);

            assertEquals(2, countAtivos);
        }

        @Test
        @DisplayName("Deve contar GCMs por posto")
        void deveContarPorPosto() {
            long countGcm = gcmRepository.countByPostoAndAtivoTrue(PostoGcm.GCM);
            long countInspetor = gcmRepository.countByPostoAndAtivoTrue(PostoGcm.INSPETOR);

            assertEquals(1, countGcm);
            assertEquals(1, countInspetor);
        }

        @Test
        @DisplayName("Deve contar GCMs com porte de arma")
        void deveContarComPorteArma() {
            long count = gcmRepository.countByPossuiPorteArmaAndAtivoTrue(true);

            assertEquals(1, count);
        }

        @Test
        @DisplayName("Deve agrupar contagem por situacao")
        void deveAgruparContagemPorSituacao() {
            List<Object[]> resultado = gcmRepository.countBySituacao();

            assertFalse(resultado.isEmpty());
            // Deve ter pelo menos ATIVO
            assertTrue(resultado.stream()
                .anyMatch(r -> r[0] == SituacaoGcm.ATIVO && ((Long) r[1]) == 2));
        }

        @Test
        @DisplayName("Deve agrupar contagem por posto")
        void deveAgruparContagemPorPosto() {
            List<Object[]> resultado = gcmRepository.countByPosto();

            assertFalse(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve agrupar contagem por lotacao")
        void deveAgruparContagemPorLotacao() {
            List<Object[]> resultado = gcmRepository.countByLotacao();

            assertEquals(2, resultado.size()); // Operacional e Administrativo (apenas ativos)
        }
    }

    // ==================== TESTES DE PERSISTENCIA ====================

    @Nested
    @DisplayName("Testes de Persistencia")
    class PersistenciaTests {

        @Test
        @DisplayName("Deve salvar novo GCM")
        void deveSalvarNovoGcm() {
            Gcm novoGcm = new Gcm();
            novoGcm.setMatricula("010");
            novoGcm.setNome("Novo Agente");
            novoGcm.setPosto(PostoGcm.GCM);
            novoGcm.setSituacao(SituacaoGcm.ATIVO);
            novoGcm.setAtivo(true);
            novoGcm.setPossuiPorteArma(false);
            novoGcm.setAptoServicoArmado(false);

            Gcm salvo = gcmRepository.save(novoGcm);

            assertNotNull(salvo.getId());
            assertEquals("010", salvo.getMatricula());
        }

        @Test
        @DisplayName("Deve atualizar GCM existente")
        void deveAtualizarGcmExistente() {
            gcm1.setNome("Joao Silva Atualizado");
            gcm1.setLotacao("ROMU");

            Gcm atualizado = gcmRepository.save(gcm1);

            assertEquals("Joao Silva Atualizado", atualizado.getNome());
            assertEquals("ROMU", atualizado.getLotacao());
        }

        @Test
        @DisplayName("Deve deletar GCM")
        void deveDeletarGcm() {
            Long id = gcm1.getId();
            gcmRepository.delete(gcm1);
            entityManager.flush();

            Optional<Gcm> resultado = gcmRepository.findById(id);

            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Deve salvar GCM com foto")
        void deveSalvarGcmComFoto() {
            gcm1.setFoto(new byte[]{1, 2, 3, 4, 5});
            gcm1.setFotoTipo("image/jpeg");

            Gcm salvo = gcmRepository.save(gcm1);
            entityManager.flush();
            entityManager.clear();

            Gcm carregado = gcmRepository.findById(salvo.getId()).orElseThrow();

            assertNotNull(carregado.getFoto());
            assertEquals(5, carregado.getFoto().length);
            assertEquals("image/jpeg", carregado.getFotoTipo());
        }
    }
}
