package com.quizawy.grading.dto;

public record ProctoringEventDTO(Long sessionId, Long examId, Long studentId, String eventType, String ipAddress) {
}
