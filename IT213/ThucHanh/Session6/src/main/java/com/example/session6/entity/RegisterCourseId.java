package com.example.session6.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "register_coursesid")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RegisterCourseId {
    @Id
    private Long id;
    @Column(name = "student_id")
    private Long stuId;
    @Column(name = "course_id")
    private Long courseId;
}
