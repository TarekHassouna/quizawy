package com.quizawy.session.controller;

import com.quizawy.session.dto.EventRequest;
import com.quizawy.session.dto.ProctoringEventDTO;
import com.quizawy.session.dto.SessionValidityDTO;
import com.quizawy.session.dto.StartSessionRequest;
import com.quizawy.session.dto.StartSessionResponse;
import com.quizawy.session.model.ExamSession;
import com.quizawy.session.service.ExamSessionService;
import com.quizawy.session.util.IpResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
public class SessionController {

    private final ExamSessionService sessionService;

    public SessionController(ExamSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/sessions/start")
    public ResponseEntity<StartSessionResponse> startSession(@RequestBody StartSessionRequest request, HttpServletRequest httpRequest) {
        String ip = IpResolver.resolve(httpRequest);
        StartSessionResponse response = sessionService.startSession(request.examId(), request.studentId(), ip);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/sessions/{id}")
    public ExamSession getSession(@PathVariable Long id) {
        return sessionService.getSession(id);
    }

    @GetMapping("/sessions/{id}/valid")
    public SessionValidityDTO validateSession(@PathVariable Long id) {
        return sessionService.validateSession(id);
    }

    @PostMapping("/sessions/{id}/complete")
    public ExamSession completeSession(@PathVariable Long id) {
        return sessionService.completeSession(id);
    }

    @PostMapping("/events/tab-switch")
    public ProctoringEventDTO tabSwitch(@RequestBody EventRequest request, HttpServletRequest httpRequest) {
        return sessionService.buildTabSwitchEvent(request, IpResolver.resolve(httpRequest));
    }

    @PostMapping("/events/ip-change")
    public ProctoringEventDTO ipChange(@RequestBody EventRequest request, HttpServletRequest httpRequest) {
        return sessionService.buildIpChangeEvent(request, IpResolver.resolve(httpRequest));
    }
}
