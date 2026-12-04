package com.example.session6.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "register_courses")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RegisterCourse {
    @Embeddable
    private RegisterCourseId registerCourseId;
}
