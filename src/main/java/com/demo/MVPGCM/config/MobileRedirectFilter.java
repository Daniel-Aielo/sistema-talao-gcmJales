package com.demo.MVPGCM.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Filtro que detecta dispositivos moveis e redireciona para /mobile.
 * Permite bypass via cookie ou query param ?desktop=true
 */
@Component
@Order(10) // Executa apos autenticacao
public class MobileRedirectFilter extends OncePerRequestFilter {

    private static final String DESKTOP_COOKIE = "prefer_desktop";
    private static final int COOKIE_MAX_AGE = 60 * 60 * 24 * 30; // 30 dias

    // Padrao para detectar User-Agents mobile
    private static final Pattern MOBILE_PATTERN = Pattern.compile(
        "Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini|Mobile|Tablet",
        Pattern.CASE_INSENSITIVE
    );

    // URIs que devem ser ignoradas (nao redirecionar)
    private static final Pattern SKIP_URI_PATTERN = Pattern.compile(
        "^/(mobile|api|css|js|images|fonts|favicon|manifest|sw\\.js|offline\\.html|login|logout|error|h2-console).*",
        Pattern.CASE_INSENSITIVE
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Usar getServletPath() para ignorar o context path
        String uri = request.getServletPath();
        String userAgent = request.getHeader("User-Agent");

        // Ignorar assets estaticos, API, login, e rotas mobile
        if (shouldSkip(uri)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Se o usuario quer forcar desktop (?desktop=true), salva cookie e continua
        if ("true".equals(request.getParameter("desktop"))) {
            setDesktopCookie(response);
            filterChain.doFilter(request, response);
            return;
        }

        // Verificar cookie de preferencia desktop
        if (hasDesktopCookie(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Detectar dispositivo mobile e redirecionar
        if (isMobile(userAgent)) {
            response.sendRedirect(request.getContextPath() + "/mobile");
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Verifica se a URI deve ser ignorada (nao redirecionar)
     */
    private boolean shouldSkip(String uri) {
        if (uri == null || uri.isEmpty() || "/".equals(uri)) {
            return false; // Raiz deve ser verificada
        }
        return SKIP_URI_PATTERN.matcher(uri).matches();
    }

    /**
     * Verifica se o User-Agent indica um dispositivo mobile
     */
    private boolean isMobile(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return false;
        }
        return MOBILE_PATTERN.matcher(userAgent).find();
    }

    /**
     * Verifica se existe cookie de preferencia por desktop
     */
    private boolean hasDesktopCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return false;
        }
        for (Cookie cookie : cookies) {
            if (DESKTOP_COOKIE.equals(cookie.getName()) && "true".equals(cookie.getValue())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Define cookie de preferencia por desktop
     */
    private void setDesktopCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(DESKTOP_COOKIE, "true");
        cookie.setPath("/");
        cookie.setMaxAge(COOKIE_MAX_AGE);
        cookie.setHttpOnly(false); // Pode ser lido por JS se necessario
        response.addCookie(cookie);
    }
}
