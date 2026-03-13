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
                // SAMEORIGIN permite funcionamento em mobile e iframes internos
                .frameOptions(frame -> frame.sameOrigin())
                // Previne MIME type sniffing
                .contentTypeOptions(contentType -> {})
                // Referrer Policy
                .referrerPolicy(referrer -> referrer
                    .policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                )
                // HSTS - Desabilitado temporariamente para ambiente de teste HTTP
                // .httpStrictTransportSecurity(hsts -> hsts
                //     .includeSubDomains(true)
                //     .maxAgeInSeconds(31536000)
                // )
                // Content Security Policy - balanceado entre seguranca e funcionalidade
                // NOTA: 'unsafe-inline' e necessario para Thymeleaf e libs CSS/JS inline
                // Em producao, considere implementar nonces para scripts inline
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives(
                        "default-src 'self'; " +
                        "script-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://unpkg.com https://cdnjs.cloudflare.com; " +
                        "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://unpkg.com https://cdnjs.cloudflare.com https://fonts.googleapis.com; " +
                        "font-src 'self' https://fonts.gstatic.com https://cdn.jsdelivr.net https://cdnjs.cloudflare.com; " +
                        "img-src 'self' data: https:; " +
                        "connect-src 'self' https://nominatim.openstreetmap.org https://a.tile.openstreetmap.org https://b.tile.openstreetmap.org https://c.tile.openstreetmap.org https://a.basemaps.cartocdn.com https://b.basemaps.cartocdn.com https://c.basemaps.cartocdn.com https://api.openweathermap.org https://api.open-meteo.com https://cdn.jsdelivr.net https://unpkg.com https://cdnjs.cloudflare.com https://fonts.googleapis.com https://fonts.gstatic.com; " +
                        "frame-src 'self' https://embed.windy.com; " +
                        "frame-ancestors 'self'; " +
                        "form-action 'self'; " +
                        "base-uri 'self'; " +
                        "object-src 'none'"
                    )
                )
                // Permissions Policy - desabilitar recursos nao utilizados
                .permissionsPolicy(permissions -> permissions
                    .policy("geolocation=(self), microphone=(), camera=(), payment=()")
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

                // === ROTAS OPERACIONAIS (AGENTE pode acessar) ===
                // Taloes: todos autenticados (AGENTE opera, gestores visualizam)
                .requestMatchers("/talao/**").authenticated()
                // Monitoramento (clima, etc): todos autenticados
                .requestMatchers("/monitoramento/**").authenticated()
                // Templates de talao: todos autenticados
                .requestMatchers("/templates/**").authenticated()
                // Checklists de viatura: todos autenticados
                .requestMatchers("/checklists/**").authenticated()
                // Abastecimentos: todos autenticados (AGENTE registra abastecimento da viatura)
                .requestMatchers("/abastecimentos/**").authenticated()

                // === NATUREZAS ===
                // Visualizacao para todos, edicao so ADMIN
                .requestMatchers("/cadastros/naturezas").authenticated()
                .requestMatchers("/cadastros/naturezas/novo", "/cadastros/naturezas/editar/**",
                                 "/cadastros/naturezas/salvar", "/cadastros/naturezas/desativar/**",
                                 "/cadastros/naturezas/ativar/**", "/cadastros/naturezas/grupos/**").hasRole("ADMIN")

                // === MEU PERFIL ===
                // Acesso para todos autenticados (AGENTE ve seus proprios dados)
                .requestMatchers("/meu-perfil/**").authenticated()

                // === MODULOS ESPECIFICOS ===
                // Armamento: acesso para ADMIN, COMANDANTE, SUBCOMANDANTE, INSPETOR
                .requestMatchers("/armamento/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE", "INSPETOR")
                // Ronda Escolar: acesso para ADMIN, COMANDANTE, SUBCOMANDANTE, INSPETOR, AGENTE
                .requestMatchers("/ronda-escolar/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE", "INSPETOR", "AGENTE")
                // Maria da Penha: acesso para ADMIN, COMANDANTE, SUBCOMANDANTE, INSPETOR, AGENTE
                .requestMatchers("/maria-penha/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE", "INSPETOR", "AGENTE")

                // === GESTAO DE EFETIVO ===
                // Efetivo: acesso para ADMIN, COMANDANTE, SUBCOMANDANTE, CORREGEDOR
                .requestMatchers("/efetivo/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE", "CORREGEDOR")

                // === GESTAO OPERACIONAL ===
                // Submenu Efetivo restrito, Relatorios so ADMIN
                .requestMatchers("/gestao/efetivo/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE", "CORREGEDOR")
                .requestMatchers("/gestao/relatorios/**").hasRole("ADMIN")
                .requestMatchers("/gestao/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE", "INSPETOR", "CORREGEDOR")

                // === CADASTROS E USUARIOS ===
                // Viaturas: visualizacao para todos, edicao restrita
                .requestMatchers("/cadastros/viaturas", "/cadastros/viaturas/{id}").authenticated()
                .requestMatchers("/cadastros/viaturas/**").hasAnyRole("ADMIN", "COMANDANTE", "SUBCOMANDANTE")
                // Demais cadastros so ADMIN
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
