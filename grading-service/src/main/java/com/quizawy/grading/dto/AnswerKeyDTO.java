package com.quizawy.grading.dto;

public record AnswerKeyDTO(Long questionId, String type, String correctAnswer, double points) {
}
