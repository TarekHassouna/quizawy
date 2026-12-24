package com.quizawy.session.service;

import com.quizawy.session.dto.EventRequest;
import com.quizawy.session.dto.ExamInfoDTO;
import com.quizawy.session.dto.ProctoringEventDTO;
import com.quizawy.session.dto.SessionValidityDTO;
import com.quizawy.session.dto.StartSessionResponse;
import com.quizawy.session.exception.DuplicateSessionException;
import com.quizawy.session.exception.ResourceNotFoundException;
import com.quizawy.session.model.ExamSession;
import com.quizawy.session.model.SessionStatus;
import com.quizawy.session.repository.ExamSessionRepository;
import com.quizawy.session.util.IpResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class ExamSessionService {

    private final ExamSessionRepository sessionRepository;
    private final RestClient examClient;

    public ExamSessionService(
            ExamSessionRepository sessionRepository,
            RestClient.Builder builder,
            @Value("${exam.service.url}") String examUrl) {
        this.sessionRepository = sessionRepository;
        this.examClient = builder.baseUrl(examUrl).build();
    }

    public StartSessionResponse startSession(Long examId, Long studentId, String clientIp) {
        if (sessionRepository.findByStudentIdAndExamId(studentId, examId).isPresent()) {
            throw new DuplicateSessionException("Duplicate exam attempt is not allowed for student " + studentId + " on exam " + examId);
        }

        ExamInfoDTO exam = examClient.get()
                .uri("/exams/{id}", examId)
                .retrieve()
                .body(ExamInfoDTO.class);

        if (exam == null) {
            throw new ResourceNotFoundException("Exam not found: " + examId);
        }

        List<Object> paper = examClient.get()
                .uri("/exams/{id}/paper", examId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endTime = now.plusMinutes(exam.durationMinutes());

        ExamSession saved = sessionRepository.save(new ExamSession(
                examId,
                studentId,
                now,
                endTime,
                IpResolver.normalize(clientIp),
                SessionStatus.IN_PROGRESS));

        return new StartSessionResponse(saved, paper != null ? paper : Collections.emptyList());
    }

    public ExamSession getSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
    }

    public SessionValidityDTO validateSession(Long sessionId) {
        ExamSession session = getSession(sessionId);
        boolean expired = session.isExpired();
        if (expired && session.getStatus() == SessionStatus.IN_PROGRESS) {
            session.setStatus(SessionStatus.EXPIRED);
            session = sessionRepository.save(session);
        }
        boolean valid = !expired && session.getStatus() == SessionStatus.IN_PROGRESS;
        return new SessionValidityDTO(valid, expired, session);
    }

    public ExamSession completeSession(Long sessionId) {
        ExamSession session = getSession(sessionId);
        session.setStatus(SessionStatus.SUBMITTED);
        return sessionRepository.save(session);
    }

    public ProctoringEventDTO buildTabSwitchEvent(EventRequest request, String fallbackIp) {
        ExamSession session = getSession(request.sessionId());
        String ip = (request.ipAddress() != null && !request.ipAddress().isBlank())
                ? IpResolver.normalize(request.ipAddress())
                : IpResolver.normalize(fallbackIp);
        return new ProctoringEventDTO(session.getSessionId(), session.getExamId(), session.getStudentId(), "TAB_SWITCH", ip);
    }

    public ProctoringEventDTO buildIpChangeEvent(EventRequest request, String fallbackIp) {
        ExamSession session = getSession(request.sessionId());
        String newIp = (request.ipAddress() != null && !request.ipAddress().isBlank())
                ? IpResolver.normalize(request.ipAddress())
                : IpResolver.normalize(fallbackIp);
        session.setClientIp(newIp);
        sessionRepository.save(session);
        return new ProctoringEventDTO(session.getSessionId(), session.getExamId(), session.getStudentId(), "IP_CHANGE", newIp);
    }
}
