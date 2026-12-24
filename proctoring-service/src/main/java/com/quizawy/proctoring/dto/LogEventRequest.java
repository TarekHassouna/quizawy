package com.quizawy.proctoring.dto;

import com.quizawy.proctoring.model.EventType;

public record LogEventRequest(Long sessionId, Long examId, Long studentId, EventType eventType, String ipAddress) {
}
