package com.demo.MVPGCM.service;
import com.demo.MVPGCM.modules.talao.model.Talao;
import com.demo.MVPGCM.modules.frota.model.Viatura;
import com.demo.MVPGCM.modules.talao.service.TalaoService;
import com.demo.MVPGCM.modules.talao.model.StatusTalao;
import com.demo.MVPGCM.modules.frota.service.ManutencaoService;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;
import com.demo.MVPGCM.modules.frota.service.AbastecimentoService;

import com.demo.MVPGCM.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do RelatorioService")
class RelatorioServiceTest {

    @Mock
    private TalaoService talaoService;

    @Mock
    private AbastecimentoService abastecimentoService;

    @Mock
    private ManutencaoService manutencaoService;

    @InjectMocks
    private RelatorioService relatorioService;

    private Talao talao;
    private Natureza natureza;
    private Viatura viatura;
    private Gcm gcm;
    private Usuario operador;

    @BeforeEach
    void setUp() {
        natureza = new Natureza();
        natureza.setId(1L);
        natureza.setNome("Patrulhamento");

        viatura = new Viatura();
        viatura.setId(1L);
        viatura.setPrefixo("GCM-01");
        viatura.setPlaca("ABC-1234");

        gcm = new Gcm();
        gcm.setId(1L);
        gcm.setNome("Silva");
        gcm.setMatricula("001");

        operador = new Usuario();
        operador.setId(1L);
        operador.setNome("Admin");
        operador.setLogin("admin");

        talao = new Talao();
        talao.setId(1L);
        talao.setNumero("23/02/2026-001");
        talao.setNatureza(natureza);
        talao.setViatura(viatura);
        talao.setGcmSolicitante(gcm);
        talao.setOperador(operador);
        talao.setLocal("Centro");
        talao.setKmInicial(10000);
        talao.setKmFinal(10050);
        talao.setDataHoraAbertura(LocalDateTime.now().minusHours(2));
        talao.setDataHoraFechamento(LocalDateTime.now());
        talao.setStatus(StatusTalao.FECHADO);
    }

    @Nested
    @DisplayName("Testes de Geracao de Excel")
    class ExcelTests {

        @Test
        @DisplayName("Deve gerar Excel com lista de taloes")
        void deveGerarExcelComTaloes() throws IOException {
            List<Talao> taloes = Arrays.asList(talao);

            byte[] resultado = relatorioService.gerarExcel(taloes);

            assertNotNull(resultado);
            assertTrue(resultado.length > 0);
        }

        @Test
        @DisplayName("Deve gerar Excel com lista vazia")
        void deveGerarExcelComListaVazia() throws IOException {
            List<Talao> taloes = Collections.emptyList();

            byte[] resultado = relatorioService.gerarExcel(taloes);

            assertNotNull(resultado);
            assertTrue(resultado.length > 0);
        }

        @Test
        @DisplayName("Deve gerar Excel com multiplos taloes")
        void deveGerarExcelComMultiplosTaloes() throws IOException {
            Talao talao2 = new Talao();
            talao2.setId(2L);
            talao2.setNumero("23/02/2026-002");
            talao2.setNatureza(natureza);
            talao2.setViatura(viatura);
            talao2.setGcmSolicitante(gcm);
            talao2.setOperador(operador);
            talao2.setLocal("Bairro Norte");
            talao2.setKmInicial(10050);
            talao2.setDataHoraAbertura(LocalDateTime.now());
            talao2.setStatus(StatusTalao.ABERTO);

            List<Talao> taloes = Arrays.asList(talao, talao2);

            byte[] resultado = relatorioService.gerarExcel(taloes);

            assertNotNull(resultado);
            assertTrue(resultado.length > 0);
        }
    }

    @Nested
    @DisplayName("Testes de Geracao de PDF")
    class PdfTests {

        @Test
        @DisplayName("Deve gerar PDF com lista de taloes")
        void deveGerarPdfComTaloes() throws Exception {
            List<Talao> taloes = Arrays.asList(talao);

            byte[] resultado = relatorioService.gerarPdf(taloes);

            assertNotNull(resultado);
            assertTrue(resultado.length > 0);
        }

        @Test
        @DisplayName("Deve gerar PDF com lista vazia")
        void deveGerarPdfComListaVazia() throws Exception {
            List<Talao> taloes = Collections.emptyList();

            byte[] resultado = relatorioService.gerarPdf(taloes);

            assertNotNull(resultado);
            assertTrue(resultado.length > 0);
        }
    }
}
