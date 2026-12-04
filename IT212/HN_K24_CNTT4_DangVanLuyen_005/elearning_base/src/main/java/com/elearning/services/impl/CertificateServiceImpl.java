package com.elearning.services.impl;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.dto.certificate.CertificateLookupResponse;
import com.elearning.models.dto.certificate.CertificateResponse;
import com.elearning.models.dto.certificate.IssueCertificateRequest;
import com.elearning.models.dto.certificate.RevokeCertificateRequest;
import com.elearning.models.entities.Certificate;
import com.elearning.models.entities.CertificateStatus;
import com.elearning.models.entities.Course;
import com.elearning.models.entities.User;
import com.elearning.models.repositories.CertificateRepository;
import com.elearning.models.repositories.CourseRepository;
import com.elearning.models.repositories.UserRepository;
import com.elearning.services.CertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Override
    public CertificateResponse issueCertificate(IssueCertificateRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BusinessException(404, "User not found"));

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new BusinessException(404, "Course not found"));

        Certificate certificate = new Certificate();

        certificate.setCertificateCode(generateCertificateCode());
        certificate.setIssueDate(LocalDate.now());
        certificate.setExpiryDate(LocalDate.now().plusYears(1));
        certificate.setStatus(CertificateStatus.ACTIVE);
        certificate.setUser(user);
        certificate.setCourse(course);

        certificate = certificateRepository.save(certificate);

        return mapToResponse(certificate);
    }

    @Override
    public CertificateLookupResponse lookupCertificate(String certificateCode) {

        Certificate certificate = certificateRepository
                .findByCertificateCode(certificateCode)
                .orElseThrow(() ->
                        new BusinessException(404, "Certificate not found"));

        if (certificate.getStatus() == CertificateStatus.REVOKED) {
            throw new BusinessException(400,
                    "Certificate revoked");
        }

        if (certificate.getExpiryDate().isBefore(LocalDate.now())) {

            certificate.setStatus(CertificateStatus.EXPIRED);
            certificateRepository.save(certificate);

            throw new BusinessException(400,
                    "Certificate expired");
        }

        return CertificateLookupResponse.builder()
                .certificateCode(certificate.getCertificateCode())
                .studentName(certificate.getUser().getFullName())
                .courseTitle(certificate.getCourse().getTitle())
                .issueDate(certificate.getIssueDate())
                .expiryDate(certificate.getExpiryDate())
                .status(certificate.getStatus())
                .message("Certificate is valid")
                .build();
    }

    @Override
    public CertificateResponse revokeCertificate(Long certificateId,
                                                 RevokeCertificateRequest request) {

        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() ->
                        new BusinessException(404,
                                "Certificate not found"));

        certificate.setStatus(CertificateStatus.REVOKED);
        certificate.setRevokedAt(LocalDateTime.now());
        certificate.setRevokeReason(request.getReason());

        certificate = certificateRepository.save(certificate);

        return mapToResponse(certificate);
    }

    private CertificateResponse mapToResponse(Certificate certificate) {

        return CertificateResponse.builder()
                .id(certificate.getId())
                .certificateCode(certificate.getCertificateCode())
                .studentName(certificate.getUser().getFullName())
                .courseTitle(certificate.getCourse().getTitle())
                .issueDate(certificate.getIssueDate())
                .expiryDate(certificate.getExpiryDate())
                .status(certificate.getStatus())
                .build();
    }

    private String generateCertificateCode() {

        String code;

        do {

            code = "CERT-" +
                    UUID.randomUUID()
                            .toString()
                            .substring(0,8)
                            .toUpperCase();

        } while (certificateRepository.existsByCertificateCode(code));

        return code;
    }

}