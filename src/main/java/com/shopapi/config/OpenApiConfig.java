package com.shopapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shopApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shop API")
                        .description("Production-quality Product & Category REST API")
                        .version("v1")
                        .contact(new Contact().name("Shop API Team").email("support@shopapi.local"))
                        .license(new License().name("MIT")));
    }
}
