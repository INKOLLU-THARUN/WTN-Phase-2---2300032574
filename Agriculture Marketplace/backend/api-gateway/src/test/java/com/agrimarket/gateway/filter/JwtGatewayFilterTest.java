package com.agrimarket.gateway.filter;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class JwtGatewayFilterTest {

    private final JwtGatewayFilter filter = new JwtGatewayFilter(
            "TestSecretKeyForJwtGatewayFilterMustBeAtLeast256BitsLong123456"
    );

    private boolean passesThrough(HttpMethod method, String path) {
        MockServerHttpRequest req = MockServerHttpRequest.method(method, path).build();
        MockServerWebExchange exchange = MockServerWebExchange.from(req);
        AtomicBoolean called = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            called.set(true);
            return Mono.empty();
        };
        filter.filter(exchange, chain).block();
        if (!called.get()) {
            assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        }
        return called.get();
    }

    @Test
    void filter_shouldAllowNewlyAlignedPublicEndpointsWithoutJwt() {
        assertTrue(passesThrough(HttpMethod.POST, "/api/ai/support/chat"));
        assertTrue(passesThrough(HttpMethod.GET, "/api/users/languages"));
        assertTrue(passesThrough(HttpMethod.GET, "/api/users/public/2"));
        assertTrue(passesThrough(HttpMethod.GET, "/api/logistics/providers"));
        assertTrue(passesThrough(HttpMethod.GET, "/api/logistics/track/order/10"));
    }

    @Test
    void filter_shouldRejectProtectedAndInternalEndpointsWithoutJwt() {
        assertFalse(passesThrough(HttpMethod.POST, "/api/inventory/reserve"));
        assertFalse(passesThrough(HttpMethod.POST, "/api/logistics/book"));
        assertFalse(passesThrough(HttpMethod.POST, "/api/logistics/track/order/10"));
        assertFalse(passesThrough(HttpMethod.GET, "/api/orders/my-orders"));
        assertFalse(passesThrough(HttpMethod.GET, "/api/users/me"));
        assertFalse(passesThrough(HttpMethod.POST, "/api/ai/assist/listing"));
    }
}
