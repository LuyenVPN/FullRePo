package com.example.b1s10.exception;


import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalArgument(
            IllegalArgumentException ex
    ) {

        log.error(
                "Lỗi dữ liệu đầu vào: {}",
                ex.getMessage()
        );

        Map<String, String> response = new HashMap<>();

        response.put("error", ex.getMessage());

        return response;
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleRuntime(
            RuntimeException ex
    ) {

        log.error(
                "Runtime exception: {}",
                ex.getMessage()
        );

        Map<String, String> response = new HashMap<>();

        response.put("error", ex.getMessage());

        return response;
    }
}
