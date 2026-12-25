package com.quizawy.exam.config;

import com.quizawy.exam.model.Exam;
import com.quizawy.exam.model.Question;
import com.quizawy.exam.model.Role;
import com.quizawy.exam.model.User;
import com.quizawy.exam.repository.ExamRepository;
import com.quizawy.exam.repository.QuestionRepository;
import com.quizawy.exam.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            ExamRepository examRepository,
            QuestionRepository questionRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        userRepository.findByEmail("instructor@quizawy.com").ifPresent(u -> {
            if ("Dr. Wafaa Samy".equals(u.getName())) {
                u.setName("Instructor Admin");
                userRepository.save(u);
            }
        });

        for (Exam existingExam : examRepository.findAll()) {
            List<Question> qs = questionRepository.findByExamId(existingExam.getExamId());
            if (!qs.isEmpty()) {
                double sum = qs.stream().mapToDouble(Question::getPoints).sum();
                if (existingExam.getTotalMarks() != sum) {
                    existingExam.setTotalMarks(sum);
                    examRepository.save(existingExam);
                }
            }
        }

        if (userRepository.count() == 0) {
            userRepository.save(new User(
                    "Instructor Admin",
                    "instructor@quizawy.com",
                    passwordEncoder.encode("instructor123"),
                    Role.INSTRUCTOR));
            userRepository.save(new User(
                    "Student One",
                    "student@quizawy.com",
                    passwordEncoder.encode("student123"),
                    Role.STUDENT));
        }
    }
}
