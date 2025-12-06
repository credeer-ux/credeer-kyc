package com.credeer.kyc.document.controller;

import com.credeer.kyc.document.dto.DocumentResponse;
import com.credeer.kyc.document.dto.DocumentUploadRequest;
import com.credeer.kyc.document.entity.DocumentStatus;
import com.credeer.kyc.document.entity.DocumentType;
import com.credeer.kyc.document.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class DocumentController {
    
    private final DocumentService documentService;
    
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") DocumentType documentType,
            @RequestParam("personId") Long personId,
            @RequestParam(value = "description", required = false) String description) {
        
        try {
            log.info("Received document upload request: type={}, personId={}, file={}", 
                    documentType, personId, file.getOriginalFilename());
            
            DocumentUploadRequest request = new DocumentUploadRequest();
            request.setFile(file);
            request.setDocumentType(documentType);
            request.setPersonId(personId);
            request.setDescription(description);
            
            DocumentResponse response = documentService.uploadDocument(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            log.error("Invalid document upload request: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            log.error("Error uploading document: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (RuntimeException e) {
            log.error("Runtime error uploading document: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocumentById(@PathVariable Long id) {
        return documentService.getDocumentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    public ResponseEntity<Page<DocumentResponse>> getAllDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "uploadedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : 
                Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<DocumentResponse> documents = documentService.getAllDocuments(pageable);
        
        return ResponseEntity.ok(documents);
    }
    
    @GetMapping("/person/{personId}")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByPersonId(@PathVariable Long personId) {
        List<DocumentResponse> documents = documentService.getDocumentsByPersonId(personId);
        return ResponseEntity.ok(documents);
    }
    
    @GetMapping("/person/{personId}/type/{documentType}")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByPersonIdAndType(
            @PathVariable Long personId,
            @PathVariable DocumentType documentType) {
        
        List<DocumentResponse> documents = documentService.getDocumentsByPersonIdAndType(personId, documentType);
        return ResponseEntity.ok(documents);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<DocumentResponse>> getDocumentsByStatus(@PathVariable DocumentStatus status) {
        List<DocumentResponse> documents = documentService.getDocumentsByStatus(status);
        return ResponseEntity.ok(documents);
    }
    
    @PostMapping("/{id}/verify")
    public ResponseEntity<DocumentResponse> verifyDocument(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        try {
            String verifiedBy = request.get("verifiedBy");
            if (verifiedBy == null || verifiedBy.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            DocumentResponse response = documentService.verifyDocument(id, verifiedBy);
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            log.error("Error verifying document {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/{id}/reject")
    public ResponseEntity<DocumentResponse> rejectDocument(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        try {
            String rejectedBy = request.get("rejectedBy");
            String rejectionReason = request.get("rejectionReason");
            
            if (rejectedBy == null || rejectionReason == null) {
                return ResponseEntity.badRequest().build();
            }
            
            DocumentResponse response = documentService.rejectDocument(id, rejectionReason, rejectedBy);
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            log.error("Error rejecting document {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable Long id) {
        try {
            byte[] documentData = documentService.downloadDocument(id);
            
            // Get document info for proper headers
            DocumentResponse document = documentService.getDocumentById(id)
                    .orElseThrow(() -> new RuntimeException("Document not found"));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(document.getContentType()));
            headers.setContentDispositionFormData("attachment", document.getOriginalFileName());
            headers.setContentLength(documentData.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(documentData);
                    
        } catch (IOException e) {
            log.error("Error downloading document {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (RuntimeException e) {
            log.error("Document not found: {}", id);
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        try {
            documentService.deleteDocument(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting document {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/statistics")
    public ResponseEntity<DocumentService.DocumentStatistics> getDocumentStatistics() {
        DocumentService.DocumentStatistics stats = documentService.getDocumentStatistics();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/types")
    public ResponseEntity<DocumentType[]> getDocumentTypes() {
        return ResponseEntity.ok(DocumentType.values());
    }
    
    @GetMapping("/statuses")
    public ResponseEntity<DocumentStatus[]> getDocumentStatuses() {
        return ResponseEntity.ok(DocumentStatus.values());
    }
}