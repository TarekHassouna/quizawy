package com.quizawy.grading.aspect;

import com.quizawy.grading.dto.SessionValidityDTO;
import com.quizawy.grading.dto.SubmissionRequest;
import com.quizawy.grading.exception.ExamExpiredException;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Aspect
@Component
public class TimeWindowAspect {

    private final RestClient sessionClient;

    public TimeWindowAspect(
            RestClient.Builder builder,
            @Value("${session.service.url}") String sessionUrl) {
        this.sessionClient = builder.baseUrl(sessionUrl).build();
    }

    @Before("execution(* com.quizawy.grading.controller.GradingController.submitExam(..)) && args(request, ..)")
    public void checkDeadline(SubmissionRequest request) {
        if (request == null || request.sessionId() == null) {
            throw new IllegalArgumentException("Please start an exam session before submitting.");
        }
        SessionValidityDTO validity;
        try {
            validity = sessionClient.get()
                    .uri("/sessions/{id}/valid", request.sessionId())
                    .retrieve()
                    .body(SessionValidityDTO.class);
        } catch (Exception ex) {
            throw new ExamExpiredException("Could not verify your exam session. Please try again.");
        }
        if (validity == null || !validity.valid()) {
            throw new ExamExpiredException("Time is up! This exam can no longer be submitted.");
        }
    }
}
