package com.elearning.models.dto.certificate;

import com.elearning.models.entities.CertificateStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class CertificateLookupResponse {

    private String certificateCode;

    private String studentName;

    private String courseTitle;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private CertificateStatus status;

    private String message;

}