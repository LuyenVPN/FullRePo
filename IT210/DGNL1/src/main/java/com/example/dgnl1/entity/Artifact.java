package com.example.dgnl1.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "artifacts")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Artifact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    @NotBlank(message = "Tên không được để trống")
    @Size(min = 5, max = 100, message = "Tên phải có độ dài từ 5 đến 100 ký tự")
    private String name;

    @Column(name = "origin")
    @NotBlank(message = "Tên không được để trống")
    private String origin;

    @Column(name = "date")
    @NotNull(message = "Ngày không được để trống")
    @PastOrPresent(message = "Không được ngày trong tương lai")
    private LocalDate date;
}
