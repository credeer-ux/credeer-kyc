package com.credeer.kyc.document.service;

import com.credeer.kyc.document.dto.DocumentResponse;
import com.credeer.kyc.document.entity.Document;
import com.credeer.kyc.document.entity.DocumentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class OcrService {
    
    @Value("${ocr.engine:TESSERACT}")
    private String ocrEngine;
    
    @Value("${ocr.enabled:false}")
    private boolean ocrEnabled;
    
    private static final Map<DocumentType, Pattern[]> DOCUMENT_PATTERNS = new HashMap<>();
    
    static {
        // Jamaica Passport patterns
        DOCUMENT_PATTERNS.put(DocumentType.PASSPORT, new Pattern[]{
            Pattern.compile("(?i)passport\\s*no[.:]*\\s*([A-Z]\\d{7})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)surname[.:]*\\s*([A-Za-z\\s]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)given\\s*names?[.:]*\\s*([A-Za-z\\s]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)date\\s*of\\s*birth[.:]*\\s*(\\d{2}/\\d{2}/\\d{4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)date\\s*of\\s*expiry[.:]*\\s*(\\d{2}/\\d{2}/\\d{4})", Pattern.CASE_INSENSITIVE)
        });
        
        // Jamaica Driver's License patterns
        DOCUMENT_PATTERNS.put(DocumentType.DRIVER_LICENSE, new Pattern[]{
            Pattern.compile("(?i)licence\\s*no[.:]*\\s*(DL\\d{8,10})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)name[.:]*\\s*([A-Za-z\\s]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)dob[.:]*\\s*(\\d{2}/\\d{2}/\\d{4})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)expiry[.:]*\\s*(\\d{2}/\\d{2}/\\d{4})", Pattern.CASE_INSENSITIVE)
        });
        
        // National ID patterns
        DOCUMENT_PATTERNS.put(DocumentType.NATIONAL_ID, new Pattern[]{
            Pattern.compile("(?i)id\\s*no[.:]*\\s*([A-Z0-9]{8,12})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)name[.:]*\\s*([A-Za-z\\s]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)dob[.:]*\\s*(\\d{2}/\\d{2}/\\d{4})", Pattern.CASE_INSENSITIVE)
        });
        
        // TRN Certificate patterns
        DOCUMENT_PATTERNS.put(DocumentType.TAX_COMPLIANCE_CERTIFICATE, new Pattern[]{
            Pattern.compile("(?i)trn[.:]*\\s*(\\d{9})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?i)taxpayer[.:]*\\s*([A-Za-z\\s]+)", Pattern.CASE_INSENSITIVE)
        });
    }
    
    public CompletableFuture<DocumentResponse.OcrResult> processDocument(Document document) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Starting OCR processing for document ID: {} of type: {}", 
                    document.getId(), document.getDocumentType());
            
            LocalDateTime startTime = LocalDateTime.now();
            
            try {
                if (ocrEnabled) {
                    return performRealOcr(document, startTime);
                } else {
                    return performSimulatedOcr(document, startTime);
                }
            } catch (Exception e) {
                log.error("Error during OCR processing for document {}: {}", document.getId(), e.getMessage());
                return DocumentResponse.OcrResult.builder()
                        .fullText("OCR processing failed")
                        .confidence(0.0)
                        .processingTime(calculateProcessingTime(startTime))
                        .build();
            }
        });
    }
    
    private DocumentResponse.OcrResult performRealOcr(Document document, LocalDateTime startTime) {
        log.info("Performing real OCR with engine: {} for document: {}", ocrEngine, document.getId());
        
        // In a real implementation, this would use Tesseract, AWS Textract, or Google Vision
        // Example with Tesseract:
        // ITesseract instance = new Tesseract();
        // instance.setDatapath("/usr/share/tesseract-ocr/tessdata");
        // String result = instance.doOCR(new File(document.getFilePath()));
        
        // For now, simulate the real OCR process
        return performSimulatedOcr(document, startTime);
    }
    
    private DocumentResponse.OcrResult performSimulatedOcr(Document document, LocalDateTime startTime) {
        log.info("Performing simulated OCR for document: {}", document.getId());
        
        // Simulate processing time based on document type
        try {
            Thread.sleep(getSimulatedProcessingTime(document.getDocumentType()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Generate realistic OCR text based on document type
        String extractedText = generateSimulatedOcrText(document);
        
        // Extract structured data from the OCR text
        Map<String, String> extractedData = extractStructuredData(extractedText, document.getDocumentType());
        
        // Calculate confidence based on document quality factors
        double confidence = calculateConfidence(document, extractedData);
        
        return DocumentResponse.OcrResult.builder()
                .fullText(extractedText)
                .documentNumber(extractedData.get("documentNumber"))
                .holderName(extractedData.get("holderName"))
                .dateOfBirth(extractedData.get("dateOfBirth"))
                .expiryDate(extractedData.get("expiryDate"))
                .issueDate(extractedData.get("issueDate"))
                .confidence(confidence)
                .processingTime(calculateProcessingTime(startTime))
                .build();
    }
    
    private String generateSimulatedOcrText(Document document) {
        String personName = "John A. Brown"; // In real implementation, get from person entity
        
        switch (document.getDocumentType()) {
            case PASSPORT:
                return String.format("""
                    JAMAICA
                    PASSPORT
                    
                    Type: P
                    Country Code: JAM
                    Passport No: J1234567
                    
                    Surname: BROWN
                    Given Names: JOHN ANDREW
                    
                    Nationality: JAMAICAN
                    Date of Birth: 15/05/1990
                    Place of Birth: KINGSTON, JAMAICA
                    Sex: M
                    
                    Date of Issue: 01/01/2020
                    Date of Expiry: 31/12/2029
                    Authority: PASSPORT IMMIGRATION & CITIZENSHIP AGENCY
                    """);
                
            case DRIVER_LICENSE:
                return String.format("""
                    ISLAND TRAFFIC AUTHORITY
                    DRIVER'S LICENCE
                    
                    Licence No: DL987654321
                    Class: 1, 2
                    
                    Name: %s
                    DOB: 15/05/1990
                    Address: 123 HOPE ROAD, KINGSTON
                    
                    Issue Date: 01/06/2020
                    Expiry Date: 15/05/2025
                    """, personName.toUpperCase());
                
            case NATIONAL_ID:
                return String.format("""
                    ELECTORAL OFFICE OF JAMAICA
                    NATIONAL IDENTIFICATION
                    
                    ID No: ID123456789
                    Name: %s
                    DOB: 15/05/1990
                    Address: 123 HOPE ROAD
                    KINGSTON, ST. ANDREW
                    """, personName.toUpperCase());
                
            case UTILITY_BILL:
                return String.format("""
                    JAMAICA PUBLIC SERVICE COMPANY
                    ELECTRICITY BILL
                    
                    Account: 123456789
                    Customer: %s
                    Service Address: 123 Hope Road
                    Kingston, St. Andrew
                    
                    Bill Date: 01/11/2024
                    Due Date: 01/12/2024
                    Amount Due: JMD 15,450.00
                    """, personName);
                
            default:
                return String.format("""
                    DOCUMENT CONTENT
                    
                    Name: %s
                    Date: %s
                    Reference: DOC123456
                    """, personName, LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }
    
    private Map<String, String> extractStructuredData(String ocrText, DocumentType documentType) {
        Map<String, String> extractedData = new HashMap<>();
        
        Pattern[] patterns = DOCUMENT_PATTERNS.get(documentType);
        if (patterns == null) {
            return extractedData;
        }
        
        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(ocrText);
            if (matcher.find()) {
                String key = determineKeyFromPattern(pattern.pattern());
                extractedData.put(key, matcher.group(1).trim());
            }
        }
        
        return extractedData;
    }
    
    private String determineKeyFromPattern(String patternString) {
        if (patternString.contains("passport.*no") || patternString.contains("licence.*no") || patternString.contains("id.*no")) {
            return "documentNumber";
        } else if (patternString.contains("surname") || patternString.contains("name")) {
            return "holderName";
        } else if (patternString.contains("birth")) {
            return "dateOfBirth";
        } else if (patternString.contains("expiry")) {
            return "expiryDate";
        } else if (patternString.contains("issue")) {
            return "issueDate";
        }
        return "unknown";
    }
    
    private double calculateConfidence(Document document, Map<String, String> extractedData) {
        double confidence = 0.7; // Base confidence
        
        // Increase confidence based on successfully extracted fields
        if (extractedData.containsKey("documentNumber")) confidence += 0.1;
        if (extractedData.containsKey("holderName")) confidence += 0.1;
        if (extractedData.containsKey("dateOfBirth")) confidence += 0.05;
        
        // Adjust based on file type (PDFs generally have higher accuracy)
        if (document.getContentType().contains("pdf")) {
            confidence += 0.05;
        }
        
        // Simulate file quality factors
        if (document.getFileSize() > 100000) { // Larger files often have better quality
            confidence += 0.02;
        }
        
        return Math.min(confidence, 1.0);
    }
    
    private long getSimulatedProcessingTime(DocumentType documentType) {
        // Simulate different processing times based on document complexity
        switch (documentType) {
            case PASSPORT:
                return 2000 + (long)(Math.random() * 1000); // 2-3 seconds
            case DRIVER_LICENSE:
                return 1500 + (long)(Math.random() * 800); // 1.5-2.3 seconds
            case NATIONAL_ID:
                return 1200 + (long)(Math.random() * 600); // 1.2-1.8 seconds
            case UTILITY_BILL:
                return 1000 + (long)(Math.random() * 500); // 1-1.5 seconds
            default:
                return 1000 + (long)(Math.random() * 1000); // 1-2 seconds
        }
    }
    
    private String calculateProcessingTime(LocalDateTime startTime) {
        long duration = java.time.Duration.between(startTime, LocalDateTime.now()).toMillis();
        return duration + "ms";
    }
}