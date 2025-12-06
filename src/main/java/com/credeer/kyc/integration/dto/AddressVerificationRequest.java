package com.credeer.kyc.integration.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AddressVerificationRequest {
    private String street;
    private String parish;
    private String country;
    private String postalCode;
    private String requestId;
}