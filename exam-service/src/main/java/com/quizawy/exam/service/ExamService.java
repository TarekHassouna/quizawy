package com.quizawy.exam.service;

import com.quizawy.exam.dto.AnswerKeyDTO;
import com.quizawy.exam.dto.CreateExamRequest;
import com.quizawy.exam.dto.ExamReportDTO;
import com.quizawy.exam.dto.SanitizedQuestionDTO;
import com.quizawy.exam.exception.ResourceNotFoundException;
import com.quizawy.exam.model.Exam;
import com.quizawy.exam.model.Question;
import com.quizawy.exam.model.QuestionType;
import com.quizawy.exam.repository.ExamRepository;
import com.quizawy.exam.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Transactional
    public Exam createExam(CreateExamRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("Please enter an exam title.");
        }
        if (request.course() == null || request.course().isBlank()) {
            throw new IllegalArgumentException("Please enter a course name.");
        }
        if (request.durationMinutes() <= 0) {
            throw new IllegalArgumentException("Exam duration must be at least 1 minute.");
        }
        if (request.questions() == null || request.questions().isEmpty()) {
            throw new IllegalArgumentException("Please add at least one question before creating the exam.");
        }
        double totalMarks = 0.0;
        for (Question q : request.questions()) {
            validateQuestion(q);
            totalMarks += q.getPoints();
        }
        Exam savedExam = examRepository.save(new Exam(
                request.title().trim(),
                request.course().trim(),
                request.durationMinutes(),
                totalMarks,
                request.instructorId()));
        for (Question q : request.questions()) {
            q.setQuestionId(null);
            q.setExamId(savedExam.getExamId());
            questionRepository.save(q);
        }
        return savedExam;
    }

    public Exam endExam(Long examId) {
        Exam exam = getExamById(examId);
        exam.setActive(false);
        return examRepository.save(exam);
    }

    public Exam resumeExam(Long examId) {
        Exam exam = getExamById(examId);
        exam.setActive(true);
        return examRepository.save(exam);
    }

    public Question addQuestion(Long examId, Question question) {
        getExamById(examId);
        validateQuestion(question);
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
        validateQuestion(updated);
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

    private void validateQuestion(Question question) {
        if (question.getText() == null || question.getText().isBlank()) {
            throw new IllegalArgumentException("Please enter the question text.");
        }
        if (question.getPoints() <= 0) {
            throw new IllegalArgumentException("Question points must be greater than 0.");
        }
        if (question.getCorrectAnswer() == null || question.getCorrectAnswer().isBlank()) {
            throw new IllegalArgumentException("Please enter the correct answer.");
        }
        if (question.getType() == QuestionType.MCQ) {
            List<String> options = question.getOptions();
            if (options == null || options.size() < 2) {
                throw new IllegalArgumentException("MCQ questions must have at least 2 options.");
            }
            String answer = question.getCorrectAnswer().trim();
            String matched = options.stream()
                    .filter(o -> o != null && o.trim().equalsIgnoreCase(answer))
                    .findFirst()
                    .orElse(null);
            if (matched == null) {
                throw new IllegalArgumentException("The correct answer must match one of the provided MCQ options.");
            }
            question.setCorrectAnswer(matched.trim());
        }
    }

    public void deleteQuestion(Long examId, Long questionId) {
        getExamById(examId);
        if (!questionRepository.existsById(questionId)) {
            throw new ResourceNotFoundException("The requested question was not found.");
        }
        List<Question> existing = questionRepository.findByExamId(examId);
        if (existing.size() <= 1) {
            throw new IllegalArgumentException("An exam must have at least one question.");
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
