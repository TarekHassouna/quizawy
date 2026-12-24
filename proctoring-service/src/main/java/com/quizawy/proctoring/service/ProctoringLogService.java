package com.quizawy.proctoring.service;

import com.quizawy.proctoring.dto.LogEventRequest;
import com.quizawy.proctoring.model.ProctoringLog;
import com.quizawy.proctoring.repository.ProctoringLogRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProctoringLogService {

    private final ProctoringLogRepository logRepository;

    public ProctoringLogService(ProctoringLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public ProctoringLog saveEvent(LogEventRequest request) {
        ProctoringLog entry = new ProctoringLog(
                request.sessionId(),
                request.examId(),
                request.studentId(),
                request.eventType(),
                request.ipAddress(),
                LocalDateTime.now());
        return logRepository.save(entry);
    }

    public List<ProctoringLog> getAllLogs() {
        return logRepository.findAllByOrderByTimestampDesc();
    }

    public List<ProctoringLog> getLogsByExam(Long examId) {
        return logRepository.findByExamIdOrderByTimestampAsc(examId);
    }

    public List<ProctoringLog> getLogsByStudent(Long studentId) {
        return logRepository.findByStudentIdOrderByTimestampAsc(studentId);
    }
}
