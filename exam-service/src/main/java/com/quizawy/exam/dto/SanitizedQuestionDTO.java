package com.quizawy.exam.dto;

import com.quizawy.exam.model.QuestionType;
import java.util.List;

public record SanitizedQuestionDTO(Long questionId, Long examId, String text, QuestionType type, List<String> options, double points) {
}
