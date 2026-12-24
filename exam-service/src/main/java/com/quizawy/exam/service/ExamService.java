package com.quizawy.exam.service;

import com.quizawy.exam.dto.AnswerKeyDTO;
import com.quizawy.exam.dto.ExamReportDTO;
import com.quizawy.exam.dto.SanitizedQuestionDTO;
import com.quizawy.exam.exception.ResourceNotFoundException;
import com.quizawy.exam.model.Exam;
import com.quizawy.exam.model.Question;
import com.quizawy.exam.repository.ExamRepository;
import com.quizawy.exam.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.Collections;
import java.util.List;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final RestClient gradingClient;
    private final RestClient proctoringClient;

    public ExamService(
            ExamRepository examRepository,
            QuestionRepository questionRepository,
            RestClient.Builder restClientBuilder,
            @Value("${grading.service.url}") String gradingUrl,
            @Value("${proctoring.service.url}") String proctoringUrl) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.gradingClient = restClientBuilder.baseUrl(gradingUrl).build();
        this.proctoringClient = restClientBuilder.baseUrl(proctoringUrl).build();
    }

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public Exam getExamById(Long examId) {
        return examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("The requested exam was not found."));
    }

    public Exam createExam(Exam exam) {
        if (exam.getTitle() == null || exam.getTitle().isBlank()) {
            throw new IllegalArgumentException("Please enter an exam title.");
        }
        if (exam.getDurationMinutes() <= 0) {
            throw new IllegalArgumentException("Exam duration must be at least 1 minute.");
        }
        return examRepository.save(exam);
    }

    public void deleteExam(Long examId) {
        getExamById(examId);
        List<Question> questions = questionRepository.findByExamId(examId);
        if (!questions.isEmpty()) {
            questionRepository.deleteAll(questions);
        }
        examRepository.deleteById(examId);
    }

    public Question addQuestion(Long examId, Question question) {
        getExamById(examId);
        question.setExamId(examId);
        Question saved = questionRepository.save(question);
        recalculateTotalMarks(examId);
        return saved;
    }

    public List<Question> getAllQuestionsForExam(Long examId) {
        getExamById(examId);
        return questionRepository.findByExamId(examId);
    }

    public Question updateQuestion(Long examId, Long questionId, Question updated) {
        getExamById(examId);
        Question existing = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("The requested question was not found."));
        existing.setText(updated.getText());
        existing.setType(updated.getType());
        existing.setOptions(updated.getOptions());
        existing.setCorrectAnswer(updated.getCorrectAnswer());
        existing.setPoints(updated.getPoints());
        Question saved = questionRepository.save(existing);
        recalculateTotalMarks(examId);
        return saved;
    }

    public void deleteQuestion(Long examId, Long questionId) {
        getExamById(examId);
        if (!questionRepository.existsById(questionId)) {
            throw new ResourceNotFoundException("The requested question was not found.");
        }
        questionRepository.deleteById(questionId);
        recalculateTotalMarks(examId);
    }

    public void recalculateTotalMarks(Long examId) {
        Exam exam = getExamById(examId);
        double sum = questionRepository.findByExamId(examId).stream()
                .mapToDouble(Question::getPoints)
                .sum();
        exam.setTotalMarks(sum);
        examRepository.save(exam);
    }

    public List<SanitizedQuestionDTO> getSanitizedPaper(Long examId) {
        getExamById(examId);
        return questionRepository.findByExamId(examId).stream()
                .map(q -> new SanitizedQuestionDTO(
                        q.getQuestionId(),
                        q.getExamId(),
                        q.getText(),
                        q.getType(),
                        q.getOptions(),
                        q.getPoints()))
                .toList();
    }

    public List<AnswerKeyDTO> getAnswerKeys(Long examId) {
        getExamById(examId);
        return questionRepository.findByExamId(examId).stream()
                .map(q -> new AnswerKeyDTO(
                        q.getQuestionId(),
                        q.getType(),
                        q.getCorrectAnswer(),
                        q.getPoints()))
                .toList();
    }

    public ExamReportDTO getExamReport(Long examId) {
        Exam exam = getExamById(examId);
        List<Object> grades = fetchGrades(examId);
        List<Object> logs = fetchLogs(examId);
        return new ExamReportDTO(exam, grades, logs);
    }

    private List<Object> fetchGrades(Long examId) {
        try {
            List<Object> result = gradingClient.get()
                    .uri("/grades/{examId}", examId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return result != null ? result : Collections.emptyList();
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    private List<Object> fetchLogs(Long examId) {
        try {
            List<Object> result = proctoringClient.get()
                    .uri("/logs/{examId}", examId)
                    .header("X-User-Role", "INSTRUCTOR")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return result != null ? result : Collections.emptyList();
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }
}
