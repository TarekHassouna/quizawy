package com.quizawy.session.dto;

import com.quizawy.session.model.ExamSession;

public record SessionValidityDTO(boolean valid, boolean expired, ExamSession session) {
}
