package com.hrm.ecorh.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration Swagger / OpenAPI 3.
 * Accessible sur : http://localhost:8080/api/v1/swagger-ui.html
 */
@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                    new Server().url("http://localhost:8080/api/v1").description("Environnement local"),
                    new Server().url("https://api.example.com/api/v1").description("Production")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                    .addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                            .name(SECURITY_SCHEME_NAME)
                            .type(SecurityScheme.Type.HTTP)
                            .scheme("bearer")
                            .bearerFormat("JWT")
                            .description("Entrez le token JWT obtenu via POST /auth/login")
                    )
                );
    }

    private Info apiInfo() {
        return new Info()
                .title("API Gestion du Personnel")
                .description("""
                    Module de gestion du personnel.
                    
                    **Rôles disponibles :**
                    - `ADMINISTRATEUR` — Gère les comptes Responsables RH
                    - `RESPONSABLE_RH` — Gère les comptes Employés
                    - `EMPLOYE`        — Consultation de son propre profil
                    """)
                .version("1.0.0")
                .contact(new Contact()
                    .name("Équipe Développement")
                    .email("dev@gestion-personnel.com"))
                .license(new License()
                    .name("MIT")
                    .url("https://opensource.org/licenses/MIT"));
    }
}
