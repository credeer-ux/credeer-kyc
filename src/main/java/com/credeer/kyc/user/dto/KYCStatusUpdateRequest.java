package com.credeer.kyc.user.dto;

import com.credeer.kyc.user.KYCStatus;
import com.credeer.kyc.user.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KYCStatusUpdateRequest {
    
    @NotNull(message = "KYC status is required")
    private KYCStatus kycStatus;
    
    private VerificationStatus identityVerificationStatus;
    
    private String comment;
    
    private String verifiedBy;
}