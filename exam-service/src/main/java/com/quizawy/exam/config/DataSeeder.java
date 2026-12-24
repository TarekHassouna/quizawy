package com.quizawy.exam.config;

import com.quizawy.exam.model.Exam;
import com.quizawy.exam.model.Question;
import com.quizawy.exam.model.QuestionType;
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
            User instructor = userRepository.save(new User(
                    "Instructor Admin",
                    "instructor@quizawy.com",
                    passwordEncoder.encode("instructor123"),
                    Role.INSTRUCTOR));
            userRepository.save(new User(
                    "Tarek Hassouna",
                    "student@quizawy.com",
                    passwordEncoder.encode("student123"),
                    Role.STUDENT));
            userRepository.save(new User(
                    "Ziad Elnoby",
                    "student2@quizawy.com",
                    passwordEncoder.encode("student123"),
                    Role.STUDENT));

            Exam exam = examRepository.save(new Exam(
                    "CSE447 Midterm Quiz",
                    "CSE447 - Aspect & Service Oriented Programming",
                    30,
                    20.0,
                    instructor.getUserId()));

            questionRepository.save(new Question(
                    exam.getExamId(),
                    "Which Spring AOP advice runs both before and after a method execution?",
                    QuestionType.MCQ,
                    List.of("@Before", "@AfterReturning", "@Around", "@AfterThrowing"),
                    "@Around",
                    5.0));

            questionRepository.save(new Question(
                    exam.getExamId(),
                    "What problem occurs when one crosscutting concern is repeated across many classes?",
                    QuestionType.MCQ,
                    List.of("Scattering", "Encapsulation", "Polymorphism", "Inheritance"),
                    "Scattering",
                    5.0));

            questionRepository.save(new Question(
                    exam.getExamId(),
                    "Write the Spring Boot annotation used to declare an Aspect class (include @):",
                    QuestionType.SHORT_ANSWER,
                    List.of(),
                    "@Aspect",
                    10.0));
        }
    }
}
