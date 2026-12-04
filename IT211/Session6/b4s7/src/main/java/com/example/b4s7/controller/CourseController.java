package com.example.b4s7.controller;

import com.example.b4s7.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @GetMapping("/{id}")
    public String getCourse(@PathVariable Long id) {

        return courseService.getCourse(id);
    }
}