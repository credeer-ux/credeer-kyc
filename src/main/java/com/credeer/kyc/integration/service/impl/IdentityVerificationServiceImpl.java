package com.credeer.kyc.integration.service.impl;

import com.credeer.kyc.integration.dto.IdentityVerificationRequest;
import com.credeer.kyc.integration.dto.IdentityVerificationResponse;
import com.credeer.kyc.integration.service.IdentityVerificationService;
import com.credeer.kyc.user.IDType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdentityVerificationServiceImpl implements IdentityVerificationService {
    
    private final RestTemplate restTemplate;
    
    @Value("${integration.immigration.base-url:https://api.immigration.gov.jm}")
    private String immigrationBaseUrl;
    
    @Value("${integration.ita.base-url:https://api.ita.gov.jm}")
    private String itaBaseUrl;
    
    @Value("${integration.eoj.base-url:https://api.eoj.com.jm}")
    private String eojBaseUrl;
    
    @Value("${integration.identity.enabled:false}")
    private boolean identityVerificationEnabled;
    
    @Override
    public CompletableFuture<IdentityVerificationResponse> verifyIdentity(IdentityVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Verifying identity document: {} type: {} for request: {}", 
                    request.getIdNumber(), request.getIdType(), request.getRequestId());
            
            switch (request.getIdType()) {
                case PASSPORT:
                    return verifyPassport(request).join();
                case DRIVER_LICENSE:
                    return verifyDriverLicense(request).join();
                case NATIONAL_ID:
                    return verifyNationalId(request).join();
                default:
                    return IdentityVerificationResponse.builder()
                            .isValid(false)
                            .status("UNSUPPORTED_ID_TYPE")
                            .responseTime(LocalDateTime.now())
                            .errorMessage("Unsupported ID type: " + request.getIdType())
                            .verificationId(UUID.randomUUID().toString())
                            .build();
            }
        });
    }
    
    @Override
    public CompletableFuture<IdentityVerificationResponse> verifyPassport(IdentityVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Verifying passport: {}", request.getIdNumber());
            
            if (identityVerificationEnabled) {
                return callImmigrationApi(request);
            } else {
                return simulatePassportVerification(request);
            }
        });
    }
    
    @Override
    public CompletableFuture<IdentityVerificationResponse> verifyDriverLicense(IdentityVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Verifying driver's license: {}", request.getIdNumber());
            
            if (identityVerificationEnabled) {
                return callItaApi(request);
            } else {
                return simulateDriverLicenseVerification(request);
            }
        });
    }
    
    @Override
    public CompletableFuture<IdentityVerificationResponse> verifyNationalId(IdentityVerificationRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Verifying national ID: {}", request.getIdNumber());
            
            if (identityVerificationEnabled) {
                return callEojApi(request);
            } else {
                return simulateNationalIdVerification(request);
            }
        });
    }
    
    @Override
    public boolean isExpired(String expiryDate) {
        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            return false; // No expiry date means no expiration
        }
        
        try {
            // Try multiple date formats
            LocalDate expiry;
            if (expiryDate.contains("T")) {
                expiry = LocalDate.parse(expiryDate.substring(0, 10));
            } else {
                expiry = LocalDate.parse(expiryDate);
            }
            return expiry.isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            log.warn("Could not parse expiry date: {}", expiryDate);
            return false; // If we can't parse, assume not expired
        }
    }
    
    private IdentityVerificationResponse callImmigrationApi(IdentityVerificationRequest request) {
        try {
            log.info("Calling Immigration API for passport verification: {}", request.getIdNumber());
            
            // In a real implementation, this would make an HTTP call to Immigration API
            String url = immigrationBaseUrl + "/v1/passport/verify";
            
            Thread.sleep(1200); // Simulate network delay
            return simulatePassportVerification(request);
            
        } catch (Exception e) {
            log.error("Error calling Immigration API for passport: {}", request.getIdNumber(), e);
            return createErrorResponse("Immigration service temporarily unavailable", "IMG_503");
        }
    }
    
    private IdentityVerificationResponse callItaApi(IdentityVerificationRequest request) {
        try {
            log.info("Calling ITA API for driver's license verification: {}", request.getIdNumber());
            
            // In a real implementation, this would make an HTTP call to ITA API
            String url = itaBaseUrl + "/v1/license/verify";
            
            Thread.sleep(1000); // Simulate network delay
            return simulateDriverLicenseVerification(request);
            
        } catch (Exception e) {
            log.error("Error calling ITA API for license: {}", request.getIdNumber(), e);
            return createErrorResponse("ITA service temporarily unavailable", "ITA_503");
        }
    }
    
    private IdentityVerificationResponse callEojApi(IdentityVerificationRequest request) {
        try {
            log.info("Calling EOJ API for national ID verification: {}", request.getIdNumber());
            
            // In a real implementation, this would make an HTTP call to EOJ API
            String url = eojBaseUrl + "/v1/voter/verify";
            
            Thread.sleep(900); // Simulate network delay
            return simulateNationalIdVerification(request);
            
        } catch (Exception e) {
            log.error("Error calling EOJ API for national ID: {}", request.getIdNumber(), e);
            return createErrorResponse("EOJ service temporarily unavailable", "EOJ_503");
        }
    }
    
    private IdentityVerificationResponse simulatePassportVerification(IdentityVerificationRequest request) {
        String idNumber = request.getIdNumber();
        String holderName = generateHolderName(request.getFirstName(), request.getLastName());
        
        // Demo logic: specific passport numbers return different results
        boolean isValid = !idNumber.equals("INVALID001");
        String status = isValid ? "VALID" : "INVALID";
        
        if (request.getExpiryDate() != null && isExpired(request.getExpiryDate())) {
            isValid = false;
            status = "EXPIRED";
        }
        
        return IdentityVerificationResponse.builder()
                .isValid(isValid)
                .status(status)
                .holderName(holderName)
                .dateOfBirth(request.getDateOfBirth())
                .expiryDate(request.getExpiryDate())
                .issueDate(generateIssueDate())
                .nameMatch(calculateNameMatch(holderName, request.getFirstName(), request.getLastName()))
                .dobMatch(true) // Simplified for demo
                .matchScore(isValid ? "HIGH" : "LOW")
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    private IdentityVerificationResponse simulateDriverLicenseVerification(IdentityVerificationRequest request) {
        String idNumber = request.getIdNumber();
        String holderName = generateHolderName(request.getFirstName(), request.getLastName());
        
        // Demo logic: licenses starting with "DL" are valid
        boolean isValid = idNumber.startsWith("DL") && idNumber.length() >= 6;
        String status = isValid ? "VALID" : "INVALID";
        
        if (request.getExpiryDate() != null && isExpired(request.getExpiryDate())) {
            isValid = false;
            status = "EXPIRED";
        }
        
        return IdentityVerificationResponse.builder()
                .isValid(isValid)
                .status(status)
                .holderName(holderName)
                .dateOfBirth(request.getDateOfBirth())
                .expiryDate(request.getExpiryDate())
                .issueDate(generateIssueDate())
                .nameMatch(calculateNameMatch(holderName, request.getFirstName(), request.getLastName()))
                .dobMatch(true)
                .matchScore(isValid ? "HIGH" : "LOW")
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    private IdentityVerificationResponse simulateNationalIdVerification(IdentityVerificationRequest request) {
        String idNumber = request.getIdNumber();
        String holderName = generateHolderName(request.getFirstName(), request.getLastName());
        
        // Demo logic: national IDs starting with "ID" are valid
        boolean isValid = idNumber.startsWith("ID") && idNumber.length() >= 8;
        String status = isValid ? "VALID" : "INVALID";
        
        // National IDs typically don't expire, but check anyway
        if (request.getExpiryDate() != null && isExpired(request.getExpiryDate())) {
            isValid = false;
            status = "EXPIRED";
        }
        
        return IdentityVerificationResponse.builder()
                .isValid(isValid)
                .status(status)
                .holderName(holderName)
                .dateOfBirth(request.getDateOfBirth())
                .expiryDate(request.getExpiryDate())
                .issueDate(generateIssueDate())
                .nameMatch(calculateNameMatch(holderName, request.getFirstName(), request.getLastName()))
                .dobMatch(true)
                .matchScore(isValid ? "HIGH" : "LOW")
                .responseTime(LocalDateTime.now())
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
    
    private String generateHolderName(String firstName, String lastName) {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return "JOHN DOE"; // Default for demo
    }
    
    private boolean calculateNameMatch(String holderName, String firstName, String lastName) {
        if (holderName == null || firstName == null || lastName == null) {
            return false;
        }
        String fullName = (firstName + " " + lastName).toUpperCase();
        return holderName.toUpperCase().equals(fullName);
    }
    
    private String generateIssueDate() {
        // Generate a random issue date within the last 10 years
        LocalDate startDate = LocalDate.now().minusYears(10);
        LocalDate endDate = LocalDate.now().minusMonths(1);

        long daysBetween = Period.between(startDate, endDate).getDays();
        LocalDate randomDate = startDate.plusDays((long) (Math.random() * daysBetween));
        
        return randomDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }
    
    private IdentityVerificationResponse createErrorResponse(String errorMessage, String errorCode) {
        return IdentityVerificationResponse.builder()
                .isValid(false)
                .responseTime(LocalDateTime.now())
                .errorMessage(errorMessage)
                .verificationId(UUID.randomUUID().toString())
                .build();
    }
}