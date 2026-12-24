package com.quizawy.proctoring.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ProctoringLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long logId;

    private Long sessionId;
    private Long examId;
    private Long studentId;

    @Enumerated(EnumType.STRING)
    private EventType eventType;

    private String ipAddress;
    private LocalDateTime timestamp;

    public ProctoringLog() {
    }

    public ProctoringLog(Long sessionId, Long examId, Long studentId, EventType eventType, String ipAddress, LocalDateTime timestamp) {
        this.sessionId = sessionId;
        this.examId = examId;
        this.studentId = studentId;
        this.eventType = eventType;
        this.ipAddress = ipAddress;
        this.timestamp = timestamp;
    }

    public Long getLogId() {
        return logId;
    }

    public void setLogId(Long logId) {
        this.logId = logId;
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

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
