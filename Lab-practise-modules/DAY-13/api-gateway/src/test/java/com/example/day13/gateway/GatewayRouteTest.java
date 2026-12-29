package com.example.day13.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class GatewayRouteTest {

    @Autowired
    private RouteDefinitionLocator routeDefinitionLocator;

    @Test
    void routesPointAtRegisteredServices() {
        Set<String> routes = routeDefinitionLocator.getRouteDefinitions()
                .map(RouteDefinition::getId)
                .collect(Collectors.toSet())
                .block();

        assertThat(routes).containsExactlyInAnyOrder(
                "student-service",
                "course-service",
                "enrollment-service",
                "ai-service");
    }
}
