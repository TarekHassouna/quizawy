package com.quizawy.grading.aspect;

import com.quizawy.grading.dto.ProctoringEventDTO;
import com.quizawy.grading.dto.SessionValidityDTO;
import com.quizawy.grading.model.GradeResult;
import com.quizawy.grading.util.IpResolver;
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
    private final RestClient sessionClient;

    public ProctoringAuditAspect(
            RestClient.Builder builder,
            @Value("${proctoring.service.url}") String proctoringUrl,
            @Value("${session.service.url}") String sessionUrl) {
        this.proctoringClient = builder.baseUrl(proctoringUrl).build();
        this.sessionClient = builder.baseUrl(sessionUrl).build();
    }

    @AfterReturning(
            pointcut = "execution(* com.quizawy.grading.controller.GradingController.submitExam(..))",
            returning = "result")
    public void recordEvent(GradeResult result) {
        if (result == null) {
            return;
        }
        HttpServletRequest req = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            req = attrs.getRequest();
        }
        String ip = IpResolver.resolve(req);

        try {
            SessionValidityDTO.SessionData session = sessionClient.get()
                    .uri("/sessions/{id}", result.getSessionId())
                    .retrieve()
                    .body(SessionValidityDTO.SessionData.class);
            if (session != null && session.clientIp() != null && !session.clientIp().equals(ip)) {
                sendLog(new ProctoringEventDTO(
                        result.getSessionId(),
                        result.getExamId(),
                        result.getStudentId(),
                        "IP_CHANGE",
                        ip));
            }
        } catch (Exception ignored) {
        }

        sendLog(new ProctoringEventDTO(
                result.getSessionId(),
                result.getExamId(),
                result.getStudentId(),
                "SUBMISSION",
                ip));
    }

    private void sendLog(ProctoringEventDTO event) {
        try {
            proctoringClient.post()
                    .uri("/logs")
                    .body(event)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Proctoring event {} recorded for session {} (IP {})", event.eventType(), event.sessionId(), event.ipAddress());
        } catch (Exception ex) {
            log.warn("Could not record proctoring event {}: {}", event.eventType(), ex.getMessage());
        }
    }
}
