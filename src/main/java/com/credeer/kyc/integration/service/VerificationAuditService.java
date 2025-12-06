package com.credeer.kyc.integration.service;

import com.credeer.kyc.integration.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationAuditService {
    
    private final ConcurrentMap<String, VerificationAuditLog> auditLogs = new ConcurrentHashMap<>();
    
    public void logVerificationRequest(String requestId, String verificationType, Object request) {
        VerificationAuditLog auditLog = VerificationAuditLog.builder()
                .requestId(requestId)
                .verificationType(verificationType)
                .requestData(request.toString())
                .requestTime(LocalDateTime.now())
                .build();
        
        auditLogs.put(requestId, auditLog);
        log.info("Logged verification request: {} for type: {}", requestId, verificationType);
    }
    
    public void logVerificationResponse(String requestId, Object response, boolean success) {
        VerificationAuditLog auditLog = auditLogs.get(requestId);
        if (auditLog != null) {
            auditLog.setResponseData(response.toString());
            auditLog.setResponseTime(LocalDateTime.now());
            auditLog.setSuccess(success);
            auditLog.setDurationMs(calculateDuration(auditLog.getRequestTime()));
            
            log.info("Logged verification response: {} with success: {} in {}ms", 
                    requestId, success, auditLog.getDurationMs());
        }
    }
    
    public VerificationAuditLog getAuditLog(String requestId) {
        return auditLogs.get(requestId);
    }
    
    private long calculateDuration(LocalDateTime requestTime) {
        return java.time.Duration.between(requestTime, LocalDateTime.now()).toMillis();
    }
    
    @lombok.Data
    @lombok.Builder
    public static class VerificationAuditLog {
        private String requestId;
        private String verificationType;
        private String requestData;
        private String responseData;
        private LocalDateTime requestTime;
        private LocalDateTime responseTime;
        private long durationMs;
        private boolean success;
    }
}