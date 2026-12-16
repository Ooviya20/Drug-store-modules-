package com.example.auth_service.service;

import com.example.auth_service.dto.AuthResponse;
import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.dto.RegisterRequest;
import com.example.auth_service.entity.Employee;
import com.example.auth_service.repository.EmployeeRepository;
import com.example.auth_service.enums.Role;
import com.example.auth_service.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public Employee registerEmployee(RegisterRequest request) {

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Employee employee = new Employee();

        employee.setEmployeeName(request.getEmployeeName());
        employee.setEmail(request.getEmail());

        // Encrypt the password
        employee.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // Assign role
        employee.setRole(Role.PHARMACIST);

        return employeeRepository.save(employee);
    }

    public AuthResponse loginEmployee(LoginRequest request) {

        Employee employee = employeeRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Employee not found")
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                employee.getPassword())) {

            throw new RuntimeException("Invalid password");
        }

        // Generate JWT token
        String token = jwtService.generateToken(
                employee.getEmail(),
                employee.getRole().name()
        );

        // Return employee details and token
        return new AuthResponse(
                employee.getEmployeeId(),
                employee.getEmployeeName(),
                employee.getEmail(),
                employee.getRole(),
                token
        );
    }

    public Employee createAdmin(RegisterRequest request) {

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Employee employee = new Employee();

        employee.setEmployeeName(request.getEmployeeName());
        employee.setEmail(request.getEmail());

        employee.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        employee.setRole(Role.ADMIN);

        return employeeRepository.save(employee);
    }
}