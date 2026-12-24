package com.quizawy.grading.repository;

import com.quizawy.grading.model.GradeResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GradeResultRepository extends JpaRepository<GradeResult, Long> {
    List<GradeResult> findByExamId(Long examId);
    List<GradeResult> findByStudentId(Long studentId);
    Optional<GradeResult> findByStudentIdAndExamId(Long studentId, Long examId);
}
