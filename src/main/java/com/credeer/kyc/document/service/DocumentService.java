package com.credeer.kyc.document.service;

import com.credeer.kyc.document.dto.DocumentResponse;
import com.credeer.kyc.document.dto.DocumentUploadRequest;
import com.credeer.kyc.document.entity.Document;
import com.credeer.kyc.document.entity.DocumentStatus;
import com.credeer.kyc.document.entity.DocumentType;
import com.credeer.kyc.document.repository.DocumentRepository;
import com.credeer.kyc.user.repository.PersonRepository;
import com.credeer.kyc.user.Person;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentService {
    
    private final DocumentRepository documentRepository;
    private final PersonRepository personRepository;
    private final FileStorageService fileStorageService;
    private final OcrService ocrService;
    
    public DocumentResponse uploadDocument(DocumentUploadRequest request) throws IOException {
        log.info("Uploading document of type {} for person {}", 
                request.getDocumentType(), request.getPersonId());
        
        // Validate person exists
        Person person = personRepository.findById(request.getPersonId())
                .orElseThrow(() -> new RuntimeException("Person not found with ID: " + request.getPersonId()));
        
        MultipartFile file = request.getFile();
        
        // Calculate file checksum to prevent duplicates
        String checksum = fileStorageService.calculateChecksum(file);
        
        // Check for duplicate documents
        if (documentRepository.existsByChecksumAndPersonId(checksum, request.getPersonId())) {
            throw new RuntimeException("Document with same content already exists for this person");
        }
        
        // Store file
        String filePath = fileStorageService.storeFile(file, request.getPersonId());
        
        // Create document entity
        Document document = new Document();
        document.setFileName(generateUniqueFileName(file.getOriginalFilename()));
        document.setOriginalFileName(file.getOriginalFilename());
        document.setFilePath(filePath);
        document.setContentType(file.getContentType());
        document.setFileSize(file.getSize());
        document.setDocumentType(request.getDocumentType());
        document.setPerson(person);
        document.setChecksum(checksum);
        document.setUploadedAt(LocalDateTime.now());
        
        Document savedDocument = documentRepository.save(document);
        
        // Start asynchronous OCR processing
        processDocumentAsync(savedDocument);
        
        log.info("Document uploaded successfully with ID: {}", savedDocument.getId());
        
        return mapToResponse(savedDocument);
    }
    
    @Async("verificationExecutor")
    public CompletableFuture<Void> processDocumentAsync(Document document) {
        return CompletableFuture.runAsync(() -> {
            try {
                log.info("Starting async processing for document ID: {}", document.getId());
                
                // Update status to processing
                document.setStatus(DocumentStatus.PROCESSING);
                documentRepository.save(document);
                
                // Perform OCR
                DocumentResponse.OcrResult ocrResult = ocrService.processDocument(document).join();
                
                // Update document with OCR results
                document.setExtractedText(ocrResult.getFullText());
                document.setOcrData(formatOcrData(ocrResult));
                document.setStatus(DocumentStatus.OCR_COMPLETED);
                document.setProcessedAt(LocalDateTime.now());
                
                // Perform basic validation
                validateDocument(document, ocrResult);
                
                documentRepository.save(document);
                
                log.info("Document processing completed for ID: {}", document.getId());
                
            } catch (Exception e) {
                log.error("Error processing document ID: {}", document.getId(), e);
                
                // Update document with error status
                document.setStatus(DocumentStatus.REJECTED);
                document.setValidationErrors("Processing failed: " + e.getMessage());
                documentRepository.save(document);
            }
        });
    }
    
    @Transactional(readOnly = true)
    public Optional<DocumentResponse> getDocumentById(Long id) {
        return documentRepository.findById(id)
                .map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByPersonId(Long personId) {
        return documentRepository.findByPersonId(personId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByPersonIdAndType(Long personId, DocumentType documentType) {
        return documentRepository.findByPersonIdAndDocumentType(personId, documentType)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public Page<DocumentResponse> getAllDocuments(Pageable pageable) {
        return documentRepository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByStatus(DocumentStatus status) {
        return documentRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    public DocumentResponse verifyDocument(Long documentId, String verifiedBy) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found with ID: " + documentId));
        
        log.info("Verifying document ID: {} by: {}", documentId, verifiedBy);
        
        document.setIsVerified(true);
        document.setVerifiedBy(verifiedBy);
        document.setVerifiedAt(LocalDateTime.now());
        document.setStatus(DocumentStatus.VERIFIED);
        
        Document updatedDocument = documentRepository.save(document);
        return mapToResponse(updatedDocument);
    }
    
    public DocumentResponse rejectDocument(Long documentId, String rejectionReason, String rejectedBy) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found with ID: " + documentId));
        
        log.info("Rejecting document ID: {} by: {} for reason: {}", documentId, rejectedBy, rejectionReason);
        
        document.setIsVerified(false);
        document.setVerifiedBy(rejectedBy);
        document.setVerifiedAt(LocalDateTime.now());
        document.setStatus(DocumentStatus.REJECTED);
        document.setValidationErrors(rejectionReason);
        
        Document updatedDocument = documentRepository.save(document);
        return mapToResponse(updatedDocument);
    }
    
    public byte[] downloadDocument(Long documentId) throws IOException {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found with ID: " + documentId));
        
        log.info("Downloading document ID: {}", documentId);
        
        return fileStorageService.loadFileAsBytes(document.getFilePath());
    }
    
    public void deleteDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found with ID: " + documentId));
        
        log.info("Deleting document ID: {}", documentId);
        
        // Delete file from storage
        fileStorageService.deleteFile(document.getFilePath());
        
        // Delete database record
        documentRepository.delete(document);
    }
    
    @Transactional(readOnly = true)
    public DocumentStatistics getDocumentStatistics() {
        long totalDocuments = documentRepository.count();
        long uploadedCount = documentRepository.countByStatus(DocumentStatus.UPLOADED);
        long processingCount = documentRepository.countByStatus(DocumentStatus.PROCESSING);
        long verifiedCount = documentRepository.countByStatus(DocumentStatus.VERIFIED);
        long rejectedCount = documentRepository.countByStatus(DocumentStatus.REJECTED);
        
        return DocumentStatistics.builder()
                .totalDocuments(totalDocuments)
                .uploadedCount(uploadedCount)
                .processingCount(processingCount)
                .verifiedCount(verifiedCount)
                .rejectedCount(rejectedCount)
                .build();
    }
    
    private void validateDocument(Document document, DocumentResponse.OcrResult ocrResult) {
        StringBuilder validationErrors = new StringBuilder();
        
        // Check OCR confidence
        if (ocrResult.getConfidence() < 0.6) {
            validationErrors.append("Low OCR confidence: ").append(ocrResult.getConfidence()).append("; ");
        }
        
        // Check for required fields based on document type
        switch (document.getDocumentType()) {
            case PASSPORT:
            case NATIONAL_ID:
            case DRIVER_LICENSE:
                if (ocrResult.getDocumentNumber() == null || ocrResult.getDocumentNumber().trim().isEmpty()) {
                    validationErrors.append("Document number not found; ");
                }
                if (ocrResult.getHolderName() == null || ocrResult.getHolderName().trim().isEmpty()) {
                    validationErrors.append("Holder name not found; ");
                }
                break;
        }
        
        if (validationErrors.length() > 0) {
            document.setValidationErrors(validationErrors.toString());
            document.setStatus(DocumentStatus.VERIFICATION_PENDING);
        } else {
            document.setStatus(DocumentStatus.VALIDATED);
        }
    }
    
    private String formatOcrData(DocumentResponse.OcrResult ocrResult) {
        return String.format("""
                {
                    "documentNumber": "%s",
                    "holderName": "%s", 
                    "dateOfBirth": "%s",
                    "expiryDate": "%s",
                    "confidence": %.2f,
                    "processingTime": "%s"
                }
                """, 
                ocrResult.getDocumentNumber(),
                ocrResult.getHolderName(),
                ocrResult.getDateOfBirth(),
                ocrResult.getExpiryDate(),
                ocrResult.getConfidence(),
                ocrResult.getProcessingTime());
    }
    
    private String generateUniqueFileName(String originalFileName) {
        String extension = "";
        int lastDotIndex = originalFileName.lastIndexOf('.');
        if (lastDotIndex != -1) {
            extension = originalFileName.substring(lastDotIndex);
        }
        
        return LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) 
                + "_" + System.nanoTime() + extension;
    }
    
    private DocumentResponse mapToResponse(Document document) {
        DocumentResponse.OcrResult ocrResult = null;
        
        if (document.getOcrData() != null) {
            // Parse OCR data from stored JSON
            try {
                // Simple parsing for demo - in production use proper JSON parsing
                ocrResult = DocumentResponse.OcrResult.builder()
                        .fullText(document.getExtractedText())
                        .confidence(0.85) // Default confidence for demo
                        .build();
            } catch (Exception e) {
                log.warn("Error parsing OCR data for document {}: {}", document.getId(), e.getMessage());
            }
        }
        
        return DocumentResponse.builder()
                .id(document.getId())
                .fileName(document.getFileName())
                .originalFileName(document.getOriginalFileName())
                .contentType(document.getContentType())
                .fileSize(document.getFileSize())
                .documentType(document.getDocumentType())
                .status(document.getStatus())
                .personId(document.getPerson().getId())
                .uploadedAt(document.getUploadedAt())
                .processedAt(document.getProcessedAt())
                .extractedText(document.getExtractedText())
                .isVerified(document.getIsVerified())
                .verifiedBy(document.getVerifiedBy())
                .verifiedAt(document.getVerifiedAt())
                .downloadUrl(fileStorageService.generateDownloadUrl(document.getFilePath(), document.getId()))
                .ocrResult(ocrResult)
                .build();
    }
    
    @lombok.Data
    @lombok.Builder
    public static class DocumentStatistics {
        private long totalDocuments;
        private long uploadedCount;
        private long processingCount;
        private long verifiedCount;
        private long rejectedCount;
        
        public double getVerificationRate() {
            return totalDocuments > 0 ? (double) verifiedCount / totalDocuments * 100 : 0;
        }
        
        public double getRejectionRate() {
            return totalDocuments > 0 ? (double) rejectedCount / totalDocuments * 100 : 0;
        }
    }
}