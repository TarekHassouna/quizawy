package com.quizawy.session;

import com.quizawy.session.controller.SessionController;
import com.quizawy.session.model.ExamSession;
import com.quizawy.session.model.SessionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SessionServiceTest {

    @Autowired
    private SessionController sessionController;

    @Test
    void proctoringAuditAspectProxyIsApplied() {
        assertTrue(AopUtils.isAopProxy(sessionController));
    }

    @Test
    void detectsExpiredAndActiveSessions() {
        ExamSession active = new ExamSession(1L, 2L, LocalDateTime.now().minusMinutes(5), LocalDateTime.now().plusMinutes(10), "127.0.0.1", SessionStatus.IN_PROGRESS);
        ExamSession expired = new ExamSession(1L, 3L, LocalDateTime.now().minusMinutes(20), LocalDateTime.now().minusMinutes(1), "127.0.0.1", SessionStatus.IN_PROGRESS);
        assertFalse(active.isExpired());
        assertTrue(expired.isExpired());
    }
}
