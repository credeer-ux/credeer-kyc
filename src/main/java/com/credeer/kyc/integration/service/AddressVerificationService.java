package com.credeer.kyc.integration.service;

import com.credeer.kyc.integration.dto.AddressVerificationRequest;
import com.credeer.kyc.integration.dto.AddressVerificationResponse;

import java.util.concurrent.CompletableFuture;

public interface AddressVerificationService {
    
    /**
     * Verify address against Jamaica Postal Service database
     */
    CompletableFuture<AddressVerificationResponse> verifyAddress(AddressVerificationRequest request);
    
    /**
     * Standardize address format
     */
    CompletableFuture<String> standardizeAddress(String street, String parish);
    
    /**
     * Get coordinates for address
     */
    CompletableFuture<AddressVerificationResponse> getAddressCoordinates(AddressVerificationRequest request);
}