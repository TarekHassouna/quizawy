package com.quizawy.exam.dto;

import com.quizawy.exam.model.Role;

public record LoginResponse(Long userId, String name, String email, Role role, String token) {
}
