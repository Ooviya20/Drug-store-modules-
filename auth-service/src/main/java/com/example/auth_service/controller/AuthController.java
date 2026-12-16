package com.example.auth_service.controller;

import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.AuthResponse;
import com.example.auth_service.entity.Employee;
import com.example.auth_service.service.EmployeeService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmployeeService employeeService;

    // Employee Registration
    @PostMapping("/register")
    public String registerEmployee(@RequestBody RegisterRequest request) {

        Employee employee = employeeService.registerEmployee(request);

        return "Employee registered successfully. Employee ID: "
                + employee.getEmployeeId();
    }

    // Employee Login
    @PostMapping("/login")
    public AuthResponse loginEmployee(@RequestBody LoginRequest request) {

        return employeeService.loginEmployee(request);
    }

    @GetMapping("/profile")
    public String profile() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String role = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .toList()
                .toString();

        return "Welcome " + authentication.getName()
                + ". Your role is " + role;
    }

    @GetMapping("/admin")
    public String adminAccess() {
        return "Welcome Admin! You have ADMIN access.";
    }

    @GetMapping("/pharmacist")
    public String pharmacistAccess() {
        return "Welcome Pharmacist! You have PHARMACIST access.";
    }

    @GetMapping("/stock-manager")
    public String stockManagerAccess() {
        return "Welcome Stock Manager! You have STOCK_MANAGER access.";
    }
}