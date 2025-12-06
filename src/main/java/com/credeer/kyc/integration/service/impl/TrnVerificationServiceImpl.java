package com.credeer.kyc.integration.service.impl;

import com.credeer.kyc.integration.dto.TrnVerificationRequest;
import com.credeer.kyc.integration.dto.TrnVerificationResponse;
import com.credeer.kyc.integration.service.TrnVerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrnVerificationServiceImpl implements TrnVerificationService {
    
    private final RestTemplate restTemplate;
    
    @Value("${integration.taj.base-url:https://api.taj.gov.jm}")
    private String tajBaseUrl;
    
    @Value("${integration.taj.api-key:demo-key}")
    private String tajApiKey;
    
    @Value("${integration.taj.enabled:false}")
    private boolean tajEnabled;
    
    private static final Pattern TRN_PATTERN = Pattern.compile("\\d{9}");
    
    @Override
    public CompletableFuture<TrnVerificationResponse> verifyTrn(TrnVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Verifying TRN: {} for request: {}", request.getTrn(), request.getRequestId());
            
            // Input validation
            if (!isValidTrnFormat(request.getTrn())) {
                return TrnVerificationResponse.builder()
                        .trn(request.getTrn())
                        .isValid(false)
                        .status("INVALID_FORMAT")
                        .verificationId(UUID.randomUUID().toString())
                        .responseTime(LocalDateTime.now())
                        .errorMessage("Invalid TRN format. Must be 9 digits.")
                        .errorCode("TRN_001")
                        .build();
            }
            
            if (tajEnabled) {
                return callTajApi(request);
            } else {
                return simulateTrnVerification(request);
            }
        });
    }
    
    @Override
    public CompletableFuture<Boolean> isTrnActive(String trn) {
        return verifyTrn(TrnVerificationRequest.builder()
                .trn(trn)
                .requestId(UUID.randomUUID().toString())
                .source("STATUS_CHECK")
                .build())
                .thenApply(response -> response.isValid() && "ACTIVE".equals(response.getStatus()));
    }
    
    @Override
    public CompletableFuture<TrnVerificationResponse> getTrnHolderDetails(String trn) {
        return verifyTrn(TrnVerificationRequest.builder()
                .trn(trn)
                .requestId(UUID.randomUUID().toString())
                .source("DETAILS_LOOKUP")
                .build());
    }
    
    private TrnVerificationResponse callTajApi(TrnVerificationRequest request) {
        try {
            log.info("Calling TAJ API for TRN verification: {}", request.getTrn());
            
            // In a real implementation, this would make an HTTP call to TAJ API
            // Example URL: https://api.taj.gov.jm/v1/trn/verify
            
            String url = tajBaseUrl + "/v1/trn/verify";
            
            // For now, simulate the API call
            Thread.sleep(1000); // Simulate network delay
            
            return simulateTrnVerification(request);
            
        } catch (Exception e) {
            log.error("Error calling TAJ API for TRN: {}", request.getTrn(), e);
            return TrnVerificationResponse.builder()
                    .trn(request.getTrn())
                    .isValid(false)
                    .verificationId(UUID.randomUUID().toString())
                    .responseTime(LocalDateTime.now())
                    .errorMessage("Service temporarily unavailable")
                    .errorCode("TAJ_503")
                    .build();
        }
    }
    
    private TrnVerificationResponse simulateTrnVerification(TrnVerificationRequest request) {
        log.info("Simulating TRN verification for: {}", request.getTrn());
        
        // Simulate different responses based on TRN patterns for demo
        String trn = request.getTrn();
        boolean isValid = true;
        String status = "ACTIVE";
        String registeredName = null;
        String errorMessage = null;
        String errorCode = null;
        
        // Demo logic: specific TRNs return different results
        switch (trn) {
            case "000000000":
                isValid = false;
                status = "NOT_FOUND";
                errorMessage = "TRN not found in database";
                errorCode = "TRN_404";
                break;
            case "111111111":
                isValid = false;
                status = "INACTIVE";
                errorMessage = "TRN is inactive";
                errorCode = "TRN_002";
                break;
            case "999999999":
                isValid = false;
                status = "SUSPENDED";
                errorMessage = "TRN is suspended";
                errorCode = "TRN_003";
                break;
            default:
                if (request.getFirstName() != null && request.getLastName() != null) {
                    registeredName = request.getFirstName() + " " + request.getLastName();
                }
                break;
        }
        
        return TrnVerificationResponse.builder()
                .trn(trn)
                .isValid(isValid)
                .status(status)
                .registeredName(registeredName)
                .registrationDate(isValid ? "2020-01-15" : null)
                .taxOffice(isValid ? "Kingston Tax Office" : null)
                .verificationId(UUID.randomUUID().toString())
                .responseTime(LocalDateTime.now())
                .errorMessage(errorMessage)
                .errorCode(errorCode)
                .build();
    }
    
    private boolean isValidTrnFormat(String trn) {
        return trn != null && TRN_PATTERN.matcher(trn).matches();
    }
}