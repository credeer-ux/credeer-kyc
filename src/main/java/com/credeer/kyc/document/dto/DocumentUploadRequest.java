package com.credeer.kyc.document.dto;

import com.credeer.kyc.document.entity.DocumentType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class DocumentUploadRequest {
    
    @NotNull(message = "Document file is required")
    private MultipartFile file;
    
    @NotNull(message = "Document type is required") 
    private DocumentType documentType;
    
    @NotNull(message = "Person ID is required")
    private Long personId;
    
    private String description;
}