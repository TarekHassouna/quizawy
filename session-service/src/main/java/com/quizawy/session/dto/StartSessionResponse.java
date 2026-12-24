package com.quizawy.session.dto;

import com.quizawy.session.model.ExamSession;
import java.util.List;

public record StartSessionResponse(ExamSession session, List<Object> paper) {
}
