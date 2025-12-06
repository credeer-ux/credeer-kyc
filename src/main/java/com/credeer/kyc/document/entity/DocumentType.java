package com.credeer.kyc.document.entity;

public enum DocumentType {
    // Identity Documents
    PASSPORT,
    NATIONAL_ID,
    DRIVER_LICENSE,
    VOTER_ID,
    
    // Proof of Address
    UTILITY_BILL,
    BANK_STATEMENT,
    LEASE_AGREEMENT,
    PROPERTY_TAX_BILL,
    
    // Employment Documents
    EMPLOYMENT_LETTER,
    PAYSLIP,
    BUSINESS_REGISTRATION,
    TAX_COMPLIANCE_CERTIFICATE,
    
    // Photos
    PASSPORT_PHOTO,
    SELFIE_WITH_ID,
    
    // Supporting Documents
    BIRTH_CERTIFICATE,
    MARRIAGE_CERTIFICATE,
    POLICE_RECORD,
    REFERENCE_LETTER,
    
    // Other
    OTHER
}