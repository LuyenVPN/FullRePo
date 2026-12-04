package com.example.miniprojectss13.auth;

import jakarta.validation.constraints.NotBlank;

// --- DTOs (Java 21 Record) ---
record LoginRequest(@NotBlank String username, @NotBlank String password) {
}
