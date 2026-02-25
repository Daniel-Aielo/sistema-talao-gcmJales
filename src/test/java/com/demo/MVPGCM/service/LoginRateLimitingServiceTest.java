package com.demo.MVPGCM.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes do LoginRateLimitingService")
class LoginRateLimitingServiceTest {

    private LoginRateLimitingService rateLimitingService;

    @BeforeEach
    void setUp() {
        rateLimitingService = new LoginRateLimitingService();
    }

    @Nested
    @DisplayName("Testes de Bloqueio de IP")
    class BloqueioIpTests {

        @Test
        @DisplayName("IP nao deve estar bloqueado inicialmente")
        void ipNaoDeviaEstarBloqueadoInicialmente() {
            assertFalse(rateLimitingService.isIpBloqueado("192.168.1.1"));
        }

        @Test
        @DisplayName("Deve ter 5 tentativas restantes inicialmente")
        void deveTermCincoTentativasInicialmente() {
            assertEquals(5, rateLimitingService.getTentativasRestantes("192.168.1.1"));
        }

        @Test
        @DisplayName("Deve decrementar tentativas apos falha")
        void deveDecrementarTentativasAposFalha() {
            String ip = "192.168.1.2";

            rateLimitingService.registrarTentativaFalha(ip);
            assertEquals(4, rateLimitingService.getTentativasRestantes(ip));

            rateLimitingService.registrarTentativaFalha(ip);
            assertEquals(3, rateLimitingService.getTentativasRestantes(ip));
        }

        @Test
        @DisplayName("Deve bloquear IP apos 5 tentativas falhas")
        void deveBloquearIpAposCincoTentativas() {
            String ip = "192.168.1.3";

            for (int i = 0; i < 4; i++) {
                boolean bloqueado = rateLimitingService.registrarTentativaFalha(ip);
                assertFalse(bloqueado);
            }

            // 5a tentativa deve bloquear
            boolean bloqueado = rateLimitingService.registrarTentativaFalha(ip);
            assertTrue(bloqueado);
            assertTrue(rateLimitingService.isIpBloqueado(ip));
        }

        @Test
        @DisplayName("IP bloqueado deve ter tempo restante de bloqueio")
        void ipBloqueadoDeveTerTempoRestante() {
            String ip = "192.168.1.4";

            for (int i = 0; i < 5; i++) {
                rateLimitingService.registrarTentativaFalha(ip);
            }

            long tempoRestante = rateLimitingService.getTempoRestanteBloqueioSegundos(ip);
            assertTrue(tempoRestante > 0);
            assertTrue(tempoRestante <= 900); // 15 minutos = 900 segundos
        }
    }

    @Nested
    @DisplayName("Testes de Limpeza de Tentativas")
    class LimpezaTentativasTests {

        @Test
        @DisplayName("Deve limpar contador apos login bem-sucedido")
        void deveLimparContadorAposLoginBemSucedido() {
            String ip = "192.168.1.5";

            rateLimitingService.registrarTentativaFalha(ip);
            rateLimitingService.registrarTentativaFalha(ip);
            assertEquals(3, rateLimitingService.getTentativasRestantes(ip));

            rateLimitingService.limparTentativas(ip);
            assertEquals(5, rateLimitingService.getTentativasRestantes(ip));
        }

        @Test
        @DisplayName("Deve permitir desbloquear IP manualmente")
        void devePermitirDesbloquearIpManualmente() {
            String ip = "192.168.1.6";

            for (int i = 0; i < 5; i++) {
                rateLimitingService.registrarTentativaFalha(ip);
            }
            assertTrue(rateLimitingService.isIpBloqueado(ip));

            rateLimitingService.desbloquearIp(ip);
            assertFalse(rateLimitingService.isIpBloqueado(ip));
            assertEquals(5, rateLimitingService.getTentativasRestantes(ip));
        }
    }

    @Nested
    @DisplayName("Testes de Isolamento de IPs")
    class IsolamentoIpsTests {

        @Test
        @DisplayName("Tentativas de um IP nao afetam outro")
        void tentativasDeUmIpNaoAfetamOutro() {
            String ip1 = "192.168.1.10";
            String ip2 = "192.168.1.11";

            rateLimitingService.registrarTentativaFalha(ip1);
            rateLimitingService.registrarTentativaFalha(ip1);

            assertEquals(3, rateLimitingService.getTentativasRestantes(ip1));
            assertEquals(5, rateLimitingService.getTentativasRestantes(ip2));
        }

        @Test
        @DisplayName("Bloqueio de um IP nao afeta outro")
        void bloqueioDeUmIpNaoAfetaOutro() {
            String ip1 = "192.168.1.12";
            String ip2 = "192.168.1.13";

            for (int i = 0; i < 5; i++) {
                rateLimitingService.registrarTentativaFalha(ip1);
            }

            assertTrue(rateLimitingService.isIpBloqueado(ip1));
            assertFalse(rateLimitingService.isIpBloqueado(ip2));
        }
    }
}
