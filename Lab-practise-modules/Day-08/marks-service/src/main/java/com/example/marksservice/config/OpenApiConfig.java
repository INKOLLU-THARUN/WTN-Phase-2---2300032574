package com.example.marksservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI marksOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Marks Service API")
                .description("Independent CRUD microservice for marks records")
                .version("1.0.0")
                .contact(new Contact().name("Day 08 Student Management")));
    }
}
