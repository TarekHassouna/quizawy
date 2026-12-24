package com.quizawy.grading.aspect;

import com.quizawy.grading.dto.ProctoringEventDTO;
import com.quizawy.grading.model.GradeResult;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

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
            pointcut = "execution(* com.quizawy.grading.controller.GradingController.submitExam(..))",
            returning = "result")
    public void recordEvent(GradeResult result) {
        if (result == null) {
            return;
        }
        String ip = "unknown";
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest req = attrs.getRequest();
            ip = req.getRemoteAddr();
        }
        ProctoringEventDTO event = new ProctoringEventDTO(
                result.getSessionId(),
                result.getExamId(),
                result.getStudentId(),
                "SUBMISSION",
                ip);
        try {
            proctoringClient.post()
                    .uri("/logs")
                    .body(event)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Submission audit event sent for session {}", result.getSessionId());
        } catch (Exception ex) {
            log.warn("Could not record submission audit event: {}", ex.getMessage());
        }
    }
}
