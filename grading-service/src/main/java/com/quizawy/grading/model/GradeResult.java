package com.quizawy.grading.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class GradeResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long resultId;

    private Long sessionId;
    private Long studentId;
    private Long examId;
    private double totalScore;
    private double maxMarks;
    private LocalDateTime submittedAt;

    public GradeResult() {
    }

    public GradeResult(Long sessionId, Long studentId, Long examId, double totalScore, double maxMarks, LocalDateTime submittedAt) {
        this.sessionId = sessionId;
        this.studentId = studentId;
        this.examId = examId;
        this.totalScore = totalScore;
        this.maxMarks = maxMarks;
        this.submittedAt = submittedAt;
    }

    public Long getResultId() {
        return resultId;
    }

    public void setResultId(Long resultId) {
        this.resultId = resultId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public double getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(double maxMarks) {
        this.maxMarks = maxMarks;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}
