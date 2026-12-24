package com.quizawy.exam.controller;

import com.quizawy.exam.dto.LoginRequest;
import com.quizawy.exam.dto.LoginResponse;
import com.quizawy.exam.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.authenticate(request);
    }
}
