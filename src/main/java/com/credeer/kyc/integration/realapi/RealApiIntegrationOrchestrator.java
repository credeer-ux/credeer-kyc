package com.credeer.kyc.integration.realapi;

import com.credeer.kyc.integration.dto.*;
import com.credeer.kyc.integration.realapi.JumioApiService.*;
import com.credeer.kyc.integration.realapi.OnfidoApiService.*;
import com.credeer.kyc.integration.realapi.TwilioVerifyService.*;
import com.credeer.kyc.user.Person;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Real API Integration Orchestrator
 * Coordinates multiple real-world verification services
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RealApiIntegrationOrchestrator {
    
    private final TruliooApiService truliooService;
    private final JamaicaGovernmentApiService jamaicaGovService;
    private final JumioApiService jumioService;
    private final OnfidoApiService onfidoService;
    private final AWSTextractService textractService;
    private final TwilioVerifyService twilioService;
    
    /**
     * Comprehensive KYC verification using multiple real APIs
     */
    @Async("verificationExecutor")
    public CompletableFuture<EnhancedKycResult> performEnhancedKycVerification(Person person, byte[] documentImage, byte[] selfieImage) {
        String sessionId = UUID.randomUUID().toString();
        log.info("Starting enhanced KYC verification session: {} for person: {}", sessionId, person.getId());
        
        return CompletableFuture.supplyAsync(() -> {
            EnhancedKycResult result = EnhancedKycResult.builder()
                    .sessionId(sessionId)
                    .personId(person.getId())
                    .startedAt(LocalDateTime.now())
                    .build();
            
            try {
                // Step 1: Government API Verification
                CompletableFuture<TrnVerificationResponse> trnVerification = verifyWithGovernmentApis(person);
                
                // Step 2: Document Verification with Multiple Providers
                CompletableFuture<List<DocumentVerificationSummary>> documentVerifications = 
                    verifyDocumentWithMultipleProviders(person, documentImage);
                
                // Step 3: Biometric Verification
                CompletableFuture<BiometricVerificationResult> biometricVerification = 
                    performBiometricVerification(person, documentImage, selfieImage);
                
                // Step 4: Phone Verification
                CompletableFuture<PhoneVerificationResult> phoneVerification = 
                    initiatePhoneVerification(person);
                
                // Wait for all verifications to complete
                CompletableFuture.allOf(trnVerification, documentVerifications, biometricVerification, phoneVerification).join();
                
                // Compile results
                result.setTrnVerification(trnVerification.join());
                result.setDocumentVerifications(documentVerifications.join());
                result.setBiometricVerification(biometricVerification.join());
                result.setPhoneVerification(phoneVerification.join());
                result.setCompletedAt(LocalDateTime.now());
                
                // Calculate overall verification score
                calculateOverallScore(result);
                
                return result;
                
            } catch (Exception e) {
                log.error("Error in enhanced KYC verification for person {}: {}", person.getId(), e.getMessage());
                result.setError("Enhanced KYC verification failed: " + e.getMessage());
                result.setCompletedAt(LocalDateTime.now());
                return result;
            }
        });
    }
    
    /**
     * Document verification using OCR + Multiple providers
     */
    public CompletableFuture<DocumentVerificationSummary> verifyDocumentWithOcr(byte[] documentImage, String documentType) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Starting comprehensive document verification for type: {}", documentType);
            
            try {
                // Step 1: OCR with AWS Textract
                CompletableFuture<com.credeer.kyc.document.dto.DocumentResponse.OcrResult> ocrResult = 
                    textractService.analyzeDocument(documentImage, documentType);
                
                // Step 2: Document verification with Jumio
                CompletableFuture<DocumentVerificationResult> jumioResult = 
                    jumioService.verifyDocument(documentImage, documentType);
                
                // Step 3: Document verification with Onfido (if applicant exists)
                // For demo purposes, we'll create a temporary applicant
                CompletableFuture<OnfidoApplicant> onfidoApplicant = 
                    onfidoService.createApplicant("Test", "User", "test@example.com");
                
                // Wait for results
                com.credeer.kyc.document.dto.DocumentResponse.OcrResult ocr = ocrResult.join();
                DocumentVerificationResult jumio = jumioResult.join();
                OnfidoApplicant applicant = onfidoApplicant.join();
                
                return DocumentVerificationSummary.builder()
                        .documentType(documentType)
                        .ocrResult(ocr)
                        .jumioResult(jumio)
                        .onfidoApplicantId(applicant.getId())
                        .overallScore(calculateDocumentScore(ocr, jumio))
                        .isVerified(jumio.isVerified() && ocr.getConfidence() > 0.8)
                        .verificationMethod("MULTI_PROVIDER")
                        .completedAt(LocalDateTime.now())
                        .build();
                        
            } catch (Exception e) {
                log.error("Error in document verification: {}", e.getMessage());
                return DocumentVerificationSummary.builder()
                        .documentType(documentType)
                        .error("Document verification failed: " + e.getMessage())
                        .isVerified(false)
                        .overallScore(0.0)
                        .completedAt(LocalDateTime.now())
                        .build();
            }
        });
    }
    
    private CompletableFuture<TrnVerificationResponse> verifyWithGovernmentApis(Person person) {
        if (person.getIdentity() == null || person.getIdentity().getTrn() == null) {
            return CompletableFuture.completedFuture(
                TrnVerificationResponse.builder()
                        .isValid(false)
                        .errorMessage("No TRN available")
                        .build()
            );
        }
        
        TrnVerificationRequest request = TrnVerificationRequest.builder()
                .trn(person.getIdentity().getTrn())
                .firstName(person.getFirstName())
                .lastName(person.getLastName())
                .dateOfBirth(person.getDateOfBirth())
                .requestId(UUID.randomUUID().toString())
                .source("ENHANCED_KYC")
                .build();
                
        return jamaicaGovService.verifyTrnWithTaj(request);
    }
    
    private CompletableFuture<List<DocumentVerificationSummary>> verifyDocumentWithMultipleProviders(Person person, byte[] documentImage) {
        return CompletableFuture.supplyAsync(() -> {
            List<DocumentVerificationSummary> results = new ArrayList<>();
            
            if (documentImage != null && person.getIdentity() != null) {
                String documentType = mapIdTypeToString(person.getIdentity().getIdType());
                
                try {
                    DocumentVerificationSummary summary = verifyDocumentWithOcr(documentImage, documentType).join();
                    results.add(summary);
                } catch (Exception e) {
                    log.error("Error in document verification: {}", e.getMessage());
                }
            }
            
            return results;
        });
    }
    
    private CompletableFuture<BiometricVerificationResult> performBiometricVerification(Person person, byte[] documentImage, byte[] selfieImage) {
        return CompletableFuture.supplyAsync(() -> {
            if (documentImage == null || selfieImage == null) {
                return BiometricVerificationResult.builder()
                        .isMatch(false)
                        .error("Missing biometric data")
                        .build();
            }
            
            try {
                // Use Jumio for face matching
                BiometricMatchResult jumioMatch = jumioService.performFaceMatch(documentImage, selfieImage).join();
                
                return BiometricVerificationResult.builder()
                        .isMatch(jumioMatch.isMatch())
                        .confidence(jumioMatch.getConfidence())
                        .provider("JUMIO")
                        .verificationMethod("FACIAL_SIMILARITY")
                        .completedAt(LocalDateTime.now())
                        .build();
                        
            } catch (Exception e) {
                log.error("Error in biometric verification: {}", e.getMessage());
                return BiometricVerificationResult.builder()
                        .isMatch(false)
                        .error("Biometric verification failed: " + e.getMessage())
                        .build();
            }
        });
    }
    
    private CompletableFuture<PhoneVerificationResult> initiatePhoneVerification(Person person) {
        if (person.getContact() == null || person.getContact().getPhoneNumber() == null) {
            return CompletableFuture.completedFuture(
                PhoneVerificationResult.builder()
                        .success(false)
                        .error("No phone number available")
                        .build()
            );
        }
        
        return twilioService.sendVerificationCode(person.getContact().getPhoneNumber());
    }
    
    private String mapIdTypeToString(com.credeer.kyc.user.IDType idType) {
        return idType != null ? idType.name() : "UNKNOWN";
    }
    
    private double calculateDocumentScore(com.credeer.kyc.document.dto.DocumentResponse.OcrResult ocr, DocumentVerificationResult jumio) {
        double score = 0.0;
        
        // OCR confidence (40% weight)
        if (ocr != null && ocr.getConfidence() != null) {
            score += ocr.getConfidence() * 0.4;
        }
        
        // Jumio verification (60% weight)
        if (jumio != null) {
            score += (jumio.isVerified() ? 1.0 : 0.0) * 0.6;
        }
        
        return score;
    }
    
    private void calculateOverallScore(EnhancedKycResult result) {
        double totalScore = 0.0;
        double maxScore = 0.0;
        
        // TRN verification (25% weight)
        if (result.getTrnVerification() != null) {
            totalScore += (result.getTrnVerification().isValid() ? 100 : 0) * 0.25;
            maxScore += 100 * 0.25;
        }
        
        // Document verification (35% weight)
        if (result.getDocumentVerifications() != null && !result.getDocumentVerifications().isEmpty()) {
            double docScore = result.getDocumentVerifications().stream()
                    .mapToDouble(doc -> doc.getOverallScore() * 100)
                    .average()
                    .orElse(0.0);
            totalScore += docScore * 0.35;
            maxScore += 100 * 0.35;
        }
        
        // Biometric verification (25% weight)
        if (result.getBiometricVerification() != null) {
            double bioScore = result.getBiometricVerification().isMatch() ? 
                result.getBiometricVerification().getConfidence() * 100 : 0.0;
            totalScore += bioScore * 0.25;
            maxScore += 100 * 0.25;
        }
        
        // Phone verification (15% weight)
        if (result.getPhoneVerification() != null) {
            totalScore += (result.getPhoneVerification().isSuccess() ? 100 : 0) * 0.15;
            maxScore += 100 * 0.15;
        }
        
        result.setOverallScore(totalScore);
        result.setMaxScore(maxScore);
        result.setScorePercentage(maxScore > 0 ? (totalScore / maxScore) * 100 : 0.0);
        
        // Determine status
        if (result.getScorePercentage() >= 85) {
            result.setStatus("FULLY_VERIFIED");
        } else if (result.getScorePercentage() >= 70) {
            result.setStatus("PARTIALLY_VERIFIED");
        } else {
            result.setStatus("VERIFICATION_FAILED");
        }
    }
    
    // Result DTOs
    @lombok.Data
    @lombok.Builder
    public static class EnhancedKycResult {
        private String sessionId;
        private Long personId;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private String status;
        private double overallScore;
        private double maxScore;
        private double scorePercentage;
        private String error;
        
        // Individual verification results
        private TrnVerificationResponse trnVerification;
        private List<DocumentVerificationSummary> documentVerifications;
        private BiometricVerificationResult biometricVerification;
        private PhoneVerificationResult phoneVerification;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class DocumentVerificationSummary {
        private String documentType;
        private com.credeer.kyc.document.dto.DocumentResponse.OcrResult ocrResult;
        private DocumentVerificationResult jumioResult;
        private String onfidoApplicantId;
        private double overallScore;
        private boolean isVerified;
        private String verificationMethod;
        private LocalDateTime completedAt;
        private String error;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class BiometricVerificationResult {
        private boolean isMatch;
        private double confidence;
        private String provider;
        private String verificationMethod;
        private LocalDateTime completedAt;
        private String error;
    }
}