package com.credeer.kyc.integration.dto;

import com.credeer.kyc.user.IDType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IdentityVerificationRequest {
    private IDType idType;
    private String idNumber;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String expiryDate;
    private String requestId;
}