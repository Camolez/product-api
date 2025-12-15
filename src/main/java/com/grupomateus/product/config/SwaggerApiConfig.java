package com.grupomateus.product.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerApiConfig {

    @Bean
    public OpenAPI productApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Gerenciamento de Produtos - Grupo Mateus")
                        .description("API REST para CRUD de produtos - Teste prático.")
                        .version("1.0.0"));
    }
}
