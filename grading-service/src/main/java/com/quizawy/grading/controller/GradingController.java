package com.quizawy.grading.controller;

import com.quizawy.grading.dto.SubmissionRequest;
import com.quizawy.grading.model.GradeResult;
import com.quizawy.grading.service.GradingService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class GradingController {

    private final GradingService gradingService;

    public GradingController(GradingService gradingService) {
        this.gradingService = gradingService;
    }

    @PostMapping("/submit")
    public GradeResult submitExam(@RequestBody SubmissionRequest request) {
        return gradingService.evaluate(request);
    }

    @GetMapping("/grades/{examId}")
    public List<GradeResult> getGradesByExam(@PathVariable Long examId) {
        return gradingService.getGradesByExam(examId);
    }

    @GetMapping("/grades/student/{studentId}")
    public List<GradeResult> getGradesByStudent(@PathVariable Long studentId) {
        return gradingService.getGradesByStudent(studentId);
    }

    @GetMapping("/grades/student/{studentId}/exam/{examId}")
    public GradeResult getGradeByStudentAndExam(@PathVariable Long studentId, @PathVariable Long examId) {
        return gradingService.getGradeByStudentAndExam(studentId, examId);
    }
}
