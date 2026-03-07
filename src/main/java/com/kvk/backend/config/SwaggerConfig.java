package com.kvk.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger Configuration.
 * Добавляет поддержку JWT Bearer в Swagger UI.
 */
@Configuration
public class SwaggerConfig {

        @Bean
        public OpenAPI openAPI() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("KVK — Квартира в кармане API")
                                                .description("Backend API for КВК mobile application")
                                                .version("1.0.0"))
                                .addSecurityItem(
                                                new SecurityRequirement().addList("Bearer Authentication"))
                                .components(
                                                new Components().addSecuritySchemes(
                                                                "Bearer Authentication",
                                                                new SecurityScheme()
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")
                                                                                .description("Вставьте JWT токен, полученный из /api/auth/login")));
        }
}
