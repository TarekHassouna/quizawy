package com.quizawy.exam.service;

import com.quizawy.exam.dto.LoginRequest;
import com.quizawy.exam.dto.LoginResponse;
import com.quizawy.exam.exception.InvalidCredentialsException;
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
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        String token = UUID.randomUUID().toString();
        return new LoginResponse(user.getUserId(), user.getName(), user.getEmail(), user.getRole(), token);
    }
}
