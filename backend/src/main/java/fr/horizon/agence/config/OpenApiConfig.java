package fr.horizon.agence.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI agenceHorizonOpenAPI() {
        String scheme = "bearer-jwt";
        return new OpenAPI()
                .info(new Info()
                        .title("Agence Horizon")
                        .version("1.0")
                        .description("API de gestion des biens, visites, offres et compromis de l'agence Horizon Immobilier Maroc. "
                                + "Authentification JWT. Les mots de passe ne sont jamais renvoyés."))
                .addSecurityItem(new SecurityRequirement().addList(scheme))
                .components(new Components().addSecuritySchemes(scheme, new SecurityScheme()
                        .name(scheme)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
