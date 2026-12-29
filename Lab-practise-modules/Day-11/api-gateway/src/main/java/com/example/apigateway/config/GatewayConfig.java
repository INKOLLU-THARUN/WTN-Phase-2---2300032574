package com.example.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {
    @Bean
    public RouteLocator customGatewayHeaders(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("gateway-resilience-info", r -> r.path("/gateway/resilience-info")
                        .filters(f -> f.addResponseHeader("X-Gateway-Day", "Day-11-Resilience4j"))
                        .uri("lb://ENROLLMENT-SERVICE"))
                .build();
    }
}
