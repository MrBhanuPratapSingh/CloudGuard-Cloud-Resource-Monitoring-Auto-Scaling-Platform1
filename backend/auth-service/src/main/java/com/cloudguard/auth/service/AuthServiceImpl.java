
package com.cloudguard.auth.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cloudguard.auth.dto.request.ForgotPasswordRequest;
import com.cloudguard.auth.dto.request.LoginRequest;
import com.cloudguard.auth.dto.request.RegisterRequest;
import com.cloudguard.auth.dto.response.AuthResponse;
import com.cloudguard.auth.entity.PasswordResetToken;
import com.cloudguard.auth.entity.User;
import com.cloudguard.auth.exception.EmailAlreadyExistsException;
import com.cloudguard.auth.repository.PasswordResetTokenRepository;
import com.cloudguard.auth.repository.UserRepository;
import com.cloudguard.auth.security.JwtUtil;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;

import com.cloudguard.auth.dto.request.CreateUserProfileRequest;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final RestClient.Builder restClientBuilder;

    @Value("${app.user-service.url}")
    private String userServiceUrl;

    @Value("${app.internal.api-key}")
    private String internalApiKey;

    // REGISTER
    @Override
    @Transactional
    public String register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Email already registered: " + request.getEmail()
            );
        }

        // Step 1: Create user in Auth Service database
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        User savedUser = userRepository.save(user);

        // Step 2: Prepare profile data for User Service
        CreateUserProfileRequest profileRequest =
                new CreateUserProfileRequest(
                        savedUser.getId(),
                        savedUser.getName(),
                        savedUser.getEmail()
                );

        // Step 3: Call User Service using internal API key
        restClientBuilder.build()
                .post()
                .uri(userServiceUrl + "/api/users/internal/profile")
                .header("X-Internal-API-Key", internalApiKey)
                .body(profileRequest)
                .retrieve()
                .toBodilessEntity();

        return "User registered successfully";
    }

    // LOGIN
    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password")
                );

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(
                user.getEmail(), user.getRole()
        );

        return new AuthResponse(
                token,
                "Bearer",
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

    // FORGOT PASSWORD
    @Override
    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        passwordResetTokenRepository.deleteByUser(user);

        String token = UUID.randomUUID().toString();

        LocalDateTime expiryDate =
                LocalDateTime.now().plusMinutes(15);

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(expiryDate)
                .used(false)
                .build();

        passwordResetTokenRepository.save(resetToken);

        String resetLink =
                "http://localhost:5173/reset-password?token=" + token;

        emailService.sendPasswordResetEmail(
                user.getEmail(), resetLink
        );

        return "Password reset link sent successfully";
    }

    // RESET PASSWORD
    @Override
    @Transactional
    public String resetPassword(String token, String newPassword) {

        PasswordResetToken resetToken =
                passwordResetTokenRepository.findByToken(token)
                        .orElseThrow(() ->
                                new RuntimeException("Invalid reset token")
                        );

        if (resetToken.isUsed()) {
            throw new RuntimeException("Reset token has already been used");
        }

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reset token has expired");
        }

        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        resetToken.setUsed(true);

        passwordResetTokenRepository.save(resetToken);

        return "Password reset successfully";
    }
}
