package com.order.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {
//	@NotBlank(message = "Email is required")
//    @Email(message = "Please enter a valid email address")
	 @NotBlank(message = "Username (email or phone) is required")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters")
    private String password;
}