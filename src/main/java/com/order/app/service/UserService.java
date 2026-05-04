package com.order.app.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.order.app.dto.AuthResponse;
import com.order.app.dto.ChangePasswordRequest;
import com.order.app.dto.ForgotPasswordRequest;
import com.order.app.dto.LoginRequest;
import com.order.app.dto.RegisterRequest;
import com.order.app.dto.ResetPasswordRequest;
import com.order.app.dto.UserDto;
import com.order.app.model.User;

public interface UserService {

	 public String register(RegisterRequest request);

	public AuthResponse login(LoginRequest request);

	public UserDto getUserById(Long id);
	
	public AuthResponse verifyOtpAndGenerateToken(String email, String otp);
	
//	public UserDto getProfile(String email);
	
	public Page<User> getAllUsers(Pageable pageable);
	public boolean toggleBlock(Long id);
	
	void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    void changePassword(ChangePasswordRequest request);
}

