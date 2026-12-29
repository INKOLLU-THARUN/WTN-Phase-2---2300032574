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
                .route("gateway-health-info", r -> r.path("/gateway/info")
                        .filters(f -> f.addResponseHeader("X-Gateway-Version", "Day-10"))
                        .uri("lb://STUDENT-SERVICE"))
                .build();
    }
}
