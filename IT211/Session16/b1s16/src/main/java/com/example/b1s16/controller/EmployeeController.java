package com.example.b1s16.controller;

import com.example.b1s16.entity.Employee;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class EmployeeController {

    @GetMapping("/api/v1/employees")
    public List<Employee> getEmployees() {

        return Arrays.asList(
                new Employee(1L, "Nguyen Van A", 15000000.0),
                new Employee(2L, "Tran Thi B", 18000000.0),
                new Employee(3L, "Le Van C", 22000000.0)
        );
    }
}
