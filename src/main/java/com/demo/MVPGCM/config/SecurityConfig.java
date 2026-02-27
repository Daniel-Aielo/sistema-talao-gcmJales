package com.demo.MVPGCM.config;

import com.demo.MVPGCM.service.UsuarioDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final LoginRateLimitFilter loginRateLimitFilter;
    private final CustomAuthenticationHandler authenticationHandler;

    public SecurityConfig(LoginRateLimitFilter loginRateLimitFilter,
                          CustomAuthenticationHandler authenticationHandler) {
        this.loginRateLimitFilter = loginRateLimitFilter;
        this.authenticationHandler = authenticationHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Headers de Seguranca
            .headers(headers -> headers
                // Previne clickjacking
                .frameOptions(frame -> frame.deny())
                // Previne MIME type sniffing
                .contentTypeOptions(contentType -> {})
                // Content Security Policy
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives(
                        "default-src 'self'; " +
                        "script-src 'self' 'unsafe-inline' 'unsafe-eval' https://cdn.jsdelivr.net https://unpkg.com https://cdnjs.cloudflare.com; " +
                        "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com https://cdn.jsdelivr.net https://cdnjs.cloudflare.com https://unpkg.com; " +
                        "style-src-elem 'self' 'unsafe-inline' https://fonts.googleapis.com https://cdn.jsdelivr.net https://cdnjs.cloudflare.com https://unpkg.com; " +
                        "font-src 'self' https://fonts.gstatic.com https://cdn.jsdelivr.net https://cdnjs.cloudflare.com; " +
                        "img-src 'self' data: https: blob:; " +
                        "connect-src 'self' https://nominatim.openstreetmap.org https://unpkg.com https://cdn.jsdelivr.net https://cdnjs.cloudflare.com https://fonts.googleapis.com https://fonts.gstatic.com https://*.tile.openstreetmap.org https://tile.openweathermap.org https://api.open-meteo.com; " +
                        "frame-src https://embed.windy.com; " +
                        "frame-ancestors 'none'; " +
                        "manifest-src 'self'; " +
                        "worker-src 'self'"
                    )
                )
                // Referrer Policy
                .referrerPolicy(referrer -> referrer
                    .policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                )
                // Permissions Policy (antigo Feature-Policy)
                .permissionsPolicy(permissions -> permissions
                    .policy("geolocation=(self), camera=(self), microphone=()")
                )
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**") // Ignora CSRF apenas para APIs REST (se houver)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/manifest.json", "/sw.js", "/offline.html", "/favicon.ico").permitAll()
                .requestMatchers("/login", "/error").permitAll()
                // Mobile - acesso para usuarios autenticados
                .requestMatchers("/mobile/**").authenticated()
                // Swagger/OpenAPI - acesso apenas para ADMIN em producao
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/swagger-resources/**").hasRole("ADMIN")
                // Naturezas: visualização para todos, edição só ADMIN
                .requestMatchers("/cadastros/naturezas").authenticated()
                .requestMatchers("/cadastros/naturezas/novo", "/cadastros/naturezas/editar/**",
                                 "/cadastros/naturezas/salvar", "/cadastros/naturezas/desativar/**",
                                 "/cadastros/naturezas/ativar/**", "/cadastros/naturezas/grupos/**").hasRole("ADMIN")
                // Efetivo: acesso para ADMIN, COMANDANTE, SUBCOMANDANTE, CORREGEDOR
                .requestMatchers("/efetivo/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE", "CORREGEDOR")
                // Gestão Operacional: submenu Efetivo restrito, Relatórios só ADMIN
                .requestMatchers("/gestao/efetivo/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE", "CORREGEDOR")
                .requestMatchers("/gestao/relatorios/**").hasRole("ADMIN")
                .requestMatchers("/gestao/**").authenticated()
                // Demais cadastros só ADMIN
                .requestMatchers("/cadastros/**", "/usuarios/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(loginRateLimitFilter, UsernamePasswordAuthenticationFilter.class)
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(authenticationHandler)
                .failureHandler(authenticationHandler)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            );

        return http.build();
    }
}
