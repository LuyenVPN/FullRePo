package com.example.b2s3.service.impl;

import com.example.b2s3.exception.ResourceNotFoundException;
import com.example.b2s3.model.Course;
import com.example.b2s3.service.CourseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class CourseServiceImpl implements CourseService {

    private final List<Course> courses = new ArrayList<>();

    private final AtomicLong counter = new AtomicLong(0);

    @Override
    public List<Course> findAll() {

        return courses;
    }

    @Override
    public Course findById(Long id) {

        return courses.stream()
                .filter(course -> course.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> {

                    log.warn("Không tìm thấy Course với id = {}", id);

                    return new ResourceNotFoundException(
                            "Không tìm thấy Course với id = " + id
                    );
                });
    }

    @Override
    public Course save(Course course) {

        course.setId(counter.incrementAndGet());

        courses.add(course);

        log.info("Tạo mới Course thành công: {}", course);

        return course;
    }

    @Override
    public Course update(Long id, Course updatedCourse) {

        Course existingCourse = findById(id);

        existingCourse.setCourseName(updatedCourse.getCourseName());
        existingCourse.setInstructor(updatedCourse.getInstructor());
        existingCourse.setDurationHours(updatedCourse.getDurationHours());
        existingCourse.setFee(updatedCourse.getFee());

        log.info("Cập nhật Course thành công với id = {}", id);

        return existingCourse;
    }

    @Override
    public void delete(Long id) {

        Course course = findById(id);

        courses.remove(course);

        log.info("Xóa Course thành công với id = {}", id);
    }
}