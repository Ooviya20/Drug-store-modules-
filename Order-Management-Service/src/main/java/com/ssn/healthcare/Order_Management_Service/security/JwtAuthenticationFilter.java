
package com.ssn.healthcare.Order_Management_Service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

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

        System.out.println("===== JWT FILTER EXECUTED =====");

        // 1. Read Authorization header
        String authorizationHeader =
                request.getHeader("Authorization");

        System.out.println("AUTH HEADER PRESENT: "
                + (authorizationHeader != null));

        System.out.println("BEARER TOKEN PRESENT: "
                + (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")));

        // 2. Check Bearer token
        if (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")) {

            String token = authorizationHeader.substring(7);

            System.out.println("REQUEST METHOD: " + request.getMethod());
            System.out.println("REQUEST URI: " + request.getRequestURI());

            System.out.println("TOKEN SEGMENT COUNT: "
                    + token.split("\\.", -1).length);

            System.out.println("TOKEN HAS EXTRA WHITESPACE: "
                    + !token.equals(token.trim()));

            System.out.println("TOKEN STARTS WITH JWT PREFIX: "
                    + token.startsWith("eyJ"));

            System.out.println("===== CHECKING JWT VALIDITY =====");

            // 3. Validate JWT
            boolean valid = jwtService.isTokenValid(token);

            System.out.println("JWT VALID RESULT: " + valid);

            if (valid) {

                // 4. Extract employee details
                String email = jwtService.extractEmail(token);
                String role = jwtService.extractRole(token);

                System.out.println("JWT EMAIL EXTRACTED: " + email);
                System.out.println("JWT ROLE EXTRACTED: " + role);

                // 5. Normalize role
                if (role.startsWith("ROLE_")) {
                    role = role.substring(5);
                }

                // 6. Create authority
                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority("ROLE_" + role);

                // 7. Create authentication
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(authority)
                        );

                // 8. Store authentication in SecurityContext
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                System.out.println("JWT AUTHENTICATION SUCCESS");
                System.out.println("EMPLOYEE EMAIL: " + email);
                System.out.println("EMPLOYEE ROLE: " + role);
                System.out.println("GRANTED AUTHORITIES: "
                        + authentication.getAuthorities());

            } else {
                System.out.println("JWT VALIDATION RETURNED FALSE");
            }

        } else {
            System.out.println("NO VALID BEARER TOKEN FOUND");
        }

        // 9. Continue filter chain
        System.out.println("===== JWT FILTER END =====");

        filterChain.doFilter(request, response);
    }
}
