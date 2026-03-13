package com.demo.MVPGCM.config;
import com.demo.MVPGCM.modules.efetivo.model.Gcm;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuracao do Swagger/OpenAPI para documentacao da API.
 * Acesse em: /swagger-ui.html ou /swagger-ui/index.html
 * JSON em: /v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    @Value("${spring.application.name:Control GCM}")
    private String applicationName;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Control GCM - API")
                        .version("1.0.0")
                        .description("""
                                API do Sistema de Gestao da Guarda Civil Municipal de Jales.

                                ## Funcionalidades
                                - Gestao de Taloes de Ocorrencia
                                - Cadastro de GCMs (Guardas Civis Municipais)
                                - Controle de Viaturas
                                - Gerenciamento de Escalas e Turnos
                                - Controle de Abastecimentos e Manutencoes
                                - Relatorios e Dashboards

                                ## Autenticacao
                                A API utiliza autenticacao baseada em sessao (cookies).
                                Para endpoints REST, utilize o token CSRF no header.
                                """)
                        .contact(new Contact()
                                .name("Suporte Control GCM")
                                .email("suporte@controlgcm.jales.sp.gov.br")
                                .url("https://gcm.jales.sp.gov.br"))
                        .license(new License()
                                .name("Uso Interno")
                                .url("https://gcm.jales.sp.gov.br/termos")))
                .servers(List.of(
                        new Server()
                                .url("/")
                                .description("Servidor Local"),
                        new Server()
                                .url("https://controlgcm.jales.sp.gov.br")
                                .description("Servidor de Producao")
                ))
                .addSecurityItem(new SecurityRequirement().addList("cookieAuth"))
                .components(new Components()
                        .addSecuritySchemes("cookieAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("JSESSIONID")
                                .description("Autenticacao via sessao. Faca login em /login primeiro.")));
    }
}
