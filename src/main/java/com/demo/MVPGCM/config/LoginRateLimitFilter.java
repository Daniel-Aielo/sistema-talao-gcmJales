package com.demo.MVPGCM.config;

import com.demo.MVPGCM.service.LoginRateLimitingService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que verifica rate limiting antes de processar tentativas de login.
 */
@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginRateLimitingService rateLimitingService;

    public LoginRateLimitFilter(LoginRateLimitingService rateLimitingService) {
        this.rateLimitingService = rateLimitingService;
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
     * Obtem o IP real do cliente, considerando proxies
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // Pega o primeiro IP da lista (IP original do cliente)
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }
}
