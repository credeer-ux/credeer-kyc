package com.credeer.kyc.integration.service;

import com.credeer.kyc.integration.dto.IdentityVerificationRequest;
import com.credeer.kyc.integration.dto.IdentityVerificationResponse;
import com.credeer.kyc.user.IDType;

import java.util.concurrent.CompletableFuture;

public interface IdentityVerificationService {
    
    /**
     * Verify identity document against government databases
     */
    CompletableFuture<IdentityVerificationResponse> verifyIdentity(IdentityVerificationRequest request);
    
    /**
     * Verify passport against Jamaica Immigration database
     */
    CompletableFuture<IdentityVerificationResponse> verifyPassport(IdentityVerificationRequest request);
    
    /**
     * Verify driver's license against Island Traffic Authority (ITA)
     */
    CompletableFuture<IdentityVerificationResponse> verifyDriverLicense(IdentityVerificationRequest request);
    
    /**
     * Verify national ID against Electoral Office of Jamaica (EOJ)
     */
    CompletableFuture<IdentityVerificationResponse> verifyNationalId(IdentityVerificationRequest request);
    
    /**
     * Check if identity document is expired
     */
    boolean isExpired(String expiryDate);
}