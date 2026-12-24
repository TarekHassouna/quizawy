package com.quizawy.grading.exception;

public class ExamExpiredException extends RuntimeException {
    public ExamExpiredException(String message) {
        super(message);
    }
}
