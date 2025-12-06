package com.credeer.kyc.integration.controller;

import com.credeer.kyc.integration.realapi.*;
import com.credeer.kyc.integration.realapi.RealApiIntegrationOrchestrator.*;
import com.credeer.kyc.integration.realapi.TwilioVerifyService.*;
import com.credeer.kyc.user.repository.PersonRepository;
import com.credeer.kyc.user.Person;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/real-integrations")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class RealApiController {
    
    private final RealApiIntegrationOrchestrator orchestrator;
    private final TruliooApiService truliooService;
    private final JamaicaGovernmentApiService govService;
    private final JumioApiService jumioService;
    private final OnfidoApiService onfidoService;
    private final AWSTextractService textractService;
    private final TwilioVerifyService twilioService;
    private final PersonRepository personRepository;
    
    /**
     * Enhanced KYC verification using multiple real APIs
     */
    @PostMapping("/{personId}/enhanced-verification")
    public CompletableFuture<ResponseEntity<EnhancedKycResult>> performEnhancedVerification(
            @PathVariable Long personId,
            @RequestParam(required = false) MultipartFile documentImage,
            @RequestParam(required = false) MultipartFile selfieImage) {
        
        return personRepository.findById(personId)
                .<CompletableFuture<ResponseEntity<EnhancedKycResult>>>map(person -> {
                    try {
                        byte[] docBytes = documentImage != null ? documentImage.getBytes() : null;
                        byte[] selfieBytes = selfieImage != null ? selfieImage.getBytes() : null;
                        
                        return orchestrator.performEnhancedKycVerification(person, docBytes, selfieBytes)
                                .thenApply(ResponseEntity::ok);
                                
                    } catch (IOException e) {
                        log.error("Error processing uploaded files: {}", e.getMessage());
                        return CompletableFuture.completedFuture(
                                ResponseEntity.<EnhancedKycResult>status(HttpStatus.BAD_REQUEST).build()
                        );
                    }
                })
                .orElse(CompletableFuture.completedFuture(ResponseEntity.notFound().build()));
    }
    
    /**
     * Document verification with OCR + multiple providers
     */
    @PostMapping("/document-verification")
    public CompletableFuture<ResponseEntity<DocumentVerificationSummary>> verifyDocument(
            @RequestParam MultipartFile document,
            @RequestParam String documentType) {
        
        try {
            byte[] documentBytes = document.getBytes();
            
            return orchestrator.verifyDocumentWithOcr(documentBytes, documentType)
                    .thenApply(ResponseEntity::ok);
                    
        } catch (IOException e) {
            log.error("Error processing document: {}", e.getMessage());
            return CompletableFuture.completedFuture(
                    ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
            );
        }
    }
    
    /**
     * Trulioo identity verification
     */
    @PostMapping("/trulioo/verify-identity")
    public CompletableFuture<ResponseEntity<Object>> verifyWithTrulioo(@RequestBody Map<String, Object> request) {
        try {
            // Extract person details from request
            String firstName = (String) request.get("firstName");
            String lastName = (String) request.get("lastName");
            String dateOfBirth = (String) request.get("dateOfBirth");
            String idNumber = (String) request.get("idNumber");
            String idType = (String) request.get("idType");
            
            com.credeer.kyc.integration.dto.IdentityVerificationRequest verificationRequest = 
                com.credeer.kyc.integration.dto.IdentityVerificationRequest.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .dateOfBirth(dateOfBirth)
                    .idNumber(idNumber)
                    .idType(com.credeer.kyc.user.IDType.valueOf(idType))
                    .requestId(java.util.UUID.randomUUID().toString())
                    .build();
            
            return truliooService.verifyIdentity(verificationRequest)
                    .thenApply(result -> ResponseEntity.ok((Object) result));
                    
        } catch (Exception e) {
            log.error("Error in Trulioo verification: {}", e.getMessage());
            return CompletableFuture.completedFuture(
                    ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
            );
        }
    }
    
    /**
     * Get Jamaica data sources from Trulioo
     */
    @GetMapping("/trulioo/jamaica-sources")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> getJamaicaDataSources() {
        return truliooService.getJamaicaDataSources()
                .thenApply(ResponseEntity::ok);
    }
    
    /**
     * Jumio document verification
     */
    @PostMapping("/jumio/verify-document")
    public CompletableFuture<ResponseEntity<JumioApiService.DocumentVerificationResult>> verifyWithJumio(
            @RequestParam MultipartFile document,
            @RequestParam String documentType) {
        
        try {
            byte[] documentBytes = document.getBytes();
            
            return jumioService.verifyDocument(documentBytes, documentType)
                    .thenApply(ResponseEntity::ok);
                    
        } catch (IOException e) {
            log.error("Error processing document for Jumio: {}", e.getMessage());
            return CompletableFuture.completedFuture(
                    ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
            );
        }
    }
    
    /**
     * Jumio biometric face matching
     */
    @PostMapping("/jumio/face-match")
    public CompletableFuture<ResponseEntity<JumioApiService.BiometricMatchResult>> performFaceMatch(
            @RequestParam MultipartFile documentPhoto,
            @RequestParam MultipartFile selfiePhoto) {
        
        try {
            byte[] docBytes = documentPhoto.getBytes();
            byte[] selfieBytes = selfiePhoto.getBytes();
            
            return jumioService.performFaceMatch(docBytes, selfieBytes)
                    .thenApply(ResponseEntity::ok);
                    
        } catch (IOException e) {
            log.error("Error processing photos for face matching: {}", e.getMessage());
            return CompletableFuture.completedFuture(
                    ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
            );
        }
    }
    
    /**
     * Onfido applicant creation
     */
    @PostMapping("/onfido/create-applicant")
    public CompletableFuture<ResponseEntity<OnfidoApiService.OnfidoApplicant>> createOnfidoApplicant(
            @RequestBody Map<String, String> request) {
        
        String firstName = request.get("firstName");
        String lastName = request.get("lastName");
        String email = request.get("email");
        
        return onfidoService.createApplicant(firstName, lastName, email)
                .thenApply(ResponseEntity::ok);
    }
    
    /**
     * Onfido document upload
     */
    @PostMapping("/onfido/{applicantId}/upload-document")
    public CompletableFuture<ResponseEntity<OnfidoApiService.OnfidoDocument>> uploadToOnfido(
            @PathVariable String applicantId,
            @RequestParam MultipartFile document,
            @RequestParam String documentType) {
        
        try {
            byte[] documentBytes = document.getBytes();
            
            return onfidoService.uploadDocument(applicantId, documentBytes, documentType)
                    .thenApply(ResponseEntity::ok);
                    
        } catch (IOException e) {
            log.error("Error uploading to Onfido: {}", e.getMessage());
            return CompletableFuture.completedFuture(
                    ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
            );
        }
    }
    
    /**
     * AWS Textract OCR processing
     */
    @PostMapping("/textract/analyze")
    public CompletableFuture<ResponseEntity<com.credeer.kyc.document.dto.DocumentResponse.OcrResult>> analyzeWithTextract(
            @RequestParam MultipartFile document,
            @RequestParam String documentType) {
        
        try {
            byte[] documentBytes = document.getBytes();
            
            return textractService.analyzeDocument(documentBytes, documentType)
                    .thenApply(ResponseEntity::ok);
                    
        } catch (IOException e) {
            log.error("Error processing document with Textract: {}", e.getMessage());
            return CompletableFuture.completedFuture(
                    ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
            );
        }
    }
    
    /**
     * Twilio SMS verification
     */
    @PostMapping("/twilio/send-verification")
    public CompletableFuture<ResponseEntity<PhoneVerificationResult>> sendSmsVerification(
            @RequestBody Map<String, String> request) {
        
        String phoneNumber = request.get("phoneNumber");
        
        return twilioService.sendVerificationCode(phoneNumber)
                .thenApply(ResponseEntity::ok);
    }
    
    /**
     * Twilio SMS code verification
     */
    @PostMapping("/twilio/verify-code")
    public CompletableFuture<ResponseEntity<CodeVerificationResult>> verifySmsCode(
            @RequestBody Map<String, String> request) {
        
        String phoneNumber = request.get("phoneNumber");
        String code = request.get("code");
        
        return twilioService.verifyCode(phoneNumber, code)
                .thenApply(ResponseEntity::ok);
    }
    
    /**
     * Jamaica Government TRN verification
     */
    @PostMapping("/jamaica-gov/verify-trn")
    public CompletableFuture<ResponseEntity<com.credeer.kyc.integration.dto.TrnVerificationResponse>> verifyTrnWithGov(
            @RequestBody Map<String, String> request) {
        
        com.credeer.kyc.integration.dto.TrnVerificationRequest trnRequest = 
            com.credeer.kyc.integration.dto.TrnVerificationRequest.builder()
                .trn(request.get("trn"))
                .firstName(request.get("firstName"))
                .lastName(request.get("lastName"))
                .dateOfBirth(request.get("dateOfBirth"))
                .requestId(java.util.UUID.randomUUID().toString())
                .source("API_TEST")
                .build();
        
        return govService.verifyTrnWithTaj(trnRequest)
                .thenApply(ResponseEntity::ok);
    }
    
    /**
     * Get integration status and configuration
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getIntegrationStatus() {
        Map<String, Object> status = Map.of(
            "trulioo", Map.of("enabled", truliooService != null, "status", "available"),
            "jumio", Map.of("enabled", jumioService != null, "status", "available"),
            "onfido", Map.of("enabled", onfidoService != null, "status", "available"),
            "textract", Map.of("enabled", textractService != null, "status", "available"),
            "twilio", Map.of("enabled", twilioService != null, "status", "available"),
            "jamaicaGov", Map.of("enabled", govService != null, "status", "available"),
            "timestamp", java.time.LocalDateTime.now(),
            "version", "1.0.0"
        );
        
        return ResponseEntity.ok(status);
    }
}