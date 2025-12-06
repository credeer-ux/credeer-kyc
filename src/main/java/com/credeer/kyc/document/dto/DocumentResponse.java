package com.credeer.kyc.document.dto;

import com.credeer.kyc.document.entity.DocumentStatus;
import com.credeer.kyc.document.entity.DocumentType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DocumentResponse {
    private Long id;
    private String fileName;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private DocumentType documentType;
    private DocumentStatus status;
    private Long personId;
    private LocalDateTime uploadedAt;
    private LocalDateTime processedAt;
    private String extractedText;
    private Boolean isVerified;
    private String verifiedBy;
    private LocalDateTime verifiedAt;
    private String downloadUrl;
    private OcrResult ocrResult;
    
    @Data
    @Builder
    public static class OcrResult {
        private String fullText;
        private String documentNumber;
        private String holderName;
        private String dateOfBirth;
        private String expiryDate;
        private String issueDate;
        private Double confidence;
        private String processingTime;
    }
}