package com.quizawy.proctoring.aspect;

import com.quizawy.proctoring.exception.ForbiddenAccessException;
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

    @Pointcut("execution(* com.quizawy.proctoring.controller.ProctoringController.getLogs*(..))")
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
            throw new ForbiddenAccessException("Access denied: INSTRUCTOR role required for " + jp.getSignature().getName());
        }
    }
}
