package com.quizawy.grading.service;

import com.quizawy.grading.dto.AnswerKeyDTO;
import com.quizawy.grading.dto.SubmissionRequest;
import com.quizawy.grading.exception.ResourceNotFoundException;
import com.quizawy.grading.model.GradeResult;
import com.quizawy.grading.repository.GradeResultRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class GradingService {

    private final GradeResultRepository gradeResultRepository;
    private final RestClient examClient;
    private final RestClient sessionClient;

    public GradingService(
            GradeResultRepository gradeResultRepository,
            RestClient.Builder builder,
            @Value("${exam.service.url}") String examUrl,
            @Value("${session.service.url}") String sessionUrl) {
        this.gradeResultRepository = gradeResultRepository;
        this.examClient = builder.baseUrl(examUrl).build();
        this.sessionClient = builder.baseUrl(sessionUrl).build();
    }

    public GradeResult evaluate(SubmissionRequest request) {
        List<AnswerKeyDTO> keys = examClient.get()
                .uri("/exams/{id}/keys", request.examId())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        List<AnswerKeyDTO> answerKeys = keys != null ? keys : Collections.emptyList();
        Map<Long, String> submitted = request.answers() != null ? request.answers() : Collections.emptyMap();

        double totalScore = calculateScore(answerKeys, submitted);
        double maxMarks = answerKeys.stream().mapToDouble(AnswerKeyDTO::points).sum();

        GradeResult result = gradeResultRepository.save(new GradeResult(
                request.sessionId(),
                request.studentId(),
                request.examId(),
                totalScore,
                maxMarks,
                LocalDateTime.now()));

        try {
            sessionClient.post()
                    .uri("/sessions/{id}/complete", request.sessionId())
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ignored) {
        }

        return result;
    }

    public double calculateScore(List<AnswerKeyDTO> keys, Map<Long, String> submitted) {
        double score = 0.0;
        for (AnswerKeyDTO key : keys) {
            String studentAns = submitted.get(key.questionId());
            if (studentAns != null && key.correctAnswer() != null
                    && key.correctAnswer().trim().equalsIgnoreCase(studentAns.trim())) {
                score += key.points();
            }
        }
        return score;
    }

    public List<GradeResult> getGradesByExam(Long examId) {
        return gradeResultRepository.findByExamId(examId);
    }

    public List<GradeResult> getGradesByStudent(Long studentId) {
        return gradeResultRepository.findByStudentId(studentId);
    }

    public GradeResult getGradeByStudentAndExam(Long studentId, Long examId) {
        return gradeResultRepository.findByStudentIdAndExamId(studentId, examId)
                .orElseThrow(() -> new ResourceNotFoundException("No grade result found for student " + studentId + " on exam " + examId));
    }
}
