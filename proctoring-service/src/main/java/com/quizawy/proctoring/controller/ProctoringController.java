package com.quizawy.proctoring.controller;

import com.quizawy.proctoring.dto.LogEventRequest;
import com.quizawy.proctoring.model.ProctoringLog;
import com.quizawy.proctoring.service.ProctoringLogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/logs")
@CrossOrigin(origins = "*")
public class ProctoringController {

    private final ProctoringLogService logService;

    public ProctoringController(ProctoringLogService logService) {
        this.logService = logService;
    }

    @PostMapping
    public ResponseEntity<ProctoringLog> saveEvent(@RequestBody LogEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(logService.saveEvent(request));
    }

    @GetMapping
    public List<ProctoringLog> getLogsAll() {
        return logService.getAllLogs();
    }

    @GetMapping("/{examId}")
    public List<ProctoringLog> getLogsByExam(@PathVariable Long examId) {
        return logService.getLogsByExam(examId);
    }

    @GetMapping("/student/{studentId}")
    public List<ProctoringLog> getLogsByStudent(@PathVariable Long studentId) {
        return logService.getLogsByStudent(studentId);
    }
}
