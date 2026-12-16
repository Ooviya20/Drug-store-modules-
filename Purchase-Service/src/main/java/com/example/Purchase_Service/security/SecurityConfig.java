package com.example.Purchase_Service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CustomAuthenticationEntryPoint authenticationEntryPoint,
            CustomAccessDeniedHandler accessDeniedHandler) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )

                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .authorizeHttpRequests(auth -> auth

                        // Read operations
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/distributors/**",
                                "/api/purchase-orders/**",
                                "/api/payments/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "PHARMACIST",
                                "STOCK_MANAGER"
                        )

                        // Create and update operations
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/distributors/**",
                                "/api/purchase-orders/**",
                                "/api/payments/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "STOCK_MANAGER"
                        )

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/distributors/**",
                                "/api/purchase-orders/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "STOCK_MANAGER"
                        )

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/distributors/**"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}

