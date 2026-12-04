package com.elearning.models.dto.certificate;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RevokeCertificateRequest {

    @NotBlank(message = "Revoke reason is required")
    private String reason;

}