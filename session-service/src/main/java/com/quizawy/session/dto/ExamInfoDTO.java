package com.quizawy.session.dto;

public record ExamInfoDTO(Long examId, String title, String course, int durationMinutes, double totalMarks, boolean active) {
}
