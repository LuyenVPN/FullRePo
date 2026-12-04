package com.example.b2s3.controller;

import com.example.b2s3.model.Course;
import com.example.b2s3.service.CourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Slf4j
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {

        log.info("Request GET /api/courses");

        return ResponseEntity.ok(courseService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCourseById(@PathVariable Long id) {

        try {

            log.info("Request GET /api/courses/{}", id);

            return ResponseEntity.ok(courseService.findById(id));

        } catch (RuntimeException e) {

            log.error("Lỗi khi lấy Course theo id = {}", id);

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<Course> createCourse(
            @RequestBody Course course
    ) {

        log.info("Request POST /api/courses");

        return new ResponseEntity<>(
                courseService.save(course),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCourse(
            @PathVariable Long id,
            @RequestBody Course course
    ) {

        try {

            log.info("Request PUT /api/courses/{}", id);

            return ResponseEntity.ok(
                    courseService.update(id, course)
            );

        } catch (RuntimeException e) {

            log.error("Lỗi cập nhật Course với id = {}", id);

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(
            @PathVariable Long id
    ) {

        try {

            log.info("Request DELETE /api/courses/{}", id);

            courseService.delete(id);

            return ResponseEntity.noContent().build();

        } catch (RuntimeException e) {

            log.error("Lỗi xóa Course với id = {}", id);

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}