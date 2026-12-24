package com.quizawy.exam.dto;

import com.quizawy.exam.model.Role;

public record RegisterRequest(String name, String email, String password, Role role) {
}
