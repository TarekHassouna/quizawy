package com.quizawy.grading.dto;

import java.util.Map;

public record SubmissionRequest(Long sessionId, Long examId, Long studentId, Map<Long, String> answers) {
}
