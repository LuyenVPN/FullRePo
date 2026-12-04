package com.example.b3s10.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("execution(* com.example.warehouse.service.InventoryService.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        long start = System.currentTimeMillis();

        try {

            Object result = joinPoint.proceed();

            long time = System.currentTimeMillis() - start;

            log.info(
                    "Hàm {} chạy mất {} ms",
                    joinPoint.getSignature().getName(),
                    time
            );

            if (time > 500) {
                log.warn(
                        "[Performance Alert] Hàm {} quá chậm ({} ms)",
                        joinPoint.getSignature().getName(),
                        time
                );
            }

            return result;

        } catch (IllegalArgumentException ex) {

            log.warn(
                    "Lỗi nghiệp vụ tại hàm {} : {}",
                    joinPoint.getSignature().getName(),
                    ex.getMessage()
            );

            throw ex;

        } catch (DataAccessException ex) {

            log.error(
                    "Lỗi database tại hàm {} : {}",
                    joinPoint.getSignature().getName(),
                    ex.getMessage()
            );

            throw ex;

        } catch (Exception ex) {

            log.error(
                    "Lỗi hệ thống tại hàm {} : {}",
                    joinPoint.getSignature().getName(),
                    ex.getMessage()
            );

            throw ex;
        }
    }
}