package com.credeer.kyc.user.controller;

import com.credeer.kyc.user.dto.KycStatistics;
import com.credeer.kyc.user.service.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/kyc")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class KycStatsController {
    
    private final PersonService personService;
    
    @GetMapping("/statistics")
    public ResponseEntity<KycStatistics> getKycStatistics() {
        KycStatistics stats = personService.getKycStatistics();
        return ResponseEntity.ok(stats);
    }
}