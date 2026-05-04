package com.order.app.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.order.app.dto.AuthResponse;
import com.order.app.dto.ChangePasswordRequest;
import com.order.app.dto.ForgotPasswordRequest;
import com.order.app.dto.LoginRequest;
import com.order.app.dto.OtpRequest;
import com.order.app.dto.RegisterRequest;
import com.order.app.dto.ResetPasswordRequest;
import com.order.app.dto.UserDto;
import com.order.app.model.User;
import com.order.app.repo.UserRepository;
import com.order.app.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
    	 String email = request.getEmail();

    	    if (userRepository.existsByEmail(email)) {
    	        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    	                             .body("Email already registered. Please login.");
    	    }
        String msg = userService.register(request);
        return ResponseEntity.ok(msg);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody OtpRequest request) {
        AuthResponse response = userService.verifyOtpAndGenerateToken(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserProfile(@PathVariable Long id) {
        UserDto dto = userService.getUserById(id);
        return ResponseEntity.ok(dto);
    }
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(Pageable pageable) {
        Page<User> page = userService.getAllUsers(pageable); // return Page<User> from service

        Map<String, Object> response = new HashMap<>();
        response.put("content", page.getContent().stream()
                                     .filter(u -> !"ADMIN".equals(u.getRole())) // exclude admin
                                     .toList());
        response.put("currentPage", page.getNumber());
        response.put("totalItems", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());

        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/toggle-block")
    public ResponseEntity<Map<String, String>> toggleBlock(@PathVariable Long id) {
        boolean blocked = userService.toggleBlock(id);
        String message = blocked ? "User blocked" : "User unblocked";

        Map<String, String> response = new HashMap<>();
        response.put("message", message);

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
    	userService.forgotPassword(request);
        return ResponseEntity.ok("Reset link sent to email");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
    	userService.resetPassword(request);
        return ResponseEntity.ok("Password reset successful");
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
    	userService.changePassword(request);
        return ResponseEntity.ok("Password changed successfully");
    }
}
