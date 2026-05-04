package com.order.app.dto;

import com.order.app.enums.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
	@NotNull(message = "User ID cannot be null")
    private Long userId;

    @NotBlank(message = "Token cannot be blank")
    private String token;

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotNull(message = "Role is required")
    private Role role;

    @NotBlank(message = "Username cannot be blank")
    private String username;
    
    private String phoneNumber;
    
    private boolean blocked;
}
