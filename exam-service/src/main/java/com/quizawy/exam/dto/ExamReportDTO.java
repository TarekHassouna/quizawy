package com.quizawy.exam.dto;

import com.quizawy.exam.model.Exam;
import java.util.List;

public record ExamReportDTO(Exam exam, List<Object> grades, List<Object> proctoringLogs) {
}
