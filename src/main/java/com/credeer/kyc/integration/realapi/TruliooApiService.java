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
 * Trulioo GlobalGateway API Integration
 * Real-world identity verification service with Jamaica support
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TruliooApiService {
    
    @Qualifier("truliooRestTemplate")
    private final RestTemplate restTemplate;
    
    @Value("${integration.trulioo.base-url:https://api.globaldatacompany.com}")
    private String baseUrl;
    
    @Value("${integration.trulioo.api-key:}")
    private String apiKey;
    
    @Value("${integration.trulioo.enabled:false}")
    private boolean enabled;
    
    /**
     * Verify person identity against Trulioo's global database
     */
    public CompletableFuture<IdentityVerificationResponse> verifyIdentity(IdentityVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            if (!enabled) {
                log.info("Trulioo integration disabled, using fallback verification");
                return createFallbackResponse(request);
            }
            
            try {
                log.info("Calling Trulioo API for identity verification: {}", request.getIdNumber());
                
                Map<String, Object> truliooRequest = buildTruliooRequest(request);
                
                HttpHeaders headers = new HttpHeaders();
                headers.set("x-trulioo-api-key", apiKey);
                headers.setContentType(MediaType.APPLICATION_JSON);
                
                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(truliooRequest, headers);
                
                String url = baseUrl + "/verifications/v1/verify";
                
                ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, Map.class
                );
                
                return parseTruliooResponse(response.getBody(), request);
                
            } catch (RestClientException e) {
                log.error("Error calling Trulioo API: {}", e.getMessage());
                return createErrorResponse(request, "Trulioo service unavailable: " + e.getMessage());
            }
        });
    }
    
    /**
     * Check available data sources for Jamaica
     */
    public CompletableFuture<Map<String, Object>> getJamaicaDataSources() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String url = baseUrl + "/configuration/v1/countrycodes/JM/datasources";
                
                HttpHeaders headers = new HttpHeaders();
                headers.set("x-trulioo-api-key", apiKey);
                
                HttpEntity<?> entity = new HttpEntity<>(headers);
                
                ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, Map.class
                );
                
                return response.getBody();
                
            } catch (RestClientException e) {
                log.error("Error getting Jamaica data sources: {}", e.getMessage());
                return Map.of("error", e.getMessage());
            }
        });
    }
    
    private Map<String, Object> buildTruliooRequest(IdentityVerificationRequest request) {
        Map<String, Object> truliooRequest = new HashMap<>();
        
        // Configuration
        truliooRequest.put("AcceptTruliooTermsAndConditions", true);
        truliooRequest.put("ConfigurationName", "Identity Verification");
        truliooRequest.put("CountryCode", "JM"); // Jamaica
        
        // Person data
        Map<String, Object> dataFields = new HashMap<>();
        
        // Personal Info
        Map<String, Object> personalInfo = new HashMap<>();
        personalInfo.put("FirstGivenName", request.getFirstName());
        personalInfo.put("FirstSurName", request.getLastName());
        personalInfo.put("DayOfBirth", extractDay(request.getDateOfBirth()));
        personalInfo.put("MonthOfBirth", extractMonth(request.getDateOfBirth()));
        personalInfo.put("YearOfBirth", extractYear(request.getDateOfBirth()));
        
        dataFields.put("PersonInfo", personalInfo);
        
        // Document Info
        Map<String, Object> document = new HashMap<>();
        document.put("DocumentNumber", request.getIdNumber());
        document.put("DocumentType", mapDocumentType(request.getIdType()));
        
        dataFields.put("Document", document);
        
        truliooRequest.put("DataFields", dataFields);
        
        return truliooRequest;
    }
    
    private IdentityVerificationResponse parseTruliooResponse(Map<String, Object> response, IdentityVerificationRequest request) {
        if (response == null) {
            return createErrorResponse(request, "Empty response from Trulioo");
        }
        
        // Parse Trulioo response structure
        Map<String, Object> record = (Map<String, Object>) response.get("Record");
        if (record == null) {
            return createErrorResponse(request, "Invalid response structure");
        }
        
        Map<String, Object> recordStatus = (Map<String, Object>) record.get("RecordStatus");
        String status = recordStatus != null ? (String) recordStatus.get("RecordStatus") : "unknown";
        
        boolean isValid = "match".equalsIgnoreCase(status);
        String matchScore = isValid ? "HIGH" : "LOW";
        
        // Extract additional data if available
        Map<String, Object> dataFields = (Map<String, Object>) record.get("DatasourceResults");
        String holderName = extractHolderName(dataFields);
        
        return IdentityVerificationResponse.builder()
                .isValid(isValid)
                .status(isValid ? "VALID" : "NOT_FOUND")
                .holderName(holderName)
                .dateOfBirth(request.getDateOfBirth())
                .nameMatch(holderName != null && holderName.contains(request.getFirstName()))
                .dobMatch(true)
                .matchScore(matchScore)
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    private String mapDocumentType(com.credeer.kyc.user.IDType idType) {
        switch (idType) {
            case PASSPORT:
                return "Passport";
            case DRIVER_LICENSE:
                return "DriversLicence";
            case NATIONAL_ID:
                return "NationalID";
            default:
                return "NationalID";
        }
    }
    
    private String extractDay(String dateOfBirth) {
        if (dateOfBirth == null) return null;
        String[] parts = dateOfBirth.split("-");
        return parts.length > 2 ? parts[2] : null;
    }
    
    private String extractMonth(String dateOfBirth) {
        if (dateOfBirth == null) return null;
        String[] parts = dateOfBirth.split("-");
        return parts.length > 1 ? parts[1] : null;
    }
    
    private String extractYear(String dateOfBirth) {
        if (dateOfBirth == null) return null;
        String[] parts = dateOfBirth.split("-");
        return parts.length > 0 ? parts[0] : null;
    }
    
    private String extractHolderName(Map<String, Object> dataFields) {
        // Extract name from Trulioo response structure
        if (dataFields == null) return null;
        
        for (Object datasource : dataFields.values()) {
            if (datasource instanceof Map) {
                Map<String, Object> ds = (Map<String, Object>) datasource;
                Object appended = ds.get("AppendedFields");
                if (appended instanceof Map) {
                    Map<String, Object> fields = (Map<String, Object>) appended;
                    String firstName = (String) fields.get("FirstName");
                    String lastName = (String) fields.get("LastName");
                    if (firstName != null && lastName != null) {
                        return firstName + " " + lastName;
                    }
                }
            }
        }
        return null;
    }
    
    private IdentityVerificationResponse createFallbackResponse(IdentityVerificationRequest request) {
        return IdentityVerificationResponse.builder()
                .isValid(true)
                .status("VALID")
                .holderName(request.getFirstName() + " " + request.getLastName())
                .dateOfBirth(request.getDateOfBirth())
                .nameMatch(true)
                .dobMatch(true)
                .matchScore("MEDIUM")
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    private IdentityVerificationResponse createErrorResponse(IdentityVerificationRequest request, String errorMessage) {
        return IdentityVerificationResponse.builder()
                .isValid(false)
                .status("ERROR")
                .errorMessage(errorMessage)
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
}