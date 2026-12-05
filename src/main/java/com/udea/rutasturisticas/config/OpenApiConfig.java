package com.udea.rutasturisticas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rutasOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Rutas Turísticas API")
                .description("API REST de países, ciudades, tipos, rutas y paradas.")
                .version("1.0.0"));
    }
}
