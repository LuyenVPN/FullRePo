package com.example.session6.repository;

import com.example.session6.entity.Course;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<RegisterCourseRepository, Long> {
}
