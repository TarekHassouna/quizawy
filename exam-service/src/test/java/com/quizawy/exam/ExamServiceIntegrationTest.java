package com.quizawy.exam;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizawy.exam.controller.ExamController;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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

    @Autowired
    private ObjectMapper objectMapper;

    private long createSampleExam() throws Exception {
        String body = "{\"title\":\"Math Quiz\",\"course\":\"MATH101\",\"durationMinutes\":30,\"questions\":[{\"text\":\"What is 2 + 2?\",\"type\":\"MCQ\",\"options\":[\"3\",\"4\",\"5\"],\"correctAnswer\":\"4\",\"points\":5}]}";
        MvcResult result = mockMvc.perform(post("/exams")
                        .header("X-User-Role", "INSTRUCTOR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("examId").asLong();
    }

    @Test
    void roleSecurityAspectProxyIsApplied() {
        assertTrue(AopUtils.isAopProxy(examController));
    }

    @Test
    void studentCannotCreateExam() throws Exception {
        mockMvc.perform(post("/exams")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized Exam\",\"course\":\"MATH101\",\"durationMinutes\":10,\"questions\":[]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void instructorCannotCreateExamWithoutQuestions() throws Exception {
        mockMvc.perform(post("/exams")
                        .header("X-User-Role", "INSTRUCTOR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Empty Exam\",\"course\":\"MATH101\",\"durationMinutes\":30,\"questions\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void instructorCanCreateExamAndSanitizedPaperHidesAnswer() throws Exception {
        long examId = createSampleExam();
        mockMvc.perform(get("/exams/" + examId + "/paper"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("correctAnswer"))));
    }

    @Test
    void registersNewUserAndBlocksDuplicateEmail() throws Exception {
        String body = "{\"name\":\"Alex Test\",\"email\":\"alex@quizawy.com\",\"password\":\"secret123\",\"role\":\"STUDENT\"}";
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
        long examId = createSampleExam();

        mockMvc.perform(post("/exams/" + examId + "/end").header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/exams/" + examId + "/end").header("X-User-Role", "INSTRUCTOR"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"active\":false")));

        mockMvc.perform(post("/exams/" + examId + "/resume").header("X-User-Role", "INSTRUCTOR"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"active\":true")));
    }

    @Test
    void rejectsMcqWhenCorrectAnswerNotInOptions() throws Exception {
        long examId = createSampleExam();
        mockMvc.perform(post("/exams/" + examId + "/questions")
                        .header("X-User-Role", "INSTRUCTOR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Pick a color\",\"type\":\"MCQ\",\"options\":[\"Red\",\"Blue\",\"Green\"],\"correctAnswer\":\"Yellow\",\"points\":5}"))
                .andExpect(status().isBadRequest());
    }
}
