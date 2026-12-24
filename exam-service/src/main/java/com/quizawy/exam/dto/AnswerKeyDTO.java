package com.quizawy.exam.dto;

import com.quizawy.exam.model.QuestionType;

public record AnswerKeyDTO(Long questionId, QuestionType type, String correctAnswer, double points) {
}
