package com.credeer.kyc.user.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KycStatistics {
    private long totalPersons;
    private long verifiedCount;
    private long pendingCount;
    private long rejectedCount;
    
    public double getVerificationRate() {
        return totalPersons > 0 ? (double) verifiedCount / totalPersons * 100 : 0;
    }
    
    public double getPendingRate() {
        return totalPersons > 0 ? (double) pendingCount / totalPersons * 100 : 0;
    }
    
    public double getRejectionRate() {
        return totalPersons > 0 ? (double) rejectedCount / totalPersons * 100 : 0;
    }
}