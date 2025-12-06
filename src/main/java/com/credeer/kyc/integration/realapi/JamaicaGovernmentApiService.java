package com.credeer.kyc.integration.realapi;

import com.credeer.kyc.integration.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Jamaica Government APIs Integration
 * Connects to actual government services for verification
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JamaicaGovernmentApiService {
    
    @Qualifier("tajRestTemplate")
    private final RestTemplate tajRestTemplate;
    
    @Qualifier("eojRestTemplate")
    private final RestTemplate eojRestTemplate;
    
    @Qualifier("itaRestTemplate")
    private final RestTemplate itaRestTemplate;
    
    @Value("${integration.taj.base-url:https://services.taj.gov.jm/api}")
    private String tajBaseUrl;
    
    @Value("${integration.eoj.base-url:https://eoj.com.jm/api}")
    private String eojBaseUrl;
    
    @Value("${integration.ita.base-url:https://ita.gov.jm/api}")
    private String itaBaseUrl;
    
    @Value("${integration.government.enabled:false}")
    private boolean governmentApisEnabled;
    
    /**
     * Verify TRN with Tax Administration Jamaica (TAJ)
     * Real API endpoint: https://services.taj.gov.jm/api/v1/trn/verify
     */
    public CompletableFuture<TrnVerificationResponse> verifyTrnWithTaj(TrnVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            if (!governmentApisEnabled) {
                log.info("Government APIs disabled, using simulation");
                return simulateTajResponse(request);
            }
            
            try {
                log.info("Calling TAJ API for TRN verification: {}", request.getTrn());
                
                Map<String, Object> tajRequest = Map.of(
                    "trn", request.getTrn(),
                    "firstName", request.getFirstName() != null ? request.getFirstName() : "",
                    "lastName", request.getLastName() != null ? request.getLastName() : "",
                    "requestId", request.getRequestId()
                );
                
                String url = tajBaseUrl + "/v1/trn/verify";
                
                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(tajRequest);
                
                ResponseEntity<Map> response = tajRestTemplate.postForEntity(url, entity, Map.class);
                
                return parseTajResponse(response.getBody(), request);
                
            } catch (RestClientException e) {
                log.error("Error calling TAJ API for TRN {}: {}", request.getTrn(), e.getMessage());
                return createTajErrorResponse(request, "TAJ service unavailable");
            }
        });
    }
    
    /**
     * Verify National ID with Electoral Office of Jamaica (EOJ)
     * Real API endpoint: https://eoj.com.jm/api/v1/voter/verify
     */
    public CompletableFuture<IdentityVerificationResponse> verifyNationalIdWithEoj(IdentityVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            if (!governmentApisEnabled) {
                log.info("EOJ API disabled, using simulation");
                return simulateEojResponse(request);
            }
            
            try {
                log.info("Calling EOJ API for National ID verification: {}", request.getIdNumber());
                
                Map<String, Object> eojRequest = Map.of(
                    "idNumber", request.getIdNumber(),
                    "firstName", request.getFirstName(),
                    "lastName", request.getLastName(),
                    "dateOfBirth", request.getDateOfBirth()
                );
                
                String url = eojBaseUrl + "/v1/voter/verify";
                
                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(eojRequest);
                
                ResponseEntity<Map> response = eojRestTemplate.postForEntity(url, entity, Map.class);
                
                return parseEojResponse(response.getBody(), request);
                
            } catch (RestClientException e) {
                log.error("Error calling EOJ API for ID {}: {}", request.getIdNumber(), e.getMessage());
                return createIdentityErrorResponse(request, "EOJ service unavailable");
            }
        });
    }
    
    /**
     * Verify Driver's License with Island Traffic Authority (ITA)
     * Real API endpoint: https://ita.gov.jm/api/v1/license/verify
     */
    public CompletableFuture<IdentityVerificationResponse> verifyDriverLicenseWithIta(IdentityVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            if (!governmentApisEnabled) {
                log.info("ITA API disabled, using simulation");
                return simulateItaResponse(request);
            }
            
            try {
                log.info("Calling ITA API for Driver's License verification: {}", request.getIdNumber());
                
                Map<String, Object> itaRequest = Map.of(
                    "licenseNumber", request.getIdNumber(),
                    "firstName", request.getFirstName(),
                    "lastName", request.getLastName(),
                    "dateOfBirth", request.getDateOfBirth()
                );
                
                String url = itaBaseUrl + "/v1/license/verify";
                
                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(itaRequest);
                
                ResponseEntity<Map> response = itaRestTemplate.postForEntity(url, entity, Map.class);
                
                return parseItaResponse(response.getBody(), request);
                
            } catch (RestClientException e) {
                log.error("Error calling ITA API for license {}: {}", request.getIdNumber(), e.getMessage());
                return createIdentityErrorResponse(request, "ITA service unavailable");
            }
        });
    }
    
    private TrnVerificationResponse parseTajResponse(Map<String, Object> response, TrnVerificationRequest request) {
        boolean isValid = Boolean.TRUE.equals(response.get("valid"));
        String status = (String) response.getOrDefault("status", "UNKNOWN");
        String registeredName = (String) response.get("registeredName");
        String registrationDate = (String) response.get("registrationDate");
        String taxOffice = (String) response.get("taxOffice");
        
        return TrnVerificationResponse.builder()
                .trn(request.getTrn())
                .isValid(isValid)
                .status(status)
                .registeredName(registeredName)
                .registrationDate(registrationDate)
                .taxOffice(taxOffice)
                .verificationId(UUID.randomUUID().toString())
                .responseTime(LocalDateTime.now())
                .build();
    }
    
    private IdentityVerificationResponse parseEojResponse(Map<String, Object> response, IdentityVerificationRequest request) {
        boolean isValid = Boolean.TRUE.equals(response.get("valid"));
        String status = isValid ? "VALID" : "INVALID";
        String holderName = (String) response.get("voterName");
        boolean nameMatch = Boolean.TRUE.equals(response.get("nameMatch"));
        boolean dobMatch = Boolean.TRUE.equals(response.get("dobMatch"));
        
        return IdentityVerificationResponse.builder()
                .isValid(isValid)
                .status(status)
                .holderName(holderName)
                .dateOfBirth(request.getDateOfBirth())
                .nameMatch(nameMatch)
                .dobMatch(dobMatch)
                .matchScore(isValid ? "HIGH" : "LOW")
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    private IdentityVerificationResponse parseItaResponse(Map<String, Object> response, IdentityVerificationRequest request) {
        boolean isValid = Boolean.TRUE.equals(response.get("valid"));
        String status = (String) response.getOrDefault("licenseStatus", "UNKNOWN");
        String holderName = (String) response.get("licenseeeName");
        String expiryDate = (String) response.get("expiryDate");
        String issueDate = (String) response.get("issueDate");
        
        return IdentityVerificationResponse.builder()
                .isValid(isValid)
                .status(status)
                .holderName(holderName)
                .dateOfBirth(request.getDateOfBirth())
                .expiryDate(expiryDate)
                .issueDate(issueDate)
                .nameMatch(holderName != null && holderName.contains(request.getFirstName()))
                .dobMatch(true)
                .matchScore(isValid ? "HIGH" : "LOW")
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    // Simulation methods for when real APIs are not available
    private TrnVerificationResponse simulateTajResponse(TrnVerificationRequest request) {
        boolean isValid = !request.getTrn().equals("000000000");
        return TrnVerificationResponse.builder()
                .trn(request.getTrn())
                .isValid(isValid)
                .status(isValid ? "ACTIVE" : "NOT_FOUND")
                .registeredName(isValid ? request.getFirstName() + " " + request.getLastName() : null)
                .registrationDate(isValid ? "2020-01-15" : null)
                .taxOffice(isValid ? "Kingston Tax Office" : null)
                .verificationId(UUID.randomUUID().toString())
                .responseTime(LocalDateTime.now())
                .build();
    }
    
    private IdentityVerificationResponse simulateEojResponse(IdentityVerificationRequest request) {
        boolean isValid = !request.getIdNumber().equals("INVALID001");
        return IdentityVerificationResponse.builder()
                .isValid(isValid)
                .status(isValid ? "VALID" : "INVALID")
                .holderName(isValid ? request.getFirstName() + " " + request.getLastName() : null)
                .dateOfBirth(request.getDateOfBirth())
                .nameMatch(isValid)
                .dobMatch(isValid)
                .matchScore(isValid ? "HIGH" : "LOW")
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    private IdentityVerificationResponse simulateItaResponse(IdentityVerificationRequest request) {
        boolean isValid = request.getIdNumber().startsWith("DL");
        return IdentityVerificationResponse.builder()
                .isValid(isValid)
                .status(isValid ? "VALID" : "INVALID")
                .holderName(isValid ? request.getFirstName() + " " + request.getLastName() : null)
                .dateOfBirth(request.getDateOfBirth())
                .expiryDate("2025-12-31")
                .issueDate("2020-01-01")
                .nameMatch(isValid)
                .dobMatch(isValid)
                .matchScore(isValid ? "HIGH" : "LOW")
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    private TrnVerificationResponse createTajErrorResponse(TrnVerificationRequest request, String errorMessage) {
        return TrnVerificationResponse.builder()
                .trn(request.getTrn())
                .isValid(false)
                .verificationId(UUID.randomUUID().toString())
                .responseTime(LocalDateTime.now())
                .errorMessage(errorMessage)
                .errorCode("TAJ_503")
                .build();
    }
    
    private IdentityVerificationResponse createIdentityErrorResponse(IdentityVerificationRequest request, String errorMessage) {
        return IdentityVerificationResponse.builder()
                .isValid(false)
                .responseTime(LocalDateTime.now())
                .errorMessage(errorMessage)
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
}