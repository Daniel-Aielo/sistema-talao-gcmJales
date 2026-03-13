package com.demo.MVPGCM.config;

import com.demo.MVPGCM.service.LoginRateLimitingService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Handler customizado para sucesso e falha de autenticacao.
 * Integra com o servico de rate limiting.
 */
@Component
public class CustomAuthenticationHandler implements AuthenticationSuccessHandler, AuthenticationFailureHandler {

    private final LoginRateLimitingService rateLimitingService;

    public CustomAuthenticationHandler(LoginRateLimitingService rateLimitingService) {
        this.rateLimitingService = rateLimitingService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String clientIp = getClientIp(request);
        rateLimitingService.limparTentativas(clientIp);

        // Detectar se e acesso mobile pelo User-Agent
        String userAgent = request.getHeader("User-Agent");
        boolean isMobile = userAgent != null &&
            (userAgent.toLowerCase().contains("mobile") ||
             userAgent.toLowerCase().contains("android") ||
             userAgent.toLowerCase().contains("iphone"));

        // Verificar se usuario e agente (operador de talao)
        boolean isAgente = authentication.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_AGENTE"));

        // Verificar se ha uma URL salva para redirect
        String redirectUrl = (String) request.getSession().getAttribute("REDIRECT_URL");
        if (redirectUrl != null && !redirectUrl.isEmpty()) {
            request.getSession().removeAttribute("REDIRECT_URL");
            response.sendRedirect(redirectUrl);
        } else if (isMobile) {
            response.sendRedirect(request.getContextPath() + "/mobile");
        } else if (isAgente) {
            // Agentes vao direto para a tela operacional de taloes
            response.sendRedirect(request.getContextPath() + "/talao");
        } else {
            // Gestores vao para o dashboard de gestao
            response.sendRedirect(request.getContextPath() + "/gestao/taloes");
        }
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String clientIp = getClientIp(request);
        boolean bloqueado = rateLimitingService.registrarTentativaFalha(clientIp);

        if (bloqueado) {
            long tempoRestante = rateLimitingService.getTempoRestanteBloqueioSegundos(clientIp);
            response.sendRedirect(request.getContextPath() + "/login?blocked=true&tempo=" + tempoRestante);
        } else {
            int tentativasRestantes = rateLimitingService.getTentativasRestantes(clientIp);
            response.sendRedirect(request.getContextPath() + "/login?error=true&tentativas=" + tentativasRestantes);
        }
    }

    /**
     * Obtem o IP real do cliente, considerando proxies
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }
}
