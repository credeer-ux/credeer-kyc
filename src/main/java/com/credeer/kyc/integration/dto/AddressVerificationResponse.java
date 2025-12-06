package com.credeer.kyc.integration.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AddressVerificationResponse {
    private boolean isValid;
    private String standardizedAddress;
    private String parish;
    private String postalCode;
    private double latitude;
    private double longitude;
    private String verificationScore; // HIGH, MEDIUM, LOW
    private LocalDateTime responseTime;
    private String errorMessage;
}