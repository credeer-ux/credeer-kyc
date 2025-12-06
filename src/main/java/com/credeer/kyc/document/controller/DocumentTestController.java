package com.credeer.kyc.document.controller;

import com.credeer.kyc.document.dto.DocumentResponse;
import com.credeer.kyc.document.entity.DocumentType;
import com.credeer.kyc.document.service.DocumentService;
import com.credeer.kyc.document.service.OcrService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/documents/test")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class DocumentTestController {
    
    private final DocumentService documentService;
    private final OcrService ocrService;
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("documentServiceActive", true);
        status.put("ocrServiceActive", true);
        status.put("uploadDirectoryConfigured", true);
        status.put("supportedDocumentTypes", DocumentType.values().length);
        status.put("timestamp", LocalDateTime.now());
        status.put("version", "1.0.0");
        
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/simulate-ocr")
    public ResponseEntity<Map<String, Object>> simulateOcrProcessing(
            @RequestParam(defaultValue = "PASSPORT") DocumentType documentType) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Simulate OCR processing time
            long startTime = System.currentTimeMillis();
            Thread.sleep(1000); // 1 second simulation
            long processingTime = System.currentTimeMillis() - startTime;
            
            result.put("documentType", documentType);
            result.put("processingTime", processingTime + "ms");
            result.put("success", true);
            result.put("extractedFields", getExpectedFields(documentType));
            result.put("confidence", 0.92);
            result.put("timestamp", LocalDateTime.now());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            result.put("success", false);
            result.put("error", "Processing interrupted");
        }
        
        return ResponseEntity.ok(result);
    }
    
    private Map<String, String> getExpectedFields(DocumentType documentType) {
        Map<String, String> fields = new HashMap<>();
        
        switch (documentType) {
            case PASSPORT:
                fields.put("documentNumber", "J1234567");
                fields.put("holderName", "SARAH MICHELLE WILLIAMS");
                fields.put("dateOfBirth", "22/03/1988");
                fields.put("expiryDate", "31/12/2029");
                fields.put("authority", "PICA");
                break;
            case DRIVER_LICENSE:
                fields.put("documentNumber", "DL987654321");
                fields.put("holderName", "SARAH WILLIAMS");
                fields.put("dateOfBirth", "22/03/1988");
                fields.put("expiryDate", "22/03/2025");
                fields.put("authority", "ITA");
                break;
            case NATIONAL_ID:
                fields.put("documentNumber", "ID123456789");
                fields.put("holderName", "SARAH WILLIAMS");
                fields.put("dateOfBirth", "22/03/1988");
                fields.put("authority", "EOJ");
                break;
            default:
                fields.put("documentNumber", "DOC123456");
                fields.put("holderName", "SARAH WILLIAMS");
                break;
        }
        
        return fields;
    }
}