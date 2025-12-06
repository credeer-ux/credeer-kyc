package com.credeer.kyc.integration.service.impl;

import com.credeer.kyc.config.JamaicaKycConstants;
import com.credeer.kyc.integration.dto.AddressVerificationRequest;
import com.credeer.kyc.integration.dto.AddressVerificationResponse;
import com.credeer.kyc.integration.service.AddressVerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class AddressVerificationServiceImpl implements AddressVerificationService {
    
    private final RestTemplate restTemplate;
    
    @Value("${integration.postal.base-url:https://api.jamaicapost.gov.jm}")
    private String postalBaseUrl;
    
    @Value("${integration.postal.api-key:demo-key}")
    private String postalApiKey;
    
    @Value("${integration.postal.enabled:false}")
    private boolean postalEnabled;
    
    // Simulated coordinates for Jamaica parishes
    private static final Map<String, double[]> PARISH_COORDINATES = new HashMap<>();
    
    static {
        PARISH_COORDINATES.put("Kingston", new double[]{17.9970, -76.7936});
        PARISH_COORDINATES.put("St. Andrew", new double[]{18.0179, -76.8099});
        PARISH_COORDINATES.put("St. Catherine", new double[]{17.9897, -76.9792});
        PARISH_COORDINATES.put("Clarendon", new double[]{17.8746, -77.2437});
        PARISH_COORDINATES.put("Manchester", new double[]{18.0459, -77.4949});
        PARISH_COORDINATES.put("St. Elizabeth", new double[]{17.9037, -77.7519});
        PARISH_COORDINATES.put("Westmoreland", new double[]{18.2571, -78.1437});
        PARISH_COORDINATES.put("Hanover", new double[]{18.4070, -78.1336});
        PARISH_COORDINATES.put("St. James", new double[]{18.4762, -77.9225});
        PARISH_COORDINATES.put("Trelawny", new double[]{18.4896, -77.6058});
        PARISH_COORDINATES.put("St. Ann", new double[]{18.4382, -77.1956});
        PARISH_COORDINATES.put("St. Mary", new double[]{18.3460, -76.8784});
        PARISH_COORDINATES.put("Portland", new double[]{18.1747, -76.4591});
        PARISH_COORDINATES.put("St. Thomas", new double[]{17.9520, -76.3581});
    }
    
    @Override
    public CompletableFuture<AddressVerificationResponse> verifyAddress(AddressVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Verifying address: {} in parish: {} for request: {}", 
                    request.getStreet(), request.getParish(), request.getRequestId());
            
            if (postalEnabled) {
                return callPostalApi(request);
            } else {
                return simulateAddressVerification(request);
            }
        });
    }
    
    @Override
    public CompletableFuture<String> standardizeAddress(String street, String parish) {
        return CompletableFuture.supplyAsync(() -> {
            if (street == null || parish == null) {
                return street;
            }
            
            // Simple standardization logic
            String standardized = street.trim().toUpperCase();
            
            // Replace common abbreviations
            standardized = standardized
                    .replace(" ST ", " STREET ")
                    .replace(" RD ", " ROAD ")
                    .replace(" AVE ", " AVENUE ")
                    .replace(" BLVD ", " BOULEVARD ")
                    .replace(" DR ", " DRIVE ");
            
            return standardized + ", " + parish.toUpperCase() + ", JAMAICA";
        });
    }
    
    @Override
    public CompletableFuture<AddressVerificationResponse> getAddressCoordinates(AddressVerificationRequest request) {
        return verifyAddress(request);
    }
    
    private AddressVerificationResponse callPostalApi(AddressVerificationRequest request) {
        try {
            log.info("Calling Postal API for address verification: {}", request.getStreet());
            
            // In a real implementation, this would make an HTTP call to Jamaica Post API
            // Example URL: https://api.jamaicapost.gov.jm/v1/address/verify
            
            String url = postalBaseUrl + "/v1/address/verify";
            
            // For now, simulate the API call
            Thread.sleep(800); // Simulate network delay
            
            return simulateAddressVerification(request);
            
        } catch (Exception e) {
            log.error("Error calling Postal API for address: {}", request.getStreet(), e);
            return AddressVerificationResponse.builder()
                    .isValid(false)
                    .responseTime(LocalDateTime.now())
                    .errorMessage("Address verification service temporarily unavailable")
                    .build();
        }
    }
    
    private AddressVerificationResponse simulateAddressVerification(AddressVerificationRequest request) {
        log.info("Simulating address verification for: {} in {}", request.getStreet(), request.getParish());
        
        // Validate parish
        if (!JamaicaKycConstants.isValidParish(request.getParish())) {
            return AddressVerificationResponse.builder()
                    .isValid(false)
                    .responseTime(LocalDateTime.now())
                    .errorMessage("Invalid parish: " + request.getParish())
                    .build();
        }
        
        // Get coordinates for parish
        double[] coordinates = PARISH_COORDINATES.get(request.getParish());
        double latitude = coordinates[0];
        double longitude = coordinates[1];
        
        // Add some randomness to simulate actual address coordinates within parish
        latitude += (Math.random() - 0.5) * 0.1; // +/- 0.05 degrees
        longitude += (Math.random() - 0.5) * 0.1;
        
        // Generate standardized address
        String standardizedAddress = standardizeAddress(request.getStreet(), request.getParish()).join();
        
        // Determine verification score based on address patterns
        String verificationScore = determineVerificationScore(request.getStreet());
        
        // Generate postal code (simulated)
        String postalCode = generatePostalCode(request.getParish());
        
        return AddressVerificationResponse.builder()
                .isValid(true)
                .standardizedAddress(standardizedAddress)
                .parish(request.getParish())
                .postalCode(postalCode)
                .latitude(latitude)
                .longitude(longitude)
                .verificationScore(verificationScore)
                .responseTime(LocalDateTime.now())
                .build();
    }
    
    private String determineVerificationScore(String street) {
        if (street == null || street.trim().isEmpty()) {
            return "LOW";
        }
        
        String upperStreet = street.toUpperCase();
        
        // Higher score for well-known streets/areas
        if (upperStreet.contains("HOPE ROAD") || upperStreet.contains("HALF WAY TREE") || 
            upperStreet.contains("NEW KINGSTON") || upperStreet.contains("SPANISH TOWN")) {
            return "HIGH";
        }
        
        // Medium score for streets with numbers and proper format
        if (upperStreet.matches(".*\\d+.*") && (upperStreet.contains("STREET") || 
            upperStreet.contains("ROAD") || upperStreet.contains("AVENUE"))) {
            return "MEDIUM";
        }
        
        return "LOW";
    }
    
    private String generatePostalCode(String parish) {
        // Jamaica uses parish-based postal codes
        Map<String, String> parishCodes = new HashMap<>();
        parishCodes.put("Kingston", "JMKIN");
        parishCodes.put("St. Andrew", "JMSAN");
        parishCodes.put("St. Catherine", "JMSCA");
        parishCodes.put("Clarendon", "JMCLA");
        parishCodes.put("Manchester", "JMMAN");
        parishCodes.put("St. Elizabeth", "JMSEL");
        parishCodes.put("Westmoreland", "JMWES");
        parishCodes.put("Hanover", "JMHAN");
        parishCodes.put("St. James", "JMSJA");
        parishCodes.put("Trelawny", "JMTRE");
        parishCodes.put("St. Ann", "JMSAN");
        parishCodes.put("St. Mary", "JMSMA");
        parishCodes.put("Portland", "JMPOR");
        parishCodes.put("St. Thomas", "JMSTF");
        
        String baseCode = parishCodes.getOrDefault(parish, "JMUNK");
        int randomSuffix = (int) (Math.random() * 900) + 100; // 100-999
        
        return baseCode + randomSuffix;
    }
}