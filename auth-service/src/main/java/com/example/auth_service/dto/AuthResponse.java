
package com.example.auth_service.dto;

import com.example.auth_service.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {

    private Long employeeId;

    private String employeeName;

    private String email;

    private Role role;

    private String token;
}
