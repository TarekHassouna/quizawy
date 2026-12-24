package com.quizawy.session.repository;

import com.quizawy.session.model.ExamSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {
    Optional<ExamSession> findByStudentIdAndExamId(Long studentId, Long examId);
}
