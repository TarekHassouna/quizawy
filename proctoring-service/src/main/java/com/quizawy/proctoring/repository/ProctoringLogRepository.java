package com.quizawy.proctoring.repository;

import com.quizawy.proctoring.model.ProctoringLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProctoringLogRepository extends JpaRepository<ProctoringLog, Long> {
    List<ProctoringLog> findAllByOrderByTimestampDesc();
    List<ProctoringLog> findByExamIdOrderByTimestampAsc(Long examId);
    List<ProctoringLog> findByStudentIdOrderByTimestampAsc(Long studentId);
}
