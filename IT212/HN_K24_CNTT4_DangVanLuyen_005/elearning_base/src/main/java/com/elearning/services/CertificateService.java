package com.elearning.services;

import com.elearning.models.dto.certificate.CertificateLookupResponse;
import com.elearning.models.dto.certificate.CertificateResponse;
import com.elearning.models.dto.certificate.IssueCertificateRequest;
import com.elearning.models.dto.certificate.RevokeCertificateRequest;

public interface CertificateService {

    CertificateResponse issueCertificate(IssueCertificateRequest request);

    CertificateLookupResponse lookupCertificate(String certificateCode);

    CertificateResponse revokeCertificate(Long certificateId,
                                          RevokeCertificateRequest request);

}