package com.credeer.kyc.integration.service;

import com.credeer.kyc.integration.dto.*;
import com.credeer.kyc.user.Person;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class KycVerificationOrchestrator {
    
    private final TrnVerificationService trnVerificationService;
    private final AddressVerificationService addressVerificationService;
    private final IdentityVerificationService identityVerificationService;
    
    @Async("verificationExecutor")
    public CompletableFuture<KycVerificationResult> performFullVerification(Person person) {
        String requestId = UUID.randomUUID().toString();
        log.info("Starting full KYC verification for person ID: {} with request ID: {}", 
                person.getId(), requestId);
        
        try {
            // Run all verifications in parallel
            CompletableFuture<TrnVerificationResponse> trnVerification = verifyTrn(person, requestId);
            CompletableFuture<AddressVerificationResponse> addressVerification = verifyAddress(person, requestId);
            CompletableFuture<IdentityVerificationResponse> identityVerification = verifyIdentity(person, requestId);
            
            // Wait for all verifications to complete
            return CompletableFuture.allOf(trnVerification, addressVerification, identityVerification)
                    .thenApply(v -> {
                        TrnVerificationResponse trnResult = trnVerification.join();
                        AddressVerificationResponse addressResult = addressVerification.join();
                        IdentityVerificationResponse identityResult = identityVerification.join();
                        
                        return buildVerificationResult(requestId, trnResult, addressResult, identityResult, person);
                    });
                    
        } catch (Exception e) {
            log.error("Error during full KYC verification for person ID: {}", person.getId(), e);
            return CompletableFuture.completedFuture(
                    KycVerificationResult.builder()
                            .requestId(requestId)
                            .personId(person.getId())
                            .overallStatus("FAILED")
                            .overallScore(0)
                            .errorMessage("Verification process failed: " + e.getMessage())
                            .build()
            );
        }
    }
    
    @Async("verificationExecutor")
    public CompletableFuture<TrnVerificationResponse> verifyTrn(Person person, String requestId) {
        if (person.getIdentity() == null || person.getIdentity().getTrn() == null) {
            log.warn("No TRN available for person ID: {}", person.getId());
            return CompletableFuture.completedFuture(
                    TrnVerificationResponse.builder()
                            .isValid(false)
                            .errorMessage("No TRN provided")
                            .build()
            );
        }
        
        TrnVerificationRequest request = TrnVerificationRequest.builder()
                .trn(person.getIdentity().getTrn())
                .firstName(person.getFirstName())
                .lastName(person.getLastName())
                .dateOfBirth(person.getDateOfBirth())
                .requestId(requestId)
                .source("KYC_VERIFICATION")
                .build();
        
        return trnVerificationService.verifyTrn(request);
    }
    
    @Async("verificationExecutor")
    public CompletableFuture<AddressVerificationResponse> verifyAddress(Person person, String requestId) {
        if (person.getAddress() == null) {
            log.warn("No address available for person ID: {}", person.getId());
            return CompletableFuture.completedFuture(
                    AddressVerificationResponse.builder()
                            .isValid(false)
                            .errorMessage("No address provided")
                            .build()
            );
        }
        
        AddressVerificationRequest request = AddressVerificationRequest.builder()
                .street(person.getAddress().getStreet())
                .parish(person.getAddress().getParish())
                .country(person.getAddress().getCountry())
                .requestId(requestId)
                .build();
        
        return addressVerificationService.verifyAddress(request);
    }
    
    @Async("verificationExecutor")
    public CompletableFuture<IdentityVerificationResponse> verifyIdentity(Person person, String requestId) {
        if (person.getIdentity() == null) {
            log.warn("No identity available for person ID: {}", person.getId());
            return CompletableFuture.completedFuture(
                    IdentityVerificationResponse.builder()
                            .isValid(false)
                            .errorMessage("No identity document provided")
                            .build()
            );
        }
        
        IdentityVerificationRequest request = IdentityVerificationRequest.builder()
                .idType(person.getIdentity().getIdType())
                .idNumber(person.getIdentity().getIdNumber())
                .firstName(person.getFirstName())
                .lastName(person.getLastName())
                .dateOfBirth(person.getDateOfBirth())
                .expiryDate(person.getIdentity().getExpiryDate() != null ? 
                           person.getIdentity().getExpiryDate().toString() : null)
                .requestId(requestId)
                .build();
        
        return identityVerificationService.verifyIdentity(request);
    }
    
    private KycVerificationResult buildVerificationResult(String requestId, 
                                                         TrnVerificationResponse trnResult,
                                                         AddressVerificationResponse addressResult,
                                                         IdentityVerificationResponse identityResult,
                                                         Person person) {
        
        // Calculate overall score and status
        int totalScore = 0;
        int maxScore = 300; // 100 points per verification type
        
        // TRN scoring
        if (trnResult.isValid()) {
            totalScore += 100;
        } else if ("INACTIVE".equals(trnResult.getStatus())) {
            totalScore += 50; // Partial credit for inactive but valid TRN
        }
        
        // Address scoring
        if (addressResult.isValid()) {
            String score = addressResult.getVerificationScore();
            if ("HIGH".equals(score)) {
                totalScore += 100;
            } else if ("MEDIUM".equals(score)) {
                totalScore += 75;
            } else if ("LOW".equals(score)) {
                totalScore += 50;
            }
        }
        
        // Identity scoring
        if (identityResult.isValid()) {
            String matchScore = identityResult.getMatchScore();
            if ("HIGH".equals(matchScore)) {
                totalScore += 100;
            } else if ("MEDIUM".equals(matchScore)) {
                totalScore += 75;
            } else if ("LOW".equals(matchScore)) {
                totalScore += 50;
            }
        }
        
        // Determine overall status
        String overallStatus;
        double percentage = (double) totalScore / maxScore * 100;
        
        if (percentage >= 80) {
            overallStatus = "VERIFIED";
        } else if (percentage >= 60) {
            overallStatus = "PARTIAL";
        } else {
            overallStatus = "FAILED";
        }
        
        log.info("Verification completed for person ID: {} with score: {}/{} ({}%)", 
                person.getId(), totalScore, maxScore, String.format("%.1f", percentage));
        
        return KycVerificationResult.builder()
                .requestId(requestId)
                .personId(person.getId())
                .trnVerification(trnResult)
                .addressVerification(addressResult)
                .identityVerification(identityResult)
                .overallStatus(overallStatus)
                .overallScore(totalScore)
                .maxScore(maxScore)
                .verificationPercentage(percentage)
                .build();
    }
}