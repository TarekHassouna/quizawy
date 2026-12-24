package com.quizawy.grading;

import com.quizawy.grading.controller.GradingController;
import com.quizawy.grading.dto.AnswerKeyDTO;
import com.quizawy.grading.service.GradingService;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("h2")
class GradingServiceTest {

    @Autowired
    private GradingService gradingService;

    @Autowired
    private GradingController gradingController;

    @Test
    void aopProxiesAreAppliedToGradingBeans() {
        assertTrue(AopUtils.isAopProxy(gradingService));
        assertTrue(AopUtils.isAopProxy(gradingController));
    }

    @Test
    void calculatesScoreForMcqAndShortAnswer() {
        List<AnswerKeyDTO> keys = List.of(
                new AnswerKeyDTO(1L, "MCQ", "@Around", 5.0),
                new AnswerKeyDTO(2L, "SHORT_ANSWER", "@Aspect", 10.0));
        Map<Long, String> answers = Map.of(
                1L, "@Around",
                2L, "  @aspect  ");
        double score = gradingService.calculateScore(keys, answers);
        assertEquals(15.0, score);
    }
}
