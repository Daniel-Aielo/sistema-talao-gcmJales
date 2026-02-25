package com.demo.MVPGCM.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service para controle de rate limiting em tentativas de login.
 * Previne ataques de forca bruta limitando tentativas por IP.
 */
@Service
public class LoginRateLimitingService {

    private static final Logger log = LoggerFactory.getLogger(LoginRateLimitingService.class);

    // Configuracoes de rate limiting
    private static final int MAX_TENTATIVAS = 5;
    private static final Duration JANELA_BLOQUEIO = Duration.ofMinutes(15);

    // Cache de tentativas por IP
    private final Cache<String, AtomicInteger> tentativasPorIp;

    // Cache de IPs bloqueados
    private final Cache<String, Long> ipsBloqueados;

    public LoginRateLimitingService() {
        this.tentativasPorIp = Caffeine.newBuilder()
                .expireAfterWrite(JANELA_BLOQUEIO)
                .maximumSize(10000)
                .build();

        this.ipsBloqueados = Caffeine.newBuilder()
                .expireAfterWrite(JANELA_BLOQUEIO)
                .maximumSize(10000)
                .build();
    }

    /**
     * Verifica se o IP esta bloqueado por excesso de tentativas
     */
    public boolean isIpBloqueado(String ip) {
        Long bloqueadoAte = ipsBloqueados.getIfPresent(ip);
        if (bloqueadoAte != null && System.currentTimeMillis() < bloqueadoAte) {
            return true;
        }
        return false;
    }

    /**
     * Registra uma tentativa de login falha
     * @return true se o IP foi bloqueado apos esta tentativa
     */
    public boolean registrarTentativaFalha(String ip) {
        AtomicInteger tentativas = tentativasPorIp.get(ip, k -> new AtomicInteger(0));
        int count = tentativas.incrementAndGet();

        log.warn("Tentativa de login falha para IP {}: {} de {} tentativas", ip, count, MAX_TENTATIVAS);

        if (count >= MAX_TENTATIVAS) {
            long bloqueioAte = System.currentTimeMillis() + JANELA_BLOQUEIO.toMillis();
            ipsBloqueados.put(ip, bloqueioAte);
            tentativasPorIp.invalidate(ip);
            log.warn("IP {} bloqueado por {} minutos devido a {} tentativas falhas",
                    ip, JANELA_BLOQUEIO.toMinutes(), count);
            return true;
        }

        return false;
    }

    /**
     * Limpa o contador de tentativas apos login bem-sucedido
     */
    public void limparTentativas(String ip) {
        tentativasPorIp.invalidate(ip);
        log.debug("Contador de tentativas limpo para IP {}", ip);
    }

    /**
     * Retorna o numero de tentativas restantes para um IP
     */
    public int getTentativasRestantes(String ip) {
        AtomicInteger tentativas = tentativasPorIp.getIfPresent(ip);
        if (tentativas == null) {
            return MAX_TENTATIVAS;
        }
        return Math.max(0, MAX_TENTATIVAS - tentativas.get());
    }

    /**
     * Retorna o tempo restante de bloqueio em segundos
     */
    public long getTempoRestanteBloqueioSegundos(String ip) {
        Long bloqueadoAte = ipsBloqueados.getIfPresent(ip);
        if (bloqueadoAte == null) {
            return 0;
        }
        long restante = bloqueadoAte - System.currentTimeMillis();
        return restante > 0 ? restante / 1000 : 0;
    }

    /**
     * Desbloqueia manualmente um IP (para uso administrativo)
     */
    public void desbloquearIp(String ip) {
        ipsBloqueados.invalidate(ip);
        tentativasPorIp.invalidate(ip);
        log.info("IP {} desbloqueado manualmente", ip);
    }
}
