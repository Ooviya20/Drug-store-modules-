
package com.ssn.healthcare.inventory.config;

import com.ssn.healthcare.inventory.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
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

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception -> exception

                        // Authentication failed or missing JWT
                        .authenticationEntryPoint((request, response, ex) -> {

                            response.setStatus(
                                    HttpServletResponse.SC_UNAUTHORIZED
                            );

                            response.setContentType("application/json");

                            response.getWriter().write(
                                    "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Invalid or missing JWT token\"}"
                            );
                        })

                        // Authenticated but insufficient permissions
                        .accessDeniedHandler((request, response, ex) -> {

                            response.setStatus(
                                    HttpServletResponse.SC_FORBIDDEN
                            );

                            response.setContentType("application/json");

                            response.getWriter().write(
                                    "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"You do not have permission to access this resource\"}"
                            );
                        })
                )

                .authorizeHttpRequests(auth -> auth

                        // GET: All roles
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/inventory/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "PHARMACIST",
                                "STOCK_MANAGER"
                        )

                        // POST: Admin and Stock Manager
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/inventory/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "STOCK_MANAGER"
                        )

                        // PUT: Admin and Stock Manager
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/inventory/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "STOCK_MANAGER"
                        )

                        // DELETE: Admin and Stock Manager
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/inventory/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "STOCK_MANAGER"
                        )

                        // All other requests require authentication
                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // Prevent the JWT filter from running twice
    // as both a servlet filter and security filter
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter>
    jwtFilterRegistration(JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}
