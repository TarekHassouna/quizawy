package com.quizawy.grading.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class GlobalExceptionAspect {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionAspect.class);

    @AfterThrowing(pointcut = "execution(* com.quizawy.grading.service.*.*(..)) || execution(* com.quizawy.grading.controller.*.*(..))", throwing = "ex")
    public void handleDomainError(JoinPoint jp, Exception ex) {
        log.error("Exception in {}: {} - {}", jp.getSignature().toShortString(), ex.getClass().getSimpleName(), ex.getMessage());
    }
}
