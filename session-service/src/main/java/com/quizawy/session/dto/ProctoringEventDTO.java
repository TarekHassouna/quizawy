package com.quizawy.session.dto;

public record ProctoringEventDTO(Long sessionId, Long examId, Long studentId, String eventType, String ipAddress) {
}
