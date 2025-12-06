package com.credeer.kyc.integration.service;

import com.credeer.kyc.integration.dto.TrnVerificationRequest;
import com.credeer.kyc.integration.dto.TrnVerificationResponse;

import java.util.concurrent.CompletableFuture;

public interface TrnVerificationService {
    
    /**
     * Verify TRN against Jamaica Tax Administration (TAJ) system
     */
    CompletableFuture<TrnVerificationResponse> verifyTrn(TrnVerificationRequest request);
    
    /**
     * Check if TRN is active and in good standing
     */
    CompletableFuture<Boolean> isTrnActive(String trn);
    
    /**
     * Get TRN holder details
     */
    CompletableFuture<TrnVerificationResponse> getTrnHolderDetails(String trn);
}