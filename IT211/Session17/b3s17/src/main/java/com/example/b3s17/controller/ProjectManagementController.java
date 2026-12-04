package com.example.b3s17.controller;

import com.example.b3s17.service.TaskService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ProjectManagementController {

    private final TaskService taskService;

    public ProjectManagementController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/projects")
    @PreAuthorize("authentication.name == 'dev1'")
    public String createProject() {
        return "Project created";
    }

    @PutMapping("/sprints/{id}")
    @PreAuthorize("authentication.name == 'dev1'")
    public String manageSprint() {
        return "Sprint updated";
    }

    @PutMapping("/tasks/{taskId}/status")
    @PreAuthorize("hasRole('ROLE_DEV')")
    public String updateTask() {
        return "Task updated";
    }

    @DeleteMapping("/tasks/{taskId}")
    @PreAuthorize("authentication.name == @taskService.getTaskCreator(#taskId)")
    public String deleteTask(@PathVariable String taskId) {
        return "Task deleted";
    }
}