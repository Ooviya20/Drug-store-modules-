
package com.example.auth_service.config;

import com.example.auth_service.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint((request, response, authException) -> {
                            System.out.println("===== 401 UNAUTHORIZED =====");
                            System.out.println("ERROR: " + authException.getMessage());

                            response.sendError(
                                    HttpServletResponse.SC_UNAUTHORIZED,
                                    "Unauthorized - JWT token required"
                            );
                        })

                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            System.out.println("===== 403 FORBIDDEN =====");
                            System.out.println("ERROR: " + accessDeniedException.getMessage());

                            response.sendError(
                                    HttpServletResponse.SC_FORBIDDEN,
                                    "Access Denied"
                            );
                        })
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers("/api/auth/admin")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/auth/pharmacist")
                        .hasRole("PHARMACIST")

                        .requestMatchers("/api/auth/stock-manager")
                        .hasRole("STOCK_MANAGER")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
