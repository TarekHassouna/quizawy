package com.quizawy.exam.service;

import com.quizawy.exam.dto.LoginRequest;
import com.quizawy.exam.dto.LoginResponse;
import com.quizawy.exam.dto.RegisterRequest;
import com.quizawy.exam.exception.InvalidCredentialsException;
import com.quizawy.exam.model.Role;
import com.quizawy.exam.model.User;
import com.quizawy.exam.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse authenticate(LoginRequest request) {
        if (request.email() == null || request.password() == null) {
            throw new InvalidCredentialsException("Email and password are required");
        }
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        String token = UUID.randomUUID().toString();
        return new LoginResponse(user.getUserId(), user.getName(), user.getEmail(), user.getRole(), token);
    }

    public LoginResponse register(RegisterRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }
        if (request.email() == null || request.email().isBlank() || !request.email().contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        if (request.password() == null || request.password().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        Role role = request.role() != null ? request.role() : Role.STUDENT;
        User saved = userRepository.save(new User(
                request.name().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                role));
        String token = UUID.randomUUID().toString();
        return new LoginResponse(saved.getUserId(), saved.getName(), saved.getEmail(), saved.getRole(), token);
    }
}
