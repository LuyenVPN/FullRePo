package com.example.b4s7.aspect;



import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ErrorLoggingAspect {

    @AfterThrowing(
            pointcut = "execution(* com.bai4.service.*.*(..))",
            throwing = "ex"
    )
    public void logError(
            JoinPoint joinPoint,
            Exception ex
    ) {

        System.out.println("===== ERROR LOG =====");

        System.out.println(
                "Method lỗi: "
                        + joinPoint.getSignature().getName()
        );

        System.out.println(
                "Exception: "
                        + ex.getMessage()
        );
    }
}