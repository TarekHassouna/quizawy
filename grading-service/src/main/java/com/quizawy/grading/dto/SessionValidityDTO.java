package com.quizawy.grading.dto;

public record SessionValidityDTO(boolean valid, boolean expired, SessionData session) {
    public record SessionData(Long sessionId, Long examId, Long studentId, String clientIp, String status) {
    }
}
