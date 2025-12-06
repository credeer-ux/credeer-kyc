package com.credeer.kyc.integration.controller;

import com.credeer.kyc.integration.dto.*;
import com.credeer.kyc.integration.service.*;
import com.credeer.kyc.user.repository.PersonRepository;
import com.credeer.kyc.user.Person;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/verification")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class VerificationController {
    
    private final TrnVerificationService trnVerificationService;
    private final AddressVerificationService addressVerificationService;
    private final IdentityVerificationService identityVerificationService;
    private final KycVerificationOrchestrator verificationOrchestrator;
    private final PersonRepository personRepository;
    
    @PostMapping("/trn")
    public CompletableFuture<ResponseEntity<TrnVerificationResponse>> verifyTrn(
            @RequestBody TrnVerificationRequest request) {
        
        log.info("Received TRN verification request for TRN: {}", request.getTrn());
        
        return trnVerificationService.verifyTrn(request)
                .thenApply(ResponseEntity::ok);
    }
    
    @PostMapping("/address")
    public CompletableFuture<ResponseEntity<AddressVerificationResponse>> verifyAddress(
            @RequestBody AddressVerificationRequest request) {
        
        log.info("Received address verification request for: {} in {}", 
                request.getStreet(), request.getParish());
        
        return addressVerificationService.verifyAddress(request)
                .thenApply(ResponseEntity::ok);
    }
    
    @PostMapping("/identity")
    public CompletableFuture<ResponseEntity<IdentityVerificationResponse>> verifyIdentity(
            @RequestBody IdentityVerificationRequest request) {
        
        log.info("Received identity verification request for ID: {} type: {}", 
                request.getIdNumber(), request.getIdType());
        
        return identityVerificationService.verifyIdentity(request)
                .thenApply(ResponseEntity::ok);
    }
    
    @PostMapping("/person/{personId}/full")
    public CompletableFuture<ResponseEntity<KycVerificationResult>> performFullVerification(
            @PathVariable Long personId) {
        
        log.info("Received full KYC verification request for person ID: {}", personId);
        
        return personRepository.findById(personId)
                .map(person -> verificationOrchestrator.performFullVerification(person)
                        .thenApply(ResponseEntity::ok))
                .orElse(CompletableFuture.completedFuture(ResponseEntity.notFound().build()));
    }
    
    @GetMapping("/trn/{trn}/status")
    public CompletableFuture<ResponseEntity<Boolean>> isTrnActive(@PathVariable String trn) {
        return trnVerificationService.isTrnActive(trn)
                .thenApply(ResponseEntity::ok);
    }
    
    @GetMapping("/address/standardize")
    public CompletableFuture<ResponseEntity<String>> standardizeAddress(
            @RequestParam String street,
            @RequestParam String parish) {
        
        return addressVerificationService.standardizeAddress(street, parish)
                .thenApply(ResponseEntity::ok);
    }
}