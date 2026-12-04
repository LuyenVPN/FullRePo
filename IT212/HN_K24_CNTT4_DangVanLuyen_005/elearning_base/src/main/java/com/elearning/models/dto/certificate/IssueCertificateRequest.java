package com.elearning.models.dto.certificate;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IssueCertificateRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

}