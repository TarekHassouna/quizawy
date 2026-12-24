package com.quizawy.grading.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class GradingProfilerAspect {

    private static final Logger log = LoggerFactory.getLogger(GradingProfilerAspect.class);
    private static final long THRESHOLD_MS = 500L;

    @Around("execution(* com.quizawy.grading.service.GradingService.evaluate(..))")
    public Object measureLatency(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        long elapsed = System.currentTimeMillis() - start;
        if (elapsed > THRESHOLD_MS) {
            log.warn("SLOW GRADING: {} took {} ms (threshold {} ms)", pjp.getSignature().toShortString(), elapsed, THRESHOLD_MS);
        } else {
            log.info("Grading {} completed in {} ms", pjp.getSignature().toShortString(), elapsed);
        }
        return result;
    }
}
