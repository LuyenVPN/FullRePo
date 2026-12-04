package com.example.hackathon.Service;

import com.example.hackathon.model.Course;
import com.example.hackathon.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    @Autowired
    private CourseRepository repo;

    public List<Course> getAll() {
        return repo.findAll();
    }

    public void save(Course c) {
        repo.save(c);
    }

    public void delete(Long id) {
        repo.delete(id);
    }

    public Course find(Long id) {
        return repo.findById(id);
    }
}
