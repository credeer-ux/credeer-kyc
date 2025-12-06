package com.credeer.kyc.integration.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class IdentityVerificationResponse {
    private boolean isValid;
    private String status; // VALID, INVALID, EXPIRED, SUSPENDED
    private String holderName;
    private String dateOfBirth;
    private String expiryDate;
    private String issueDate;
    private boolean nameMatch;
    private boolean dobMatch;
    private String matchScore; // HIGH, MEDIUM, LOW
    private LocalDateTime responseTime;
    private String errorMessage;
    private String verificationId;
}