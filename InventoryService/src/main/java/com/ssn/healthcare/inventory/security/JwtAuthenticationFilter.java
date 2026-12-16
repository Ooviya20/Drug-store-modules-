
package com.ssn.healthcare.inventory.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        System.out.println("===== JWT FILTER START =====");
        System.out.println("METHOD: " + request.getMethod());
        System.out.println("URI: " + request.getRequestURI());

        String authHeader = request.getHeader(
                HttpHeaders.AUTHORIZATION
        );

        // No token: continue.
        // Spring Security will handle unauthenticated access.
        if (authHeader == null || authHeader.isBlank()) {

            System.out.println("AUTHORIZATION HEADER MISSING");

            filterChain.doFilter(request, response);
            return;
        }

        // Check Bearer format
        if (!authHeader.startsWith("Bearer ")) {

            System.out.println("INVALID AUTHORIZATION FORMAT");

            sendUnauthorized(response);
            return;
        }

        String token = authHeader.substring(7).trim();

        if (token.isEmpty()) {

            System.out.println("EMPTY JWT TOKEN");

            sendUnauthorized(response);
            return;
        }

        try {

            // Validate JWT
            if (!jwtService.isTokenValid(token)) {

                System.out.println("JWT TOKEN INVALID");

                sendUnauthorized(response);
                return;
            }

            System.out.println("JWT TOKEN VALID");

            // Extract claims
            var claims = jwtService.extractAllClaims(token);

            String email = claims.getSubject();

            String role = claims.get("role", String.class);

            if (email == null || email.isBlank()
                    || role == null || role.isBlank()) {

                System.out.println("JWT CLAIMS MISSING");

                sendUnauthorized(response);
                return;
            }

            // Normalize role
            role = role.trim().toUpperCase(Locale.ROOT);

            // Avoid duplicate ROLE_ prefix
            if (role.startsWith("ROLE_")) {
                role = role.substring(5);
            }

            System.out.println("EMPLOYEE EMAIL: " + email);
            System.out.println("EMPLOYEE ROLE: " + role);

            // Convert role into Spring Security authority
            SimpleGrantedAuthority authority =
                    new SimpleGrantedAuthority("ROLE_" + role);

            // Create authenticated user
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(authority)
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            // Store authentication in SecurityContext
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            System.out.println(
                    "AUTHENTICATION SET SUCCESSFULLY"
            );

            System.out.println(
                    "GRANTED AUTHORITY: " + authority.getAuthority()
            );

        } catch (Exception e) {

            System.out.println(
                    "JWT AUTHENTICATION ERROR: " + e.getMessage()
            );

            SecurityContextHolder.clearContext();

            sendUnauthorized(response);
            return;
        }

        System.out.println("===== JWT FILTER END =====");

        filterChain.doFilter(request, response);
    }

    private void sendUnauthorized(HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        response.setStatus(
                HttpServletResponse.SC_UNAUTHORIZED
        );

        response.setContentType("application/json");

        response.getWriter().write(
                "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Invalid or expired JWT token\"}"
        );
    }
}
