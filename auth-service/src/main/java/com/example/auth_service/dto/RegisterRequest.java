
package com.example.auth_service.dto;

import com.example.auth_service.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    private String employeeName;

    private String email;

    private String password;

    private Role role;
}
