package com.quizawy.exam.controller;

import com.quizawy.exam.dto.AnswerKeyDTO;
import com.quizawy.exam.dto.CreateExamRequest;
import com.quizawy.exam.dto.ExamReportDTO;
import com.quizawy.exam.dto.SanitizedQuestionDTO;
import com.quizawy.exam.model.Exam;
import com.quizawy.exam.model.Question;
import com.quizawy.exam.service.ExamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/exams")
@CrossOrigin(origins = "*")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping
    public List<Exam> getAllExams() {
        return examService.getAllExams();
    }

    @GetMapping("/{id}")
    public Exam getExam(@PathVariable Long id) {
        return examService.getExamById(id);
    }

    @PostMapping
    public ResponseEntity<Exam> createExam(@RequestBody CreateExamRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(examService.createExam(request));
    }

    @PostMapping("/{id}/end")
    public Exam endExam(@PathVariable Long id) {
        return examService.endExam(id);
    }

    @PostMapping("/{id}/resume")
    public Exam resumeExam(@PathVariable Long id) {
        return examService.resumeExam(id);
    }

    @GetMapping("/{id}/questions")
    public List<Question> getQuestions(@PathVariable Long id) {
        return examService.getAllQuestionsForExam(id);
    }

    @PostMapping("/{id}/questions")
    public ResponseEntity<Question> addQuestion(@PathVariable Long id, @RequestBody Question question) {
        return ResponseEntity.status(HttpStatus.CREATED).body(examService.addQuestion(id, question));
    }

    @PutMapping("/{examId}/questions/{questionId}")
    public Question updateQuestion(@PathVariable Long examId, @PathVariable Long questionId, @RequestBody Question question) {
        return examService.updateQuestion(examId, questionId, question);
    }

    @DeleteMapping("/{examId}/questions/{questionId}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long examId, @PathVariable Long questionId) {
        examService.deleteQuestion(examId, questionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/paper")
    public List<SanitizedQuestionDTO> getSanitizedPaper(@PathVariable Long id) {
        return examService.getSanitizedPaper(id);
    }

    @GetMapping("/{id}/keys")
    public List<AnswerKeyDTO> getAnswerKeys(@PathVariable Long id) {
        return examService.getAnswerKeys(id);
    }

    @GetMapping("/{id}/report")
    public ExamReportDTO getExamReport(@PathVariable Long id) {
        return examService.getExamReport(id);
    }
}
