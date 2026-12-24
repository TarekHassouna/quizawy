package com.quizawy.session.dto;

public record EventRequest(Long sessionId, Long examId, Long studentId, String ipAddress) {
}
