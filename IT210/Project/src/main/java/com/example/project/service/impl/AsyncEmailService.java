package com.example.project.service.impl;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncEmailService {

    @Async
    public void sendAppointmentConfirmation(String email, String message) {
        // mock gửi mail
        System.out.println("Sending email to " + email + ": " + message);
    }
}
