package com.example.session6.repository;

import com.example.session6.entity.RegisterCourse;
import org.springframework.stereotype.Repository;

@Repository
public interface RegisterCourseRepository extends JpaRepository<RegisterCourse, RegisterCourse> {
}
