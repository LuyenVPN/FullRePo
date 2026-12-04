package com.example.project.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ModelAndView handleRuntimeException(
            RuntimeException e
    ) {

        ModelAndView modelAndView =
                new ModelAndView();

        modelAndView.addObject(
                "message",
                e.getMessage()
        );

        modelAndView.setViewName(
                "error/error"
        );

        return modelAndView;
    }
}
