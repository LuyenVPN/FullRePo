package com.example.b2s10.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleRuntime(
            RuntimeException e
    ) {

        log.error(
                "Exception xảy ra: {}",
                e.getMessage(),
                e
        );

        Map<String, String> response = new HashMap<>();

        response.put("message", e.getMessage());

        return response;
    }
}
