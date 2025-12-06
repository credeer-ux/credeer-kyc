package com.credeer.kyc.integration.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TrnVerificationResponse {
    private String trn;
    private boolean isValid;
    private String status; // ACTIVE, INACTIVE, SUSPENDED, NOT_FOUND
    private String registeredName;
    private String registrationDate;
    private String taxOffice;
    private String verificationId;
    private LocalDateTime responseTime;
    private String errorMessage;
    private String errorCode;
}