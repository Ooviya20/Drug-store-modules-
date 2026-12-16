package com.ssn.healthcare.Order_Management_Service.config;

import com.ssn.healthcare.Order_Management_Service.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        System.out.println("===== ORDER SECURITY CONFIG METHOD CALLED =====");

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        ))

                .authorizeHttpRequests(auth -> auth

                        // GET APIs
                        .requestMatchers(HttpMethod.GET, "/api/orders/**")
                        .hasAnyRole(
                                "ADMIN",
                                "PHARMACIST",
                                "STOCK_MANAGER"
                        )

                        // POST API
                        .requestMatchers(HttpMethod.POST, "/api/orders")
                        .hasAnyRole(
                                "ADMIN",
                                "PHARMACIST"
                        )

                        // PUT API
                        .requestMatchers(HttpMethod.PUT, "/api/orders/**")
                        .hasAnyRole(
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

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter>
    jwtFilterRegistration(JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }

}

