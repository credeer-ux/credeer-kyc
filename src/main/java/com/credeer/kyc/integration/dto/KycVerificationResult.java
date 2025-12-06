package com.credeer.kyc.integration.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class KycVerificationResult {
    private String requestId;
    private Long personId;
    private TrnVerificationResponse trnVerification;
    private AddressVerificationResponse addressVerification;
    private IdentityVerificationResponse identityVerification;
    private String overallStatus; // VERIFIED, PARTIAL, FAILED
    private int overallScore;
    private int maxScore;
    private double verificationPercentage;
    private String errorMessage;
    
    @Builder.Default
    private LocalDateTime completedAt = LocalDateTime.now();
    
    public boolean isFullyVerified() {
        return "VERIFIED".equals(overallStatus);
    }
    
    public boolean isPartiallyVerified() {
        return "PARTIAL".equals(overallStatus);
    }
    
    public boolean hasFailed() {
        return "FAILED".equals(overallStatus);
    }
}