package com.example.b3s17.service;

import org.springframework.stereotype.Service;
@Service
public class TaskService {

    public String getTaskCreator(String taskId) {
        return "dev1";
    }
}