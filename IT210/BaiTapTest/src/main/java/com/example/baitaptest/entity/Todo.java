package com.example.baitaptest.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "todos")
public class Todo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{todo.content.notblank}")
    private String content;

    @NotNull(message = "{todo.duedate.notnull}")
    @FutureOrPresent(message = "{todo.duedate.future}")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "{todo.status.notnull}")
    private Status status;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "{todo.priority.notnull}")
    private Priority priority;
}