package com.demo.MVPGCM.config;

import com.demo.MVPGCM.service.LoginRateLimitingService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Filtro que verifica rate limiting antes de processar tentativas de login.
 *
 * SEGURANCA: Este filtro valida headers de proxy (X-Forwarded-For, X-Real-IP)
 * apenas quando a requisicao vem de um proxy confiavel, prevenindo IP spoofing.
 */
@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginRateLimitingService rateLimitingService;

    // Proxies confiaveis - podem ser configurados via propriedade
    private final Set<String> trustedProxies;

    // Padrao para validar IPv4
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );

    // Padrao para validar IPv6 simplificado
    private static final Pattern IPV6_PATTERN = Pattern.compile(
            "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$|" +
            "^::([0-9a-fA-F]{1,4}:){0,6}[0-9a-fA-F]{1,4}$|" +
            "^([0-9a-fA-F]{1,4}:){1,7}:$|" +
            "^([0-9a-fA-F]{1,4}:){0,6}::([0-9a-fA-F]{1,4}:){0,5}[0-9a-fA-F]{1,4}$"
    );

    public LoginRateLimitFilter(
            LoginRateLimitingService rateLimitingService,
            @Value("${app.security.trusted-proxies:127.0.0.1,::1,10.0.0.0/8,172.16.0.0/12,192.168.0.0/16}") String trustedProxiesConfig) {
        this.rateLimitingService = rateLimitingService;
        this.trustedProxies = parseTrustedProxies(trustedProxiesConfig);
    }

    private Set<String> parseTrustedProxies(String config) {
        Set<String> proxies = new HashSet<>();
        if (config != null && !config.isBlank()) {
            Arrays.stream(config.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(proxies::add);
        }
        // Sempre confiar em localhost
        proxies.add("127.0.0.1");
        proxies.add("::1");
        proxies.add("0:0:0:0:0:0:0:1");
        return proxies;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Apenas intercepta POST para /login
        if ("POST".equalsIgnoreCase(request.getMethod()) && "/login".equals(request.getRequestURI())) {
            String clientIp = getClientIp(request);

            if (rateLimitingService.isIpBloqueado(clientIp)) {
                long tempoRestante = rateLimitingService.getTempoRestanteBloqueioSegundos(clientIp);
                response.sendRedirect("/login?blocked=true&tempo=" + tempoRestante);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Obtem o IP real do cliente de forma segura.
     *
     * SEGURANCA: Headers X-Forwarded-For e X-Real-IP so sao considerados
     * quando a requisicao vem de um proxy confiavel. Isso previne ataques
     * de IP spoofing onde um atacante define esses headers diretamente.
     */
    private String getClientIp(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();

        // So confia em headers de proxy se a requisicao vem de proxy confiavel
        if (isTrustedProxy(remoteAddr)) {
            // Tentar X-Forwarded-For primeiro
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                // Pega o primeiro IP da lista (IP original do cliente)
                String clientIp = xForwardedFor.split(",")[0].trim();
                // Validar que e um IP valido
                if (isValidIpAddress(clientIp)) {
                    return clientIp;
                }
            }

            // Tentar X-Real-IP
            String xRealIp = request.getHeader("X-Real-IP");
            if (xRealIp != null && !xRealIp.isEmpty() && isValidIpAddress(xRealIp)) {
                return xRealIp;
            }
        }

        // Fallback para o IP direto da conexao
        return remoteAddr;
    }

    /**
     * Verifica se o IP e de um proxy confiavel.
     */
    private boolean isTrustedProxy(String ip) {
        if (ip == null) {
            return false;
        }

        // Verificar correspondencia exata
        if (trustedProxies.contains(ip)) {
            return true;
        }

        // Verificar ranges CIDR para redes privadas
        try {
            InetAddress addr = InetAddress.getByName(ip);
            byte[] bytes = addr.getAddress();

            // 10.0.0.0/8
            if (bytes.length == 4 && (bytes[0] & 0xFF) == 10) {
                return trustedProxies.stream().anyMatch(p -> p.startsWith("10."));
            }

            // 172.16.0.0/12
            if (bytes.length == 4 && (bytes[0] & 0xFF) == 172 &&
                (bytes[1] & 0xFF) >= 16 && (bytes[1] & 0xFF) <= 31) {
                return trustedProxies.stream().anyMatch(p -> p.startsWith("172.16."));
            }

            // 192.168.0.0/16
            if (bytes.length == 4 && (bytes[0] & 0xFF) == 192 && (bytes[1] & 0xFF) == 168) {
                return trustedProxies.stream().anyMatch(p -> p.startsWith("192.168."));
            }

            // Localhost IPv6
            if (addr.isLoopbackAddress()) {
                return true;
            }
        } catch (UnknownHostException e) {
            // IP invalido, nao e confiavel
            return false;
        }

        return false;
    }

    /**
     * Valida se a string e um endereco IP valido (IPv4 ou IPv6).
     * Previne injecao de valores maliciosos nos headers.
     */
    private boolean isValidIpAddress(String ip) {
        if (ip == null || ip.isBlank()) {
            return false;
        }

        String trimmed = ip.trim();

        // Verificar IPv4
        if (IPV4_PATTERN.matcher(trimmed).matches()) {
            return true;
        }

        // Verificar IPv6
        if (IPV6_PATTERN.matcher(trimmed).matches()) {
            return true;
        }

        // Tentar parsing como InetAddress como fallback
        try {
            InetAddress.getByName(trimmed);
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
