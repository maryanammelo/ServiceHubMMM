package com.servicehub.servicehub_api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean org.springdoc.core.models.GroupedOpenApi v1Api() {
        return org.springdoc.core.models.GroupedOpenApi.builder().group("v1").pathsToMatch("/api/v1/**").build();
    }
    @Bean org.springdoc.core.models.GroupedOpenApi legacyApi() {
        return org.springdoc.core.models.GroupedOpenApi.builder().group("legacy").pathsToMatch("/api/auth/**","/api/servicos/**","/api/usuarios/**").build();
    }
    @Bean OpenAPI serviceHubOpenAPI() {
        return new OpenAPI().info(new Info().title("ServiceHub API").version("v1")
                .description("API de serviços com autenticação JWT e perfis ADMIN, PROVIDER e CLIENT."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
