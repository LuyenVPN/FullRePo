package com.example.b2s3.service;

import com.example.b2s3.model.Course;

import java.util.List;

public interface CourseService {

    List<Course> findAll();

    Course findById(Long id);

    Course save(Course course);

    Course update(Long id, Course course);

    void delete(Long id);
}