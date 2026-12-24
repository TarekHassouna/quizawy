package com.quizawy.exam;

import com.quizawy.exam.controller.ExamController;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class ExamServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExamController examController;

    @Test
    void roleSecurityAspectProxyIsApplied() {
        assertTrue(AopUtils.isAopProxy(examController));
    }

    @Test
    void studentCannotCreateExam() throws Exception {
        mockMvc.perform(post("/exams")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized Exam\",\"course\":\"CSE447\",\"durationMinutes\":10,\"totalMarks\":10}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void instructorCannotCreateExamWithoutQuestions() throws Exception {
        mockMvc.perform(post("/exams")
                        .header("X-User-Role", "INSTRUCTOR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Empty Exam\",\"course\":\"CSE447\",\"durationMinutes\":30,\"questions\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void instructorCanCreateExam() throws Exception {
        String body = "{\"title\":\"Final Exam\",\"course\":\"CSE447\",\"durationMinutes\":60,\"questions\":[{\"text\":\"What is AOP?\",\"type\":\"SHORT_ANSWER\",\"options\":[],\"correctAnswer\":\"Aspect Oriented Programming\",\"points\":10}]}";
        mockMvc.perform(post("/exams")
                        .header("X-User-Role", "INSTRUCTOR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void sanitizedPaperDoesNotExposeCorrectAnswer() throws Exception {
        mockMvc.perform(get("/exams/1/paper"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("correctAnswer"))));
    }

    @Test
    void registersNewUserAndBlocksDuplicateEmail() throws Exception {
        String body = "{\"name\":\"Marwan Draz\",\"email\":\"marwan@quizawy.com\",\"password\":\"secret123\",\"role\":\"STUDENT\"}";
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlyInstructorCanEndAndResumeExam() throws Exception {
        mockMvc.perform(post("/exams/1/end").header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/exams/1/end").header("X-User-Role", "INSTRUCTOR"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"active\":false")));

        mockMvc.perform(post("/exams/1/resume").header("X-User-Role", "INSTRUCTOR"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"active\":true")));
    }

    @Test
    void rejectsMcqWhenCorrectAnswerNotInOptions() throws Exception {
        mockMvc.perform(post("/exams/1/questions")
                        .header("X-User-Role", "INSTRUCTOR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"How are u\",\"type\":\"MCQ\",\"options\":[\"not good\",\"bad\",\"awful\"],\"correctAnswer\":\"mohamed\",\"points\":5}"))
                .andExpect(status().isBadRequest());
    }
}
