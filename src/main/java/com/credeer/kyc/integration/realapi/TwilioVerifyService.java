package com.credeer.kyc.integration.realapi;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Twilio Verify API Integration
 * Real-world phone number verification service
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TwilioVerifyService {
    
    private final RestTemplate restTemplate;
    
    @Value("${integration.twilio.account-sid:}")
    private String accountSid;
    
    @Value("${integration.twilio.auth-token:}")
    private String authToken;
    
    @Value("${integration.twilio.verify-sid:}")
    private String verifySid;
    
    @Value("${integration.twilio.enabled:false}")
    private boolean enabled;
    
    /**
     * Send SMS verification code to phone number
     */
    public CompletableFuture<PhoneVerificationResult> sendVerificationCode(String phoneNumber) {
        return CompletableFuture.supplyAsync(() -> {
            if (!enabled) {
                return simulateCodeSent(phoneNumber);
            }
            
            try {
                log.info("Sending SMS verification code to: {}", phoneNumber);
                
                String url = String.format("https://verify.twilio.com/v2/Services/%s/Verifications", verifySid);
                
                HttpHeaders headers = createTwilioHeaders();
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                
                String body = String.format("To=%s&Channel=sms", phoneNumber);
                HttpEntity<String> entity = new HttpEntity<>(body, headers);
                
                ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, Map.class
                );
                
                return parseVerificationResponse(response.getBody(), phoneNumber);
                
            } catch (RestClientException e) {
                log.error("Error sending Twilio verification: {}", e.getMessage());
                return PhoneVerificationResult.builder()
                        .success(false)
                        .phoneNumber(phoneNumber)
                        .error("SMS service unavailable")
                        .build();
            }
        });
    }
    
    /**
     * Verify the SMS code entered by user
     */
    public CompletableFuture<CodeVerificationResult> verifyCode(String phoneNumber, String code) {
        return CompletableFuture.supplyAsync(() -> {
            if (!enabled) {
                return simulateCodeVerification(phoneNumber, code);
            }
            
            try {
                log.info("Verifying SMS code for: {}", phoneNumber);
                
                String url = String.format("https://verify.twilio.com/v2/Services/%s/VerificationCheck", verifySid);
                
                HttpHeaders headers = createTwilioHeaders();
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                
                String body = String.format("To=%s&Code=%s", phoneNumber, code);
                HttpEntity<String> entity = new HttpEntity<>(body, headers);
                
                ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, Map.class
                );
                
                return parseCodeVerificationResponse(response.getBody(), phoneNumber);
                
            } catch (RestClientException e) {
                log.error("Error verifying Twilio code: {}", e.getMessage());
                return CodeVerificationResult.builder()
                        .verified(false)
                        .phoneNumber(phoneNumber)
                        .error("Verification service unavailable")
                        .build();
            }
        });
    }
    
    private HttpHeaders createTwilioHeaders() {
        HttpHeaders headers = new HttpHeaders();
        
        if (accountSid != null && authToken != null && !accountSid.isEmpty() && !authToken.isEmpty()) {
            String auth = accountSid + ":" + authToken;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);
        }
        
        return headers;
    }
    
    private PhoneVerificationResult parseVerificationResponse(Map<String, Object> response, String phoneNumber) {
        String status = (String) response.get("status");
        String sid = (String) response.get("sid");
        
        boolean success = "pending".equals(status);
        
        return PhoneVerificationResult.builder()
                .success(success)
                .phoneNumber(phoneNumber)
                .verificationSid(sid)
                .status(status)
                .sentAt(LocalDateTime.now())
                .build();
    }
    
    private CodeVerificationResult parseCodeVerificationResponse(Map<String, Object> response, String phoneNumber) {
        String status = (String) response.get("status");
        boolean verified = "approved".equals(status);
        
        return CodeVerificationResult.builder()
                .verified(verified)
                .phoneNumber(phoneNumber)
                .status(status)
                .verifiedAt(verified ? LocalDateTime.now() : null)
                .build();
    }
    
    // Simulation methods
    private PhoneVerificationResult simulateCodeSent(String phoneNumber) {
        return PhoneVerificationResult.builder()
                .success(true)
                .phoneNumber(phoneNumber)
                .verificationSid("SM" + UUID.randomUUID().toString().replace("-", ""))
                .status("pending")
                .sentAt(LocalDateTime.now())
                .build();
    }
    
    private CodeVerificationResult simulateCodeVerification(String phoneNumber, String code) {
        // Simulate verification logic - accept codes starting with "1"
        boolean verified = code != null && code.startsWith("1");
        
        return CodeVerificationResult.builder()
                .verified(verified)
                .phoneNumber(phoneNumber)
                .status(verified ? "approved" : "invalid")
                .verifiedAt(verified ? LocalDateTime.now() : null)
                .build();
    }
    
    // Response DTOs
    @lombok.Data
    @lombok.Builder
    public static class PhoneVerificationResult {
        private boolean success;
        private String phoneNumber;
        private String verificationSid;
        private String status;
        private LocalDateTime sentAt;
        private String error;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class CodeVerificationResult {
        private boolean verified;
        private String phoneNumber;
        private String status;
        private LocalDateTime verifiedAt;
        private String error;
    }
}