package com.example.auth_service.config;

import com.example.auth_service.entity.Employee;
import com.example.auth_service.enums.Role;
import com.example.auth_service.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class AdminDataInitializer {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner createAdmin() {

        return args -> {

            if (!employeeRepository.existsByEmail("admin@gmail.com")) {

                Employee admin = new Employee();

                admin.setEmployeeName("System Admin");
                admin.setEmail("admin@gmail.com");

                admin.setPassword(
                        passwordEncoder.encode("Admin@123")
                );

                admin.setRole(Role.ADMIN);

                employeeRepository.save(admin);

                System.out.println("ADMIN ACCOUNT CREATED SUCCESSFULLY");

            } else {

                System.out.println("ADMIN ACCOUNT ALREADY EXISTS");
            }
        };
    }
}