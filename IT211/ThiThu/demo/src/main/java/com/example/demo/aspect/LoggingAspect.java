package com.example.demo.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("""
            execution(* com.example.demo.service.impl.MedicationServiceImpl.create(..))
            || execution(* com.example.demo.service.impl.MedicationServiceImpl.update(..))
            || execution(* com.example.demo.service.impl.MedicationServiceImpl.patch(..))
            """)
    public void medicationMethods() {
    }

    @Before("medicationMethods()")
    public void logMethod(JoinPoint joinPoint) {

        log.info("Method called: {}", joinPoint.getSignature().getName());
    }
}
