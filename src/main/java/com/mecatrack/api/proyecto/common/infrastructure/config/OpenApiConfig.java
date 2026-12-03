package com.mecatrack.api.proyecto.common.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mecatrackOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MecaTrack API")
                        .version("1.0")
                        .description("Endpoints de autenticación, perfil y seguimiento académico"));
    }
}