package com.quizawy.exam.dto;

import com.quizawy.exam.model.Question;
import java.util.List;

public record CreateExamRequest(String title, String course, int durationMinutes, Long instructorId, List<Question> questions) {
}
