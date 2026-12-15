package com.khirbladna.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI khirBladnaOpenAPI() {
        final String schemeName = "basicAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("API Khir Bladna — Produits Locaux Tunisiens")
                        .version("1.0.0")
                        .description("Service Web RESTful développé dans le cadre du module SOA et Services Web. "
                                + "Permet la découverte des produits du terroir tunisien (Gabès et Sud tunisien) "
                                + "et leur gestion sécurisée par les producteurs via HTTP Basic Authentication.")
                        .contact(new Contact()
                                .name("Équipe Khir Bladna")
                                .email("contact@khirbladna.tn")))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Authentification HTTP Basic requise pour POST, PUT, DELETE et /api/auth/me")));
    }
}
