package com.demo.MVPGCM.repository;

import com.demo.MVPGCM.modules.efetivo.model.*;
import com.demo.MVPGCM.modules.efetivo.repository.ConvocacaoGcmRepository;
import com.demo.MVPGCM.modules.efetivo.repository.ConvocacaoRepository;
import com.demo.MVPGCM.modules.efetivo.repository.GcmRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste de INTEGRACAO para ConvocacaoGcmRepository.
 *
 * Diferente dos testes unitarios com @Mock, este teste:
 * - Inicializa o Spring Data JPA real
 * - Valida os nomes dos metodos do repository
 * - Usa banco H2 em memoria (configurado em application-test.properties)
 */
@DataJpaTest  // Configura apenas a camada de persistencia
@ActiveProfiles("test")  // Usa application-test.properties
@DisplayName("Testes de Integracao - ConvocacaoGcmRepository")
class ConvocacaoGcmRepositoryIntegrationTest {

    @Autowired
    private ConvocacaoGcmRepository convocacaoGcmRepository;

    @Autowired
    private ConvocacaoRepository convocacaoRepository;

    @Autowired
    private GcmRepository gcmRepository;

    private Convocacao convocacao;
    private Gcm gcm1;
    private Gcm gcm2;

    @BeforeEach
    void setUp() {
        // Criar GCMs de teste
        gcm1 = new Gcm();
        gcm1.setNome("Almeida Silva");
        gcm1.setMatricula("001");
        gcm1.setSituacao(SituacaoGcm.ATIVO);
        gcm1 = gcmRepository.save(gcm1);

        gcm2 = new Gcm();
        gcm2.setNome("Borges Santos");
        gcm2.setMatricula("002");
        gcm2.setSituacao(SituacaoGcm.ATIVO);
        gcm2 = gcmRepository.save(gcm2);

        // Criar Convocacao de teste
        convocacao = new Convocacao();
        convocacao.setNome("Operacao Carnaval");
        convocacao.setDataInicio(LocalDate.now().plusDays(10));
        convocacao.setDataFim(LocalDate.now().plusDays(15));
        convocacao.setTipo(TipoConvocacao.EVENTO);
        convocacao.setStatus(StatusConvocacao.PLANEJADA);
        convocacao = convocacaoRepository.save(convocacao);
    }

    @Test
    @DisplayName("Deve listar GCMs ordenados por nome")
    void deveListarGcmsOrdenadosPorNome() {
        // Adicionar GCMs a convocacao (Borges primeiro, Almeida segundo)
        ConvocacaoGcm cg1 = new ConvocacaoGcm();
        cg1.setConvocacao(convocacao);
        cg1.setGcm(gcm2); // Borges
        cg1.setStatus(StatusConvocacaoGcm.PENDENTE);
        convocacaoGcmRepository.save(cg1);

        ConvocacaoGcm cg2 = new ConvocacaoGcm();
        cg2.setConvocacao(convocacao);
        cg2.setGcm(gcm1); // Almeida
        cg2.setStatus(StatusConvocacaoGcm.PENDENTE);
        convocacaoGcmRepository.save(cg2);

        // Buscar ordenado por nome
        List<ConvocacaoGcm> resultado = convocacaoGcmRepository
            .findByConvocacaoOrderByGcm_Nome(convocacao);

        // Verificar ordenacao (Almeida deve vir antes de Borges)
        assertEquals(2, resultado.size());
        assertEquals("Almeida Silva", resultado.get(0).getGcm().getNome());
        assertEquals("Borges Santos", resultado.get(1).getGcm().getNome());
    }

    @Test
    @DisplayName("Deve verificar se GCM ja esta na convocacao")
    void deveVerificarSeGcmJaEstaNaConvocacao() {
        // Adicionar GCM
        ConvocacaoGcm cg = new ConvocacaoGcm();
        cg.setConvocacao(convocacao);
        cg.setGcm(gcm1);
        cg.setStatus(StatusConvocacaoGcm.PENDENTE);
        convocacaoGcmRepository.save(cg);

        // Verificar
        assertTrue(convocacaoGcmRepository.existsByConvocacaoAndGcm(convocacao, gcm1));
        assertFalse(convocacaoGcmRepository.existsByConvocacaoAndGcm(convocacao, gcm2));
    }

    @Test
    @DisplayName("Deve contar por status")
    void deveContarPorStatus() {
        // Adicionar GCMs com status diferentes
        ConvocacaoGcm cg1 = new ConvocacaoGcm();
        cg1.setConvocacao(convocacao);
        cg1.setGcm(gcm1);
        cg1.setStatus(StatusConvocacaoGcm.ACEITA);
        convocacaoGcmRepository.save(cg1);

        ConvocacaoGcm cg2 = new ConvocacaoGcm();
        cg2.setConvocacao(convocacao);
        cg2.setGcm(gcm2);
        cg2.setStatus(StatusConvocacaoGcm.PENDENTE);
        convocacaoGcmRepository.save(cg2);

        // Contar
        assertEquals(1, convocacaoGcmRepository.countByConvocacaoAndStatus(
            convocacao, StatusConvocacaoGcm.ACEITA));
        assertEquals(1, convocacaoGcmRepository.countByConvocacaoAndStatus(
            convocacao, StatusConvocacaoGcm.PENDENTE));
        assertEquals(0, convocacaoGcmRepository.countByConvocacaoAndStatus(
            convocacao, StatusConvocacaoGcm.RECUSADA));
    }

    @Test
    @DisplayName("Deve buscar por convocacao e GCM")
    void deveBuscarPorConvocacaoEGcm() {
        ConvocacaoGcm cg = new ConvocacaoGcm();
        cg.setConvocacao(convocacao);
        cg.setGcm(gcm1);
        cg.setStatus(StatusConvocacaoGcm.ACEITA);
        convocacaoGcmRepository.save(cg);

        // Buscar
        var resultado = convocacaoGcmRepository.findByConvocacaoAndGcm(convocacao, gcm1);

        assertTrue(resultado.isPresent());
        assertEquals(StatusConvocacaoGcm.ACEITA, resultado.get().getStatus());
    }
}
