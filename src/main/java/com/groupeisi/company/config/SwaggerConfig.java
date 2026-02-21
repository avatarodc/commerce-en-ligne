package com.groupeisi.company.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration de la documentation OpenAPI 3 (Swagger UI).
 * Accessible sur : http://localhost:8080/swagger-ui/index.html
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Commerce En Ligne API")
                        .description("API REST de gestion des produits, achats et ventes.\n\n" +
                                "## Fonctionnalités\n" +
                                "- **Produits** : CRUD complet avec vérification d'unicité de la référence\n" +
                                "- **Achats** : Enregistrement avec mise à jour automatique du stock (+)\n" +
                                "- **Ventes** : Enregistrement avec mise à jour automatique du stock (-) et vérification de disponibilité")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Mamadou Gueye")
                                .email("odcmamadougueye@gmail.com"))
                        .license(new License()
                                .name("MIT License")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Serveur local"),
                        new Server().url("http://localhost:8090").description("Serveur Docker")
                ));
    }
}
