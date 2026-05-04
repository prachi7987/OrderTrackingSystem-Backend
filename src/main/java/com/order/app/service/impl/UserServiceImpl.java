package com.order.app.service.impl;

import com.order.app.dto.*;
import com.order.app.enums.Role;
import com.order.app.model.PasswordResetToken;
import com.order.app.model.User;
import com.order.app.repo.PasswordResetTokenRepository;
import com.order.app.repo.UserRepository;
import com.order.app.service.UserService;
import com.order.app.utils.EmailService;
import com.order.app.utils.JwtToken;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtToken jwtToken;

	@Autowired
	private EmailService emailService;
	@Autowired
	private PasswordResetTokenRepository tokenRepository;
	
	@Autowired
	private SimpMessagingTemplate messagingTemplate;

	private final Map<String, RegisterRequest> pendingUsers = new HashMap<>();
	private final Map<String, String> otpStorage = new HashMap<>();

	@Override
	public String register(RegisterRequest request) {
		String email = request.getEmail();
		
		 if (userRepository.existsByEmail(email)) {
		        return "Email already registered. Please login.";
		    }

//		if (pendingUsers.containsKey(email)) {
//			return "OTP already sent. Please verify.";
//		}
		 
		 if (pendingUsers.containsKey(email)) {
			    otpStorage.remove(email);
			    pendingUsers.remove(email);
			}
		pendingUsers.put(email, request);

		String otp = generateOtp();
		otpStorage.put(email, otp);

		try {
			emailService.sendOtpEmail(email, otp);
		} catch (Exception e) {
			System.err.println("Failed to send OTP: " + e.getMessage());
		}
		System.out.println("OTP for " + email + " is: " + otp);

		return "OTP sent to " + email + ". Please verify.";
	}

	@Override
	public AuthResponse verifyOtpAndGenerateToken(String email, String otp) {
		String storedOtp = otpStorage.get(email);
		RegisterRequest request = pendingUsers.get(email);

		if (storedOtp != null && storedOtp.equals(otp) && request != null) {
			// remove from temporary storage
			otpStorage.remove(email);
			pendingUsers.remove(email);

			User user = new User();
			BeanUtils.copyProperties(request, user);
			user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

			boolean isFirstUser = userRepository.count() == 0;
			if (isFirstUser) {
				user.setRole(Role.ADMIN);
			} else {
				user.setRole(Role.CUSTOMER);
			}
			user.setVerified(true);
			userRepository.save(user);

			Map<String, Object> claims = new HashMap<>();
			claims.put("role", user.getRole().name());
			String token = jwtToken.generateToken(email, claims);

			AuthResponse response = new AuthResponse();
			response.setToken(token);
			return response;
		} else {
			throw new RuntimeException("Invalid or expired OTP");
		}
	}

	@Override
	public AuthResponse login(LoginRequest request) {
		String input = request.getUsername();

	    Optional<User> userOptional = userRepository
	            .findByEmailOrPhoneNumber(input, input);

	    User user = userOptional.orElseThrow(() ->
	            new IllegalStateException("Invalid email or phone number"));

		 if (user.isBlocked()) {
		        throw new IllegalStateException("Your account is blocked. Please contact admin.");
		 }
		 
		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			throw new IllegalStateException("Invalid email or password");
		}

		if (!user.isVerified()) {
			throw new IllegalStateException("Please verify your account with OTP first.");
		}

		Map<String, Object> claims = new HashMap<>();
		claims.put("role", user.getRole().name());
		String token = jwtToken.generateToken(user.getEmail(), claims);

		AuthResponse response = new AuthResponse();
		response.setToken(token);
		response.setEmail(user.getEmail());
		response.setRole(user.getRole());
		response.setUserId(user.getId());
		response.setUsername(user.getUsername());
		response.setPhoneNumber(user.getPhoneNumber());
		response.setBlocked(user.isBlocked());
		return response;
	}

	@Override
	public UserDto getUserById(Long id) {
		User user = userRepository.findById(id).orElseThrow(() -> new IllegalStateException("User not found"));

		UserDto dto = new UserDto();
		BeanUtils.copyProperties(user, dto);
		return dto;
	}

	private String generateOtp() {
		return String.valueOf(new Random().nextInt(900000) + 100000);
	}
	
	public Page<User> getAllUsers(Pageable pageable) {
	    // Fetch paginated users from DB
	    Page<User> usersPage = userRepository.findAll(pageable);

	    // Filter out ADMIN users
	    List<User> filteredUsers = usersPage.getContent().stream()
	        .filter(u -> !"ADMIN".equals(u.getRole()))
	        .collect(Collectors.toList());

	    // Return a new Page object with filtered users
	    return new PageImpl<User>(filteredUsers, pageable, usersPage.getTotalElements());
	}
	
	public boolean toggleBlock(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        user.setBlocked(!user.isBlocked());

        userRepository.save(user);
        
        if (user.isBlocked()) {
            Map<String, Object> payload = new HashMap<>();
            payload.put("type", "LOGOUT");
            payload.put("userId", user.getId());
            payload.put("email", user.getEmail());

            messagingTemplate.convertAndSend("/topic/user-block", payload);
        }

        return user.isBlocked();
    }
	
	
	 @Override
	 @Transactional
	    public void forgotPassword(ForgotPasswordRequest request) {

	        User user = userRepository.findByEmail(request.getEmail())
	                .orElseThrow(() -> new RuntimeException("User not found"));

	        tokenRepository.deleteByUser(user);

	        String token = UUID.randomUUID().toString();

	        PasswordResetToken resetToken = PasswordResetToken.builder()
	                .token(token)
	                .user(user)
	                .expiryDate(LocalDateTime.now().plusMinutes(10)) // 10 min expiry
	                .build();

	        tokenRepository.save(resetToken);

	        // send email
	        String resetLink = "http://localhost:4200/reset-password?token=" + token;

	        emailService.sendEmail(
	                user.getEmail(),
	                "Reset Password",
	                "Click here to reset password: " + resetLink
	        );
	    }

	    @Override
	    @Transactional
	    public void resetPassword(ResetPasswordRequest request) {

	        PasswordResetToken token = tokenRepository.findByToken(request.getToken())
	                .orElseThrow(() -> new RuntimeException("Invalid token"));

	        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
	            throw new RuntimeException("Token expired");
	        }

	        User user = token.getUser();
	        
	        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
	            throw new RuntimeException("New password cannot be same as old password");
	        }

	        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
	        userRepository.save(user);

	        tokenRepository.delete(token);
	    }

	    @Override
	    @Transactional
	    public void changePassword(ChangePasswordRequest request) {

	        User user = getCurrentUser(); 

	        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
	            throw new RuntimeException("Old password incorrect");
	        }
	        
	        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
	            throw new RuntimeException("New password cannot be same as old password");
	        }

	        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
	        userRepository.save(user);
	    }

	    private User getCurrentUser() {
	        return jwtToken.getCurrentUser();
	    }
}
