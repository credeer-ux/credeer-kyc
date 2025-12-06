package com.credeer.kyc.document.entity;

public enum DocumentStatus {
    UPLOADED,           // Initial upload state
    PROCESSING,         // Being processed by OCR
    OCR_COMPLETED,      // OCR processing finished
    VALIDATED,          // Document format and content validated
    VERIFICATION_PENDING, // Awaiting manual verification
    VERIFIED,           // Manually verified as authentic
    REJECTED,           // Rejected due to issues
    EXPIRED            // Document has expired
}