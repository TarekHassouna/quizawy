package com.quizawy.exam.aspect;

import com.quizawy.exam.exception.ForbiddenAccessException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class RoleSecurityAspect {

    @Pointcut("execution(* com.quizawy.exam.controller.ExamController.createExam(..)) || "
            + "execution(* com.quizawy.exam.controller.ExamController.endExam(..)) || "
            + "execution(* com.quizawy.exam.controller.ExamController.resumeExam(..)) || "
            + "execution(* com.quizawy.exam.controller.ExamController.getQuestions(..)) || "
            + "execution(* com.quizawy.exam.controller.ExamController.addQuestion(..)) || "
            + "execution(* com.quizawy.exam.controller.ExamController.updateQuestion(..)) || "
            + "execution(* com.quizawy.exam.controller.ExamController.deleteQuestion(..)) || "
            + "execution(* com.quizawy.exam.controller.ExamController.getExamReport(..))")
    public void instructorEndpoints() {
    }

    @Before("instructorEndpoints()")
    public void verifyRole(JoinPoint jp) {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return;
        }
        HttpServletRequest request = attrs.getRequest();
        String role = request.getHeader("X-User-Role");
        if (role == null || !role.equalsIgnoreCase("INSTRUCTOR")) {
            throw new ForbiddenAccessException("You do not have permission to perform this action.");
        }
    }
}
