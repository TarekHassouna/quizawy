package com.quizawy.session.aspect;

import com.quizawy.session.dto.ProctoringEventDTO;
import com.quizawy.session.dto.StartSessionResponse;
import com.quizawy.session.model.ExamSession;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Aspect
@Component
public class ProctoringAuditAspect {

    private static final Logger log = LoggerFactory.getLogger(ProctoringAuditAspect.class);
    private final RestClient proctoringClient;

    public ProctoringAuditAspect(
            RestClient.Builder builder,
            @Value("${proctoring.service.url}") String proctoringUrl) {
        this.proctoringClient = builder.baseUrl(proctoringUrl).build();
    }

    @AfterReturning(
            pointcut = "execution(* com.quizawy.session.controller.SessionController.startSession(..))",
            returning = "response")
    public void auditSessionStart(Object response) {
        if (response instanceof ResponseEntity<?> entity && entity.getBody() instanceof StartSessionResponse body) {
            ExamSession s = body.session();
            recordEvent(new ProctoringEventDTO(s.getSessionId(), s.getExamId(), s.getStudentId(), "SESSION_STARTED", s.getClientIp()));
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.quizawy.session.controller.SessionController.tabSwitch(..))",
            returning = "event")
    public void auditTabSwitch(ProctoringEventDTO event) {
        if (event != null) {
            recordEvent(event);
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.quizawy.session.controller.SessionController.ipChange(..))",
            returning = "event")
    public void auditIpChange(ProctoringEventDTO event) {
        if (event != null) {
            recordEvent(event);
        }
    }

    public void recordEvent(ProctoringEventDTO event) {
        try {
            proctoringClient.post()
                    .uri("/logs")
                    .body(event)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Proctoring event recorded: {} for session {}", event.eventType(), event.sessionId());
        } catch (Exception ex) {
            log.warn("Could not send proctoring event {}: {}", event.eventType(), ex.getMessage());
        }
    }
}
