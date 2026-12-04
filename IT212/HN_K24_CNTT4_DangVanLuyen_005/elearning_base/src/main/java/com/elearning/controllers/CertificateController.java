package com.elearning.controllers;

import com.elearning.advice.ApiResponse;
import com.elearning.models.dto.certificate.CertificateLookupResponse;
import com.elearning.models.dto.certificate.CertificateResponse;
import com.elearning.models.dto.certificate.IssueCertificateRequest;
import com.elearning.models.dto.certificate.RevokeCertificateRequest;
import com.elearning.services.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    /**
     * Admin cấp chứng chỉ
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<CertificateResponse> issueCertificate(
            @Valid @RequestBody IssueCertificateRequest request) {

        return ApiResponse.success(
                certificateService.issueCertificate(request)
        );
    }

    /**
     * Public tra cứu chứng chỉ
     */
    @GetMapping("/{certificateCode}")
    public ApiResponse<CertificateLookupResponse> lookupCertificate(
            @PathVariable String certificateCode) {

        return ApiResponse.success(
                certificateService.lookupCertificate(certificateCode)
        );
    }

    /**
     * Admin thu hồi chứng chỉ
     */
    @PutMapping("/{id}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<CertificateResponse> revokeCertificate(
            @PathVariable Long id,
            @Valid @RequestBody RevokeCertificateRequest request) {

        return ApiResponse.success(
                certificateService.revokeCertificate(id, request)
        );
    }

}