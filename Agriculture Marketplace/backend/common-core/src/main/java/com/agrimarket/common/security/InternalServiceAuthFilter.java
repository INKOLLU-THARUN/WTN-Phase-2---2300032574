package com.agrimarket.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Authenticates trusted internal service-to-service calls carrying X-Internal-Service-Token.
 */
public class InternalServiceAuthFilter extends OncePerRequestFilter {

    public static final String HEADER_NAME = "X-Internal-Service-Token";
    public static final String ROLE_INTERNAL_SERVICE = "ROLE_INTERNAL_SERVICE";

    private final byte[] expectedTokenBytes;

    public InternalServiceAuthFilter(String expectedToken) {
        this.expectedTokenBytes = (expectedToken == null ? "" : expectedToken)
                .getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (expectedTokenBytes.length > 0 && SecurityContextHolder.getContext().getAuthentication() == null) {
            String supplied = request.getHeader(HEADER_NAME);
            if (supplied != null && !supplied.isBlank()) {
                byte[] suppliedBytes = supplied.getBytes(StandardCharsets.UTF_8);
                if (MessageDigest.isEqual(expectedTokenBytes, suppliedBytes)) {
                    var auth = new UsernamePasswordAuthenticationToken(
                            "internal-service",
                            null,
                            List.of(new SimpleGrantedAuthority(ROLE_INTERNAL_SERVICE))
                    );
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
