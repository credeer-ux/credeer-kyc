package com.credeer.kyc.user.controller;

import com.credeer.kyc.config.JamaicaKycConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/v1/validation")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class KycValidationController {
    
    @GetMapping("/parishes")
    public ResponseEntity<List<String>> getJamaicaParishes() {
        return ResponseEntity.ok(JamaicaKycConstants.JAMAICA_PARISHES);
    }
    
    @PostMapping("/trn")
    public ResponseEntity<Map<String, Object>> validateTrn(@RequestBody Map<String, String> request) {
        String trn = request.get("trn");
        Map<String, Object> response = new HashMap<>();
        
        boolean isValid = trn != null && Pattern.matches(JamaicaKycConstants.TRN_REGEX, trn);
        response.put("valid", isValid);
        response.put("message", isValid ? "Valid TRN format" : "TRN must be 9 digits");
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/phone")
    public ResponseEntity<Map<String, Object>> validatePhoneNumber(@RequestBody Map<String, String> request) {
        String phoneNumber = request.get("phoneNumber");
        Map<String, Object> response = new HashMap<>();
        
        boolean isValid = phoneNumber != null && Pattern.matches(JamaicaKycConstants.JAMAICA_PHONE_REGEX, phoneNumber);
        response.put("valid", isValid);
        response.put("message", isValid ? "Valid Jamaica phone number" : "Invalid Jamaica phone number format");
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/parish")
    public ResponseEntity<Map<String, Object>> validateParish(@RequestBody Map<String, String> request) {
        String parish = request.get("parish");
        Map<String, Object> response = new HashMap<>();
        
        boolean isValid = JamaicaKycConstants.isValidParish(parish);
        response.put("valid", isValid);
        response.put("message", isValid ? "Valid Jamaica parish" : "Invalid Jamaica parish");
        
        return ResponseEntity.ok(response);
    }
}