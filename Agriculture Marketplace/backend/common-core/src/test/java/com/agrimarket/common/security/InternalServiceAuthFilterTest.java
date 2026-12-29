package com.agrimarket.common.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;

class InternalServiceAuthFilterTest {

    private static final String TOKEN = "test-internal-service-token-123";

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_shouldAuthenticateWithValidInternalToken() throws Exception {
        InternalServiceAuthFilter filter = new InternalServiceAuthFilter(TOKEN);
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/inventory/reserve");
        req.addHeader(InternalServiceAuthFilter.HEADER_NAME, TOKEN);
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilter(req, res, new MockFilterChain());

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertTrue(auth.getAuthorities().stream()
                .anyMatch(a -> InternalServiceAuthFilter.ROLE_INTERNAL_SERVICE.equals(a.getAuthority())));
    }

    @Test
    void doFilter_shouldLeaveUnauthenticatedWhenTokenMissingOrInvalid() throws Exception {
        InternalServiceAuthFilter filter = new InternalServiceAuthFilter(TOKEN);

        MockHttpServletRequest missingReq = new MockHttpServletRequest("POST", "/api/inventory/reserve");
        filter.doFilter(missingReq, new MockHttpServletResponse(), new MockFilterChain());
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        MockHttpServletRequest badReq = new MockHttpServletRequest("POST", "/api/inventory/reserve");
        badReq.addHeader(InternalServiceAuthFilter.HEADER_NAME, "wrong-token");
        filter.doFilter(badReq, new MockHttpServletResponse(), new MockFilterChain());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
