package com.credeer.kyc.user.controller;

import com.credeer.kyc.user.KYCStatus;
import com.credeer.kyc.user.dto.*;
import com.credeer.kyc.user.service.PersonService;
import com.credeer.kyc.integration.dto.KycVerificationResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/persons")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*") // Configure properly for production
public class PersonController {
    
    private final PersonService personService;
    
    @PostMapping
    public ResponseEntity<PersonResponse> registerPerson(@Valid @RequestBody PersonRegistrationRequest request) {
        log.info("Received person registration request for: {} {}", 
                request.getFirstName(), request.getLastName());
        
        try {
            PersonResponse response = personService.registerPerson(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            log.error("Error registering person: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PersonResponse> getPersonById(@PathVariable Long id) {
        return personService.getPersonById(id)
                .map(person -> ResponseEntity.ok(person))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/trn/{trn}")
    public ResponseEntity<PersonResponse> getPersonByTrn(@PathVariable String trn) {
        return personService.getPersonByTrn(trn)
                .map(person -> ResponseEntity.ok(person))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    public ResponseEntity<Page<PersonResponse>> getAllPersons(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : 
                Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<PersonResponse> persons = personService.getAllPersons(pageable);
        
        return ResponseEntity.ok(persons);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<PersonResponse>> getPersonsByStatus(@PathVariable KYCStatus status) {
        List<PersonResponse> persons = personService.getPersonsByStatus(status);
        return ResponseEntity.ok(persons);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PersonResponse> updatePerson(
            @PathVariable Long id,
            @Valid @RequestBody PersonRegistrationRequest request) {
        
        try {
            PersonResponse response = personService.updatePersonDetails(id, request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Error updating person {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<PersonResponse> updateKycStatus(
            @PathVariable Long id,
            @Valid @RequestBody KYCStatusUpdateRequest request) {
        
        try {
            PersonResponse response = personService.updateKycStatus(id, request);
            log.info("Updated KYC status for person {} to {}", id, request.getKycStatus());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Error updating KYC status for person {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/{id}/verify")
    public CompletableFuture<ResponseEntity<KycVerificationResult>> performFullVerification(
            @PathVariable Long id) {
        
        log.info("Received full verification request for person ID: {}", id);
        
        try {
            return personService.performFullVerification(id)
                    .thenApply(ResponseEntity::ok);
        } catch (RuntimeException e) {
            log.error("Error starting verification for person {}: {}", id, e.getMessage());
            return CompletableFuture.completedFuture(ResponseEntity.notFound().build());
        }
    }
}