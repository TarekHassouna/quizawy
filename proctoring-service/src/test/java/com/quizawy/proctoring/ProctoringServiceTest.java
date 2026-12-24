package com.quizawy.proctoring;

import com.quizawy.proctoring.controller.ProctoringController;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class ProctoringServiceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProctoringController proctoringController;

    @Test
    void roleSecurityAspectProxyIsApplied() {
        assertTrue(AopUtils.isAopProxy(proctoringController));
    }

    @Test
    void savesLogAndRestrictsViewingToInstructor() throws Exception {
        mockMvc.perform(post("/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":1,\"examId\":1,\"studentId\":2,\"eventType\":\"TAB_SWITCH\",\"ipAddress\":\"127.0.0.1\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/logs/1").header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/logs/1").header("X-User-Role", "INSTRUCTOR"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/logs").header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/logs").header("X-User-Role", "INSTRUCTOR"))
                .andExpect(status().isOk());
    }
}
