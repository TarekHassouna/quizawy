package com.quizawy.session.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ExamSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sessionId;

    private Long examId;
    private Long studentId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String clientIp;

    @Enumerated(EnumType.STRING)
    private SessionStatus status;

    public ExamSession() {
    }

    public ExamSession(Long examId, Long studentId, LocalDateTime startTime, LocalDateTime endTime, String clientIp, SessionStatus status) {
        this.examId = examId;
        this.studentId = studentId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.clientIp = clientIp;
        this.status = status;
    }

    public boolean isExpired() {
        return endTime != null && LocalDateTime.now().isAfter(endTime.plusSeconds(5));
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }
}
