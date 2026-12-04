package com.example.hackathon.repository;

import com.example.hackathon.model.Course;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CourseRepository {

    private final List<Course> list = new ArrayList<>();
    private Long id = 1L;

    public List<Course> findAll() {
        return new ArrayList<>(list);
    }

    public void save(Course c) {
        if (c.getId() == null) {
            c.setId(id++);
            list.add(c);
        } else {
            delete(c.getId());
            list.add(c);
        }
    }

    public void delete(Long id) {
        list.removeIf(c -> c.getId().equals(id));
    }

    public Course findById(Long id) {
        return list.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
