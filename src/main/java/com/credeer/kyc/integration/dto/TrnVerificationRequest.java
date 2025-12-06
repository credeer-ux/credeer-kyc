package com.credeer.kyc.integration.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TrnVerificationRequest {
    private String trn;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String requestId;
    private String source;
}