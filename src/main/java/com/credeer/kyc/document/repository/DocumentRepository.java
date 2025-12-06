package com.credeer.kyc.document.repository;

import com.credeer.kyc.document.entity.Document;
import com.credeer.kyc.document.entity.DocumentStatus;
import com.credeer.kyc.document.entity.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    
    List<Document> findByPersonId(Long personId);
    
    List<Document> findByPersonIdAndDocumentType(Long personId, DocumentType documentType);
    
    List<Document> findByStatus(DocumentStatus status);
    
    List<Document> findByPersonIdAndStatus(Long personId, DocumentStatus status);
    
    @Query("SELECT d FROM Document d WHERE d.person.id = :personId AND d.documentType = :documentType AND d.status = :status")
    Optional<Document> findByPersonIdAndDocumentTypeAndStatus(
            @Param("personId") Long personId, 
            @Param("documentType") DocumentType documentType,
            @Param("status") DocumentStatus status);
    
    @Query("SELECT d FROM Document d WHERE d.uploadedAt BETWEEN :startDate AND :endDate")
    List<Document> findByUploadedAtBetween(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(d) FROM Document d WHERE d.status = :status")
    Long countByStatus(@Param("status") DocumentStatus status);
    
    @Query("SELECT d FROM Document d WHERE d.status = 'PROCESSING' AND d.uploadedAt < :cutoffTime")
    List<Document> findStuckProcessingDocuments(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    boolean existsByChecksumAndPersonId(String checksum, Long personId);
}