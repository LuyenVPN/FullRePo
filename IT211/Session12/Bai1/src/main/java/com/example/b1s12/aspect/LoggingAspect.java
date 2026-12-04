package com.example.b1s12.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    // =========================
    // @Before
    // =========================
    @Before("execution(* com.bai1.controller.*.*(..))")
    public void logBeforeController(JoinPoint joinPoint) {

        String methodName = joinPoint.getSignature().getName();

        Object[] args = joinPoint.getArgs();

        System.out.println("========== BEFORE ==========");
        System.out.println("Method: " + methodName);
        System.out.println("Arguments: " + Arrays.toString(args));
    }

    // =========================
    // @AfterReturning
    // =========================
    @AfterReturning(
            pointcut = "execution(* com.bai1.service.*.*(..)) || execution(* com.bai1.service.impl.*.*(..))",
            returning = "result"
    )
    public void logAfterReturning(JoinPoint joinPoint, Object result) {

        String methodName = joinPoint.getSignature().getName();

        System.out.println("========== AFTER RETURNING ==========");
        System.out.println("Method: " + methodName);
        System.out.println("Result: " + result);
    }

    // =========================
    // @Around
    // =========================
    @Around("execution(* com.bai1.controller.*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {

        long startTime = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long endTime = System.currentTimeMillis();

        String methodName = joinPoint.getSignature().getName();

        System.out.println("========== AROUND ==========");
        System.out.println("Method: " + methodName);
        System.out.println("Execution Time: " + (endTime - startTime) + " ms");

        return result;
    }
}
